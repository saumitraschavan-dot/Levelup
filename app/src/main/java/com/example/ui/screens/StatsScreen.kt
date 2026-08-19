package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.PlayerProfile
import com.example.data.models.StatEntity
import com.example.ui.components.StatRadarView
import com.example.ui.components.SystemHoloCard
import com.example.ui.components.SystemProgressBar
import com.example.ui.components.SystemRankBadge
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ShadowPurple
import com.example.ui.theme.SoftBlue
import com.example.ui.theme.SystemBackground
import com.example.ui.theme.SystemBorder
import com.example.ui.theme.SystemMonospace
import com.example.ui.theme.SystemSuccess
import com.example.ui.theme.SystemSurface
import com.example.ui.theme.SystemSurfaceCard
import com.example.ui.theme.SystemWarning
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.Typography

@Composable
fun StatsScreen(
    profile: PlayerProfile?,
    stats: List<StatEntity>,
    onAllocatePoint: (String) -> Unit
) {
    val p = profile ?: PlayerProfile()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SystemBackground)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "◆ ATTRIBUTE MATRIX ◆",
                    fontFamily = SystemMonospace,
                    style = Typography.titleMedium,
                    color = CyanGlow
                )
                SystemRankBadge(rank = p.rank)
            }
        }

        // Available Points Bank Card
        item {
            SystemHoloCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = if (p.availableStatPoints > 0) CyanGlow else SystemBorder,
                glowColor = if (p.availableStatPoints > 0) CyanGlow.copy(alpha = 0.25f) else ElectricBlue.copy(alpha = 0.1f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "AVAILABLE STAT POINTS",
                            fontFamily = SystemMonospace,
                            fontSize = 11.sp,
                            color = if (p.availableStatPoints > 0) CyanGlow else TextSecondary
                        )
                        Text(
                            text = "${p.availableStatPoints} PTS",
                            fontFamily = SystemMonospace,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 24.sp,
                            color = TextPrimary
                        )
                        Text(
                            text = if (p.availableStatPoints > 0) "Tap (+) on any attribute below to allocate" else "Level up or conquer bosses to earn stat points",
                            style = Typography.bodySmall,
                            color = TextSecondary
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(if (p.availableStatPoints > 0) CyanGlow.copy(alpha = 0.2f) else SystemSurface)
                            .border(1.dp, if (p.availableStatPoints > 0) CyanGlow else SystemBorder, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = if (p.availableStatPoints > 0) CyanGlow else TextMuted,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }

        // Polygonal Stat Radar
        item {
            SystemHoloCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = ShadowPurple,
                glowColor = ShadowPurple.copy(alpha = 0.15f)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "REAL-LIFE ATTRIBUTE RADAR",
                        fontFamily = SystemMonospace,
                        style = Typography.labelMedium,
                        color = CyanGlow
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    StatRadarView(stats = stats)
                }
            }
        }

        // Stat List Header
        item {
            Text(
                text = "● ATTRIBUTE BREAKDOWN",
                fontFamily = SystemMonospace,
                style = Typography.titleMedium,
                color = SoftBlue
            )
        }

        items(stats) { stat ->
            StatRowItem(
                stat = stat,
                canAllocate = p.availableStatPoints > 0,
                onAllocate = { onAllocatePoint(stat.id) }
            )
        }

        // Power Level Info Breakdown
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, SystemBorder, RoundedCornerShape(10.dp)),
                colors = CardDefaults.cardColors(containerColor = SystemSurfaceCard)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = CyanGlow,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "HOW POWER LEVEL IS CALCULATED",
                            fontFamily = SystemMonospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = CyanGlow
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Power Level represents your overall real-life capability:\n• Player Level: Base 35 per level\n• Total XP Earned: +1 Power per 10 XP\n• Allocated Stat Points: +10 Power per attribute point\n• Unlocked Skill Perks: +25 Power bonus each",
                        style = Typography.bodySmall,
                        color = TextSecondary,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(32.dp)) }
    }
}

@Composable
private fun StatRowItem(
    stat: StatEntity,
    canAllocate: Boolean,
    onAllocate: () -> Unit
) {
    val progress = ((stat.xpEarned % 100).toFloat() / 100f).coerceIn(0f, 1f)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, SystemBorder, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = SystemSurfaceCard)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stat.statType.displayName.uppercase(),
                        fontFamily = SystemMonospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = TextPrimary
                    )
                    Text(
                        text = stat.statType.domainDescription,
                        style = Typography.bodySmall,
                        color = SoftBlue
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${stat.value}",
                            fontFamily = SystemMonospace,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp,
                            color = CyanGlow
                        )
                        if (stat.allocatedPoints > 0) {
                            Text(
                                text = "(+${stat.allocatedPoints} allocated)",
                                fontFamily = SystemMonospace,
                                fontSize = 9.sp,
                                color = TextMuted
                            )
                        }
                    }

                    if (canAllocate) {
                        IconButton(
                            onClick = onAllocate,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(ElectricBlue)
                                .testTag("allocate_${stat.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Allocate point",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stat.statType.description,
                style = Typography.bodySmall,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "XP: ${stat.xpEarned % 100}/100 to next Stat Point",
                    fontFamily = SystemMonospace,
                    fontSize = 10.sp,
                    color = TextSecondary
                )
                Text(
                    text = "Total XP: ${stat.xpEarned}",
                    fontFamily = SystemMonospace,
                    fontSize = 10.sp,
                    color = TextMuted
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            SystemProgressBar(
                progress = progress,
                height = 6.dp,
                startColor = ElectricBlue,
                endColor = CyanGlow
            )
        }
    }
}
