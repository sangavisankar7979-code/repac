package com.example.repackai.data.remote

import com.example.repackai.domain.model.DefectDetail
import com.example.repackai.domain.model.InspectionGrade
import com.example.repackai.domain.model.InspectionResult
import com.example.repackai.domain.model.PackageType
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class AiVisionService {

    suspend fun analyzePackagingImage(
        packageId: String,
        packageSerial: String,
        packageType: PackageType,
        imageUriString: String?
    ): InspectionResult {
        // Simulate AI Vision processing latency (1.5 seconds)
        delay(1500)

        // Deterministic simulation based on package ID length or hash for realistic demo output
        val hash = (packageId + packageSerial).hashCode()
        val wearScore = (70 + (Math.abs(hash) % 28)) // 70 to 98
        val soilScore = (Math.abs(hash) % 25)        // 0 to 24 (low soil)
        val confidenceScore = (91 + (Math.abs(hash) % 8)) // 91% to 98%

        val defects = mutableListOf<DefectDetail>()

        val recommendedGrade = when {
            wearScore >= 85 && soilScore < 15 -> {
                defects.add(
                    DefectDetail("Minor Surface Scuff", "Low", 96, "Lid Exterior")
                )
                InspectionGrade.PASS_REUSE
            }
            wearScore >= 65 || soilScore in 15..45 -> {
                defects.add(
                    DefectDetail("Corner Seal Abrasion", "Medium", 92, "Bottom Right Hinge")
                )
                defects.add(
                    DefectDetail("Barcode Label Wear", "Low", 89, "Front Panel")
                )
                InspectionGrade.MINOR_REPAIR
            }
            else -> {
                defects.add(
                    DefectDetail("Structural Wall Crack", "High", 98, "Side Panel B")
                )
                defects.add(
                    DefectDetail("Deep Polymer Gouge", "High", 95, "Base Plate")
                )
                InspectionGrade.RECYCLE
            }
        }

        val timeStamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

        return InspectionResult(
            inspectionId = "INSP-" + UUID.randomUUID().toString().take(8).uppercase(Locale.ROOT),
            packageId = packageId,
            packageSerial = packageSerial,
            packageType = packageType,
            inspectionTimestamp = timeStamp,
            aiWearScore = wearScore,
            aiSoilLevelScore = soilScore,
            aiConfidenceScore = confidenceScore,
            recommendedGrade = recommendedGrade,
            finalGrade = recommendedGrade,
            isOverriddenByStaff = false,
            staffNotes = "AI vision analysis completed automatically.",
            detectedDefects = defects,
            imageUrl = imageUriString
        )
    }
}
