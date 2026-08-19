package com.example.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "boss_battles")
data class BossBattle(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String, // e.g., "BOSS: Semester Final Examination", "BOSS: Production Android App Release"
    val subtitle: String = "Major Milestone Boss",
    val description: String,
    val maxHp: Int = 100,
    val currentHp: Int = 100,
    val deadline: String = "Target: End of Month",
    val xpReward: Int = 500,
    val statPointsReward: Int = 5,
    val isDefeated: Boolean = false,
    val defeatedTimestamp: Long? = null,
    val primaryStat: StatType = StatType.INTELLIGENCE,
    val actionHistory: String = "" // log of actions that struck boss: "Read chapter 1: -15 HP|||Mock exam: -20 HP"
) {
    val hpPercentage: Float
        get() = (currentHp.coerceAtLeast(0).toFloat() / maxHp.toFloat()).coerceIn(0f, 1f)

    val actionsList: List<String>
        get() = if (actionHistory.isBlank()) emptyList() else actionHistory.split("|||")
}
