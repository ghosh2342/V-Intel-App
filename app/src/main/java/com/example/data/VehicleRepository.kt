package com.example.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

class VehicleRepository(private val vehicleDao: VehicleDao) {

    val allUploadedFiles: Flow<List<UploadFile>> = vehicleDao.getAllUploadedFiles()

    val totalRecordCount: Flow<Int> = vehicleDao.getRecordCount()

    val totalFileCount: Flow<Int> = vehicleDao.getFileCount()

    val totalMarkedCount: Flow<Int> = vehicleDao.getMarkedRecordsCount()

    val allMarkedRecords: Flow<List<VehicleRecord>> = vehicleDao.getAllMarkedRecordsFlow()

    // Import service for processing upload files - saves to local Room database
    suspend fun importFile(
        context: Context,
        uri: Uri,
        fileName: String,
        selectedMonth: String,
        onProgress: (Float) -> Unit
    ): Result<UploadFile> = withContext(Dispatchers.IO) {
        try {
            onProgress(0.05f)
            val rows = context.contentResolver.openInputStream(uri)?.use { stream ->
                if (fileName.lowercase(Locale.ROOT).endsWith(".xlsx")) {
                    FileParsingHelper.parseXlsxStream(stream)
                } else {
                    FileParsingHelper.parseCsvStream(stream)
                }
            } ?: return@withContext Result.failure(Exception("Could not open file stream"))

            onProgress(0.20f)
            if (rows.isEmpty()) {
                return@withContext Result.failure(Exception("File has no data content"))
            }

            val headers = rows[0].map { it.trim() }
            val headersJson = FileParsingHelper.headersToJson(headers)

            // Map rows to Entities
            val recordCount = rows.size - 1
            val fileRecord = UploadFile(
                fileName = fileName,
                recordCount = recordCount,
                markedCount = 0,
                monthMonth = selectedMonth,
                originalHeadersJson = headersJson
            )

            // Insert to local database
            val fileId = vehicleDao.insertUploadFile(fileRecord).toInt()
            onProgress(0.35f)

            val records = FileParsingHelper.processRowsToRecords(rows, fileId)
            val batches = records.chunked(500)
            val totalBatches = batches.size

            batches.forEachIndexed { index, batch ->
                vehicleDao.insertVehicleRecords(batch)
                val batchProgress = 0.35f + ((index + 1).toFloat() / totalBatches.toFloat()) * 0.65f
                onProgress(batchProgress)
            }

            val initialMarkedCount = records.count { it.isMarked }
            vehicleDao.refreshFileMarkedCount(fileId)

            Result.success(fileRecord.copy(id = fileId, recordCount = records.size, markedCount = initialMarkedCount))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Toggle Mark / Unmark for a record
    suspend fun toggleMarkStatus(recordId: Int, isMarked: Boolean): VehicleRecord? = withContext(Dispatchers.IO) {
        val markedText = if (isMarked) "MARKED" else ""
        vehicleDao.updateMarkStatus(recordId, isMarked, markedText)
        val updated = vehicleDao.getRecordById(recordId)
        if (updated != null) {
            vehicleDao.refreshFileMarkedCount(updated.fileId)
        }
        updated
    }

    // Exports updated file containing the MARKED column
    suspend fun exportUpdatedFile(context: Context, fileId: Int, asCsv: Boolean = false): File? = withContext(Dispatchers.IO) {
        try {
            val file = vehicleDao.getUploadedFileById(fileId) ?: return@withContext null
            val records = vehicleDao.getRecordsForFile(fileId)
            if (asCsv || file.fileName.lowercase(Locale.ROOT).endsWith(".csv")) {
                ExcelExportHelper.exportUpdatedCsv(context, file, records)
            } else {
                ExcelExportHelper.exportUpdatedXlsx(context, file, records)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // Exports only marked records across all files or current active dataset
    suspend fun exportMarkedRecordsOnly(context: Context, asCsv: Boolean = false): File? = withContext(Dispatchers.IO) {
        try {
            val records = vehicleDao.getAllMarkedRecords()
            if (records.isEmpty()) return@withContext null
            if (asCsv) {
                ExcelExportHelper.exportMarkedRecordsCsv(context, records)
            } else {
                ExcelExportHelper.exportMarkedRecordsXlsx(context, records)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun getAllMarkedRecords(): List<VehicleRecord> = withContext(Dispatchers.IO) {
        vehicleDao.getAllMarkedRecords()
    }

    suspend fun getRecordsForFile(fileId: Int): List<VehicleRecord> = withContext(Dispatchers.IO) {
        vehicleDao.getRecordsForFile(fileId)
    }

    suspend fun getUploadedFile(fileId: Int): UploadFile? = withContext(Dispatchers.IO) {
        vehicleDao.getUploadedFileById(fileId)
    }

    // Levenshtein Edit Distance for fuzzy spelling matching
    private fun levenshteinDistance(lhs: CharSequence, rhs: CharSequence): Int {
        val len0 = lhs.length + 1
        val len1 = rhs.length + 1

        var cost = IntArray(len0)
        var newcost = IntArray(len0)

        for (i in 0 until len0) cost[i] = i

        for (j in 1 until len1) {
            newcost[0] = j
            for (i in 1 until len0) {
                val match = if (lhs[i - 1] == rhs[j - 1]) 0 else 1
                val costReplace = cost[i - 1] + match
                val costInsert = cost[i] + 1
                val costDelete = newcost[i - 1] + 1
                newcost[i] = minOf(minOf(costInsert, costDelete), costReplace)
            }
            val swap = cost
            cost = newcost
            newcost = swap
        }
        return cost[len0 - 1]
    }

    private fun calculateSimilarity(s1: String, s2: String): Float {
        if (s1 == s2) return 1.0f
        val maxLength = maxOf(s1.length, s2.length)
        if (maxLength == 0) return 1.0f
        return 1.0f - (levenshteinDistance(s1, s2).toFloat() / maxLength)
    }

    // Cleans the search query from common prefixes, symbols, and labels
    private fun cleanSearchQuery(query: String): String {
        var q = query.trim()
        
        if (q.contains(":")) {
            val parts = q.split(":", limit = 2)
            val afterColon = parts[1].trim()
            if (afterColon.isNotEmpty()) {
                q = afterColon
            }
        }
        
        val prefixRegex = Regex(
            "^(?:REGISTRATION\\s*(?:NUMBER|NO)?\\.?|" +
            "REGISTRATUIN\\s*(?:NUMBER|NO)?\\.?|" +
            "REG\\s*(?:NUMBER|NO|NUM)?\\.?|" +
            "REGDNUM\\b|REGDNO\\b|REGNO\\b|REGD\\s*(?:NUMBER|NO)?\\.?|" +
            "VEHICLE\\s*(?:NUMBER|NO|NUM)?\\.?|VEHICAL\\s*(?:NUMBER|NO|NUM)?\\.?|" +
            "CHASSIS\\s*(?:NO)?\\.?|CHAS\\s*(?:NO)?\\.?|CHASSISNO\\b|" +
            "ENGINE\\s*(?:NO)?\\.?|ENGINENO\\b|ENG\\b|PLATE\\b)",
            RegexOption.IGNORE_CASE
        )
        
        val match = prefixRegex.find(q)
        if (match != null) {
            val remain = q.substring(match.range.last + 1).trim()
            val cleanRemain = remain.replaceFirst(Regex("^[^a-zA-Z0-9]+"), "").trim()
            if (cleanRemain.isNotEmpty()) {
                q = cleanRemain
            }
        }
        return q
    }

    // Replaces similar lookalike characters to account for transcription typos
    private fun normalizeLookalikes(text: String): String {
        return text.uppercase(Locale.ROOT)
            .replace('O', '0')
            .replace('I', '1')
            .replace('S', '5')
            .replace('Z', '2')
            .replace('B', '8')
            .replace('G', '6')
    }

    // Score a candidate string against a normalized query
    private fun scoreTargetString(target: String, normQuery: String): Float {
        if (target.isEmpty() || normQuery.isEmpty()) return 0f
        val q = normQuery

        val canonTarget = normalizeLookalikes(target)
        val canonQ = normalizeLookalikes(q)

        if (target == q) {
            return 100f
        }
        if (canonTarget == canonQ) {
            return 95f
        }

        val qLen = q.length
        if (qLen >= 4 && (target.endsWith(q) || canonTarget.endsWith(canonQ))) {
            return 90f + (qLen.toFloat() / maxOf(1, target.length).toFloat() * 4f)
        }

        if (target.endsWith(q)) {
            return 75f + (qLen.toFloat() / maxOf(1, target.length).toFloat() * 5f)
        }
        if (canonTarget.endsWith(canonQ)) {
            return 70f + (qLen.toFloat() / maxOf(1, target.length).toFloat() * 5f)
        }

        if (target.startsWith(q)) {
            return 80f + (qLen.toFloat() / maxOf(1, target.length).toFloat() * 5f)
        }
        if (canonTarget.startsWith(canonQ)) {
            return 75f + (qLen.toFloat() / maxOf(1, target.length).toFloat() * 5f)
        }

        if (target.contains(q)) {
            return 60f + (qLen.toFloat() / maxOf(1, target.length).toFloat() * 5f)
        }
        if (canonTarget.contains(canonQ)) {
            return 55f + (qLen.toFloat() / maxOf(1, target.length).toFloat() * 5f)
        }

        val sim = calculateSimilarity(target, q)
        if (sim >= 0.65f) {
            return 20f + (sim * 20f)
        }

        return 0f
    }

    // High performance search logic strictly isolated by SearchType
    suspend fun search(
        query: String,
        searchType: SearchType = SearchType.VEHICLE_NUMBER
    ): List<ScoredVehicleRecord> = withContext(Dispatchers.Default) {
        val cleaned = cleanSearchQuery(query)
        val normQuery = FileParsingHelper.normalizeSearchField(cleaned)
        if (normQuery.isEmpty()) {
            return@withContext emptyList()
        }

        when (searchType) {
            SearchType.VEHICLE_NUMBER -> searchByVehicleNumber(normQuery, cleaned)
            SearchType.ENGINE_NUMBER -> searchByEngineNumber(normQuery, cleaned)
            SearchType.CHASSIS_NUMBER -> searchByChassisNumber(normQuery, cleaned)
        }
    }

    private suspend fun searchByVehicleNumber(normQuery: String, originalQuery: String): List<ScoredVehicleRecord> {
        // Step 1: Exact match first
        val exactMatches = vehicleDao.searchExactRegistration(normQuery)
        if (exactMatches.isNotEmpty()) {
            return exactMatches.distinctBy { it.id }.map { record ->
                ScoredVehicleRecord(
                    record = record,
                    score = 100f,
                    searchType = SearchType.VEHICLE_NUMBER,
                    matchedField = record.registrationColName.ifEmpty { "REGISTRATION NO" },
                    matchedValue = record.registrationNoOriginal.ifEmpty { record.registrationNo },
                    isExactMatch = true
                )
            }
        }

        // Step 2: Partial match within Vehicle Registration Number only
        val candidatesList = mutableListOf<VehicleRecord>()
        val sqlPattern1 = "%$normQuery%"
        candidatesList.addAll(vehicleDao.searchVehiclesByRegistration(sqlPattern1))

        val lookalikeNormalized = normalizeLookalikes(normQuery)
        if (lookalikeNormalized != normQuery) {
            val sqlPattern2 = "%$lookalikeNormalized%"
            candidatesList.addAll(vehicleDao.searchVehiclesByRegistration(sqlPattern2))
        }

        val digitGroups = Regex("\\d{2,}").findAll(originalQuery).map { it.value }.toList()
        for (digits in digitGroups) {
            val normDigits = FileParsingHelper.normalizeSearchField(digits)
            if (normDigits.isNotEmpty() && normDigits != normQuery && normDigits != lookalikeNormalized) {
                val sqlPatternDigits = "%$normDigits%"
                candidatesList.addAll(vehicleDao.searchVehiclesByRegistration(sqlPatternDigits))
            }
        }

        val uniqueCandidates = candidatesList.distinctBy { it.id }
        val scored = uniqueCandidates.mapNotNull { record ->
            val score = scoreTargetString(record.registrationNo, normQuery)
            if (score > 0) {
                ScoredVehicleRecord(
                    record = record,
                    score = score,
                    searchType = SearchType.VEHICLE_NUMBER,
                    matchedField = record.registrationColName.ifEmpty { "REGISTRATION NO" },
                    matchedValue = record.registrationNoOriginal.ifEmpty { record.registrationNo },
                    isExactMatch = (score >= 95f)
                )
            } else {
                null
            }
        }
        return scored.sortedByDescending { it.score }
    }

    private suspend fun searchByEngineNumber(normQuery: String, originalQuery: String): List<ScoredVehicleRecord> {
        // Step 1: Exact match first
        val exactMatches = vehicleDao.searchExactEngineNo(normQuery)
        if (exactMatches.isNotEmpty()) {
            return exactMatches.distinctBy { it.id }.map { record ->
                ScoredVehicleRecord(
                    record = record,
                    score = 100f,
                    searchType = SearchType.ENGINE_NUMBER,
                    matchedField = record.engineColName.ifEmpty { "ENGINE NO" },
                    matchedValue = record.engineNoOriginal.ifEmpty { record.engineNo },
                    isExactMatch = true
                )
            }
        }

        // Step 2: Partial match within Engine Number only
        val candidatesList = mutableListOf<VehicleRecord>()
        val sqlPattern1 = "%$normQuery%"
        candidatesList.addAll(vehicleDao.searchVehiclesByEngineNo(sqlPattern1))

        val lookalikeNormalized = normalizeLookalikes(normQuery)
        if (lookalikeNormalized != normQuery) {
            val sqlPattern2 = "%$lookalikeNormalized%"
            candidatesList.addAll(vehicleDao.searchVehiclesByEngineNo(sqlPattern2))
        }

        val digitGroups = Regex("\\d{2,}").findAll(originalQuery).map { it.value }.toList()
        for (digits in digitGroups) {
            val normDigits = FileParsingHelper.normalizeSearchField(digits)
            if (normDigits.isNotEmpty() && normDigits != normQuery && normDigits != lookalikeNormalized) {
                val sqlPatternDigits = "%$normDigits%"
                candidatesList.addAll(vehicleDao.searchVehiclesByEngineNo(sqlPatternDigits))
            }
        }

        val uniqueCandidates = candidatesList.distinctBy { it.id }
        val scored = uniqueCandidates.mapNotNull { record ->
            val score = scoreTargetString(record.engineNo, normQuery)
            if (score > 0) {
                ScoredVehicleRecord(
                    record = record,
                    score = score,
                    searchType = SearchType.ENGINE_NUMBER,
                    matchedField = record.engineColName.ifEmpty { "ENGINE NO" },
                    matchedValue = record.engineNoOriginal.ifEmpty { record.engineNo },
                    isExactMatch = (score >= 95f)
                )
            } else {
                null
            }
        }
        return scored.sortedByDescending { it.score }
    }

    private suspend fun searchByChassisNumber(normQuery: String, originalQuery: String): List<ScoredVehicleRecord> {
        // Step 1: Exact match first
        val exactMatches = vehicleDao.searchExactChassisNo(normQuery)
        if (exactMatches.isNotEmpty()) {
            return exactMatches.distinctBy { it.id }.map { record ->
                ScoredVehicleRecord(
                    record = record,
                    score = 100f,
                    searchType = SearchType.CHASSIS_NUMBER,
                    matchedField = record.chassisColName.ifEmpty { "CHASSIS NO" },
                    matchedValue = record.chassisNoOriginal.ifEmpty { record.chassisNo },
                    isExactMatch = true
                )
            }
        }

        // Step 2: Partial match within Chassis Number only
        val candidatesList = mutableListOf<VehicleRecord>()
        val sqlPattern1 = "%$normQuery%"
        candidatesList.addAll(vehicleDao.searchVehiclesByChassisNo(sqlPattern1))

        val lookalikeNormalized = normalizeLookalikes(normQuery)
        if (lookalikeNormalized != normQuery) {
            val sqlPattern2 = "%$lookalikeNormalized%"
            candidatesList.addAll(vehicleDao.searchVehiclesByChassisNo(sqlPattern2))
        }

        val digitGroups = Regex("\\d{2,}").findAll(originalQuery).map { it.value }.toList()
        for (digits in digitGroups) {
            val normDigits = FileParsingHelper.normalizeSearchField(digits)
            if (normDigits.isNotEmpty() && normDigits != normQuery && normDigits != lookalikeNormalized) {
                val sqlPatternDigits = "%$normDigits%"
                candidatesList.addAll(vehicleDao.searchVehiclesByChassisNo(sqlPatternDigits))
            }
        }

        val uniqueCandidates = candidatesList.distinctBy { it.id }
        val scored = uniqueCandidates.mapNotNull { record ->
            val score = scoreTargetString(record.chassisNo, normQuery)
            if (score > 0) {
                ScoredVehicleRecord(
                    record = record,
                    score = score,
                    searchType = SearchType.CHASSIS_NUMBER,
                    matchedField = record.chassisColName.ifEmpty { "CHASSIS NO" },
                    matchedValue = record.chassisNoOriginal.ifEmpty { record.chassisNo },
                    isExactMatch = (score >= 95f)
                )
            } else {
                null
            }
        }
        return scored.sortedByDescending { it.score }
    }

    suspend fun hasEngineNumberData(): Boolean = withContext(Dispatchers.IO) {
        vehicleDao.countRecordsWithEngineNo() > 0
    }

    suspend fun hasChassisNumberData(): Boolean = withContext(Dispatchers.IO) {
        vehicleDao.countRecordsWithChassisNo() > 0
    }

    suspend fun hasRegistrationNumberData(): Boolean = withContext(Dispatchers.IO) {
        vehicleDao.countRecordsWithRegistrationNo() > 0
    }

    suspend fun deleteFile(fileId: Int, fileName: String, monthMonth: String) {
        vehicleDao.deleteFileWithRecords(fileId)
    }

    suspend fun clearAllData() {
        vehicleDao.clearDatabase()
    }

    suspend fun getSampleRecords(): List<VehicleRecord> {
        return vehicleDao.getSampleRecords()
    }
}

enum class SearchType(
    val displayName: String,
    val placeholder: String,
    val emptyMessage: String,
    val noColumnMessage: String
) {
    VEHICLE_NUMBER(
        displayName = "Vehicle Number",
        placeholder = "Enter Vehicle Registration Number",
        emptyMessage = "No record found with this Vehicle Registration Number.",
        noColumnMessage = "No Vehicle Registration Number column was detected in the uploaded Excel file."
    ),
    ENGINE_NUMBER(
        displayName = "Engine Number",
        placeholder = "Enter Engine Number",
        emptyMessage = "No record found with this Engine Number.",
        noColumnMessage = "No Engine Number column was detected in the uploaded Excel file."
    ),
    CHASSIS_NUMBER(
        displayName = "Chassis Number",
        placeholder = "Enter Chassis Number",
        emptyMessage = "No record found with this Chassis Number.",
        noColumnMessage = "No Chassis Number column was detected in the uploaded Excel file."
    )
}

// Scored Wrapper class with isolation, exact match tracking, and matched field attribution
data class ScoredVehicleRecord(
    val record: VehicleRecord,
    val score: Float,
    val searchType: SearchType,
    val matchedField: String,
    val matchedValue: String,
    val isExactMatch: Boolean = false
)
