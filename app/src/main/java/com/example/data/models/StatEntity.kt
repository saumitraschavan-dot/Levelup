package com.example.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class StatType(
    val displayName: String,
    val description: String,
    val iconName: String,
    val domainDescription: String
) {
    INTELLIGENCE("Intelligence", "Studies, Reading, Courses, Problem Solving", "school", "Academic & Knowledge Mastery"),
    STRENGTH("Strength", "Workouts, Calisthenics, Gym, Heavy Training", "fitness_center", "Physical Capacity & Power"),
    AGILITY("Agility", "Mobility, Cardio, Reflexes, Active Movement", "directions_run", "Speed & Flexibility"),
    VITALITY("Vitality", "Sleep, Hydration, Recovery, Nutrition", "favorite", "Health & Energy Longevity"),
    DISCIPLINE("Discipline", "Routine Consistency, Resisting Procrastination", "shield", "Willpower & Execution"),
    FOCUS("Focus", "Deep Work, Coding, Distraction-Free Flow", "center_focus_strong", "Cognitive Concentration"),
    CREATIVITY("Creativity", "Designing, Writing, Brainstorming, Building", "palette", "Innovation & Expression"),
    SOCIAL("Social", "Communication, Networking, Public Speaking, Teamwork", "group", "Interpersonal Synergy");

    companion object {
        fun fromString(name: String): StatType {
            return entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: INTELLIGENCE
        }
    }
}

@Entity(tableName = "player_stats")
data class StatEntity(
    @PrimaryKey val id: String, // e.g. "INTELLIGENCE"
    val statType: StatType,
    val customName: String? = null,
    val value: Int = 10,
    val xpEarned: Int = 0,
    val allocatedPoints: Int = 0
)
