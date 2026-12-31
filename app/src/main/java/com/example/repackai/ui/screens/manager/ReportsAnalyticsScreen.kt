package com.example.repackai.ui.screens.manager

import android.widget.Toast
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Co2
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.repackai.domain.model.AnalyticsReport
import com.example.repackai.ui.components.*
import com.example.repackai.ui.theme.EcoLeafGreen
import com.example.repackai.ui.theme.EmeraldGradMid
import com.example.repackai.ui.theme.StatusDanger
import com.example.repackai.ui.theme.StatusInfo

@Composable
fun ReportsAnalyticsScreen(
    report: AnalyticsReport?,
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
                title = "Admin ESG Dashboard",
                actions = {
                    IconButton(onClick = {
                        Toast.makeText(context, "Downloading ESG Analytics PDF Report...", Toast.LENGTH_SHORT).show()
                    }) {
                        Icon(Icons.Default.Download, contentDescription = "Export Report", tint = EmeraldGradMid)
                    }
                }
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                contentPadding = PaddingValues(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Key Performance Metric Cards
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        GlassCard(modifier = Modifier.weight(1f), cornerRadius = 20.dp) {
                            Column {
                                Icon(Icons.Default.Autorenew, contentDescription = null, tint = EcoLeafGreen)
                                Spacer(modifier = Modifier.height(8.dp))
                                CountUpText(targetValue = 94, suffix = "%")
                                Text("Return Rate", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                            }
                        }

                        GlassCard(modifier = Modifier.weight(1f), cornerRadius = 20.dp) {
                            Column {
                                Icon(Icons.Default.Warning, contentDescription = null, tint = StatusDanger)
                                Spacer(modifier = Modifier.height(8.dp))
                                CountUpText(targetValue = 3, suffix = ".8%")
                                Text("Damaged Rate", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                            }
                        }

                        GlassCard(modifier = Modifier.weight(1f), cornerRadius = 20.dp) {
                            Column {
                                Icon(Icons.Default.Analytics, contentDescription = null, tint = StatusInfo)
                                Spacer(modifier = Modifier.height(8.dp))
                                CountUpText(targetValue = 12840, suffix = "")
                                Text("Total Reuses", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                            }
                        }
                    }
                }

                // Return Rate Trend Chart (Canvas Line Chart)
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Monthly Return Rate Trend (%)", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(160.dp)
                                    .padding(vertical = 8.dp)
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val points = listOf(65f, 72f, 80f, 86f, 92f, 94.2f)
                                    val widthStep = size.width / (points.size - 1)
                                    val maxVal = 100f

                                    val linePath = Path()
                                    points.forEachIndexed { i, pt ->
                                        val x = i * widthStep
                                        val y = size.height - (pt / maxVal * size.height)
                                        if (i == 0) linePath.moveTo(x, y) else linePath.lineTo(x, y)
                                    }

                                    drawPath(
                                        path = linePath,
                                        brush = Brush.horizontalGradient(listOf(StatusInfo, EmeraldGradMid, EcoLeafGreen)),
                                        style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                                    )
                                }
                            }

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                listOf("Sep", "Oct", "Nov", "Dec", "Jan", "Feb").forEach { m ->
                                    Text(m, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                }
                            }
                        }
                    }
                }

                // Damaged vs Reusable Box Bar Breakdown Chart
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Packaging Quality Disposition Breakdown", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))

                            listOf(
                                Triple("Grade A (Passed Reuse)", 0.82f, EcoLeafGreen),
                                Triple("Grade B (Minor Repair)", 0.14f, Color(0xFFF59E0B)),
                                Triple("Grade C (Sent to Recycle)", 0.04f, StatusDanger)
                            ).forEach { (label, ratio, color) ->
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(label, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                                        Text("${(ratio * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = color)
                                    }
                                    Box(modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)).background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f))) {
                                        Box(modifier = Modifier.fillMaxHeight().fillMaxWidth(ratio).clip(RoundedCornerShape(5.dp)).background(color))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
