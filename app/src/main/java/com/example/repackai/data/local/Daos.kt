package com.example.repackai.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PickupRequestDao {
    @Query("SELECT * FROM pickup_requests ORDER BY requestDate DESC")
    fun getAllRequests(): Flow<List<PickupRequestEntity>>

    @Query("SELECT * FROM pickup_requests WHERE id = :id")
    fun getRequestById(id: String): Flow<PickupRequestEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRequest(request: PickupRequestEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(requests: List<PickupRequestEntity>)

    @Query("UPDATE pickup_requests SET status = :status, driverNotes = :driverNotes WHERE id = :id")
    suspend fun updateStatus(id: String, status: String, driverNotes: String)
}

@Dao
interface PackagingItemDao {
    @Query("SELECT * FROM packaging_items")
    fun getAllItems(): Flow<List<PackagingItemEntity>>

    @Query("SELECT * FROM packaging_items WHERE id = :id")
    fun getItemById(id: String): Flow<PackagingItemEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: PackagingItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<PackagingItemEntity>)

    @Query("UPDATE packaging_items SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: String, status: String)
}

@Dao
interface InspectionRecordDao {
    @Query("SELECT * FROM inspection_records ORDER BY inspectionTimestamp DESC")
    fun getAllInspections(): Flow<List<InspectionRecordEntity>>

    @Query("SELECT * FROM inspection_records WHERE inspectionId = :id")
    fun getInspectionById(id: String): Flow<InspectionRecordEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInspection(record: InspectionRecordEntity)

    @Query("UPDATE inspection_records SET finalGrade = :finalGrade, isOverriddenByStaff = :isOverridden, staffNotes = :staffNotes WHERE inspectionId = :id")
    suspend fun updateDecision(id: String, finalGrade: String, isOverridden: Boolean, staffNotes: String)
}
