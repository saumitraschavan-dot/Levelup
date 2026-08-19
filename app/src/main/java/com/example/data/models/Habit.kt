package com.example.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "habits")
data class Habit(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val statType: StatType,
    val xpReward: Int = 30,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val totalCompletions: Int = 0,
    val isCompletedToday: Boolean = false,
    val lastCompletedEpochDay: Long = 0,
    val iconName: String = "check_circle",
    val frequencyLabel: String = "Daily"
)
