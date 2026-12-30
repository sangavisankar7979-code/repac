package com.example.repackai.data.repository

import com.example.repackai.data.preferences.UserPreferencesRepository
import com.example.repackai.data.remote.AiVisionService
import com.example.repackai.domain.model.*
import com.example.repackai.domain.repository.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.*

class PackageRepositoryImpl : PackageRepository {

    private val packagesState = MutableStateFlow<List<PackagingItem>>(
        listOf(
            PackagingItem("PKG-1001", "BOX-8921-X", PackageType.REUSABLE_BOX, PackageStatus.APPROVED_REUSABLE, 14, 50, "2025-02-18", 92),
            PackagingItem("PKG-1002", "TOT-4402-A", PackageType.PLASTIC_TOTE, PackageStatus.IN_TRANSIT, 22, 60, "2025-02-19", 84),
            PackagingItem("PKG-1003", "PAL-9912-Z", PackageType.PALLET_CONTAINER, PackageStatus.INSPECTION_PENDING, 8, 40, "2025-02-20", 78),
            PackagingItem("PKG-1004", "CLR-3310-M", PackageType.INSULATED_COOLER, PackageStatus.APPROVED_REUSABLE, 31, 50, "2025-02-17", 95),
            PackagingItem("PKG-1005", "BOX-1109-Y", PackageType.REUSABLE_BOX, PackageStatus.NEEDS_REPAIR, 42, 50, "2025-02-15", 61),
            PackagingItem("PKG-1006", "TOT-7721-B", PackageType.PLASTIC_TOTE, PackageStatus.RECYCLED, 52, 50, "2025-02-10", 35)
        )
    )

    override fun getAllPackages(): Flow<List<PackagingItem>> = packagesState.asStateFlow()

    override fun getPackageById(id: String): Flow<PackagingItem?> = packagesState.map { list ->
        list.find { it.id == id || it.serialNumber == id }
    }

    override suspend fun updatePackageStatus(id: String, status: PackageStatus) {
        val currentList = packagesState.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == id || it.serialNumber == id }
        if (index != -1) {
            currentList[index] = currentList[index].copy(status = status)
            packagesState.value = currentList
        }
    }

    override suspend fun insertPackage(item: PackagingItem) {
        val currentList = packagesState.value.toMutableList()
        currentList.add(0, item)
        packagesState.value = currentList
    }
}

class PickupRepositoryImpl : PickupRepository {

    private val pickupRequestsState = MutableStateFlow<List<PickupRequest>>(
        listOf(
            PickupRequest(
                id = "REQ-8801",
                customerName = "EcoSmart Retailers",
                customerAddress = "124 Innovation Way, Tech Park, Suite 400",
                contactPhone = "+1 (555) 019-2834",
                requestDate = "2025-02-20",
                scheduledTimeSlot = "10:00 AM - 12:00 PM",
                packageType = PackageType.PLASTIC_TOTE,
                quantity = 12,
                status = PackageStatus.REQUESTED,
                qrCodePayload = "REPACK_REQ_8801_TOT_12",
                driverNotes = "Ring bell at loading dock B"
            ),
            PickupRequest(
                id = "REQ-8802",
                customerName = "GreenGrocer Logistics",
                customerAddress = "782 Harvest Blvd, Central District",
                contactPhone = "+1 (555) 014-9981",
                requestDate = "2025-02-20",
                scheduledTimeSlot = "01:00 PM - 03:00 PM",
                packageType = PackageType.REUSABLE_BOX,
                quantity = 25,
                status = PackageStatus.DRIVER_ASSIGNED,
                qrCodePayload = "REPACK_REQ_8802_BOX_25",
                driverNotes = "Driver Dave en route"
            ),
            PickupRequest(
                id = "REQ-8803",
                customerName = "BioPharma Cold Chain",
                customerAddress = "45 Science Park Drive, Lab 2",
                contactPhone = "+1 (555) 017-3342",
                requestDate = "2025-02-19",
                scheduledTimeSlot = "09:00 AM - 11:00 AM",
                packageType = PackageType.INSULATED_COOLER,
                quantity = 8,
                status = PackageStatus.IN_TRANSIT,
                qrCodePayload = "REPACK_REQ_8803_CLR_8",
                driverNotes = "Picked up safely by Driver Dave"
            ),
            PickupRequest(
                id = "REQ-8804",
                customerName = "Metro Goods Co.",
                customerAddress = "990 Commercial Ave, Floor 1",
                contactPhone = "+1 (555) 012-7711",
                requestDate = "2025-02-18",
                scheduledTimeSlot = "03:00 PM - 05:00 PM",
                packageType = PackageType.PALLET_CONTAINER,
                quantity = 4,
                status = PackageStatus.INSPECTION_PENDING,
                qrCodePayload = "REPACK_REQ_8804_PAL_4",
                driverNotes = "Received at Hub 3"
            )
        )
    )

