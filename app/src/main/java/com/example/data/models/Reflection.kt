package com.example.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reflections")
data class Reflection(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateString: String,
    val epochDay: Long,
    val accomplishedText: String,
    val difficultText: String,
    val learnedText: String,
    val improvementPlanText: String,
    val moodRating: Int = 4, // 1 to 5
    val energyRating: Int = 4, // 1 to 5
    val systemAdviceSummary: String = "Balanced day recorded. Focus and Intelligence stats elevated."
)

@Entity(tableName = "system_notifications")
data class SystemNotification(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val message: String,
    val type: String = "SYSTEM",
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)
