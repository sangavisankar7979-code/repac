package com.example.repackai.ui.screens.inspector

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color

import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.repackai.domain.model.InspectionGrade
import com.example.repackai.domain.model.InspectionResult
import com.example.repackai.ui.components.*
import com.example.repackai.ui.theme.AiPurple
import com.example.repackai.ui.theme.EcoLeafGreen
import com.example.repackai.ui.theme.EmeraldGradMid

@Composable
fun InspectionResultScreen(
    inspectionResult: InspectionResult?,
    onSubmitDecision: (finalGrade: InspectionGrade, isOverridden: Boolean, notes: String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isOverridden by remember { mutableStateOf(inspectionResult?.isOverriddenByStaff ?: false) }
    var selectedGrade by remember { mutableStateOf(inspectionResult?.finalGrade ?: InspectionGrade.PASS_REUSE) }
    var staffNotes by remember { mutableStateOf(inspectionResult?.staffNotes ?: "Surface clean. Approved for immediate reuse.") }

    GlassBackgroundContainer(modifier = modifier) {
        Column(modifier = Modifier.fillMaxSize().systemBarsPadding()) {
            GlassTopBar(
                title = "Inspection Result & Decision",
                onBackClick = onBack
            )

            if (inspectionResult == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No inspection result available.", style = MaterialTheme.typography.titleMedium)
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Summary Result Card
                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Icon(Icons.Default.Inventory2, contentDescription = null, tint = EmeraldGradMid)
                                    Column {
                                        Text("Serial: ${inspectionResult.packageSerial}", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                        Text("Scanned: ${inspectionResult.inspectionTimestamp}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                    }
                                }

                                GradeBadge(grade = selectedGrade)
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f))

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Wear Integrity Score:", style = MaterialTheme.typography.bodyMedium)
                                Text("${inspectionResult.aiWearScore}/100", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = EcoLeafGreen)
                            }

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("AI Soil Rating:", style = MaterialTheme.typography.bodyMedium)
                                Text("${inspectionResult.aiSoilLevelScore}/100", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = EmeraldGradMid)
                            }
                        }
                    }

                    // Manual Grade Override Options
                    Text("Assign Final Quality Grade:", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))

                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            InspectionGrade.entries.forEach { grade ->
                                val isSelected = selectedGrade == grade
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(if (isSelected) EmeraldGradMid.copy(alpha = 0.2f) else Color.Transparent)
                                        .border(1.dp, if (isSelected) EmeraldGradMid else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f), RoundedCornerShape(16.dp))
                                        .clickable {
                                            selectedGrade = grade
                                            if (grade != inspectionResult.recommendedGrade) isOverridden = true
                                        }
                                        .padding(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(grade.label, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal))
                                        if (isSelected) Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldGradMid, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }

                    // Inspector Notes Text Field
                    OutlinedTextField(
                        value = staffNotes,
                        onValueChange = { staffNotes = it },
                        label = { Text("Inspector Notes & Disposition Logs") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    )

                    PrimaryButton(
                        text = "Commit Final Grade to Cloud Inventory",
                        icon = Icons.Default.CheckCircle,
                        onClick = {
                            onSubmitDecision(selectedGrade, isOverridden, staffNotes)
                            Toast.makeText(context, "Final Grade Committed!", Toast.LENGTH_SHORT).show()
                            onBack()
                        }
                    )
                }
            }
        }
    }
}
