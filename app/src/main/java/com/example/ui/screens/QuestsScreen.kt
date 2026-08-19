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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Timer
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
import com.example.data.models.Quest
import com.example.data.models.QuestDifficulty
import com.example.data.models.QuestType
import com.example.data.models.StatType
import com.example.ui.components.SystemHoloCard
import com.example.ui.components.SystemProgressBar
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
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.Typography

@Composable
fun QuestsScreen(
    quests: List<Quest>,
    onCompleteQuest: (Long) -> Unit,
    onToggleSubtask: (Long, Int, Int) -> Unit,
    onStartFocus: (Quest) -> Unit,
    onCreateQuest: (String, String, QuestType, QuestDifficulty, StatType, Int, String, Int) -> Unit,
    onDeleteQuest: (Long) -> Unit
) {
    var selectedFilter by remember { mutableStateOf<QuestType?>(QuestType.DAILY) }
    var showCompletedOnly by remember { mutableStateOf(false) }
    var showCreateDialog by remember { mutableStateOf(false) }

    val filteredQuests = quests.filter { quest ->
        if (showCompletedOnly) {
            quest.isCompleted
        } else {
            !quest.isCompleted && (selectedFilter == null || quest.questType == selectedFilter)
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(SystemBackground)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // Header Ticker
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "◆ SYSTEM QUEST PROTOCOL ◆",
                    fontFamily = SystemMonospace,
                    style = Typography.titleMedium,
                    color = CyanGlow
                )

                Text(
                    text = "${quests.count { it.isCompleted }}/${quests.size} FINISHED",
                    fontFamily = SystemMonospace,
                    fontSize = 11.sp,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Filter Chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    QuestFilterChip(
                        label = "ALL ACTIVE",
                        isSelected = selectedFilter == null && !showCompletedOnly,
                        onClick = {
                            selectedFilter = null
                            showCompletedOnly = false
                        }
                    )
                }
                item {
                    QuestFilterChip(
                        label = "DAILY QUESTS",
                        isSelected = selectedFilter == QuestType.DAILY && !showCompletedOnly,
                        onClick = {
                            selectedFilter = QuestType.DAILY
                            showCompletedOnly = false
                        }
                    )
                }
                item {
                    QuestFilterChip(
                        label = "WEEKLY QUESTS",
                        isSelected = selectedFilter == QuestType.WEEKLY && !showCompletedOnly,
                        onClick = {
                            selectedFilter = QuestType.WEEKLY
                            showCompletedOnly = false
                        }
                    )
                }
                item {
                    QuestFilterChip(
                        label = "MAIN QUESTS",
                        isSelected = selectedFilter == QuestType.MAIN && !showCompletedOnly,
                        onClick = {
                            selectedFilter = QuestType.MAIN
                            showCompletedOnly = false
                        }
                    )
                }
                item {
                    QuestFilterChip(
                        label = "COMPLETED",
                        isSelected = showCompletedOnly,
                        onClick = { showCompletedOnly = true }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (filteredQuests.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = CyanGlow,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (showCompletedOnly) "No completed quests yet" else "No active quests in this tier",
                            fontFamily = SystemMonospace,
                            color = TextSecondary
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredQuests, key = { it.id }) { quest ->
                        QuestDetailCard(
                            quest = quest,
                            onComplete = { onCompleteQuest(quest.id) },
                            onToggleSubtask = { count ->
                                onToggleSubtask(quest.id, count, quest.totalSubtasksCount)
                            },
                            onStartFocus = { onStartFocus(quest) },
                            onDelete = { onDeleteQuest(quest.id) }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(72.dp)) }
                }
            }
        }

        // Floating Action Button to Add Quest
        FloatingActionButton(
            onClick = { showCreateDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("forge_quest_fab"),
            containerColor = ElectricBlue,
            contentColor = Color.White
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Add, contentDescription = "Forge Quest")
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "FORGE QUEST",
                    fontFamily = SystemMonospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }
    }

    if (showCreateDialog) {
        CreateQuestDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { title, desc, qType, diff, stat, xp, subtasks, focusMins ->
                onCreateQuest(title, desc, qType, diff, stat, xp, subtasks, focusMins)
                showCreateDialog = false
            }
        )
    }
}

@Composable
private fun QuestFilterChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (isSelected) ElectricBlue else SystemSurfaceCard)
            .border(1.dp, if (isSelected) CyanGlow else SystemBorder, RoundedCornerShape(6.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            fontFamily = SystemMonospace,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = if (isSelected) Color.White else TextSecondary
        )
    }
}

