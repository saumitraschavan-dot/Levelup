package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.window.Dialog
import com.example.data.models.BossBattle
import com.example.data.models.StatType
import com.example.ui.components.SystemHoloCard
import com.example.ui.components.SystemProgressBar
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.RankSColor
import com.example.ui.theme.ShadowPurple
import com.example.ui.theme.SoftBlue
import com.example.ui.theme.SystemBackground
import com.example.ui.theme.SystemBorder
import com.example.ui.theme.SystemError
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
fun BossBattlesScreen(
    bosses: List<BossBattle>,
    onStrikeBoss: (Long, Int, String) -> Unit,
    onCreateBoss: (String, String, String, Int, Int, StatType, String) -> Unit
) {
    var selectedBossForStrike by remember { mutableStateOf<BossBattle?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize().background(SystemBackground)) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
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
                        text = "★ BOSS MISSION CHAMBER ★",
                        fontFamily = SystemMonospace,
                        style = Typography.titleMedium,
                        color = ShadowPurple
                    )
                    Text(
                        text = "${bosses.count { it.isDefeated }} SLAIN",
                        fontFamily = SystemMonospace,
                        fontSize = 11.sp,
                        color = RankSColor
                    )
                }
            }

            item {
                SystemHoloCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = ShadowPurple,
                    glowColor = ShadowPurple.copy(alpha = 0.2f)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = null,
                                tint = CyanGlow,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "REAL-LIFE BOSS TRANSLATION",
                                fontFamily = SystemMonospace,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = CyanGlow
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Major milestones (Exams, Thesis, Portfolio Launch, Internships) are registered as Boss Battles. Complete sub-actions and revision sprints to deplete Boss HP.",
                            style = Typography.bodySmall,
                            color = TextSecondary,
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            if (bosses.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No boss targets registered yet.\nTap 'REGISTER BOSS' below to create a major goal.",
                            fontFamily = SystemMonospace,
                            color = TextSecondary,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            } else {
                items(bosses, key = { it.id }) { boss ->
                    BossBattleCard(
                        boss = boss,
                        onStrike = { selectedBossForStrike = boss }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }

        // Floating Action Button
        FloatingActionButton(
            onClick = { showCreateDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("register_boss_fab"),
            containerColor = ShadowPurple,
            contentColor = Color.White
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Add, contentDescription = "Register Boss")
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "REGISTER BOSS",
                    fontFamily = SystemMonospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }
    }

    // Strike Boss Dialog
    selectedBossForStrike?.let { boss ->
        StrikeBossDialog(
            boss = boss,
            onDismiss = { selectedBossForStrike = null },
            onStrike = { damage, actionText ->
                onStrikeBoss(boss.id, damage, actionText)
                selectedBossForStrike = null
            }
        )
    }

    // Create Boss Dialog
    if (showCreateDialog) {
        CreateBossDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { title, sub, desc, hp, xp, stat, deadline ->
                onCreateBoss(title, sub, desc, hp, xp, stat, deadline)
                showCreateDialog = false
            }
        )
    }
}

