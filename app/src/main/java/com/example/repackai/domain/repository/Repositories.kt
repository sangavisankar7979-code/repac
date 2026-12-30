package com.example.repackai.domain.repository

import com.example.repackai.domain.model.*
import kotlinx.coroutines.flow.Flow

interface PackageRepository {
    fun getAllPackages(): Flow<List<PackagingItem>>
    fun getPackageById(id: String): Flow<PackagingItem?>
    suspend fun updatePackageStatus(id: String, status: PackageStatus)
    suspend fun insertPackage(item: PackagingItem)
}

interface PickupRepository {
    fun getAllPickupRequests(): Flow<List<PickupRequest>>
    fun getPickupRequestById(id: String): Flow<PickupRequest?>
    suspend fun createPickupRequest(
        customerName: String,
        address: String,
        phone: String,
        date: String,
        timeSlot: String,
        packageType: PackageType,
        quantity: Int,
        notes: String
    ): PickupRequest

    suspend fun updatePickupStatus(requestId: String, status: PackageStatus, driverNotes: String = "")
}

interface InspectionRepository {
    fun getPendingInspections(): Flow<List<PickupRequest>>
    fun getAllInspectionRecords(): Flow<List<InspectionResult>>
    fun getInspectionById(inspectionId: String): Flow<InspectionResult?>

    suspend fun runAiInspection(
        packageId: String,
        packageSerial: String,
        packageType: PackageType,
        imageUriString: String?
    ): InspectionResult

    suspend fun submitInspectionDecision(
        inspectionId: String,
        finalGrade: InspectionGrade,
        isOverridden: Boolean,
        staffNotes: String
    )
}

interface AnalyticsRepository {
    fun getInventorySummary(): Flow<InventorySummary>
    fun getAnalyticsReport(): Flow<AnalyticsReport>
}

interface UserRepository {
    fun getUserProfile(): Flow<UserProfile>
    suspend fun updateUserRole(role: UserRole)
}
