package com.example.ui

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ExcelExportHelper
import com.example.data.UploadFile
import com.example.data.VehicleRecord
import com.example.data.VehicleRepository
import com.example.data.ScoredVehicleRecord
import com.example.data.SearchType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

enum class AppTab {
    SEARCH,
    MARKED_RECORDS,
    DASHBOARD,
    UPLOAD
}

enum class MarkedFilter(val label: String) {
    ALL("All"),
    MARKED("Marked"),
    UNMARKED("Unmarked")
}

data class UploadTask(
    val id: String,
    val fileName: String,
    val progress: Float,
    val status: String, // "Processing", "Completed", "Failed"
    val errorMessage: String? = null
)

class SearchViewModel(private val repository: VehicleRepository) : ViewModel() {

    // Cache of precompiled Regexes for fast sorting/filtering
    private val regexCache = ConcurrentHashMap<String, Regex>()

    // Tab Management
    private val _currentTab = MutableStateFlow(AppTab.SEARCH)
    val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

    fun selectTab(tab: AppTab) {
        _currentTab.value = tab
    }

    // Search Mode / Type Isolation
    private val _activeSearchType = MutableStateFlow(SearchType.VEHICLE_NUMBER)
    val activeSearchType: StateFlow<SearchType> = _activeSearchType.asStateFlow()

    private val _hasEngineColumnData = MutableStateFlow(true)
    val hasEngineColumnData: StateFlow<Boolean> = _hasEngineColumnData.asStateFlow()

    private val _hasChassisColumnData = MutableStateFlow(true)
    val hasChassisColumnData: StateFlow<Boolean> = _hasChassisColumnData.asStateFlow()

    private val _hasRegColumnData = MutableStateFlow(true)
    val hasRegColumnData: StateFlow<Boolean> = _hasRegColumnData.asStateFlow()

    fun selectSearchType(type: SearchType) {
        if (_activeSearchType.value != type) {
            _activeSearchType.value = type
            checkColumnAvailability()
            if (_searchQuery.value.trim().isNotEmpty()) {
                onSearchQueryChanged(_searchQuery.value)
            }
        }
    }

