package com.example.repackai.ui.screens.inspector

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.repackai.domain.model.PackagingItem
import com.example.repackai.domain.model.PickupRequest
import com.example.repackai.ui.components.MetricCard
import com.example.repackai.ui.components.StatusBadge
import com.example.repackai.ui.theme.AiPurple

@Composable
fun InspectionQueueScreen(
    pendingRequests: List<PickupRequest>,
    packages: List<PackagingItem>,
    onStartAiInspection: (String, String, com.example.repackai.domain.model.PackageType) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // AI Vision Banner
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = AiPurple.copy(alpha = 0.15f))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "AI Package Vision Inspection",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = AiPurple
                            )
                            Text(
                                text = "Automated quality grading & defect detection",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = AiPurple,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricCard(
                    title = "Pending Queue",
                    value = "${pendingRequests.size + 4}",
                    subtitle = "Awaiting Vision Scan",
                    icon = Icons.Default.Scanner,
                    accentColor = AiPurple,
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = "AI Accuracy",
                    value = "96.4%",
                    subtitle = "Calibrated Model",
                    icon = Icons.Default.Verified,
                    accentColor = Color(0xFF16A34A),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Text(
                text = "Items Ready For Quality Inspection",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        }

        items(pendingRequests) { req ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        val sampleSerial = "BOX-" + req.id.takeLast(4) + "-X"
                        onStartAiInspection(req.id, sampleSerial, req.packageType)
                    },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = req.packageType.label,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        StatusBadge(status = req.status)
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Batch ID: #${req.id} | Qty: ${req.quantity} units",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Source: ${req.customerName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            val sampleSerial = "BOX-" + req.id.takeLast(4) + "-X"
                            onStartAiInspection(req.id, sampleSerial, req.packageType)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = AiPurple),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Camera, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Start AI Packaging Scan")
                    }
                }
            }
        }
    }
}
