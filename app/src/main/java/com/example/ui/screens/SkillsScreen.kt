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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.PlayerProfile
import com.example.data.models.SkillBranch
import com.example.data.models.SkillNode
import com.example.ui.components.SystemHoloCard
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
fun SkillsScreen(
    profile: PlayerProfile?,
    skills: List<SkillNode>,
    onUnlockSkill: (String) -> Unit
) {
    val p = profile ?: PlayerProfile()
    var selectedBranch by remember { mutableStateOf(SkillBranch.TECH) }

    val branchSkills = skills.filter { it.branch == selectedBranch }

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
                    text = "◆ REAL-LIFE SKILL TREE ◆",
                    fontFamily = SystemMonospace,
                    style = Typography.titleMedium,
                    color = CyanGlow
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(ElectricBlue.copy(alpha = 0.2f))
                        .border(1.dp, CyanGlow, RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${p.availableSkillPoints} SKILL PTS",
                        fontFamily = SystemMonospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = CyanGlow
                    )
                }
            }
        }

        // Branch Switcher Bar
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(SkillBranch.entries) { branch ->
                    val isSelected = selectedBranch == branch
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) ElectricBlue else SystemSurfaceCard)
                            .border(1.dp, if (isSelected) CyanGlow else SystemBorder, RoundedCornerShape(8.dp))
                            .clickable { selectedBranch = branch }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = branch.displayName.uppercase(),
                            fontFamily = SystemMonospace,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) Color.White else TextSecondary
                        )
                    }
                }
            }
        }

        // Branch Description Card
        item {
            SystemHoloCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = CyanGlow,
                glowColor = ElectricBlue.copy(alpha = 0.15f)
            ) {
                Column {
                    Text(
                        text = "${selectedBranch.displayName.uppercase()} PROGRESSION PATH",
                        fontFamily = SystemMonospace,
                        style = Typography.labelMedium,
                        color = CyanGlow
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = selectedBranch.subtitle,
                        style = Typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }

        // Skill Nodes List
        items(branchSkills, key = { it.id }) { skill ->
            val canUnlock = !skill.isUnlocked && p.level >= skill.requiredLevel && p.availableSkillPoints >= 1

            SkillNodeCard(
                skill = skill,
                playerLevel = p.level,
                canUnlock = canUnlock,
                onUnlock = { onUnlockSkill(skill.id) }
            )
        }

        item { Spacer(modifier = Modifier.height(32.dp)) }
    }
}

@Composable
private fun SkillNodeCard(
    skill: SkillNode,
    playerLevel: Int,
    canUnlock: Boolean,
    onUnlock: () -> Unit
) {
    val borderColor = when {
        skill.isUnlocked -> SystemSuccess
        canUnlock -> CyanGlow
        else -> SystemBorder
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, borderColor.copy(alpha = if (skill.isUnlocked) 0.8f else 0.4f), RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = SystemSurfaceCard)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    skill.isUnlocked -> SystemSuccess.copy(alpha = 0.2f)
                                    canUnlock -> CyanGlow.copy(alpha = 0.2f)
                                    else -> SystemSurface
                                }
                            )
                            .border(1.dp, borderColor, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when {
                                skill.isUnlocked -> Icons.Default.Check
                                canUnlock -> Icons.Default.Stars
                                else -> Icons.Default.Lock
                            },
                            contentDescription = null,
                            tint = when {
                                skill.isUnlocked -> SystemSuccess
                                canUnlock -> CyanGlow
                                else -> TextMuted
                            },
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Text(
                            text = "TIER ${skill.tier} • ${skill.name}",
                            style = Typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (skill.isUnlocked) TextPrimary else TextSecondary
                        )
                        Text(
                            text = "Boosts: ${skill.statBoost.displayName}",
                            style = Typography.bodySmall,
                            color = SoftBlue
                        )
                    }
                }

                if (skill.isUnlocked) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(SystemSuccess.copy(alpha = 0.2f))
                            .border(1.dp, SystemSuccess, RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "ACTIVE",
                            fontFamily = SystemMonospace,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = SystemSuccess
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = skill.description,
                style = Typography.bodySmall,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Passive Perk Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(SystemSurface)
                    .padding(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = CyanGlow,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "PERK: ${skill.perkBuff}",
                        fontFamily = SystemMonospace,
                        fontSize = 10.sp,
                        color = CyanGlow
                    )
                }
            }

            if (!skill.isUnlocked) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (playerLevel < skill.requiredLevel) "Requires Level ${skill.requiredLevel}" else "Cost: 1 Skill Point",
                        fontFamily = SystemMonospace,
                        fontSize = 10.sp,
                        color = if (playerLevel < skill.requiredLevel) TextMuted else SoftBlue
                    )

                    Button(
                        onClick = onUnlock,
                        enabled = canUnlock,
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.testTag("unlock_${skill.id}")
                    ) {
                        Text(
                            text = "LEARN SKILL",
                            fontFamily = SystemMonospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}