    override fun getAllPickupRequests(): Flow<List<PickupRequest>> = pickupRequestsState.asStateFlow()

    override fun getPickupRequestById(id: String): Flow<PickupRequest?> = pickupRequestsState.map { list ->
        list.find { it.id == id }
    }

    override suspend fun createPickupRequest(
        customerName: String,
        address: String,
        phone: String,
        date: String,
        timeSlot: String,
        packageType: PackageType,
        quantity: Int,
        notes: String
    ): PickupRequest {
        val newId = "REQ-" + (8805 + pickupRequestsState.value.size)
        val qrCode = "REPACK_${newId}_${packageType.name}_$quantity"
        val newRequest = PickupRequest(
            id = newId,
            customerName = customerName,
            customerAddress = address,
            contactPhone = phone,
            requestDate = date,
            scheduledTimeSlot = timeSlot,
            packageType = packageType,
            quantity = quantity,
            status = PackageStatus.REQUESTED,
            qrCodePayload = qrCode,
            driverNotes = notes
        )

        val currentList = pickupRequestsState.value.toMutableList()
        currentList.add(0, newRequest)
        pickupRequestsState.value = currentList
        return newRequest
    }

    override suspend fun updatePickupStatus(requestId: String, status: PackageStatus, driverNotes: String) {
        val currentList = pickupRequestsState.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == requestId }
        if (index != -1) {
            val existing = currentList[index]
            val updatedNotes = if (driverNotes.isNotBlank()) driverNotes else existing.driverNotes
            currentList[index] = existing.copy(status = status, driverNotes = updatedNotes)
            pickupRequestsState.value = currentList
        }
    }
}

