package com.example.repackai.ui.screens.customer

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.repackai.domain.model.PackageStatus
import com.example.repackai.domain.model.PickupRequest
import com.example.repackai.ui.components.*
import com.example.repackai.ui.theme.EcoLeafGreen
import com.example.repackai.ui.theme.EmeraldGradMid

@Composable
fun PickupTrackingScreen(
    request: PickupRequest?,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isSheetExpanded by remember { mutableStateOf(false) }

    // Pulse animation for driver pin on map
    val infiniteTransition = rememberInfiniteTransition(label = "driver_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(tween(1200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )

    GlassBackgroundContainer(modifier = modifier) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Full-Screen Map Visualization Canvas
            Canvas(modifier = Modifier.fillMaxSize()) {
                val gridStep = 60.dp.toPx()
                // Draw grid lines representing city streets
                for (x in 0..size.width.toInt() step gridStep.toInt()) {
                    drawLine(Color.White.copy(alpha = 0.08f), Offset(x.toFloat(), 0f), Offset(x.toFloat(), size.height), strokeWidth = 1.dp.toPx())
                }
                for (y in 0..size.height.toInt() step gridStep.toInt()) {
                    drawLine(Color.White.copy(alpha = 0.08f), Offset(0f, y.toFloat()), Offset(size.width, y.toFloat()), strokeWidth = 1.dp.toPx())
                }

                // Draw Animated Route Polyline
                val path = androidx.compose.ui.graphics.Path().apply {
                    moveTo(size.width * 0.25f, size.height * 0.35f)
                    lineTo(size.width * 0.45f, size.height * 0.45f)
                    lineTo(size.width * 0.65f, size.height * 0.38f)
                }
                drawPath(
                    path = path,
                    color = EmeraldGradMid,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(
                        width = 4.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(20f, 15f), 0f)
                    )
                )
            }

            // Driver Pin on Map
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(x = (-40).dp, y = (-60).dp)
            ) {
                Box(
                    modifier = Modifier
                        .size((44 * pulseScale).dp)
                        .clip(CircleShape)
                        .background(EmeraldGradMid.copy(alpha = 0.3f))
                )
                IconButton(
                    onClick = { Toast.makeText(context, "Driver Marcus Vance • 12 mins away", Toast.LENGTH_SHORT).show() },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(EmeraldGradMid)
                        .align(Alignment.Center)
                ) {
                    Icon(Icons.Default.Navigation, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp).rotate(45f))
                }
            }

            // Destination Pin
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(x = 60.dp, y = (-120).dp)
            ) {
                Icon(Icons.Default.LocationOn, contentDescription = null, tint = EcoLeafGreen, modifier = Modifier.size(42.dp))
            }

            // Top Bar
            GlassTopBar(
                title = "Live Pickup Tracking",
                onBackClick = onBackClick,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
            )

            // Draggable Glass Bottom Sheet
            GlassCard(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(if (isSheetExpanded) 540.dp else 320.dp)
                    .padding(16.dp),
                cornerRadius = 32.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Drag Handle
                    Box(
                        modifier = Modifier
                            .width(40.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f))
                            .align(Alignment.CenterHorizontally)
                            .clickable { isSheetExpanded = !isSheetExpanded }
                    )

                    // Delivery Person Profile Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldGradMid.copy(alpha = 0.2f))
                                    .border(1.dp, EmeraldGradMid, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.LocalShipping, contentDescription = null, tint = EmeraldGradMid, modifier = Modifier.size(28.dp))
                            }
                            Column {
                                Text("Marcus Vance", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(16.dp))
                                    Text("4.9 (124 Pickups)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconButton(
                                onClick = { Toast.makeText(context, "Calling Marcus Vance...", Toast.LENGTH_SHORT).show() },
                                modifier = Modifier.clip(CircleShape).background(EmeraldGradMid.copy(alpha = 0.15f))
                            ) { Icon(Icons.Default.Call, contentDescription = "Call", tint = EmeraldGradMid) }
                            IconButton(
                                onClick = { Toast.makeText(context, "Opening Chat...", Toast.LENGTH_SHORT).show() },
                                modifier = Modifier.clip(CircleShape).background(EmeraldGradMid.copy(alpha = 0.15f))
                            ) { Icon(Icons.Default.Message, contentDescription = "Message", tint = EmeraldGradMid) }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f))

                    // Animated Lifecycle Timeline
                    Text("Box Lifecycle Timeline", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))

                    val steps = listOf(
                        "Pickup Requested" to true,
                        "Driver Assigned & En Route" to true,
                        "Box Collected at Doorstep" to false,
                        "Arrived at AI Hub & Inspected" to false,
                        "Approved & Reused" to false
                    )

                    steps.forEachIndexed { index, (label, isCompleted) ->
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(
                                imageVector = if (isCompleted) Icons.Default.CheckCircle else Icons.Default.LocalShipping,
                                contentDescription = null,
                                tint = if (isCompleted) EcoLeafGreen else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = if (isCompleted) FontWeight.Bold else FontWeight.Normal),
                                color = if (isCompleted) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                        }
                    }
                }
            }
        }
    }
}
