package com.example.repackai.ui.screens.customer

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.repackai.domain.model.PickupRequest
import com.example.repackai.domain.model.UserProfile
import com.example.repackai.ui.components.*
import com.example.repackai.ui.theme.EcoLeafGreen
import com.example.repackai.ui.theme.EmeraldGradMid
import com.example.repackai.ui.theme.StatusInfo

@Composable
fun CustomerHomeScreen(
    userProfile: UserProfile?,
    requests: List<PickupRequest>,
    onSchedulePickupClick: () -> Unit,
    onAddBoxClick: () -> Unit,
    onRewardsClick: () -> Unit,
    onRequestClick: (String) -> Unit,
    onNotificationsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassBackgroundContainer(modifier = modifier) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 20.dp),
            contentPadding = PaddingValues(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Personal Greeting Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Hello, ${userProfile?.name ?: "Alex Morgan"} 👋",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Packaging Lifecycle Dashboard",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    }

                    IconButton(
                        onClick = onNotificationsClick,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(EmeraldGradMid.copy(alpha = 0.15f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notifications",
                            tint = EmeraldGradMid
                        )
                    }
                }
            }

            // Glass Stat Cards with Count-Up Numbers
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GlassCard(modifier = Modifier.weight(1f), cornerRadius = 20.dp) {
                        Column {
                            Icon(Icons.Default.Inventory2, contentDescription = null, tint = EmeraldGradMid, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            CountUpText(targetValue = 12, suffix = " Boxes")
                            Text("Active Boxes", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        }
                    }

                    GlassCard(modifier = Modifier.weight(1f), cornerRadius = 20.dp) {
                        Column {
                            Icon(Icons.Default.Autorenew, contentDescription = null, tint = StatusInfo, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            CountUpText(targetValue = userProfile?.totalPackagesReturned ?: 38, suffix = " Done")
                            Text("Returned", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        }
                    }

                    GlassCard(modifier = Modifier.weight(1f), cornerRadius = 20.dp, onClick = onRewardsClick) {
                        Column {
                            Icon(Icons.Default.Park, contentDescription = null, tint = EcoLeafGreen, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            CountUpText(targetValue = userProfile?.ecoPoints ?: 450, suffix = " pts")
                            Text("Reward Pts", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        }
                    }
                }
            }

            // Animated Eco-Impact Ring & Summary
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Surface(shape = RoundedCornerShape(12.dp), color = EcoLeafGreen.copy(alpha = 0.15f)) {
                                Text(
                                    text = "SUSTAINABILITY SCORE",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = EcoLeafGreen,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "94% Eco Impact",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Saved 48.5 kg CO₂ & diverted 14kg landfill waste.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                        }

                        EcoImpactRing(progress = 0.94f, scoreText = "94%")
                    }
                }
            }

            // Quick Actions
            item {
                Text(
                    text = "Quick Actions",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PrimaryButton(
                        text = "Add Box by ID",
                        icon = Icons.Default.Add,
                        onClick = onAddBoxClick,
                        modifier = Modifier.weight(1f)
                    )

                    PrimaryButton(
                        text = "Request Return",
                        icon = Icons.Default.LocalShipping,
                        onClick = onSchedulePickupClick,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Recent Pickup Requests Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Pickup Activities",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // List of Recent Activity Cards
            items(requests) { req ->
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 20.dp,
                    onClick = { onRequestClick(req.id) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(EmeraldGradMid.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Inventory2,
                                    contentDescription = null,
                                    tint = EmeraldGradMid
                                )
                            }

                            Column {
                                Text(
                                    text = "${req.packageType.label} (x${req.quantity})",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${req.requestDate} • ${req.scheduledTimeSlot}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }
                        }

                        StatusBadge(status = req.status)
                    }
                }
            }
        }
    }
}