@Composable
private fun QuestDetailCard(
    quest: Quest,
    onComplete: () -> Unit,
    onToggleSubtask: (Int) -> Unit,
    onStartFocus: () -> Unit,
    onDelete: () -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(
                1.dp,
                if (quest.isCompleted) SystemSuccess.copy(alpha = 0.5f) else SystemBorder,
                RoundedCornerShape(12.dp)
            ),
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
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(quest.difficulty.colorHex).copy(alpha = 0.2f))
                            .border(1.dp, Color(quest.difficulty.colorHex), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = quest.difficulty.name,
                            fontFamily = SystemMonospace,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(quest.difficulty.colorHex)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = quest.questType.title,
                        style = Typography.labelSmall,
                        color = TextSecondary
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "+${quest.xpReward} XP",
                        fontFamily = SystemMonospace,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = CyanGlow
                    )
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = TextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = quest.title,
                style = Typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            if (quest.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = quest.description,
                    style = Typography.bodySmall,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Subtasks list if any
            if (quest.subtaskList.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isExpanded = !isExpanded }
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Subtasks (${quest.completedSubtasksCount}/${quest.totalSubtasksCount})",
                        fontFamily = SystemMonospace,
                        fontSize = 11.sp,
                        color = SoftBlue
                    )
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = "Toggle Subtasks",
                        tint = SoftBlue
                    )
                }

                AnimatedVisibility(visible = isExpanded) {
                    Column(
                        modifier = Modifier.padding(top = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        quest.subtaskList.forEachIndexed { index, subtask ->
                            val isDone = index < quest.completedSubtasksCount
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(SystemSurface)
                                    .clickable {
                                        val newCount = if (isDone) quest.completedSubtasksCount - 1 else quest.completedSubtasksCount + 1
                                        onToggleSubtask(newCount)
                                    }
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isDone) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = if (isDone) SystemSuccess else TextMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = subtask,
                                    style = Typography.bodySmall,
                                    color = if (isDone) TextMuted else TextPrimary
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Bottom Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "STAT: ${quest.statReward.displayName}",
                        fontFamily = SystemMonospace,
                        fontSize = 10.sp,
                        color = TextSecondary
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (quest.focusDurationMinutes > 0 && !quest.isCompleted) {
                        Button(
                            onClick = onStartFocus,
                            colors = ButtonDefaults.buttonColors(containerColor = ShadowPurple),
                            shape = RoundedCornerShape(6.dp),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Timer,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${quest.focusDurationMinutes}m Focus",
                                fontFamily = SystemMonospace,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Button(
                        onClick = onComplete,
                        enabled = !quest.isCompleted,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (quest.isCompleted) SystemSurface else ElectricBlue
                        ),
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (quest.isCompleted) "CLAIMED" else "COMPLETE",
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
private fun CreateQuestDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, QuestType, QuestDifficulty, StatType, Int, String, Int) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var questType by remember { mutableStateOf(QuestType.DAILY) }
    var difficulty by remember { mutableStateOf(QuestDifficulty.D) }
    var statReward by remember { mutableStateOf(StatType.INTELLIGENCE) }
    var subtasksText by remember { mutableStateOf("") }
    var focusMinutes by remember { mutableIntStateOf(30) }

    val calculatedXp = (30 * difficulty.baseMultiplier).toInt()

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, CyanGlow, RoundedCornerShape(16.dp)),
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
                            text = "FORGE REAL-LIFE QUEST",
                            fontFamily = SystemMonospace,
                            style = Typography.titleMedium,
                            color = CyanGlow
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
                        label = { Text("Quest Objective (e.g. Study 45 min, 10k Steps)") },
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
                        label = { Text("Details / Purpose") },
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
                        text = "QUEST CADENCE:",
                        fontFamily = SystemMonospace,
                        fontSize = 11.sp,
                        color = SoftBlue
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        QuestType.entries.forEach { qType ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (questType == qType) ElectricBlue else SystemSurfaceCard)
                                    .border(1.dp, if (questType == qType) CyanGlow else SystemBorder, RoundedCornerShape(6.dp))
                                    .clickable { questType = qType }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = qType.name,
                                    fontFamily = SystemMonospace,
                                    fontSize = 10.sp,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "DIFFICULTY RANK:",
                        fontFamily = SystemMonospace,
                        fontSize = 11.sp,
                        color = SoftBlue
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(QuestDifficulty.entries) { diff ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (difficulty == diff) Color(diff.colorHex) else SystemSurfaceCard)
                                    .border(1.dp, Color(diff.colorHex), RoundedCornerShape(6.dp))
                                    .clickable { difficulty = diff }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = diff.name,
                                    fontFamily = SystemMonospace,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (difficulty == diff) Color.Black else Color(diff.colorHex)
                                )
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "STAT DOMAIN:",
                        fontFamily = SystemMonospace,
                        fontSize = 11.sp,
                        color = SoftBlue
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(StatType.entries) { stat ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (statReward == stat) ShadowPurple else SystemSurfaceCard)
                                    .border(1.dp, if (statReward == stat) CyanGlow else SystemBorder, RoundedCornerShape(6.dp))
                                    .clickable { statReward = stat }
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
                    OutlinedTextField(
                        value = subtasksText,
                        onValueChange = { subtasksText = it },
                        label = { Text("Subtasks (One per line)") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyanGlow,
                            unfocusedBorderColor = SystemBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                }

                item {
                    Button(
                        onClick = {
                            if (title.isNotBlank()) {
                                onCreate(
                                    title,
                                    description,
                                    questType,
                                    difficulty,
                                    statReward,
                                    calculatedXp,
                                    subtasksText,
                                    focusMinutes
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "REGISTER QUEST (+${calculatedXp} XP)",
                            fontFamily = SystemMonospace,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
