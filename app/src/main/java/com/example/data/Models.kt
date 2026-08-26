package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index

@Entity(tableName = "uploaded_files")
data class UploadFile(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fileName: String,
    val recordCount: Int,
    val markedCount: Int = 0,
    val uploadTime: Long = System.currentTimeMillis(),
    val monthMonth: String, // E.g., "May 2026", "June 2026"
    val originalHeadersJson: String = "[]"
)

@Entity(
    tableName = "vehicle_records",
    indices = [
        Index(value = ["registrationNo"]),
        Index(value = ["chassisNo"]),
        Index(value = ["engineNo"]),
        Index(value = ["ownerName"]),
        Index(value = ["agreementNo"]),
        Index(value = ["isMarked"]),
        Index(value = ["fileId"])
    ]
)
data class VehicleRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fileId: Int, // References UploadFile.id
    val rowIndex: Int = 0, // Original row index in Excel/CSV
    val uniqueRowId: String = "", // Stable unique row identifier
    val isMarked: Boolean = false, // True if record is marked
    val marked: String = "", // "MARKED" or empty
    val agreementNo: String = "", // Agreement / Account / Loan number
    val agreementColName: String = "AGREEMENT NO",
    val registrationNo: String, // Normalized uppercase, no spacing/special symbols
    val chassisNo: String,      // Normalized uppercase, no spacing/special symbols
    val engineNo: String,       // Normalized uppercase, no spacing/special symbols
    val registrationNoOriginal: String, // Preserves user formatting
    val chassisNoOriginal: String,      // Preserves user formatting
    val engineNoOriginal: String,       // Preserves user formatting
    val registrationColName: String = "REGISTRATION NO", // Original column name from Excel
    val chassisColName: String = "CHASSIS NO",           // Original column name from Excel
    val engineColName: String = "ENGINE NO",             // Original column name from Excel
    val ownerName: String = "",
    val vehicleModel: String = "",
    val address: String = "",
    val extraFieldsJson: String = "{}" // JSON mapped dynamic headers in key-value string
)
