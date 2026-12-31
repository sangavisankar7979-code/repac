package com.example.repackai.ui.screens.customer

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.repackai.domain.model.PackageType
import com.example.repackai.ui.components.*
import com.example.repackai.ui.theme.EmeraldGradMid
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun CreateRequestScreen(
    onSubmitRequest: (address: String, phone: String, date: String, timeSlot: String, type: PackageType, quantity: Int, notes: String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var currentStep by remember { mutableIntStateOf(1) } // 1, 2, 3
    var name by remember { mutableStateOf("Alex Morgan") }
    var phone by remember { mutableStateOf("+1 (555) 019-2834") }
    var email by remember { mutableStateOf("alex.morgan@repackai.com") }

    var address by remember { mutableStateOf("124 Innovation Way, Tech Park, Suite 400") }
    var date by remember { mutableStateOf("Tomorrow, 10:00 AM") }
    var selectedTimeSlot by remember { mutableStateOf("10:00 AM - 12:00 PM") }

    var selectedType by remember { mutableStateOf(PackageType.REUSABLE_BOX) }
    var quantity by remember { mutableIntStateOf(3) }
    var notes by remember { mutableStateOf("Leave with front desk receptionist") }

    var isSubmitting by remember { mutableStateOf(false) }
    var isSuccess by remember { mutableStateOf(false) }

    val progressAnim by animateFloatAsState(
        targetValue = when (currentStep) {
            1 -> 0.33f
            2 -> 0.66f
            else -> 1f
        },
        animationSpec = tween(500, easing = FastOutSlowInEasing),
        label = "step_progress"
    )

    GlassBackgroundContainer(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
        ) {
            GlassTopBar(
                title = "Register Box Return",
                onBackClick = {
                    if (currentStep > 1) currentStep-- else onBack()
                }
            )

            // Step Progress Bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Step $currentStep of 3: ${
                            when (currentStep) {
                                1 -> "Personal Details"
                                2 -> "Address & Pickup Slot"
                                else -> "Confirm & Submit"
                            }
                        }",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = EmeraldGradMid
                    )
                    Text(
                        text = "${(progressAnim * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = EmeraldGradMid
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progressAnim)
                            .clip(RoundedCornerShape(4.dp))
                            .background(EmeraldGradMid)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                AnimatedContent(
                    targetState = currentStep,
                    transitionSpec = {
                        slideInHorizontally { width -> if (targetState > initialState) width else -width } + fadeIn() togetherWith
                                slideOutHorizontally { width -> if (targetState > initialState) -width else width } + fadeOut()
                    },
                    label = "wizard_steps"
                ) { step ->
                    when (step) {
                        1 -> Step1PersonalDetails(
                            name = name, onNameChange = { name = it },
                            phone = phone, onPhoneChange = { phone = it },
                            email = email, onEmailChange = { email = it }
                        )
                        2 -> Step2AddressAndSlot(
                            address = address, onAddressChange = { address = it },
                            selectedTimeSlot = selectedTimeSlot, onSlotChange = { selectedTimeSlot = it }
                        )
                        3 -> Step3Confirm(
                            selectedType = selectedType, onTypeChange = { selectedType = it },
                            quantity = quantity, onQuantityChange = { quantity = it },
                            notes = notes, onNotesChange = { notes = it },
                            address = address, timeSlot = selectedTimeSlot
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                if (isSuccess) {
                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldGradMid, modifier = Modifier.size(64.dp))
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Pickup Registered!", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold))
                            Text("Delivery agent assigned. You can track your return live.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                        }
                    }
                } else {
                    PrimaryButton(
                        text = if (currentStep < 3) "Next Step" else "Confirm & Schedule Pickup",
                        isLoading = isSubmitting,
                        onClick = {
                            if (currentStep < 3) {
                                currentStep++
                            } else {
                                isSubmitting = true
                                coroutineScope.launch {
                                    delay(1200)
                                    isSubmitting = false
                                    isSuccess = true
                                    delay(800)
                                    onSubmitRequest(address, phone, date, selectedTimeSlot, selectedType, quantity, notes)
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun Step1PersonalDetails(
    name: String, onNameChange: (String) -> Unit,
    phone: String, onPhoneChange: (String) -> Unit,
    email: String, onEmailChange: (String) -> Unit
) {
    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Step 1: Your Contact Information", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))

            OutlinedTextField(
                value = name, onValueChange = onNameChange,
                label = { Text("Full Name") },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = EmeraldGradMid) },
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)
            )

            OutlinedTextField(
                value = phone, onValueChange = onPhoneChange,
                label = { Text("Phone Number") },
                leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = EmeraldGradMid) },
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)
            )

            OutlinedTextField(
                value = email, onValueChange = onEmailChange,
                label = { Text("Email Address") },
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)
            )
        }
    }
}

@Composable
private fun Step2AddressAndSlot(
    address: String, onAddressChange: (String) -> Unit,
    selectedTimeSlot: String, onSlotChange: (String) -> Unit
) {
    val timeSlots = listOf("09:00 AM - 11:00 AM", "11:00 AM - 01:00 PM", "02:00 PM - 04:00 PM", "04:00 PM - 06:00 PM")

    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Step 2: Pickup Location & Time Slot", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))

            OutlinedTextField(
                value = address, onValueChange = onAddressChange,
                label = { Text("Pickup Street Address") },
                leadingIcon = { Icon(Icons.Default.Home, contentDescription = null, tint = EmeraldGradMid) },
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)
            )

            Text("Select Preferred Pickup Window:", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                timeSlots.forEach { slot ->
                    val isSelected = selectedTimeSlot == slot
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isSelected) EmeraldGradMid.copy(alpha = 0.2f) else Color.Transparent)
                            .border(1.dp, if (isSelected) EmeraldGradMid else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f), RoundedCornerShape(14.dp))
                            .clickable { onSlotChange(slot) }
                            .padding(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text(slot, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal))
                            if (isSelected) Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldGradMid, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Step3Confirm(
    selectedType: PackageType, onTypeChange: (PackageType) -> Unit,
    quantity: Int, onQuantityChange: (Int) -> Unit,
    notes: String, onNotesChange: (String) -> Unit,
    address: String, timeSlot: String
) {
    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Step 3: Packaging Type & Notes", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))

            Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text("Box Type:", style = MaterialTheme.typography.bodyMedium)
                Text(selectedType.label, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = EmeraldGradMid)
            }

            Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text("Quantity to Collect:", style = MaterialTheme.typography.bodyMedium)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(onClick = { if (quantity > 1) onQuantityChange(quantity - 1) }) { Text("-", style = MaterialTheme.typography.headlineSmall) }
                    Text("$quantity", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    IconButton(onClick = { onQuantityChange(quantity + 1) }) { Text("+", style = MaterialTheme.typography.headlineSmall) }
                }
            }

            OutlinedTextField(
                value = notes, onValueChange = onNotesChange,
                label = { Text("Driver Pickup Instructions") },
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)
            )
        }
    }
}
