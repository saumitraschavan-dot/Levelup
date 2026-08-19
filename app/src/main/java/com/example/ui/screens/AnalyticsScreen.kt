package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.HunterRank
import com.example.data.models.PlayerProfile
import com.example.data.models.StatEntity
import com.example.ui.components.SystemHoloCard
import com.example.ui.components.SystemProgressBar
import com.example.ui.components.SystemRankBadge
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.RankSColor
import com.example.ui.theme.ShadowPurple
import com.example.ui.theme.SoftBlue
import com.example.ui.theme.SystemBackground
import com.example.ui.theme.SystemBorder
import com.example.ui.theme.SystemMonospace
import com.example.ui.theme.SystemSuccess
import com.example.ui.theme.SystemSurface
import com.example.ui.theme.SystemSurfaceCard
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.Typography

@Composable
fun AnalyticsScreen(
    profile: PlayerProfile?,
    stats: List<StatEntity>
) {
    val p = profile ?: PlayerProfile()

    val nextRank = when (p.rank) {
        HunterRank.E -> HunterRank.D
        HunterRank.D -> HunterRank.C
        HunterRank.C -> HunterRank.B
        HunterRank.B -> HunterRank.A
        HunterRank.A -> HunterRank.S
        HunterRank.S -> null
    }

    val rankProgress = if (nextRank != null) {
        val minP = p.rank.minPower
        val maxP = nextRank.minPower
        ((p.powerLevel - minP).toFloat() / (maxP - minP).toFloat()).coerceIn(0f, 1f)
    } else 1f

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
                    text = "◆ PROGRESSION ANALYTICS ◆",
                    fontFamily = SystemMonospace,
                    style = Typography.titleMedium,
                    color = CyanGlow
                )
                SystemRankBadge(rank = p.rank)
            }
        }

        // Summary Metric Grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricCard(
                    title = "TOTAL XP",
                    value = "${p.totalXpEarned}",
                    subtitle = "+${p.dailyXpEarnedToday} Today",
                    color = CyanGlow,
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = "POWER LEVEL",
                    value = "${p.powerLevel}",
                    subtitle = "${p.rank.name}-Rank Tier",
                    color = ElectricBlue,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricCard(
                    title = "QUESTS DONE",
                    value = "${p.totalQuestsCompleted}",
                    subtitle = "Objectives Logged",
                    color = SystemSuccess,
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = "BOSSES SLAIN",
                    value = "${p.totalBossesDefeated}",
                    subtitle = "Major Milestones",
                    color = ShadowPurple,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Hunter Rank Progression Road to Next Rank
        item {
            SystemHoloCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = CyanGlow,
                glowColor = ElectricBlue.copy(alpha = 0.2f)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ROAD TO NEXT HUNTER RANK",
                            fontFamily = SystemMonospace,
                            style = Typography.labelMedium,
                            color = CyanGlow
                        )
                        if (nextRank != null) {
                            Text(
                                text = "NEXT: ${nextRank.name}-RANK",
                                fontFamily = SystemMonospace,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = SoftBlue
                            )
                        } else {
                            Text(
                                text = "PINNACLE MONARCH",
                                fontFamily = SystemMonospace,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = RankSColor
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    SystemProgressBar(
                        progress = rankProgress,
                        height = 12.dp,
                        label = "${(rankProgress * 100).toInt()}% towards ${nextRank?.name ?: "S"}-Rank"
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = if (nextRank != null) {
                            "Require ${nextRank.minPower - p.powerLevel} more Power Level to advance. Gain power by completing high-difficulty quests, finishing boss milestones, and allocating stat points."
                        } else {
                            "You have attained S-Rank pinnacle capability. Continue sustainable real-life mastery."
                        },
                        style = Typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }

        // Stat Distribution Breakdown
        item {
            Text(
                text = "● ATTRIBUTE MASTERY DISTRIBUTION",
                fontFamily = SystemMonospace,
                style = Typography.titleMedium,
                color = SoftBlue
            )
        }

        items(stats) { stat ->
            val highestValue = stats.maxOfOrNull { it.value } ?: 20
            val ratio = (stat.value.toFloat() / highestValue.toFloat()).coerceIn(0.1f, 1f)

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .border(1.dp, SystemBorder, RoundedCornerShape(8.dp)),
                colors = CardDefaults.cardColors(containerColor = SystemSurfaceCard)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stat.statType.displayName,
                                fontFamily = SystemMonospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = TextPrimary
                            )
                            Text(
                                text = "LV. ${stat.value} (${stat.xpEarned} XP)",
                                fontFamily = SystemMonospace,
                                fontSize = 11.sp,
                                color = CyanGlow
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        SystemProgressBar(
                            progress = ratio,
                            height = 6.dp,
                            startColor = ElectricBlue,
                            endColor = CyanGlow
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(32.dp)) }
    }
}

@Composable
private fun MetricCard(
    title: String,
    value: String,
    subtitle: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .border(1.dp, color.copy(alpha = 0.4f), RoundedCornerShape(10.dp)),
        colors = CardDefaults.cardColors(containerColor = SystemSurfaceCard)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = title,
                fontFamily = SystemMonospace,
                fontSize = 9.sp,
                color = color
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                fontFamily = SystemMonospace,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 20.sp,
                color = TextPrimary
            )
            Text(
                text = subtitle,
                style = Typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}
