package com.example.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import java.io.File
import java.io.FileOutputStream
import java.nio.charset.StandardCharsets
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

object ExcelExportHelper {

    private val moshi = Moshi.Builder().build()
    private val listAdapter = moshi.adapter<List<String>>(
        Types.newParameterizedType(List::class.java, String::class.java)
    )
    private val mapAdapter = moshi.adapter<Map<String, String>>(
        Types.newParameterizedType(Map::class.java, String::class.java, String::class.java)
    )

    private fun escapeXml(str: String): String {
        return str
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&apos;")
    }

    private fun colIndexToRef(colIndex: Int): String {
        var temp = colIndex
        val colName = StringBuilder()
        while (temp >= 0) {
            val rem = temp % 26
            colName.append(('A'.code + rem).toChar())
            temp = temp / 26 - 1
        }
        return colName.reverse().toString()
    }

    private fun escapeCsvCell(value: String): String {
        val needsQuotes = value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r")
        return if (needsQuotes) {
            "\"" + value.replace("\"", "\"\"") + "\""
        } else {
            value
        }
    }

    // Resolves value of a record for a specific header column
    fun getRecordValueForHeader(record: VehicleRecord, header: String): String {
        val norm = FileParsingHelper.normalizeColumnName(header)
        if (norm == "MARKED" || norm == "MARK" || norm == "FOLLOWUP" || norm == "FOLLOW_UP" || norm == "STATUSMARK" || norm == "FLAG") {
            return if (record.isMarked || record.marked.isNotEmpty()) "MARKED" else ""
        }
        if (FileParsingHelper.isRegistrationColumn(header) || header.equals(record.registrationColName, ignoreCase = true)) {
            return record.registrationNoOriginal.ifEmpty { record.registrationNo }
        }
        if (FileParsingHelper.isEngineColumn(header) || header.equals(record.engineColName, ignoreCase = true)) {
            return record.engineNoOriginal.ifEmpty { record.engineNo }
        }
        if (FileParsingHelper.isChassisColumn(header) || header.equals(record.chassisColName, ignoreCase = true)) {
            return record.chassisNoOriginal.ifEmpty { record.chassisNo }
        }
        if (FileParsingHelper.isAgreementColumn(header) || header.equals(record.agreementColName, ignoreCase = true)) {
            return record.agreementNo
        }
        if (norm.contains("OWNER") || norm.contains("CUST") || norm.contains("CLIENT") || norm.contains("NAME")) {
            return record.ownerName
        }
        if (norm.contains("MODEL") || norm.contains("MAKE") || norm.contains("TYPE")) {
            return record.vehicleModel
        }
        if (norm.contains("ADDRESS") || norm.contains("ADDR") || norm.contains("CITY") || norm.contains("LOC")) {
            return record.address
        }

        if (record.extraFieldsJson.isNotEmpty() && record.extraFieldsJson != "{}") {
            try {
                val map = mapAdapter.fromJson(record.extraFieldsJson)
                if (map != null) {
                    val direct = map[header]
                    if (direct != null) return direct
                    for ((k, v) in map) {
                        if (k.equals(header, ignoreCase = true) || FileParsingHelper.normalizeColumnName(k) == norm) {
                            return v
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        return ""
    }

    // Determines complete headers list with MARKED column included
    fun buildCompleteHeaders(uploadFile: UploadFile, records: List<VehicleRecord>): List<String> {
        val headers = mutableListOf<String>()
        if (uploadFile.originalHeadersJson.isNotEmpty() && uploadFile.originalHeadersJson != "[]") {
            try {
                val parsed = listAdapter.fromJson(uploadFile.originalHeadersJson)
                if (!parsed.isNullOrEmpty()) {
                    headers.addAll(parsed)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        if (headers.isEmpty()) {
            // Build fallback headers from known record fields
            val first = records.firstOrNull()
            if (first != null) {
                if (first.agreementNo.isNotEmpty()) headers.add(first.agreementColName.ifEmpty { "AGREEMENT NO" })
                headers.add(first.registrationColName.ifEmpty { "REGISTRATION NO" })
                headers.add(first.engineColName.ifEmpty { "ENGINE NO" })
                headers.add(first.chassisColName.ifEmpty { "CHASSIS NO" })
                if (first.ownerName.isNotEmpty()) headers.add("OWNER NAME")
                if (first.vehicleModel.isNotEmpty()) headers.add("VEHICLE MODEL")
                if (first.address.isNotEmpty()) headers.add("ADDRESS")
                
                try {
                    val map = mapAdapter.fromJson(first.extraFieldsJson)
                    map?.keys?.forEach { k ->
                        if (!headers.contains(k)) headers.add(k)
                    }
                } catch (_: Exception) {}
            } else {
                headers.addAll(listOf("REGISTRATION NO", "ENGINE NO", "CHASSIS NO", "OWNER NAME", "VEHICLE MODEL", "ADDRESS"))
            }
        }

        // Ensure MARKED column is present
        val hasMarkedCol = headers.any { 
            val n = FileParsingHelper.normalizeColumnName(it)
            n == "MARKED" || n == "MARK" || n == "FOLLOWUP" || n == "FOLLOW_UP" || n == "STATUSMARK"
        }
        if (!hasMarkedCol) {
            headers.add("MARKED")
        }

        return headers
    }

    // Generates an updated Excel (.xlsx) file
    fun exportUpdatedXlsx(
        context: Context,
        uploadFile: UploadFile,
        records: List<VehicleRecord>
    ): File {
        val cleanBaseName = uploadFile.fileName
            .removeSuffix(".xlsx")
            .removeSuffix(".csv")
            .removeSuffix(".xls")
            .replace(Regex("[^a-zA-Z0-9_-]"), "_")

        val exportDir = File(context.cacheDir, "exports")
        if (!exportDir.exists()) exportDir.mkdirs()

        val targetFile = File(exportDir, "${cleanBaseName}_MARKED.xlsx")
        val headers = buildCompleteHeaders(uploadFile, records)

        ZipOutputStream(FileOutputStream(targetFile)).use { zip ->
            // 1. [Content_Types].xml
            zip.putNextEntry(ZipEntry("[Content_Types].xml"))
            val contentTypesXml = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
  <Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
  <Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>
</Types>"""
            zip.write(contentTypesXml.toByteArray(StandardCharsets.UTF_8))
            zip.closeEntry()

            // 2. _rels/.rels
            zip.putNextEntry(ZipEntry("_rels/.rels"))
            val relsXml = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
</Relationships>"""
            zip.write(relsXml.toByteArray(StandardCharsets.UTF_8))
            zip.closeEntry()

            // 3. xl/_rels/workbook.xml.rels
            zip.putNextEntry(ZipEntry("xl/_rels/workbook.xml.rels"))
            val wbRelsXml = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>
  <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>
</Relationships>"""
            zip.write(wbRelsXml.toByteArray(StandardCharsets.UTF_8))
            zip.closeEntry()

            // 4. xl/workbook.xml
            zip.putNextEntry(ZipEntry("xl/workbook.xml"))
            val wbXml = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
  <sheets>
    <sheet name="Vehicles" sheetId="1" r:id="rId1"/>
  </sheets>
</workbook>"""
            zip.write(wbXml.toByteArray(StandardCharsets.UTF_8))
            zip.closeEntry()

            // 5. xl/styles.xml
            zip.putNextEntry(ZipEntry("xl/styles.xml"))
            val stylesXml = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
  <fonts count="1"><font><sz val="11"/><name val="Calibri"/></font></fonts>
  <fills count="2"><fill><patternFill patternType="none"/></fill><fill><patternFill patternType="gray125"/></fill></fills>
  <borders count="1"><border><left/><right/><top/><bottom/><diagonal/></border></borders>
  <cellStyleXfs count="1"><xf numFmtId="0" fontId="0" fillId="0" borderId="0"/></cellStyleXfs>
  <cellXfs count="1"><xf numFmtId="0" fontId="0" fillId="0" borderId="0" xfId="0"/></cellXfs>
</styleSheet>"""
            zip.write(stylesXml.toByteArray(StandardCharsets.UTF_8))
            zip.closeEntry()

            // 6. xl/worksheets/sheet1.xml
            zip.putNextEntry(ZipEntry("xl/worksheets/sheet1.xml"))
            val sheetXmlBuilder = StringBuilder()
            sheetXmlBuilder.append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
            sheetXmlBuilder.append("""<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"><sheetData>""")

            // Header Row (Row 1)
            sheetXmlBuilder.append("""<row r="1">""")
            headers.forEachIndexed { colIdx, header ->
                val cellRef = "${colIndexToRef(colIdx)}1"
                sheetXmlBuilder.append("""<c r="$cellRef" t="inlineStr"><is><t>${escapeXml(header)}</t></is></c>""")
            }
            sheetXmlBuilder.append("""</row>""")

            // Body Rows (Row 2 .. N+1)
            records.sortedBy { it.rowIndex }.forEachIndexed { index, record ->
                val rowNum = index + 2
                sheetXmlBuilder.append("""<row r="$rowNum">""")
                headers.forEachIndexed { colIdx, header ->
                    val cellRef = "${colIndexToRef(colIdx)}$rowNum"
                    val valStr = getRecordValueForHeader(record, header)
                    sheetXmlBuilder.append("""<c r="$cellRef" t="inlineStr"><is><t>${escapeXml(valStr)}</t></is></c>""")
                }
                sheetXmlBuilder.append("""</row>""")
            }

            sheetXmlBuilder.append("""</sheetData></worksheet>""")
            zip.write(sheetXmlBuilder.toString().toByteArray(StandardCharsets.UTF_8))
            zip.closeEntry()
        }

        return targetFile
    }

    // Generates an updated CSV file
    fun exportUpdatedCsv(
        context: Context,
        uploadFile: UploadFile,
        records: List<VehicleRecord>
    ): File {
        val cleanBaseName = uploadFile.fileName
            .removeSuffix(".xlsx")
            .removeSuffix(".csv")
            .removeSuffix(".xls")
            .replace(Regex("[^a-zA-Z0-9_-]"), "_")

        val exportDir = File(context.cacheDir, "exports")
        if (!exportDir.exists()) exportDir.mkdirs()

        val targetFile = File(exportDir, "${cleanBaseName}_MARKED.csv")
        val headers = buildCompleteHeaders(uploadFile, records)

        FileOutputStream(targetFile).use { fos ->
            // Write UTF-8 BOM for Excel compatibility
            fos.write(byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()))

            // Header row
            val headerLine = headers.joinToString(",") { escapeCsvCell(it) } + "\r\n"
            fos.write(headerLine.toByteArray(StandardCharsets.UTF_8))

            // Body rows
            records.sortedBy { it.rowIndex }.forEach { record ->
                val rowLine = headers.joinToString(",") { header ->
                    val valStr = getRecordValueForHeader(record, header)
                    escapeCsvCell(valStr)
                } + "\r\n"
                fos.write(rowLine.toByteArray(StandardCharsets.UTF_8))
            }
        }

        return targetFile
    }

    // Generates an Excel (.xlsx) file containing ONLY marked records
    fun exportMarkedRecordsXlsx(
        context: Context,
        records: List<VehicleRecord>
    ): File {
        val exportDir = File(context.cacheDir, "exports")
        if (!exportDir.exists()) exportDir.mkdirs()

        val targetFile = File(exportDir, "Marked_Records.xlsx")
        val dummyUploadFile = UploadFile(
            id = 0,
            fileName = "Marked_Records",
            recordCount = records.size,
            markedCount = records.size,
            monthMonth = "All"
        )
        val headers = buildCompleteHeaders(dummyUploadFile, records)

        ZipOutputStream(FileOutputStream(targetFile)).use { zip ->
            zip.putNextEntry(ZipEntry("[Content_Types].xml"))
            val contentTypesXml = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
  <Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
  <Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>
</Types>"""
            zip.write(contentTypesXml.toByteArray(StandardCharsets.UTF_8))
            zip.closeEntry()

            zip.putNextEntry(ZipEntry("_rels/.rels"))
            val relsXml = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
</Relationships>"""
            zip.write(relsXml.toByteArray(StandardCharsets.UTF_8))
            zip.closeEntry()

            zip.putNextEntry(ZipEntry("xl/_rels/workbook.xml.rels"))
            val wbRelsXml = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>
  <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>
</Relationships>"""
            zip.write(wbRelsXml.toByteArray(StandardCharsets.UTF_8))
            zip.closeEntry()

            zip.putNextEntry(ZipEntry("xl/workbook.xml"))
            val wbXml = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
  <sheets>
    <sheet name="Marked Records" sheetId="1" r:id="rId1"/>
  </sheets>
</workbook>"""
            zip.write(wbXml.toByteArray(StandardCharsets.UTF_8))
            zip.closeEntry()

            zip.putNextEntry(ZipEntry("xl/styles.xml"))
            val stylesXml = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
  <fonts count="1"><font><sz val="11"/><name val="Calibri"/></font></fonts>
  <fills count="2"><fill><patternFill patternType="none"/></fill><fill><patternFill patternType="gray125"/></fill></fills>
  <borders count="1"><border><left/><right/><top/><bottom/><diagonal/></border></borders>
  <cellStyleXfs count="1"><xf numFmtId="0" fontId="0" fillId="0" borderId="0"/></cellStyleXfs>
  <cellXfs count="1"><xf numFmtId="0" fontId="0" fillId="0" borderId="0" xfId="0"/></cellXfs>
</styleSheet>"""
            zip.write(stylesXml.toByteArray(StandardCharsets.UTF_8))
            zip.closeEntry()

            zip.putNextEntry(ZipEntry("xl/worksheets/sheet1.xml"))
            val sheetXmlBuilder = StringBuilder()
            sheetXmlBuilder.append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
            sheetXmlBuilder.append("""<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"><sheetData>""")

            sheetXmlBuilder.append("""<row r="1">""")
            headers.forEachIndexed { colIdx, header ->
                val cellRef = "${colIndexToRef(colIdx)}1"
                sheetXmlBuilder.append("""<c r="$cellRef" t="inlineStr"><is><t>${escapeXml(header)}</t></is></c>""")
            }
            sheetXmlBuilder.append("""</row>""")

            records.sortedBy { it.rowIndex }.forEachIndexed { index, record ->
                val rowNum = index + 2
                sheetXmlBuilder.append("""<row r="$rowNum">""")
                headers.forEachIndexed { colIdx, header ->
                    val cellRef = "${colIndexToRef(colIdx)}$rowNum"
                    val valStr = getRecordValueForHeader(record, header)
                    sheetXmlBuilder.append("""<c r="$cellRef" t="inlineStr"><is><t>${escapeXml(valStr)}</t></is></c>""")
                }
                sheetXmlBuilder.append("""</row>""")
            }

            sheetXmlBuilder.append("""</sheetData></worksheet>""")
            zip.write(sheetXmlBuilder.toString().toByteArray(StandardCharsets.UTF_8))
            zip.closeEntry()
        }

        return targetFile
    }

    // Generates a CSV file containing ONLY marked records
    fun exportMarkedRecordsCsv(
        context: Context,
        records: List<VehicleRecord>
    ): File {
        val exportDir = File(context.cacheDir, "exports")
        if (!exportDir.exists()) exportDir.mkdirs()

        val targetFile = File(exportDir, "Marked_Records.csv")
        val dummyUploadFile = UploadFile(
            id = 0,
            fileName = "Marked_Records",
            recordCount = records.size,
            markedCount = records.size,
            monthMonth = "All"
        )
        val headers = buildCompleteHeaders(dummyUploadFile, records)

        FileOutputStream(targetFile).use { fos ->
            fos.write(byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()))
            val headerLine = headers.joinToString(",") { escapeCsvCell(it) } + "\r\n"
            fos.write(headerLine.toByteArray(StandardCharsets.UTF_8))

            records.sortedBy { it.rowIndex }.forEach { record ->
                val rowLine = headers.joinToString(",") { header ->
                    val valStr = getRecordValueForHeader(record, header)
                    escapeCsvCell(valStr)
                } + "\r\n"
                fos.write(rowLine.toByteArray(StandardCharsets.UTF_8))
            }
        }

        return targetFile
    }

    // Shares or saves file via Android Intent
    fun shareExportedFile(context: Context, file: File, mimeType: String = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet") {
        try {
            val contentUri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            val intent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, contentUri)
                putExtra(Intent.EXTRA_SUBJECT, "Updated Vehicle Data (${file.name})")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            val chooser = Intent.createChooser(intent, "Download / Share Updated File").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
