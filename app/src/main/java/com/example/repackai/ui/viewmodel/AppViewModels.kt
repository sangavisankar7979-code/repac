package com.example.repackai.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.repackai.domain.model.*
import com.example.repackai.domain.repository.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel(
    private val userRepository: UserRepository,
    private val pickupRepository: PickupRepository,
    private val packageRepository: PackageRepository,
    private val inspectionRepository: InspectionRepository,
    private val analyticsRepository: AnalyticsRepository
) : ViewModel() {

    private val _userProfile = MutableStateFlow<UserProfile?>(null)
    val userProfile: StateFlow<UserProfile?> = _userProfile.asStateFlow()

    private val _allPickupRequests = MutableStateFlow<List<PickupRequest>>(emptyList())
    val allPickupRequests: StateFlow<List<PickupRequest>> = _allPickupRequests.asStateFlow()

    private val _allPackages = MutableStateFlow<List<PackagingItem>>(emptyList())
    val allPackages: StateFlow<List<PackagingItem>> = _allPackages.asStateFlow()

    private val _allInspections = MutableStateFlow<List<InspectionResult>>(emptyList())
    val allInspections: StateFlow<List<InspectionResult>> = _allInspections.asStateFlow()

    private val _inventorySummary = MutableStateFlow<InventorySummary?>(null)
    val inventorySummary: StateFlow<InventorySummary?> = _inventorySummary.asStateFlow()

    private val _analyticsReport = MutableStateFlow<AnalyticsReport?>(null)
    val analyticsReport: StateFlow<AnalyticsReport?> = _analyticsReport.asStateFlow()

    // Inspection flow state
    private val _currentInspectionResult = MutableStateFlow<InspectionResult?>(null)
    val currentInspectionResult: StateFlow<InspectionResult?> = _currentInspectionResult.asStateFlow()

    private val _isAnalyzingImage = MutableStateFlow(false)
    val isAnalyzingImage: StateFlow<Boolean> = _isAnalyzingImage.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            userRepository.getUserProfile().collect { profile ->
                _userProfile.value = profile
            }
        }
        viewModelScope.launch {
            pickupRepository.getAllPickupRequests().collect { list ->
                _allPickupRequests.value = list
            }
        }
        viewModelScope.launch {
            packageRepository.getAllPackages().collect { list ->
                _allPackages.value = list
            }
        }
        viewModelScope.launch {
            inspectionRepository.getAllInspectionRecords().collect { list ->
                _allInspections.value = list
            }
        }
        viewModelScope.launch {
            analyticsRepository.getInventorySummary().collect { summary ->
                _inventorySummary.value = summary
            }
        }
        viewModelScope.launch {
            analyticsRepository.getAnalyticsReport().collect { report ->
                _analyticsReport.value = report
            }
        }
    }

    fun switchRole(newRole: UserRole) {
        viewModelScope.launch {
            userRepository.updateUserRole(newRole)
        }
    }

    fun createPickupRequest(
        address: String,
        phone: String,
        date: String,
        timeSlot: String,
        packageType: PackageType,
        quantity: Int,
        notes: String,
        onSuccess: (PickupRequest) -> Unit
    ) {
        viewModelScope.launch {
            val name = _userProfile.value?.name ?: "Customer User"
            val newReq = pickupRepository.createPickupRequest(
                customerName = name,
                address = address,
                phone = phone,
                date = date,
                timeSlot = timeSlot,
                packageType = packageType,
                quantity = quantity,
                notes = notes
            )
            onSuccess(newReq)
        }
    }

    fun updatePickupStatus(requestId: String, newStatus: PackageStatus, driverNotes: String = "") {
        viewModelScope.launch {
            pickupRepository.updatePickupStatus(requestId, newStatus, driverNotes)
        }
    }

    fun runAiInspection(
        packageId: String,
        packageSerial: String,
        packageType: PackageType,
        imageUriString: String?,
        onComplete: (InspectionResult) -> Unit
    ) {
        viewModelScope.launch {
            _isAnalyzingImage.value = true
            val result = inspectionRepository.runAiInspection(packageId, packageSerial, packageType, imageUriString)
            _currentInspectionResult.value = result
            _isAnalyzingImage.value = false
            onComplete(result)
        }
    }

    fun submitInspectionDecision(
        inspectionId: String,
        finalGrade: InspectionGrade,
        isOverridden: Boolean,
        staffNotes: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            inspectionRepository.submitInspectionDecision(inspectionId, finalGrade, isOverridden, staffNotes)
            _currentInspectionResult.value = _currentInspectionResult.value?.copy(
                finalGrade = finalGrade,
                isOverriddenByStaff = isOverridden,
                staffNotes = staffNotes
            )
            onSuccess()
        }
    }
}
