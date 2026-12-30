package com.example.repackai.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pickup_requests")
data class PickupRequestEntity(
    @PrimaryKey val id: String,
    val customerName: String,
    val customerAddress: String,
    val contactPhone: String,
    val requestDate: String,
    val scheduledTimeSlot: String,
    val packageType: String,
    val quantity: Int,
    val status: String,
    val qrCodePayload: String,
    val driverNotes: String,
    val photoUrl: String?
)

@Entity(tableName = "packaging_items")
data class PackagingItemEntity(
    @PrimaryKey val id: String,
    val serialNumber: String,
    val type: String,
    val status: String,
    val totalCyclesCompleted: Int,
    val maxEstimatedLifecycle: Int,
    val lastInspectedDate: String,
    val healthScore: Int
)

@Entity(tableName = "inspection_records")
data class InspectionRecordEntity(
    @PrimaryKey val inspectionId: String,
    val packageId: String,
    val packageSerial: String,
    val packageType: String,
    val inspectionTimestamp: String,
    val aiWearScore: Int,
    val aiSoilLevelScore: Int,
    val aiConfidenceScore: Int,
    val recommendedGrade: String,
    val finalGrade: String,
    val isOverriddenByStaff: Boolean,
    val staffNotes: String,
    val defectsJson: String,
    val imageUrl: String?
)
