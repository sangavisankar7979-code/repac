package com.example.repackai.ui.screens.inspector

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Camera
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
import androidx.compose.ui.unit.sp
import com.example.repackai.domain.model.InspectionGrade
import com.example.repackai.domain.model.InspectionResult
import com.example.repackai.domain.model.PackageType
import com.example.repackai.ui.components.*
import com.example.repackai.ui.theme.AiPurple
import com.example.repackai.ui.theme.EcoLeafGreen
import com.example.repackai.ui.theme.EmeraldGradMid

@Composable
fun AiInspectionScreen(
    packageId: String,
    packageSerial: String,
    packageType: PackageType,
    isAnalyzing: Boolean,
    inspectionResult: InspectionResult?,
    onRunScan: () -> Unit,
    onViewFullResult: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    GlassBackgroundContainer(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
        ) {
            GlassTopBar(
                title = "AI Vision Scanner",
                onBackClick = onBack
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Camera Viewfinder Box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.Black.copy(alpha = 0.85f))
                        .border(2.dp, AiPurple, RoundedCornerShape(24.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (isAnalyzing) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = AiPurple, modifier = Modifier.size(52.dp), strokeWidth = 3.5.dp)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Running AI Computer Vision Neural Net...",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Text(
                                text = "Evaluating surface tears, wear score & soil levels",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.7f)
                            )
                        }
                    } else if (inspectionResult != null) {
                        // Visual Defect Bounding Boxes Overlay
                        Box(modifier = Modifier.fillMaxSize()) {
                            Icon(
                                imageVector = Icons.Default.Inventory2,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.3f),
                                modifier = Modifier
                                    .size(140.dp)
                                    .align(Alignment.Center)
                            )

                            // Bounding Box 1 (Surface Integrity - Pass)
                            Box(
                                modifier = Modifier
                                    .offset(x = 30.dp, y = 40.dp)
                                    .size(110.dp, 70.dp)
                                    .border(2.dp, EcoLeafGreen, RoundedCornerShape(10.dp))
                                    .background(EcoLeafGreen.copy(alpha = 0.15f))
                                    .padding(6.dp)
                            ) {
                                Text("Lid Surface: PASS", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = EcoLeafGreen)
                            }

                            // Bounding Box 2 (Minor Label Scratch - Warning)
                            Box(
                                modifier = Modifier
                                    .offset(x = 180.dp, y = 140.dp)
                                    .size(100.dp, 60.dp)
                                    .border(2.dp, Color(0xFFF59E0B), RoundedCornerShape(10.dp))
                                    .background(Color(0xFFF59E0B).copy(alpha = 0.15f))
                                    .padding(6.dp)
                            ) {
                                Text("Minor Scratch 94%", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color(0xFFF59E0B))
                            }
                        }
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Camera, contentDescription = null, tint = Color.White.copy(alpha = 0.5f), modifier = Modifier.size(56.dp))
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Position box inside camera frame", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.7f))
                        }
                    }
                }

                // Inspection Controls & Results Card
                GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(packageType.label, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                Text("Serial: $packageSerial", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                            }

                            if (inspectionResult != null) {
                                GradeBadge(grade = inspectionResult.recommendedGrade)
                            }
                        }

                        if (inspectionResult != null) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f))

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Structural Wear Score:", style = MaterialTheme.typography.bodyMedium)
                                Text("${inspectionResult.aiWearScore}/100", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = EcoLeafGreen)
                            }

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("AI Model Confidence:", style = MaterialTheme.typography.bodyMedium)
                                Text("${inspectionResult.aiConfidenceScore}%", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = AiPurple)
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            PrimaryButton(
                                text = "Confirm Grade & Update Stock",
                                icon = Icons.Default.CheckCircle,
                                onClick = {
                                    Toast.makeText(context, "Box $packageSerial updated to Grade A Reuse!", Toast.LENGTH_SHORT).show()
                                    onViewFullResult()
                                }
                            )
                        } else {
                            PrimaryButton(
                                text = "Run AI Inspection Scan",
                                icon = Icons.Default.AutoAwesome,
                                isLoading = isAnalyzing,
                                onClick = onRunScan
                            )
                        }
                    }
                }
            }
        }
    }
}