@Composable
private fun BossBattleCard(
    boss: BossBattle,
    onStrike: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .border(
                1.dp,
                if (boss.isDefeated) SystemSuccess.copy(alpha = 0.6f) else ShadowPurple.copy(alpha = 0.7f),
                RoundedCornerShape(14.dp)
            ),
        colors = CardDefaults.cardColors(containerColor = SystemSurfaceCard)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = boss.title,
                        style = Typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (boss.isDefeated) SystemSuccess else TextPrimary
                    )
                    Text(
                        text = boss.subtitle,
                        style = Typography.bodySmall,
                        color = SoftBlue
                    )
                }

                if (boss.isDefeated) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(SystemSuccess.copy(alpha = 0.2f))
                            .border(1.dp, SystemSuccess, RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = null,
                                tint = SystemSuccess,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "SLAIN",
                                fontFamily = SystemMonospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = SystemSuccess
                            )
                        }
                    }
                } else {
                    Text(
                        text = "${boss.currentHp}/${boss.maxHp} HP (${(boss.hpPercentage * 100).toInt()}%)",
                        fontFamily = SystemMonospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = if (boss.hpPercentage < 0.3f) SystemWarning else ShadowPurple
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = boss.description,
                style = Typography.bodySmall,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Boss HP Bar
            SystemProgressBar(
                progress = boss.hpPercentage,
                height = 14.dp,
                startColor = if (boss.hpPercentage < 0.3f) SystemError else ShadowPurple,
                endColor = if (boss.hpPercentage < 0.3f) SystemWarning else CyanGlow,
                label = if (boss.isDefeated) "BOSS DEFEATED" else "${(boss.hpPercentage * 100).toInt()}% HP REMAINING"
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Action History Preview
            if (boss.actionsList.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(SystemSurface)
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "RECENT MILESTONE STRIKES:",
                        fontFamily = SystemMonospace,
                        fontSize = 9.sp,
                        color = CyanGlow
                    )
                    boss.actionsList.takeLast(3).reversed().forEach { log ->
                        Text(
                            text = "• $log",
                            style = Typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "REWARDS: +${boss.xpReward} XP, +${boss.statPointsReward} STAT PTS",
                    fontFamily = SystemMonospace,
                    fontSize = 10.sp,
                    color = CyanGlow
                )

                if (!boss.isDefeated) {
                    Button(
                        onClick = onStrike,
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FlashOn,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "STRIKE BOSS",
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

@Composable
private fun StrikeBossDialog(
    boss: BossBattle,
    onDismiss: () -> Unit,
    onStrike: (Int, String) -> Unit
) {
    var actionText by remember { mutableStateOf("") }
    var damageAmount by remember { mutableIntStateOf(15) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, ShadowPurple, RoundedCornerShape(16.dp)),
            color = SystemSurface
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "EXECUTE BOSS STRIKE",
                        fontFamily = SystemMonospace,
                        style = Typography.titleMedium,
                        color = ShadowPurple
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = TextSecondary)
                    }
                }

                Text(
                    text = "Target: ${boss.title}",
                    style = Typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                OutlinedTextField(
                    value = actionText,
                    onValueChange = { actionText = it },
                    label = { Text("Real-Life Milestone Accomplished") },
                    placeholder = { Text("e.g. Completed Chapter 4, Wrote 200 lines code") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyanGlow,
                        unfocusedBorderColor = SystemBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )

                Text(
                    text = "SELECT DAMAGE SEVERITY:",
                    fontFamily = SystemMonospace,
                    fontSize = 11.sp,
                    color = SoftBlue
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf(
                        Pair(10, "Minor (-10)"),
                        Pair(20, "Major (-20)"),
                        Pair(35, "Critical (-35)")
                    ).forEach { (dmg, label) ->
                        val isSelected = damageAmount == dmg
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isSelected) ShadowPurple else SystemSurfaceCard)
                                .border(1.dp, if (isSelected) CyanGlow else SystemBorder, RoundedCornerShape(6.dp))
                                .clickable { damageAmount = dmg }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontFamily = SystemMonospace,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        if (actionText.isNotBlank()) {
                            onStrike(damageAmount, actionText)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "CONFIRM STRIKE (-$damageAmount HP)",
                        fontFamily = SystemMonospace,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun CreateBossDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, String, Int, Int, StatType, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var subtitle by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var hp by remember { mutableIntStateOf(100) }
    var statType by remember { mutableStateOf(StatType.INTELLIGENCE) }
    var deadline by remember { mutableStateOf("Target: 30 Days") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, ShadowPurple, RoundedCornerShape(16.dp)),
            color = SystemSurface
        ) {
            LazyColumn(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "REGISTER BOSS TARGET",
                            fontFamily = SystemMonospace,
                            style = Typography.titleMedium,
                            color = ShadowPurple
                        )
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = TextSecondary)
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Boss Title (e.g. BOSS: Thesis Defense)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyanGlow,
                            unfocusedBorderColor = SystemBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                }

                item {
                    OutlinedTextField(
                        value = subtitle,
                        onValueChange = { subtitle = it },
                        label = { Text("Subtitle / Category") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyanGlow,
                            unfocusedBorderColor = SystemBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                }

                item {
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Milestone Roadmap / Description") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyanGlow,
                            unfocusedBorderColor = SystemBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                }

                item {
                    Text(
                        text = "PRIMARY ATTRIBUTE:",
                        fontFamily = SystemMonospace,
                        fontSize = 11.sp,
                        color = SoftBlue
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(StatType.entries) { stat ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (statType == stat) ShadowPurple else SystemSurfaceCard)
                                    .border(1.dp, if (statType == stat) CyanGlow else SystemBorder, RoundedCornerShape(6.dp))
                                    .clickable { statType = stat }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = stat.displayName,
                                    style = Typography.bodySmall,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                item {
                    Button(
                        onClick = {
                            if (title.isNotBlank()) {
                                onCreate(
                                    if (title.startsWith("BOSS:")) title else "BOSS: $title",
                                    subtitle.ifBlank { "Major Milestone" },
                                    description,
                                    hp,
                                    hp * 6,
                                    statType,
                                    deadline
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ShadowPurple),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "REGISTER BOSS GOAL",
                            fontFamily = SystemMonospace,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
