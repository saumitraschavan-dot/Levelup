package com.example.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class HunterRank(val displayName: String, val minPower: Int) {
    E("E-Rank (Apprentice)", 0),
    D("D-Rank (Awakened)", 150),
    C("C-Rank (Vanguard)", 400),
    B("B-Rank (Elite)", 800),
    A("A-Rank (Master)", 1500),
    S("S-Rank (Monarch)", 3000);

    companion object {
        fun fromPower(power: Int): HunterRank {
            return when {
                power >= S.minPower -> S
                power >= A.minPower -> A
                power >= B.minPower -> B
                power >= C.minPower -> C
                power >= D.minPower -> D
                else -> E
            }
        }
    }
}

@Entity(tableName = "player_profile")
data class PlayerProfile(
    @PrimaryKey val id: Int = 1,
    val name: String = "Jin-Woo",
    val title: String = "Shadow Monarch in Training",
    val level: Int = 1,
    val currentXp: Int = 85,
    val xpToNextLevel: Int = 200,
    val totalXpEarned: Int = 85,
    val powerLevel: Int = 120,
    val availableStatPoints: Int = 3,
    val availableSkillPoints: Int = 1,
    val rank: HunterRank = HunterRank.E,
    val currentStreak: Int = 4,
    val bestStreak: Int = 7,
    val lastActiveEpochDay: Long = 0,
    val dailyXpEarnedToday: Int = 65,
    val dailyXpGoal: Int = 200,
    val totalQuestsCompleted: Int = 6,
    val totalBossesDefeated: Int = 1
)