    fun checkColumnAvailability() {
        viewModelScope.launch {
            try {
                _hasEngineColumnData.value = repository.hasEngineNumberData()
                _hasChassisColumnData.value = repository.hasChassisNumberData()
                _hasRegColumnData.value = repository.hasRegistrationNumberData()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Search Operations
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    private val _searchResults = MutableStateFlow<List<ScoredVehicleRecord>>(emptyList())
    val searchResults: StateFlow<List<ScoredVehicleRecord>> = _searchResults.asStateFlow()

    private val _selectedMonthFilter = MutableStateFlow("All")
    val selectedMonthFilter: StateFlow<String> = _selectedMonthFilter.asStateFlow()

    // Marked Filter: All | Marked | Unmarked
    private val _markedFilter = MutableStateFlow(MarkedFilter.ALL)
    val markedFilter: StateFlow<MarkedFilter> = _markedFilter.asStateFlow()

    fun setMarkedFilter(filter: MarkedFilter) {
        _markedFilter.value = filter
    }

    // Reset and Clear
    fun clearSearch() {
        _searchQuery.value = ""
        _searchResults.value = emptyList()
        searchJob?.cancel()
        _isSearching.value = false
        clearSortAndFilter()
    }

    // Sort and Filter States
    private val _sortColumn = MutableStateFlow<String?>(null)
    val sortColumn: StateFlow<String?> = _sortColumn.asStateFlow()

    private val _sortAscending = MutableStateFlow(true)
    val sortAscending: StateFlow<Boolean> = _sortAscending.asStateFlow()

    private val _filterColumn = MutableStateFlow<String?>(null)
    val filterColumn: StateFlow<String?> = _filterColumn.asStateFlow()

    private val _filterValue = MutableStateFlow<String?>(null)
    val filterValue: StateFlow<String?> = _filterValue.asStateFlow()

    // Helper to extract nested or standard field value for sorting/filtering
    fun getRecordFieldValue(record: VehicleRecord, column: String): String {
        val colUpper = column.uppercase(Locale.ROOT)
        when (colUpper) {
            "AGREEMENTNO", "AGREEMENT NO", "AGREEMENT", "LOAN NO", "ACCOUNT NO" ->
                return record.agreementNo
            "REGDNUM", "REG NO", "REGISTRATION NO", "REGISTRATION", "VEHICLE NUMBER", "VEHICLENO" -> 
                return record.registrationNoOriginal.ifEmpty { record.registrationNo }
            "CHASSIS NUMBER", "CHASSIS NO", "CHASSIS", "CHASIS NO", "CHASIS", "CHS NO" -> 
                return record.chassisNoOriginal.ifEmpty { record.chassisNo }
            "ENGINE NO", "ENGINE", "ENGINENUM", "ENGNO", "ENGINGNO" -> 
                return record.engineNoOriginal.ifEmpty { record.engineNo }
            "OWNER NAME", "OWNER", "CUSTOMER NAME", "CUST NAME" -> 
                return record.ownerName
            "MODEL", "VEHICLE MODEL" -> 
                return record.vehicleModel
            "ADDRESS" -> 
                return record.address
            "MARKED", "FOLLOW UP", "STATUS" ->
                return if (record.isMarked) "MARKED" else ""
        }
        val regex = regexCache.getOrPut(column) {
            Regex("\"" + Regex.escape(column) + "\"\\s*:\\s*\"([^\"]*)\"", RegexOption.IGNORE_CASE)
        }
        val match = regex.find(record.extraFieldsJson)
        if (match != null) {
            return match.groupValues[1]
        }
        return ""
    }

    private val _dbColumns = MutableStateFlow<Set<String>>(emptySet())
    val dbColumns: StateFlow<Set<String>> = _dbColumns.asStateFlow()

    fun loadDatabaseColumns() {
        viewModelScope.launch {
            try {
                val samples = repository.getSampleRecords()
                val colSet = mutableSetOf<String>()
                samples.forEach { record ->
                    if (record.extraFieldsJson.isNotEmpty() && record.extraFieldsJson != "{}") {
                        val regex = Regex("\"([^\"]+)\"\\s*:\\s*\"[^\"]*\"")
                        val matches = regex.findAll(record.extraFieldsJson)
                        matches.forEach { match ->
                            val key = match.groupValues[1].trim()
                            if (key.isNotEmpty()) {
                                colSet.add(key.uppercase(Locale.ROOT))
                            }
                        }
                    }
                }
                _dbColumns.value = colSet
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Dynamic list of sorting/filtering columns available in database
    val availableColumns: StateFlow<List<String>> = _dbColumns.map { dbCols ->
        val cols = mutableSetOf<String>()
        cols.add("AGREEMENTNO")
        cols.add("ZONE")
        cols.add("REG NO")
        cols.add("REGDNUM")
        cols.add("OWNER NAME")
        cols.add("MODEL")
        cols.add("ENGINE NO")
        cols.add("ADDRESS")
        
        cols.addAll(dbCols)
        cols.toList()
    }.flowOn(Dispatchers.Default)
     .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), listOf("AGREEMENTNO", "ZONE", "REG NO", "REGDNUM", "OWNER NAME", "MODEL", "ENGINE NO", "ADDRESS"))

    // Helper data holder for multi-flow combine
    private data class FilterSortConfig(
        val sCol: String?,
        val sAsc: Boolean,
        val fCol: String?,
        val fVal: String?,
        val mFilter: MarkedFilter
    )

    // Combined reactive sorted and filtered search results
    val sortedFilteredResults: StateFlow<List<ScoredVehicleRecord>> = combine(
        _searchResults,
        combine(_sortColumn, _sortAscending, _filterColumn, _filterValue, _markedFilter) { sCol, sAsc, fCol, fVal, mFilter ->
            FilterSortConfig(sCol, sAsc, fCol, fVal, mFilter)
        }
    ) { results, config ->
        var list = results

        // 1. Apply Marked filter
        when (config.mFilter) {
            MarkedFilter.MARKED -> list = list.filter { it.record.isMarked }
            MarkedFilter.UNMARKED -> list = list.filter { !it.record.isMarked }
            MarkedFilter.ALL -> {}
        }

        // 2. Apply Filtering if active
        if (config.fCol != null && !config.fVal.isNullOrEmpty()) {
            list = list.filter { scored ->
                val valStr = getRecordFieldValue(scored.record, config.fCol)
                valStr.contains(config.fVal, ignoreCase = true)
            }
        }

        // 3. Apply Sorting if active
        if (config.sCol != null) {
            list = list.sortedWith { a, b ->
                val valA = getRecordFieldValue(a.record, config.sCol)
                val valB = getRecordFieldValue(b.record, config.sCol)

                val numA = valA.filter { it.isDigit() }.toLongOrNull()
                val numB = valB.filter { it.isDigit() }.toLongOrNull()
                val compareResult = if (numA != null && numB != null) {
                    numA.compareTo(numB)
                } else {
                    valA.compareTo(valB, ignoreCase = true)
                }
                if (config.sAsc) compareResult else -compareResult
            }
        }

        list
    }.flowOn(Dispatchers.Default)
     .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Direct toggle actions for columns
    fun toggleSortColumn(column: String) {
        val currentCol = _sortColumn.value
        val currentAsc = _sortAscending.value
        if (currentCol == column) {
            if (currentAsc) {
                _sortAscending.value = false
            } else {
                _sortColumn.value = null
            }
        } else {
            _sortColumn.value = column
            _sortAscending.value = true
        }
    }

    fun setSortColumn(column: String?, ascending: Boolean) {
        _sortColumn.value = column
        _sortAscending.value = ascending
    }

    fun setFilter(column: String?, value: String?) {
        _filterColumn.value = column
        _filterValue.value = value
    }

    fun clearSortAndFilter() {
        _sortColumn.value = null
        _sortAscending.value = true
        _filterColumn.value = null
        _filterValue.value = null
    }

    // Expanded Record sheet
    private val _expandedRecord = MutableStateFlow<VehicleRecord?>(null)
    val expandedRecord: StateFlow<VehicleRecord?> = _expandedRecord.asStateFlow()

    // Upload Tasks Tracking
    private val _activeUploads = MutableStateFlow<List<UploadTask>>(emptyList())
    val activeUploads: StateFlow<List<UploadTask>> = _activeUploads.asStateFlow()

    private val _uploadMonthSelected = MutableStateFlow("")
    val uploadMonthSelected: StateFlow<String> = _uploadMonthSelected.asStateFlow()

    // Database statistics flow
    val allUploadedFiles: StateFlow<List<UploadFile>> = repository.allUploadedFiles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalRecords: StateFlow<Int> = repository.totalRecordCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val totalFiles: StateFlow<Int> = repository.totalFileCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val totalMarked: StateFlow<Int> = repository.totalMarkedCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val unmarkedRecordsCount: StateFlow<Int> = combine(totalRecords, totalMarked) { total, marked ->
        (total - marked).coerceAtLeast(0)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val markedPercentage: StateFlow<String> = combine(totalRecords, totalMarked) { total, marked ->
        if (total > 0) {
            val pct = (marked.toDouble() / total.toDouble()) * 100.0
            String.format(Locale.US, "%.2f%%", pct)
        } else {
            "0.00%"
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "0.00%")

    val allMarkedRecords: StateFlow<List<VehicleRecord>> = repository.allMarkedRecords
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _markedSearchQuery = MutableStateFlow("")
    val markedSearchQuery: StateFlow<String> = _markedSearchQuery.asStateFlow()

    fun setMarkedSearchQuery(query: String) {
        _markedSearchQuery.value = query
    }

    // Filtered marked records strictly within marked set
    val filteredMarkedRecords: StateFlow<List<VehicleRecord>> = combine(
        allMarkedRecords,
        _markedSearchQuery
    ) { records, query ->
        val q = query.trim()
        if (q.isEmpty()) {
            records
        } else {
            val normQ = com.example.data.FileParsingHelper.normalizeSearchField(q)
            records.filter { record ->
                record.registrationNoOriginal.contains(q, ignoreCase = true) ||
                record.registrationNo.contains(normQ, ignoreCase = true) ||
                record.engineNoOriginal.contains(q, ignoreCase = true) ||
                record.engineNo.contains(normQ, ignoreCase = true) ||
                record.chassisNoOriginal.contains(q, ignoreCase = true) ||
                record.chassisNo.contains(normQ, ignoreCase = true) ||
                record.agreementNo.contains(q, ignoreCase = true) ||
                record.ownerName.contains(q, ignoreCase = true) ||
                record.vehicleModel.contains(q, ignoreCase = true) ||
                record.address.contains(q, ignoreCase = true) ||
                record.extraFieldsJson.contains(q, ignoreCase = true)
            }
        }
    }.flowOn(Dispatchers.Default)
     .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Analytics state in-memory
    private val _totalSearchQueriesCount = MutableStateFlow(0)
    val totalSearchQueriesCount: StateFlow<Int> = _totalSearchQueriesCount.asStateFlow()

    private val _searchAnalyticsMap = MutableStateFlow<Map<String, Int>>(emptyMap())
    val searchAnalyticsMap: StateFlow<Map<String, Int>> = _searchAnalyticsMap.asStateFlow()

    private var searchJob: Job? = null

    init {
        // Auto initialize upload target month to current Month
        val sdf = SimpleDateFormat("MMMM yyyy", Locale.US)
        _uploadMonthSelected.value = sdf.format(Date())

        // Load columns on database contents update
        viewModelScope.launch {
            totalRecords.collect { count ->
                if (count > 0) {
                    loadDatabaseColumns()
                } else {
                    _dbColumns.value = emptySet()
                }
            }
        }
    }

    // Unmark Confirmation Dialog State
    private val _pendingUnmarkRecord = MutableStateFlow<VehicleRecord?>(null)
    val pendingUnmarkRecord: StateFlow<VehicleRecord?> = _pendingUnmarkRecord.asStateFlow()

    // Central Request Mark/Unmark function
    fun requestToggleMark(record: VehicleRecord) {
        if (record.isMarked) {
            // Prompt confirmation dialog before unmarking
            _pendingUnmarkRecord.value = record
        } else {
            // Mark directly
            markRecord(record)
        }
    }

    fun cancelUnmark() {
        _pendingUnmarkRecord.value = null
    }

    fun confirmUnmark(onSuccessToast: ((String) -> Unit)? = null) {
        val record = _pendingUnmarkRecord.value ?: return
        _pendingUnmarkRecord.value = null
        unmarkRecord(record, onSuccessToast)
    }

    private fun markRecord(record: VehicleRecord) {
        viewModelScope.launch {
            // Optimistically update memory state
            _searchResults.value = _searchResults.value.map { scored ->
                if (scored.record.id == record.id) {
                    scored.copy(record = scored.record.copy(isMarked = true, marked = "MARKED"))
                } else {
                    scored
                }
            }
            if (_expandedRecord.value?.id == record.id) {
                _expandedRecord.value = _expandedRecord.value?.copy(isMarked = true, marked = "MARKED")
            }

            // Persist to Room DB & update file marked count
            val updated = repository.toggleMarkStatus(record.id, true)
            if (updated != null) {
                _searchResults.value = _searchResults.value.map { scored ->
                    if (scored.record.id == updated.id) {
                        scored.copy(record = updated)
                    } else {
                        scored
                    }
                }
                if (_expandedRecord.value?.id == updated.id) {
                    _expandedRecord.value = updated
                }
            }
        }
    }

    private fun unmarkRecord(record: VehicleRecord, onSuccessToast: ((String) -> Unit)? = null) {
        viewModelScope.launch {
            // Optimistically update memory state
            _searchResults.value = _searchResults.value.map { scored ->
                if (scored.record.id == record.id) {
                    scored.copy(record = scored.record.copy(isMarked = false, marked = ""))
                } else {
                    scored
                }
            }
            if (_expandedRecord.value?.id == record.id) {
                _expandedRecord.value = _expandedRecord.value?.copy(isMarked = false, marked = "")
            }

            // Persist to Room DB & update file marked count
            val updated = repository.toggleMarkStatus(record.id, false)
            if (updated != null) {
                _searchResults.value = _searchResults.value.map { scored ->
                    if (scored.record.id == updated.id) {
                        scored.copy(record = updated)
                    } else {
                        scored
                    }
                }
                if (_expandedRecord.value?.id == updated.id) {
                    _expandedRecord.value = updated
                }
            }
            onSuccessToast?.invoke("Record successfully unmarked.")
        }
    }

    // Toggle Mark/Unmark on a record (delegates to universal confirmation flow)
    fun toggleMarkRecord(record: VehicleRecord) {
        requestToggleMark(record)
    }

    // Exports updated file (Excel/CSV) with MARKED column and prompts download/share
    fun exportUpdatedFile(context: Context, fileId: Int, asCsv: Boolean = false) {
        viewModelScope.launch {
            val file = repository.exportUpdatedFile(context, fileId, asCsv)
            if (file != null) {
                val mimeType = if (asCsv || file.name.endsWith(".csv")) "text/csv" else "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                ExcelExportHelper.shareExportedFile(context, file, mimeType)
            }
        }
    }

    // Exports only marked records (Marked_Records.xlsx or Marked_Records.csv)
    fun exportMarkedRecords(context: Context, asCsv: Boolean = false) {
        viewModelScope.launch {
            val file = repository.exportMarkedRecordsOnly(context, asCsv)
            if (file != null) {
                val mimeType = if (asCsv || file.name.endsWith(".csv")) "text/csv" else "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                ExcelExportHelper.shareExportedFile(context, file, mimeType)
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
        searchJob?.cancel()

        if (query.trim().length < 2) {
            _searchResults.value = emptyList()
            return
        }

        searchJob = viewModelScope.launch {
            delay(280) // Smooth, pleasant debounces
            _isSearching.value = true
            try {
                val results = repository.search(query, _activeSearchType.value)
                val filteredResults = if (_selectedMonthFilter.value == "All") {
                    results
                } else {
                    val matchedFileIds = allUploadedFiles.value
                        .filter { it.monthMonth == _selectedMonthFilter.value }
                        .map { it.id }
                        .toSet()
                    results.filter { it.record.fileId in matchedFileIds }
                }
                _searchResults.value = filteredResults

                if (query.trim().length >= 3) {
                    recordSearchTermInAnalytics(query.trim())
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isSearching.value = false
            }
        }
    }

    fun selectMonthFilter(month: String) {
        _selectedMonthFilter.value = month
        onSearchQueryChanged(_searchQuery.value)
    }

    fun selectUploadMonth(month: String) {
        _uploadMonthSelected.value = month
    }

    fun showDetails(record: VehicleRecord?) {
        _expandedRecord.value = record
    }

    private fun recordSearchTermInAnalytics(term: String) {
        _totalSearchQueriesCount.value += 1
        val currentMap = _searchAnalyticsMap.value.toMutableMap()
        val formattedKey = term.uppercase(Locale.ROOT)
        currentMap[formattedKey] = (currentMap[formattedKey] ?: 0) + 1
        _searchAnalyticsMap.value = currentMap
    }

    // Simultaneously uploads multiple CSV or XLSX records
    fun uploadFiles(context: Context, uris: List<Uri>) {
        if (uris.isEmpty()) return

        val currentMonth = _uploadMonthSelected.value
        val uniqueSessionTasks = uris.map { uri ->
            val name = getFileName(context, uri) ?: "unknown_file_${System.currentTimeMillis()}"
            UploadTask(
                id = uri.toString() + System.currentTimeMillis(),
                fileName = name,
                progress = 0.0f,
                status = "Queued"
            )
        }

        _activeUploads.value = _activeUploads.value + uniqueSessionTasks

        // Spin coroutine threads for concurrent processing
        uniqueSessionTasks.forEach { task ->
            viewModelScope.launch {
                updateTask(task.id, progress = 0.05f, status = "Processing")
                
                // Duplicate prevention checks across uploaded filenames
                val isDuplicateFile = allUploadedFiles.value.any { 
                    it.fileName == task.fileName && it.monthMonth == currentMonth 
                }
                
                if (isDuplicateFile) {
                    updateTask(task.id, progress = 0.0f, status = "Failed", errorMessage = "File already uploaded for $currentMonth")
                    return@launch
                }

                val result = repository.importFile(
                    context = context,
                    uri = uris[uniqueSessionTasks.indexOf(task)],
                    fileName = task.fileName,
                    selectedMonth = currentMonth,
                    onProgress = { ratio ->
                        updateTask(task.id, progress = ratio)
                    }
                )

                result.onSuccess {
                    updateTask(task.id, progress = 1.0f, status = "Completed")
                }.onFailure { err ->
                    updateTask(task.id, progress = 0.0f, status = "Failed", errorMessage = err.localizedMessage ?: "Parsing error")
                }
            }
        }
    }

    private fun updateTask(
        id: String,
        progress: Float? = null,
        status: String? = null,
        errorMessage: String? = null
    ) {
        val currentList = _activeUploads.value.map { task ->
            if (task.id == id) {
                task.copy(
                    progress = progress ?: task.progress,
                    status = status ?: task.status,
                    errorMessage = errorMessage ?: task.errorMessage
                )
            } else {
                task
            }
        }
        _activeUploads.value = currentList
    }

    fun dismissTask(id: String) {
        _activeUploads.value = _activeUploads.value.filter { it.id != id }
    }

    fun deleteFile(fileId: Int, fileName: String, monthMonth: String) {
        viewModelScope.launch {
            repository.deleteFile(fileId, fileName, monthMonth)
            if (_searchQuery.value.trim().isNotEmpty()) {
                onSearchQueryChanged(_searchQuery.value)
            }
        }
    }

    fun deleteFileFromDb(fileId: Int, fileName: String, monthMonth: String) {
        deleteFile(fileId, fileName, monthMonth)
    }

    fun clearAllData() {
        viewModelScope.launch {
            repository.clearAllData()
            clearSearch()
        }
    }

    fun wipeAllData() {
        clearAllData()
    }

    private fun getFileName(context: Context, uri: Uri): String? {
        var result: String? = null
        if (uri.scheme == "content") {
            val cursor = context.contentResolver.query(uri, null, null, null, null)
            cursor?.use {
                if (it.moveToFirst()) {
                    val index = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (index != -1) {
                        result = it.getString(index)
                    }
                }
            }
        }
        if (result == null) {
            result = uri.path
            val cut = result?.lastIndexOf('/')
            if (cut != null && cut != -1) {
                result = result?.substring(cut + 1)
            }
        }
        return result
    }
}

class SearchViewModelFactory(private val repository: VehicleRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SearchViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SearchViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
