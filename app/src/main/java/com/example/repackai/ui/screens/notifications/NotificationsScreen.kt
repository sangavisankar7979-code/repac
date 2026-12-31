package com.example.repackai.ui.screens.notifications

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.repackai.ui.components.*
import com.example.repackai.ui.theme.EcoLeafGreen
import com.example.repackai.ui.theme.EmeraldGradMid
import com.example.repackai.ui.theme.StatusInfo

data class NotificationItem(
    val id: String,
    val title: String,
    val message: String,
    val time: String,
    val icon: ImageVector,
    val group: String // "Today" or "Yesterday"
)

val initialNotifications = listOf(
    NotificationItem("1", "Driver Assigned", "Marcus Vance is en route to collect 3 EcoBoxes.", "10 mins ago", Icons.Default.LocalShipping, "Today"),
    NotificationItem("2", "AI Inspection Passed", "Box #RPK882 passed Grade A reuse verification.", "2 hours ago", Icons.Default.CheckCircle, "Today"),
    NotificationItem("3", "+50 Eco Points Credited", "You earned 50 points for your recent box return!", "Yesterday, 4:30 PM", Icons.Default.EmojiEvents, "Yesterday"),
    NotificationItem("4", "Pickup Scheduled", "Your return pickup request #REQ-9014 was confirmed.", "Yesterday, 11:00 AM", Icons.Default.Autorenew, "Yesterday")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var notificationsList by remember { mutableStateOf(initialNotifications) }

    GlassBackgroundContainer(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
        ) {
            GlassTopBar(
                title = "Notifications",
                onBackClick = onBackClick,
                actions = {
                    TextButton(onClick = {
                        notificationsList = emptyList()
                        Toast.makeText(context, "All notifications cleared", Toast.LENGTH_SHORT).show()
                    }) {
                        Text("Clear All", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = EmeraldGradMid)
                    }
                }
            )

            if (notificationsList.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No notifications.", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                }
            } else {
                val grouped = notificationsList.groupBy { it.group }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp),
                    contentPadding = PaddingValues(vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    grouped.forEach { (groupTitle, itemsInGroup) ->
                        item {
                            Text(groupTitle, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = EmeraldGradMid)
                        }

                        items(itemsInGroup, key = { it.id }) { item ->
                            val dismissState = rememberSwipeToDismissBoxState(
                                confirmValueChange = { dismissValue ->
                                    if (dismissValue != SwipeToDismissBoxValue.Settled) {
                                        notificationsList = notificationsList.filter { it.id != item.id }
                                        Toast.makeText(context, "Notification dismissed", Toast.LENGTH_SHORT).show()
                                        true
                                    } else false
                                }
                            )

                            SwipeToDismissBox(
                                state = dismissState,
                                backgroundContent = {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(RoundedCornerShape(20.dp))
                                            .background(Color.Red.copy(alpha = 0.2f))
                                            .padding(horizontal = 20.dp),
                                        contentAlignment = Alignment.CenterEnd
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                                    }
                                }
                            ) {
                                GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(46.dp)
                                                .clip(CircleShape)
                                                .background(EmeraldGradMid.copy(alpha = 0.15f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(item.icon, contentDescription = null, tint = EmeraldGradMid)
                                        }

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(item.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                            Text(item.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                                            Text(item.time, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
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
}
