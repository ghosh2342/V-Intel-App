package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface VehicleDao {
    @Query("SELECT * FROM uploaded_files ORDER BY uploadTime DESC")
    fun getAllUploadedFiles(): Flow<List<UploadFile>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUploadFile(uploadFile: UploadFile): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVehicleRecords(records: List<VehicleRecord>)

    @Query("UPDATE vehicle_records SET isMarked = :isMarked, marked = :marked WHERE id = :id")
    suspend fun updateMarkStatus(id: Int, isMarked: Boolean, marked: String)

    @Query("UPDATE uploaded_files SET markedCount = (SELECT COUNT(*) FROM vehicle_records WHERE fileId = :fileId AND isMarked = 1) WHERE id = :fileId")
    suspend fun refreshFileMarkedCount(fileId: Int)

    @Query("SELECT * FROM uploaded_files WHERE id = :fileId LIMIT 1")
    suspend fun getUploadedFileById(fileId: Int): UploadFile?

    @Query("SELECT * FROM vehicle_records WHERE fileId = :fileId ORDER BY rowIndex ASC")
    suspend fun getRecordsForFile(fileId: Int): List<VehicleRecord>

    @Query("SELECT * FROM vehicle_records WHERE id = :id LIMIT 1")
    suspend fun getRecordById(id: Int): VehicleRecord?

    @Query("SELECT COUNT(*) FROM vehicle_records WHERE isMarked = 1")
    fun getMarkedRecordsCount(): Flow<Int>

    @Query("SELECT * FROM vehicle_records WHERE isMarked = 1 ORDER BY rowIndex ASC")
    fun getAllMarkedRecordsFlow(): Flow<List<VehicleRecord>>

    @Query("SELECT * FROM vehicle_records WHERE isMarked = 1 ORDER BY rowIndex ASC")
    suspend fun getAllMarkedRecords(): List<VehicleRecord>

    @Query("""
        SELECT * FROM vehicle_records 
        WHERE registrationNo = :normQuery
        LIMIT 100
    """)
    suspend fun searchExactRegistration(normQuery: String): List<VehicleRecord>

    @Query("""
        SELECT * FROM vehicle_records 
        WHERE registrationNo LIKE :query 
           OR registrationNoOriginal LIKE :query 
        LIMIT 200
    """)
    suspend fun searchVehiclesByRegistration(query: String): List<VehicleRecord>

    @Query("""
        SELECT * FROM vehicle_records 
        WHERE engineNo = :normQuery
        LIMIT 100
    """)
    suspend fun searchExactEngineNo(normQuery: String): List<VehicleRecord>

    @Query("""
        SELECT * FROM vehicle_records 
        WHERE engineNo LIKE :query 
           OR engineNoOriginal LIKE :query 
        LIMIT 200
    """)
    suspend fun searchVehiclesByEngineNo(query: String): List<VehicleRecord>

    @Query("""
        SELECT * FROM vehicle_records 
        WHERE chassisNo = :normQuery
        LIMIT 100
    """)
    suspend fun searchExactChassisNo(normQuery: String): List<VehicleRecord>

    @Query("""
        SELECT * FROM vehicle_records 
        WHERE chassisNo LIKE :query 
           OR chassisNoOriginal LIKE :query 
        LIMIT 200
    """)
    suspend fun searchVehiclesByChassisNo(query: String): List<VehicleRecord>

    @Query("SELECT COUNT(*) FROM vehicle_records WHERE engineNo != ''")
    suspend fun countRecordsWithEngineNo(): Int

    @Query("SELECT COUNT(*) FROM vehicle_records WHERE chassisNo != ''")
    suspend fun countRecordsWithChassisNo(): Int

    @Query("SELECT COUNT(*) FROM vehicle_records WHERE registrationNo != ''")
    suspend fun countRecordsWithRegistrationNo(): Int

    @Query("""
        SELECT * FROM vehicle_records 
        WHERE ownerName LIKE :query 
        LIMIT 150
    """)
    suspend fun searchVehiclesByOwnerName(query: String): List<VehicleRecord>

    @Query("""
        SELECT * FROM vehicle_records 
        WHERE registrationNo LIKE :query 
           OR ownerName LIKE :query 
        LIMIT 150
    """)
    suspend fun searchVehicles(query: String): List<VehicleRecord>

    @Query("SELECT COUNT(*) FROM vehicle_records")
    fun getRecordCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM uploaded_files")
    fun getFileCount(): Flow<Int>

    @Query("SELECT * FROM vehicle_records LIMIT 80")
    suspend fun getSampleRecords(): List<VehicleRecord>

    @Query("DELETE FROM vehicle_records WHERE fileId = :fileId")
    suspend fun deleteRecordsByFileId(fileId: Int)

    @Query("DELETE FROM uploaded_files WHERE id = :fileId")
    suspend fun deleteUploadedFile(fileId: Int)

    @Transaction
    suspend fun deleteFileWithRecords(fileId: Int) {
        deleteRecordsByFileId(fileId)
        deleteUploadedFile(fileId)
    }

    @Query("DELETE FROM vehicle_records")
    suspend fun clearAllRecords()

    @Query("DELETE FROM uploaded_files")
    suspend fun clearAllFiles()

    @Transaction
    suspend fun clearDatabase() {
        clearAllRecords()
        clearAllFiles()
    }
}
