package com.example.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class QuestType(val title: String) {
    DAILY("Daily Quest"),
    WEEKLY("Weekly Quest"),
    MAIN("Main Quest")
}

enum class QuestDifficulty(val rankLabel: String, val colorHex: Long, val baseMultiplier: Float) {
    E("E-Rank (Very Easy)", 0xFF8290A8, 1.0f),
    D("D-Rank (Easy)", 0xFF26A69A, 1.3f),
    C("C-Rank (Moderate)", 0xFF29B6F6, 1.7f),
    B("B-Rank (Hard)", 0xFF2979FF, 2.2f),
    A("A-Rank (Very Hard)", 0xFFAB47BC, 3.0f),
    S("S-Rank (Major)", 0xFFFFD700, 4.5f)
}

@Entity(tableName = "quests")
data class Quest(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val questType: QuestType,
    val difficulty: QuestDifficulty,
    val statReward: StatType,
    val xpReward: Int,
    val statPointsBonus: Int = 1,
    val isCompleted: Boolean = false,
    val completedTimestamp: Long? = null,
    val deadline: String = "Today, 23:59",
    val subtasksRaw: String = "", // Comma-separated or newline-separated subtasks
    val completedSubtasksCount: Int = 0,
    val totalSubtasksCount: Int = 0,
    val isRecoveryQuest: Boolean = false,
    val focusDurationMinutes: Int = 0 // Optional focus timer attached
) {
    val subtaskList: List<String>
        get() = if (subtasksRaw.isBlank()) emptyList() else subtasksRaw.split("|||")
}
