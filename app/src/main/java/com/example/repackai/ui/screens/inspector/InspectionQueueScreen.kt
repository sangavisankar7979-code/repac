package com.example.repackai.ui.screens.inspector

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.repackai.domain.model.PackageType
import com.example.repackai.domain.model.PackagingItem
import com.example.repackai.domain.model.PickupRequest
import com.example.repackai.ui.components.*
import com.example.repackai.ui.theme.AiPurple
import com.example.repackai.ui.theme.EcoLeafGreen
import com.example.repackai.ui.theme.EmeraldGradMid

@Composable
fun InspectionQueueScreen(
    pendingRequests: List<PickupRequest>,
    packages: List<PackagingItem>,
    onStartAiInspection: (String, String, PackageType) -> Unit,
    modifier: Modifier = Modifier
) {
    GlassBackgroundContainer(modifier = modifier) {
        Column(modifier = Modifier.fillMaxSize().systemBarsPadding()) {
            GlassTopBar(title = "AI Inspection Queue")

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                contentPadding = PaddingValues(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Banner Card
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("AI VISION QUALITY HUB", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = AiPurple)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Automated Defect Scan", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                Text("Model: Packaging-Vision-v2 (96.4% Acc.)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                            }

                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(CircleShape)
                                    .background(AiPurple.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = AiPurple, modifier = Modifier.size(28.dp))
                            }
                        }
                    }
                }

                item {
                    Text("Packages Awaiting AI Inspection", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                }

                items(packages) { item ->
                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(AiPurple.copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Inventory2, contentDescription = null, tint = AiPurple)
                                }

                                Column {
                                    Text(item.type.label, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                    Text("Serial: ${item.serialNumber} • Cycles: ${item.totalCyclesCompleted}/50", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                }
                            }

                            Button(
                                onClick = { onStartAiInspection(item.id, item.serialNumber, item.type) },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = AiPurple)
                            ) {
                                Icon(Icons.Default.QrCodeScanner, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Scan", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                            }
                        }
                    }
                }
            }
        }
    }
}
