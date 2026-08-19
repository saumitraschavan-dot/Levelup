package com.example.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class SkillBranch(val displayName: String, val subtitle: String, val iconName: String) {
    TECH("Technology", "Programming, Android, Backend, Cloud", "computer"),
    EDUCATION("Education", "Research, Deep Learning, Problem Solving", "school"),
    CAREER("Career", "Portfolios, Interviews, Networking, Communication", "work"),
    PERSONAL("Personal", "Discipline, Sleep Architecture, Focus Mastery", "shield"),
    CREATIVITY("Creativity", "UI/UX Architecture, Writing, Visual Design", "brush")
}

@Entity(tableName = "skills")
data class SkillNode(
    @PrimaryKey val id: String, // e.g. "TECH_KOTLIN", "TECH_COROUTINES"
    val branch: SkillBranch,
    val name: String,
    val description: String,
    val tier: Int = 1, // 1 to 5
    val isUnlocked: Boolean = false,
    val requiredLevel: Int = 1,
    val requiredSkillPointCost: Int = 1,
    val prerequisiteSkillId: String? = null,
    val perkBuff: String = "+5% XP from Tech Quests",
    val statBoost: StatType = StatType.INTELLIGENCE
)
