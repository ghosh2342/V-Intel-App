package com.example.data

import android.content.Context
import android.net.Uri
import android.util.Xml
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import org.xmlpull.v1.XmlPullParser
import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader
import java.util.Locale
import java.util.zip.ZipInputStream

object FileParsingHelper {

    private val moshi = Moshi.Builder().build()
    private val mapAdapter = moshi.adapter<Map<String, String>>(
        Types.newParameterizedType(Map::class.java, String::class.java, String::class.java)
    )
    private val listAdapter = moshi.adapter<List<String>>(
        Types.newParameterizedType(List::class.java, String::class.java)
    )

    fun headersToJson(headers: List<String>): String {
        return listAdapter.toJson(headers) ?: "[]"
    }

    // Robust quote-aware CSV line parsing
    fun parseCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        var current = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val c = line[i]
            if (c == '"') {
                inQuotes = !inQuotes
            } else if (c == ',' && !inQuotes) {
                result.add(current.toString().trim())
                current = StringBuilder()
            } else {
                current.append(c)
            }
            i++
        }
        result.add(current.toString().trim())
        return result
    }

    fun parseCsvStream(inputStream: InputStream): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        try {
            BufferedReader(InputStreamReader(inputStream, "UTF-8")).use { reader ->
                var line = reader.readLine()
                while (line != null) {
                    if (line.trim().isNotEmpty()) {
                        rows.add(parseCsvLine(line))
                    }
                    line = reader.readLine()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return rows
    }

    // Normalizes column name: 1. Uppercase 2. Remove spaces 3. Remove punctuation
    fun normalizeColumnName(name: String): String {
        return name.uppercase(Locale.ROOT).replace(Regex("[^A-Z0-9]"), "")
    }

    // Predefined aliases for Vehicle Registration Number
    val REGISTRATION_ALIASES = setOf(
        "REGDNUM",
        "REGNO",
        "REGISTRATIONNO",
        "REGNUM",
        "REGDNO",
        "REGISTRATIONNUMBER",
        "REGISTRATION",
        "VEHICLENO",
        "VEHICLENUMBER",
        "VEHICALNUMBER",
        "VEHICALNO",
        "VEHICLEREGNO",
        "VEHICLEREGISTRATIONNO",
        "VEHICLEREGISTRATIONNUMBER",
        "PLATENO",
        "PLATE",
        "RCNO"
    )

    // Predefined aliases for Engine Number
    val ENGINE_ALIASES = setOf(
        "ENGINENUM",
        "ENGINENO",
        "ENGNO",
        "ENGINGNO",
        "ENGINENUMBER",
        "ENGINGNUM",
        "ENGINGNUMBER",
        "ENGNUM",
        "ENGINE",
        "MOTORNO"
    )

    // Predefined aliases for Chassis Number
    val CHASSIS_ALIASES = setOf(
        "CHASISNUM",
        "CHASISHNO",
        "CHSNO",
        "CHASSIS",
        "CHASISNO",
        "CHASSISNO",
        "CHASIS",
        "CHASSISNUMBER",
        "CHASISNUMBER",
        "VIN",
        "VINNO",
        "VINNUMBER",
        "FRAMENO"
    )

    // Predefined aliases for Agreement / Loan / Account Unique Identifiers
    val AGREEMENT_ALIASES = setOf(
        "AGREEMENTNO",
        "AGREEMENT_NO",
        "AGREEMENTNUM",
        "AGREEMENT",
        "AGRNO",
        "LOANNO",
        "LOAN_NO",
        "LOANNUMBER",
        "LOANID",
        "ACCOUNTNO",
        "ACCOUNT_NO",
        "ACCOUNTNUMBER",
        "ACCNO",
        "PROPOSALNO",
        "LAN",
        "CONTRACTNO",
        "CONTRACT_NO",
        "CASENO",
        "APPLICATIONNO",
        "APPLNO",
        "UNIQUEID"
    )

    // Predefined aliases for Marked / Follow-up Status Column
    val MARKED_ALIASES = setOf(
        "MARKED",
        "MARK",
        "FOLLOWUP",
        "FOLLOW_UP",
        "FLAG",
        "STATUSMARK",
        "MARKEDSTATUS",
        "STATUS"
    )

    fun isRegistrationColumn(header: String): Boolean {
        val norm = normalizeColumnName(header)
        if (norm in REGISTRATION_ALIASES) return true
        if (norm.contains("REG") && (norm.contains("NO") || norm.contains("NUM") || norm.contains("BER") || norm.contains("D"))) return true
        if ((norm.contains("VEHIC") || norm.contains("VEHICAL")) && (norm.contains("NO") || norm.contains("NUM") || norm.contains("BER"))) return true
        return false
    }

    fun isEngineColumn(header: String): Boolean {
        val norm = normalizeColumnName(header)
        if (norm in ENGINE_ALIASES) return true
        return norm.contains("ENGIN") || norm.contains("ENGNO") || norm.contains("ENGING")
    }

    fun isChassisColumn(header: String): Boolean {
        val norm = normalizeColumnName(header)
        if (norm in CHASSIS_ALIASES) return true
        return norm.contains("CHAS") || norm.contains("CHSNO") || norm.contains("VIN")
    }

    fun isAgreementColumn(header: String): Boolean {
        val norm = normalizeColumnName(header)
        if (norm in AGREEMENT_ALIASES) return true
        return norm.contains("AGREEMENT") || norm.contains("LOAN") || norm.contains("CONTRACT") || norm.contains("PROPOSAL")
    }

    fun isMarkedColumn(header: String): Boolean {
        val norm = normalizeColumnName(header)
        if (norm in MARKED_ALIASES) return true
        return norm == "MARKED" || norm == "FOLLOWUP"
    }

    fun isMarkedValue(value: String): Boolean {
        val upper = value.trim().uppercase(Locale.ROOT)
        return upper == "MARKED" || upper == "YES" || upper == "TRUE" || upper == "Y" || upper == "1" || upper == "V" || upper == "CHECKED"
    }

    // Normalizes search field values for comparison: removes spaces, punctuation, dashes, uppercase
    fun normalizeSearchField(text: String): String {
        return text.replace(Regex("[^A-Za-z0-9]"), "").uppercase(Locale.ROOT)
    }

    // Converts column reference like "A", "AB" to 0-indexed column index
    private fun cellRefToColumnIndex(ref: String?): Int {
        if (ref == null) return -1
        var letters = ""
        for (c in ref) {
            if (c.isLetter()) {
                letters += c.uppercaseChar()
            } else {
                break
            }
        }
        if (letters.isEmpty()) return -1
        var col = 0
        for (i in 0 until letters.length) {
            col = col * 26 + (letters[i] - 'A' + 1)
        }
        return col - 1
    }

    // Parses shared strings from xl/sharedStrings.xml
    private fun parseSharedStrings(inputStream: InputStream): List<String> {
        val strings = mutableListOf<String>()
        try {
            val parser = Xml.newPullParser()
            parser.setInput(inputStream, "UTF-8")
            var eventType = parser.eventType
            var currentText = StringBuilder()
            var inT = false
            while (eventType != XmlPullParser.END_DOCUMENT) {
                when (eventType) {
                    XmlPullParser.START_TAG -> {
                        if (parser.name == "t") {
                            inT = true
                            currentText = StringBuilder()
                        }
                    }
                    XmlPullParser.TEXT -> {
                        if (inT) {
                            currentText.append(parser.text)
                        }
                    }
                    XmlPullParser.END_TAG -> {
                        if (parser.name == "t") {
                            strings.add(currentText.toString())
                            inT = false
                        }
                    }
                }
                eventType = parser.next()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return strings
    }

    // Parses sheet XML to get rows
    private fun parseSheet(inputStream: InputStream, sharedStrings: List<String>): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        try {
            val parser = Xml.newPullParser()
            parser.setInput(inputStream, "UTF-8")
            var eventType = parser.eventType
            
            var currentRow = mutableMapOf<Int, String>()
            var currentCellCol = -1
            var isSharedString = false
            var currentText = StringBuilder()
            var cellRef: String?

            while (eventType != XmlPullParser.END_DOCUMENT) {
                when (eventType) {
                    XmlPullParser.START_TAG -> {
                        val tagName = parser.name
                        if (tagName == "row") {
                            currentRow = mutableMapOf()
                        } else if (tagName == "c") {
                            cellRef = parser.getAttributeValue(null, "r")
                            val typeAttr = parser.getAttributeValue(null, "t")
                            isSharedString = (typeAttr == "s")
                            currentCellCol = cellRefToColumnIndex(cellRef)
                            currentText = StringBuilder()
                        }
                    }
                    XmlPullParser.TEXT -> {
                        currentText.append(parser.text)
                    }
                    XmlPullParser.END_TAG -> {
                        if (parser.name == "c") {
                            val rawValue = currentText.toString().trim()
                            val finalValue = if (isSharedString && rawValue.isNotEmpty()) {
                                val index = rawValue.toIntOrNull()
                                if (index != null && index >= 0 && index < sharedStrings.size) {
                                    sharedStrings[index]
                                } else {
                                    rawValue
                                }
                            } else {
                                rawValue
                            }
                            if (currentCellCol >= 0) {
                                currentRow[currentCellCol] = finalValue
                            }
                        } else if (parser.name == "row") {
                            if (currentRow.isNotEmpty()) {
                                val maxCol = if (currentRow.keys.isNotEmpty()) currentRow.keys.maxOrNull() ?: 0 else 0
                                val rowList = ArrayList<String>(maxCol + 1)
                                for (col in 0..maxCol) {
                                    rowList.add(currentRow[col] ?: "")
                                }
                                rows.add(rowList)
                            }
                        }
                    }
                }
                eventType = parser.next()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return rows
    }

    // Direct sequential stream unzip and extraction
    fun parseXlsxStream(inputStream: InputStream): List<List<String>> {
        var sharedStrings = listOf<String>()
        var sheetRows = listOf<List<String>>()

        val zipEntries = mutableMapOf<String, ByteArray>()
        try {
            val zipStream = ZipInputStream(inputStream)
            var entry = zipStream.nextEntry
            while (entry != null) {
                if (entry.name == "xl/sharedStrings.xml" || entry.name.contains("sheet1.xml") || entry.name.contains("sheet.xml")) {
                    zipEntries[entry.name] = zipStream.readBytes()
                }
                zipStream.closeEntry()
                entry = zipStream.nextEntry
            }
            zipStream.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        val sharedStringsBytes = zipEntries["xl/sharedStrings.xml"]
        if (sharedStringsBytes != null) {
            sharedStrings = parseSharedStrings(sharedStringsBytes.inputStream())
        }

        val sheetKey = zipEntries.keys.firstOrNull { it.contains("sheet1.xml") || it.contains("sheet.xml") } ?: "xl/worksheets/sheet1.xml"
        val sheetBytes = zipEntries[sheetKey]
        if (sheetBytes != null) {
            sheetRows = parseSheet(sheetBytes.inputStream(), sharedStrings)
        }

        return sheetRows
    }

    // Row-to-Record mapping engine
    fun processRowsToRecords(
        rows: List<List<String>>,
        fileId: Int
    ): List<VehicleRecord> {
        if (rows.isEmpty()) return emptyList()

        val headers = rows[0].map { it.trim() }
        val bodyRows = rows.drop(1)

        var regIdx = -1
        var chassisIdx = -1
        var engineIdx = -1
        var agreementIdx = -1
        var markedIdx = -1
        var ownerIdx = -1
        var modelIdx = -1
        var addressIdx = -1

        var regColOriginalName = "REGISTRATION NO"
        var chassisColOriginalName = "CHASSIS NO"
        var engineColOriginalName = "ENGINE NO"
        var agreementColOriginalName = "AGREEMENT NO"

        // 1. Column detection using normalized alias comparison
        for (i in headers.indices) {
            val h = headers[i]
            val norm = normalizeColumnName(h)

            if (regIdx == -1 && isRegistrationColumn(h)) {
                regIdx = i
                regColOriginalName = h
            } else if (engineIdx == -1 && isEngineColumn(h)) {
                engineIdx = i
                engineColOriginalName = h
            } else if (chassisIdx == -1 && isChassisColumn(h)) {
                chassisIdx = i
                chassisColOriginalName = h
            } else if (agreementIdx == -1 && isAgreementColumn(h)) {
                agreementIdx = i
                agreementColOriginalName = h
            } else if (markedIdx == -1 && isMarkedColumn(h)) {
                markedIdx = i
            } else if (ownerIdx == -1 && (norm.contains("OWNER") || norm.contains("CUST") || norm.contains("CLIENT") || norm.contains("NAME"))) {
                ownerIdx = i
            } else if (modelIdx == -1 && (norm.contains("MODEL") || norm.contains("MAKE") || norm.contains("TYPE"))) {
                modelIdx = i
            } else if (addressIdx == -1 && (norm.contains("ADDRESS") || norm.contains("ADDR") || norm.contains("CITY") || norm.contains("LOC"))) {
                addressIdx = i
            }
        }

        // Logical fallback checks if headers are unnamed/generic
        if (regIdx == -1 && headers.isNotEmpty()) {
            regIdx = 0
            regColOriginalName = headers[0]
        }
        if (chassisIdx == -1 && headers.size > 1 && engineIdx != 1 && agreementIdx != 1) {
            chassisIdx = 1
            chassisColOriginalName = headers[1]
        }

        val records = mutableListOf<VehicleRecord>()
        val seenSignatures = HashSet<String>()

        for (rowIndex in bodyRows.indices) {
            val row = bodyRows[rowIndex]
            if (row.isEmpty()) continue

            val regOrig = if (regIdx in row.indices) row[regIdx].trim() else ""
            val chassisOrig = if (chassisIdx in row.indices) row[chassisIdx].trim() else ""
            val engineOrig = if (engineIdx in row.indices) row[engineIdx].trim() else ""
            val agreementOrig = if (agreementIdx in row.indices) row[agreementIdx].trim() else ""
            val markedRaw = if (markedIdx in row.indices) row[markedIdx].trim() else ""

            val isMarked = isMarkedValue(markedRaw)
            val markedVal = if (isMarked) "MARKED" else ""

            val regNormal = normalizeSearchField(regOrig)
            val chassisNormal = normalizeSearchField(chassisOrig)
            val engineNormal = normalizeSearchField(engineOrig)

            if (regNormal.isEmpty() && chassisNormal.isEmpty() && engineNormal.isEmpty()) continue

            // Stable unique row identifier
            val stableKey = if (agreementOrig.isNotEmpty()) {
                agreementOrig
            } else {
                "${regNormal}_${engineNormal}_${chassisNormal}"
            }
            val uniqueRowId = "${fileId}_${stableKey}_$rowIndex"

            // Duplicate prevention signature for this upload
            val signature = "$regNormal|$chassisNormal|$engineNormal|$agreementOrig"
            if (seenSignatures.contains(signature)) continue
            seenSignatures.add(signature)

            val owner = if (ownerIdx in row.indices) row[ownerIdx].trim() else ""
            val model = if (modelIdx in row.indices) row[modelIdx].trim() else ""
            val address = if (addressIdx in row.indices) row[addressIdx].trim() else ""

            val extraFields = mutableMapOf<String, String>()
            for (idx in headers.indices) {
                if (idx != regIdx && idx != chassisIdx && idx != engineIdx && idx != agreementIdx && idx != markedIdx && idx != ownerIdx && idx != modelIdx && idx != addressIdx) {
                    if (idx in row.indices) {
                        val key = headers[idx]
                        val value = row[idx].trim()
                        if (value.isNotEmpty()) {
                            extraFields[key] = value
                        }
                    }
                }
            }
            val jsonStr = mapAdapter.toJson(extraFields) ?: "{}"

            records.add(
                VehicleRecord(
                    fileId = fileId,
                    rowIndex = rowIndex,
                    uniqueRowId = uniqueRowId,
                    isMarked = isMarked,
                    marked = markedVal,
                    agreementNo = agreementOrig,
                    agreementColName = if (agreementIdx != -1) agreementColOriginalName else "AGREEMENT NO",
                    registrationNo = regNormal,
                    chassisNo = chassisNormal,
                    engineNo = engineNormal,
                    registrationNoOriginal = regOrig,
                    chassisNoOriginal = chassisOrig,
                    engineNoOriginal = engineOrig,
                    registrationColName = if (regIdx != -1) regColOriginalName else "REGISTRATION NO",
                    chassisColName = if (chassisIdx != -1) chassisColOriginalName else "CHASSIS NO",
                    engineColName = if (engineIdx != -1) engineColOriginalName else "ENGINE NO",
                    ownerName = owner,
                    vehicleModel = model,
                    address = address,
                    extraFieldsJson = jsonStr
                )
            )
        }

        return records
    }
}
