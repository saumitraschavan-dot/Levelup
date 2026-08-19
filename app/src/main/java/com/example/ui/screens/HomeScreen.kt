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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Timer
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.BossBattle
import com.example.data.models.PlayerProfile
import com.example.data.models.Quest
import com.example.data.models.StatEntity
import com.example.data.models.StatType
import com.example.ui.components.StatRadarView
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
import com.example.ui.theme.SystemBorderGlow
import com.example.ui.theme.SystemMonospace
import com.example.ui.theme.SystemSuccess
import com.example.ui.theme.SystemSurface
import com.example.ui.theme.SystemSurfaceCard
import com.example.ui.theme.SystemWarning
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.Typography
import com.example.ui.viewmodel.SystemTab

@Composable
fun HomeScreen(
    profile: PlayerProfile?,
    stats: List<StatEntity>,
    quests: List<Quest>,
    bosses: List<BossBattle>,
    onCompleteQuest: (Long) -> Unit,
    onStartFocus: (Quest) -> Unit,
    onNavigateTab: (SystemTab) -> Unit,
    onOpenBossChamber: () -> Unit
) {
    val activeQuests = quests.filter { !it.isCompleted }.take(4)
    val activeBoss = bosses.firstOrNull { !it.isDefeated }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SystemBackground)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(4.dp))
            // Immersive System Identity & Level HUD
            ImmersivePlayerHud(profile = profile)
        }

        item {
            // Immersive System Notice with cyan glowing edge
            ImmersiveSystemNotice(stats = stats, onStartFocus = {
                val focusQuest = activeQuests.firstOrNull { it.focusDurationMinutes > 0 } ?: activeQuests.firstOrNull()
                if (focusQuest != null) onStartFocus(focusQuest)
            })
        }

        // Active Quests Section
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(14.dp)
                            .clip(RoundedCornerShape(1.dp))
                            .background(ElectricBlue)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "ACTIVE QUESTS",
                        fontFamily = SystemMonospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 1.5.sp,
                        color = TextSecondary
                    )
                }

                Text(
                    text = String.format("%02d REMAINING", quests.count { !it.isCompleted }),
                    fontFamily = SystemMonospace,
                    fontSize = 10.sp,
                    color = CyanGlow,
                    modifier = Modifier
                        .clickable { onNavigateTab(SystemTab.QUESTS) }
                        .padding(4.dp)
                )
            }
        }

        if (activeQuests.isEmpty()) {
            item {
                SystemHoloCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = SystemSuccess
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = SystemSuccess,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "ALL DAILY QUESTS COMPLETED",
                            fontFamily = SystemMonospace,
                            fontWeight = FontWeight.Bold,
                            color = SystemSuccess,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        } else {
            items(activeQuests) { quest ->
                ImmersiveQuestItemCard(
                    quest = quest,
                    onComplete = { onCompleteQuest(quest.id) },
                    onStartFocus = { onStartFocus(quest) }
                )
            }
        }

        // 4-Column Attribute Matrix Grid (STR, INT, DSC, VIT)
        item {
            ImmersiveStatFourGrid(stats = stats, onNavigateStats = { onNavigateTab(SystemTab.STATS) })
        }

        // Active Boss Threat Banner
        if (activeBoss != null) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height(14.dp)
                                .clip(RoundedCornerShape(1.dp))
                                .background(ShadowPurple)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "ACTIVE BOSS TARGET",
                            fontFamily = SystemMonospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            letterSpacing = 1.5.sp,
                            color = ShadowPurple
                        )
                    }

                    Text(
                        text = "ENTER CHAMBER →",
                        fontFamily = SystemMonospace,
                        fontSize = 10.sp,
                        color = CyanGlow,
                        modifier = Modifier
                            .clickable { onOpenBossChamber() }
                            .padding(4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                ActiveBossPreviewCard(
                    boss = activeBoss,
                    onClick = onOpenBossChamber
                )
            }
        }

        // Quick Stat Radar Preview
        item {
            SystemHoloCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = ElectricBlue.copy(alpha = 0.25f)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "SYSTEM ATTRIBUTE RADAR",
                            fontFamily = SystemMonospace,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = CyanGlow,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "ALLOCATE STATS →",
                            fontFamily = SystemMonospace,
                            fontSize = 10.sp,
                            color = SoftBlue,
                            modifier = Modifier.clickable { onNavigateTab(SystemTab.STATS) }
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    StatRadarView(stats = stats)
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ImmersivePlayerHud(profile: PlayerProfile?) {
    val p = profile ?: PlayerProfile()
    val xpProgress = (p.currentXp.toFloat() / p.xpToNextLevel.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "SYSTEM IDENTITY",
                    fontFamily = SystemMonospace,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    color = TextSecondary
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = p.name.uppercase(),
                        fontFamily = SystemMonospace,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        fontSize = 24.sp,
                        letterSpacing = (-0.5).sp,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "[${p.rank.name}]",
                        fontFamily = SystemMonospace,
                        fontWeight = FontWeight.Black,
                        fontSize = 20.sp,
                        color = CyanGlow
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "CURRENT LEVEL",
                    fontFamily = SystemMonospace,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    color = TextSecondary
                )
                Text(
                    text = "${p.level}",
                    fontFamily = SystemMonospace,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                    fontSize = 34.sp,
                    color = ElectricBlue,
                    lineHeight = 34.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // XP Progress Bar matching design mockup
        SystemProgressBar(
            progress = xpProgress,
            height = 24.dp,
            label = "XP: ${p.currentXp} / ${p.xpToNextLevel}"
        )
    }
}

@Composable
private fun ImmersiveSystemNotice(
    stats: List<StatEntity>,
    onStartFocus: () -> Unit
) {
    val lowestStat = stats.minByOrNull { it.value }?.statType?.displayName ?: "Discipline"

    val shape = RoundedCornerShape(3.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(SystemSurfaceCard.copy(alpha = 0.5f))
            .border(1.dp, CyanGlow.copy(alpha = 0.35f), shape)
            .clickable { onStartFocus() }
            .drawBehind {
                // Left glowing cyan vertical bar
                val barW = 4.dp.toPx()
                drawRect(
                    color = CyanGlow,
                    topLeft = Offset(0f, 0f),
                    size = androidx.compose.ui.geometry.Size(barW, size.height)
                )
            }
            .padding(start = 14.dp, end = 12.dp, top = 10.dp, bottom = 10.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "SYSTEM NOTICE",
                fontFamily = SystemMonospace,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp,
                color = CyanGlow
            )
            Text(
                text = "Intelligence growth detected. $lowestStat stat is currently below average for your tier. Recommended: Deep Work session.",
                style = Typography.bodySmall,
                fontSize = 11.sp,
                color = SoftBlue,
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
private fun ImmersiveQuestItemCard(
    quest: Quest,
    onComplete: () -> Unit,
    onStartFocus: () -> Unit
) {
    val iconForQuest: ImageVector = when (quest.statReward) {
        StatType.INTELLIGENCE -> Icons.Default.Book
        StatType.STRENGTH, StatType.AGILITY, StatType.VITALITY -> Icons.Default.FitnessCenter
        StatType.FOCUS, StatType.DISCIPLINE -> Icons.Default.Timer
        else -> Icons.Default.FlashOn
    }

    val iconBorderColor = when (quest.difficulty.name) {
        "S", "A" -> ShadowPurple
        "B", "C" -> ElectricBlue
        else -> CyanGlow
    }

    val shape = RoundedCornerShape(6.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(SystemSurface)
            .border(1.dp, ElectricBlue.copy(alpha = 0.2f), shape)
            .clickable { onComplete() }
            .padding(10.dp)
            .testTag("quick_quest_${quest.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Square Icon Box matching mockup
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(SystemBackground)
                        .border(1.dp, iconBorderColor.copy(alpha = 0.5f), RoundedCornerShape(4.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = iconForQuest,
                        contentDescription = null,
                        tint = iconBorderColor,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = quest.title,
                        style = Typography.titleMedium,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Rewards: ${quest.statReward.name.take(3)} +2, XP +${quest.xpReward}",
                        fontFamily = SystemMonospace,
                        fontSize = 10.sp,
                        color = TextSecondary
                    )
                }
            }

            Text(
                text = "${quest.difficulty.name}-RANK",
                fontFamily = SystemMonospace,
                fontWeight = FontWeight.Bold,
                fontStyle = FontStyle.Italic,
                fontSize = 11.sp,
                color = iconBorderColor,
                letterSpacing = (-0.5).sp
            )
        }
    }
}

@Composable
private fun ImmersiveStatFourGrid(
    stats: List<StatEntity>,
    onNavigateStats: () -> Unit
) {
    val statMap = stats.associateBy { it.statType }

    val str = statMap[StatType.STRENGTH]?.value ?: 24
    val intVal = statMap[StatType.INTELLIGENCE]?.value ?: 38
    val dsc = statMap[StatType.DISCIPLINE]?.value ?: 19
    val vit = statMap[StatType.VITALITY]?.value ?: 22

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onNavigateStats() },
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        StatColumnCard(label = "STR", value = str, bottomBorderColor = ElectricBlue, modifier = Modifier.weight(1f))
        StatColumnCard(label = "INT", value = intVal, bottomBorderColor = CyanGlow, modifier = Modifier.weight(1f))
        StatColumnCard(label = "DSC", value = dsc, bottomBorderColor = ShadowPurple, modifier = Modifier.weight(1f))
        StatColumnCard(label = "VIT", value = vit, bottomBorderColor = Color(0xFF10B981), modifier = Modifier.weight(1f))
    }
}

@Composable
private fun StatColumnCard(
    label: String,
    value: Int,
    bottomBorderColor: Color,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(2.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(SystemSurface)
            .border(1.dp, SystemBorder.copy(alpha = 0.5f), shape)
            .drawBehind {
                val strokeW = 2.5.dp.toPx()
                drawLine(
                    color = bottomBorderColor,
                    start = Offset(0f, size.height),
                    end = Offset(size.width, size.height),
                    strokeWidth = strokeW
                )
            }
            .padding(vertical = 8.dp, horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = label,
                fontFamily = SystemMonospace,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "$value",
                fontFamily = SystemMonospace,
                fontWeight = FontWeight.Black,
                fontSize = 18.sp,
                color = TextPrimary
            )
        }
    }
}

