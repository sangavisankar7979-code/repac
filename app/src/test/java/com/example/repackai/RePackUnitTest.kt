package com.example.repackai

import com.example.repackai.data.remote.AiVisionService
import com.example.repackai.data.repository.InspectionRepositoryImpl
import com.example.repackai.data.repository.PackageRepositoryImpl
import com.example.repackai.data.repository.PickupRepositoryImpl
import com.example.repackai.domain.model.InspectionGrade
import com.example.repackai.domain.model.PackageStatus
import com.example.repackai.domain.model.PackageType
import com.example.repackai.domain.usecase.CreatePickupRequestUseCase
import com.example.repackai.domain.usecase.GetPickupRequestsUseCase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class RePackUnitTest {

    @Test
    fun testPickupRepository_createRequest() = runBlocking {
        val repository = PickupRepositoryImpl()
        val createUseCase = CreatePickupRequestUseCase(repository)
        val getUseCase = GetPickupRequestsUseCase(repository)

        val newRequest = createUseCase(
            customerName = "Test Logistics",
            address = "100 Innovation Park",
            phone = "+1 555-0100",
            date = "2025-02-21",
            timeSlot = "10:00 AM",
            packageType = PackageType.PLASTIC_TOTE,
            quantity = 10,
            notes = "Test notes"
        )

        val allRequests = getUseCase().first()
        assertTrue(allRequests.any { it.id == newRequest.id })
        assertEquals(PackageStatus.REQUESTED, newRequest.status)
        assertEquals(10, newRequest.quantity)
    }

    @Test
    fun testAiVisionService_analysis() = runBlocking {
        val aiService = AiVisionService()
        val result = aiService.analyzePackagingImage(
            packageId = "PKG-1001",
            packageSerial = "BOX-8921-X",
            packageType = PackageType.REUSABLE_BOX,
            imageUriString = null
        )

        assertNotNull(result)
        assertTrue(result.aiWearScore in 0..100)
        assertTrue(result.aiConfidenceScore in 80..100)
        assertNotNull(result.recommendedGrade)
    }

    @Test
    fun testPackageRepository_getAllPackages() = runBlocking {
        val repository = PackageRepositoryImpl()
        val packages = repository.getAllPackages().first()
        assertTrue(packages.isNotEmpty())
        assertEquals(6, packages.size)
    }
}
