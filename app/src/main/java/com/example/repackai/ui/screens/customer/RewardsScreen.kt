package com.example.repackai.ui.screens.customer

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Star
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
import com.example.repackai.ui.components.*
import com.example.repackai.ui.theme.EcoGold
import com.example.repackai.ui.theme.EcoLeafGreen
import com.example.repackai.ui.theme.EmeraldGradMid

data class RewardVoucher(
    val title: String,
    val pointsCost: Int,
    val description: String,
    val category: String
)

val rewardList = listOf(
    RewardVoucher("$5 Eco Shipping Credit", 200, "Applies directly to your next return shipment.", "DISCOUNT"),
    RewardVoucher("Plant 2 Native Trees", 350, "We plant 2 trees in your name with Eden Reforestation.", "ESG IMPACT"),
    RewardVoucher("Zero-Waste Pioneer Badge", 500, "Unlocks verified green badge on your public profile.", "BADGE"),
    RewardVoucher("$15 Sustainable Store Coupon", 750, "Redeemable at participating eco-friendly partner stores.", "VOUCHER")
)

@Composable
fun RewardsScreen(
    ecoPoints: Int = 450,
    onBackClick: () -> Unit,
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
                title = "Eco Rewards & Badges",
                onBackClick = onBackClick
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                contentPadding = PaddingValues(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Wallet Card
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth().padding(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(70.dp)
                                    .clip(CircleShape)
                                    .background(EcoGold.copy(alpha = 0.2f))
                                    .border(1.dp, EcoGold, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = EcoGold, modifier = Modifier.size(38.dp))
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text("TOTAL REWARD POINTS", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = EcoGold)
                            Spacer(modifier = Modifier.height(4.dp))
                            CountUpText(targetValue = ecoPoints, suffix = " PTS", style = MaterialTheme.typography.headlineLarge)

                            Spacer(modifier = Modifier.height(12.dp))

                            // Level Progress Bar
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Level 3: Emerald Master", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                                Text("$ecoPoints / 1000 PTS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)).background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f))) {
                                Box(modifier = Modifier.fillMaxHeight().fillMaxWidth(ecoPoints / 1000f).clip(RoundedCornerShape(4.dp)).background(EcoGold))
                            }
                        }
                    }
                }

                // Level Badges Row
                item {
                    Text("Achievement Badges", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf("Bronze" to 100, "Silver" to 250, "Gold" to 500, "Emerald" to 1000).forEach { (tier, reqPts) ->
                            val isUnlocked = ecoPoints >= reqPts
                            GlassCard(modifier = Modifier.weight(1f), cornerRadius = 16.dp, surfaceAlpha = if (isUnlocked) 0.5f else 0.2f) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = null,
                                        tint = if (isUnlocked) EcoGold else Color.Gray,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(tier, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                                }
                            }
                        }
                    }
                }

                // Rewards Catalogue
                item {
                    Text("Redeem Rewards", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                }

                items(rewardList) { item ->
                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Box(
                                    modifier = Modifier.size(46.dp).clip(RoundedCornerShape(12.dp)).background(EmeraldGradMid.copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.CardGiftcard, contentDescription = null, tint = EmeraldGradMid)
                                }
                                Column {
                                    Text(item.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                    Text(item.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                }
                            }

                            Button(
                                onClick = {
                                    if (ecoPoints >= item.pointsCost) {
                                        Toast.makeText(context, "Redeemed ${item.title}!", Toast.LENGTH_SHORT).show()
                                    } else {
                                        Toast.makeText(context, "Need ${item.pointsCost - ecoPoints} more points", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldGradMid)
                            ) {
                                Text("${item.pointsCost} PTS", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                            }
                        }
                    }
                }
            }
        }
    }
}