@Composable
private fun ActiveBossPreviewCard(
    boss: BossBattle,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(6.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(SystemSurface)
            .border(1.dp, ShadowPurple.copy(alpha = 0.4f), shape)
            .clickable { onClick() }
            .padding(12.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(SystemBackground)
                            .border(1.dp, ShadowPurple.copy(alpha = 0.6f), RoundedCornerShape(4.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.FlashOn,
                            contentDescription = null,
                            tint = ShadowPurple,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Text(
                            text = boss.title,
                            style = Typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = TextPrimary
                        )
                        Text(
                            text = "HP: ${(boss.hpPercentage * 100).toInt()}% | XP +${boss.xpReward}",
                            fontFamily = SystemMonospace,
                            fontSize = 10.sp,
                            color = TextSecondary
                        )
                    }
                }

                Text(
                    text = "B-RANK",
                    fontFamily = SystemMonospace,
                    fontWeight = FontWeight.Bold,
                    fontStyle = FontStyle.Italic,
                    fontSize = 11.sp,
                    color = ShadowPurple
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            SystemProgressBar(
                progress = boss.hpPercentage,
                height = 14.dp,
                startColor = ShadowPurple,
                endColor = CyanGlow,
                label = "HP: ${boss.currentHp} / ${boss.maxHp}"
            )
        }
    }
}