class InspectionRepositoryImpl(
    private val aiVisionService: AiVisionService
) : InspectionRepository {

    private val inspectionRecordsState = MutableStateFlow<List<InspectionResult>>(
        listOf(
            InspectionResult(
                inspectionId = "INSP-9011",
                packageId = "PKG-1001",
                packageSerial = "BOX-8921-X",
                packageType = PackageType.REUSABLE_BOX,
                inspectionTimestamp = "2025-02-19 14:30:00",
                aiWearScore = 92,
                aiSoilLevelScore = 5,
                aiConfidenceScore = 97,
                recommendedGrade = InspectionGrade.PASS_REUSE,
                finalGrade = InspectionGrade.PASS_REUSE,
                isOverriddenByStaff = false,
                staffNotes = "Passed automated inspection without issues.",
                detectedDefects = listOf(
                    DefectDetail("Minor Scuff", "Low", 96, "Lid Corner")
                )
            ),
            InspectionResult(
                inspectionId = "INSP-9012",
                packageId = "PKG-1005",
                packageSerial = "BOX-1109-Y",
                packageType = PackageType.REUSABLE_BOX,
                inspectionTimestamp = "2025-02-18 11:15:00",
                aiWearScore = 64,
                aiSoilLevelScore = 22,
                aiConfidenceScore = 94,
                recommendedGrade = InspectionGrade.MINOR_REPAIR,
                finalGrade = InspectionGrade.MINOR_REPAIR,
                isOverriddenByStaff = false,
                staffNotes = "Hinge re-sealing needed.",
                detectedDefects = listOf(
                    DefectDetail("Hinge Abrasion", "Medium", 92, "Bottom Rail"),
                    DefectDetail("Label Residue", "Low", 88, "Front Panel")
                )
            )
        )
    )

    override fun getPendingInspections(): Flow<List<PickupRequest>> {
        // Mock pending items
        return MutableStateFlow(
            listOf(
                PickupRequest(
                    id = "REQ-8804",
                    customerName = "Metro Goods Co.",
                    customerAddress = "990 Commercial Ave",
                    contactPhone = "+1 (555) 012-7711",
                    requestDate = "2025-02-18",
                    scheduledTimeSlot = "03:00 PM",
                    packageType = PackageType.PALLET_CONTAINER,
                    quantity = 4,
                    status = PackageStatus.INSPECTION_PENDING,
                    qrCodePayload = "REPACK_REQ_8804_PAL_4"
                ),
                PickupRequest(
                    id = "REQ-8805",
                    customerName = "Apex E-Commerce",
                    customerAddress = "310 Logistics Highway",
                    contactPhone = "+1 (555) 018-4422",
                    requestDate = "2025-02-19",
                    scheduledTimeSlot = "11:00 AM",
                    packageType = PackageType.PLASTIC_TOTE,
                    quantity = 15,
                    status = PackageStatus.INSPECTION_PENDING,
                    qrCodePayload = "REPACK_REQ_8805_TOT_15"
                )
            )
        )
    }

    override fun getAllInspectionRecords(): Flow<List<InspectionResult>> = inspectionRecordsState.asStateFlow()

    override fun getInspectionById(inspectionId: String): Flow<InspectionResult?> = inspectionRecordsState.map { list ->
        list.find { it.inspectionId == inspectionId }
    }

    override suspend fun runAiInspection(
        packageId: String,
        packageSerial: String,
        packageType: PackageType,
        imageUriString: String?
    ): InspectionResult {
        val result = aiVisionService.analyzePackagingImage(packageId, packageSerial, packageType, imageUriString)
        val current = inspectionRecordsState.value.toMutableList()
        current.add(0, result)
        inspectionRecordsState.value = current
        return result
    }

    override suspend fun submitInspectionDecision(
        inspectionId: String,
        finalGrade: InspectionGrade,
        isOverridden: Boolean,
        staffNotes: String
    ) {
        val current = inspectionRecordsState.value.toMutableList()
        val index = current.indexOfFirst { it.inspectionId == inspectionId }
        if (index != -1) {
            val record = current[index]
            current[index] = record.copy(
                finalGrade = finalGrade,
                isOverriddenByStaff = isOverridden,
                staffNotes = staffNotes
            )
            inspectionRecordsState.value = current
        }
    }
}

class AnalyticsRepositoryImpl : AnalyticsRepository {

    override fun getInventorySummary(): Flow<InventorySummary> = MutableStateFlow(
        InventorySummary(
            totalActivePackages = 1480,
            availableInWarehouse = 820,
            inTransitCount = 310,
            underInspectionCount = 190,
            underRepairCount = 110,
            recycledCount = 50,
            typeBreakdown = mapOf(
                PackageType.REUSABLE_BOX to 650,
                PackageType.PLASTIC_TOTE to 420,
                PackageType.PALLET_CONTAINER to 230,
                PackageType.INSULATED_COOLER to 180
            )
        )
    )

    override fun getAnalyticsReport(): Flow<AnalyticsReport> = MutableStateFlow(
        AnalyticsReport(
            totalRequestsProcessed = 3420,
            totalCo2SavedKg = 18450.5,
            treesEquivalentSaved = 880,
            totalLandfillDivertedKg = 12600.0,
            averageTurnaroundHours = 18.5,
            reusePassRatePercent = 84,
            repairRatePercent = 11,
            recycleRatePercent = 5
        )
    )
}

class UserRepositoryImpl(
    private val preferencesRepository: UserPreferencesRepository
) : UserRepository {

    private val userProfileState = MutableStateFlow(
        UserProfile(
            id = "USER-7712",
            name = "Alex Morgan",
            email = "alex.morgan@repackai.com",
            currentRole = UserRole.CUSTOMER,
            ecoPoints = 580,
            totalPackagesReturned = 42
        )
    )

    override fun getUserProfile(): Flow<UserProfile> = userProfileState.asStateFlow()

    override suspend fun updateUserRole(role: UserRole) {
        preferencesRepository.saveSelectedRole(role)
        userProfileState.value = userProfileState.value.copy(currentRole = role)
    }
}
