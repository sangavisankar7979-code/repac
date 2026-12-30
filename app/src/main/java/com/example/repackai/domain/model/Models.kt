package com.example.repackai.domain.model

enum class UserRole(val displayName: String, val roleDescription: String) {
    CUSTOMER("Customer", "Request pickups, track QR status & view eco-impact"),
    COLLECTION_STAFF("Collection Staff", "Manage daily routes, scan QR & pick up packages"),
    AI_INSPECTOR("AI Inspector", "Scan returned packages, evaluate AI vision damage & grade items"),
    WAREHOUSE_MANAGER("Warehouse Manager", "Track stock inventory & monitor ESG analytics reports")
}

enum class PackageType(val label: String, val description: String, val iconName: String) {
    REUSABLE_BOX("EcoBox Standard", "Heavy-duty foldable corrugated box", "inventory_2"),
    PLASTIC_TOTE("Duratote Heavy", "Stackable polymer crate with locking lid", "shopping_bag"),
    PALLET_CONTAINER("MegaPallet Cargo", "Large volume palletized container", "grid_view"),
    INSULATED_COOLER("ThermoGuard Cooler", "Temperature-controlled thermal packaging", "ac_unit")
}

enum class PackageStatus(val label: String, val stepIndex: Int) {
    REQUESTED("Pickup Requested", 1),
    DRIVER_ASSIGNED("Driver Assigned", 2),
    IN_TRANSIT("In Transit to Hub", 3),
    INSPECTION_PENDING("Awaiting AI Inspection", 4),
    APPROVED_REUSABLE("Passed (Available Stock)", 5),
    NEEDS_REPAIR("Needs Refurbishment", 5),
    RECYCLED("Sent to Recycling", 5)
}

enum class InspectionGrade(val label: String, val actionText: String) {
    PASS_REUSE("Grade A - Pass (Reusable)", "Return to active inventory"),
    MINOR_REPAIR("Grade B - Minor Repair", "Send to refurbishment station"),
    RECYCLE("Grade C - Recycle", "Dispatch to recycling facility")
}

data class DefectDetail(
    val defectType: String,       // e.g. "Surface Scratch", "Structural Tear", "Stain / Soil", "Label Obstruction"
    val severity: String,         // "Low", "Medium", "High"
    val confidencePercent: Int,  // e.g. 94%
    val boundingBoxLabel: String  // e.g. "Top Lid Rim"
)

data class PackagingItem(
    val id: String,
    val serialNumber: String,
    val type: PackageType,
    val status: PackageStatus,
    val totalCyclesCompleted: Int,
    val maxEstimatedLifecycle: Int = 50,
    val lastInspectedDate: String,
    val healthScore: Int // 0-100%
)

data class PickupRequest(
    val id: String,
    val customerName: String,
    val customerAddress: String,
    val contactPhone: String,
    val requestDate: String,
    val scheduledTimeSlot: String,
    val packageType: PackageType,
    val quantity: Int,
    val status: PackageStatus,
    val qrCodePayload: String,
    val driverNotes: String = "",
    val photoUrl: String? = null
)

data class InspectionResult(
    val inspectionId: String,
    val packageId: String,
    val packageSerial: String,
    val packageType: PackageType,
    val inspectionTimestamp: String,
    val aiWearScore: Int,            // 0 - 100 (100 = brand new)
    val aiSoilLevelScore: Int,       // 0 - 100 (0 = clean)
    val aiConfidenceScore: Int,      // 0 - 100%
    val recommendedGrade: InspectionGrade,
    val finalGrade: InspectionGrade,
    val isOverriddenByStaff: Boolean = false,
    val staffNotes: String = "",
    val detectedDefects: List<DefectDetail> = emptyList(),
    val imageUrl: String? = null
)

data class InventorySummary(
    val totalActivePackages: Int,
    val availableInWarehouse: Int,
    val inTransitCount: Int,
    val underInspectionCount: Int,
    val underRepairCount: Int,
    val recycledCount: Int,
    val typeBreakdown: Map<PackageType, Int>
)

data class AnalyticsReport(
    val totalRequestsProcessed: Int,
    val totalCo2SavedKg: Double,
    val treesEquivalentSaved: Int,
    val totalLandfillDivertedKg: Double,
    val averageTurnaroundHours: Double,
    val reusePassRatePercent: Int,
    val repairRatePercent: Int,
    val recycleRatePercent: Int
)

data class UserProfile(
    val id: String,
    val name: String,
    val email: String,
    val currentRole: UserRole,
    val ecoPoints: Int = 450,
    val totalPackagesReturned: Int = 38
)
