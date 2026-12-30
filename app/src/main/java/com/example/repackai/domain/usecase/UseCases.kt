package com.example.repackai.domain.usecase

import com.example.repackai.domain.model.*
import com.example.repackai.domain.repository.*
import kotlinx.coroutines.flow.Flow

class GetPickupRequestsUseCase(
    private val repository: PickupRepository
) {
    operator fun invoke(): Flow<List<PickupRequest>> = repository.getAllPickupRequests()
}

class CreatePickupRequestUseCase(
    private val repository: PickupRepository
) {
    suspend operator fun invoke(
        customerName: String,
        address: String,
        phone: String,
        date: String,
        timeSlot: String,
        packageType: PackageType,
        quantity: Int,
        notes: String
    ): PickupRequest = repository.createPickupRequest(
        customerName, address, phone, date, timeSlot, packageType, quantity, notes
    )
}

class UpdatePickupStatusUseCase(
    private val repository: PickupRepository
) {
    suspend operator fun invoke(requestId: String, status: PackageStatus, driverNotes: String = "") {
        repository.updatePickupStatus(requestId, status, driverNotes)
    }
}

class RunAiInspectionUseCase(
    private val repository: InspectionRepository
) {
    suspend operator fun invoke(
        packageId: String,
        packageSerial: String,
        packageType: PackageType,
        imageUriString: String?
    ): InspectionResult = repository.runAiInspection(packageId, packageSerial, packageType, imageUriString)
}

class SubmitInspectionDecisionUseCase(
    private val repository: InspectionRepository
) {
    suspend operator fun invoke(
        inspectionId: String,
        finalGrade: InspectionGrade,
        isOverridden: Boolean,
        staffNotes: String
    ) {
        repository.submitInspectionDecision(inspectionId, finalGrade, isOverridden, staffNotes)
    }
}

class GetInventorySummaryUseCase(
    private val repository: AnalyticsRepository
) {
    operator fun invoke(): Flow<InventorySummary> = repository.getInventorySummary()
}

class GetAnalyticsReportUseCase(
    private val repository: AnalyticsRepository
) {
    operator fun invoke(): Flow<AnalyticsReport> = repository.getAnalyticsReport()
}
