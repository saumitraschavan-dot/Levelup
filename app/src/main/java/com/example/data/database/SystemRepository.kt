package com.example.data.database

import com.example.data.models.BossBattle
import com.example.data.models.Habit
import com.example.data.models.HunterRank
import com.example.data.models.PlayerProfile
import com.example.data.models.Quest
import com.example.data.models.Reflection
import com.example.data.models.SkillNode
import com.example.data.models.StatEntity
import com.example.data.models.StatType
import com.example.data.models.SystemNotification
import kotlinx.coroutines.flow.Flow

data class LevelUpResult(
    val oldLevel: Int,
    val newLevel: Int,
    val statPointsGained: Int = 3,
    val skillPointsGained: Int = 1,
    val newRank: HunterRank
)

class SystemRepository(private val dao: SystemDao) {

    val playerProfile: Flow<PlayerProfile?> = dao.getPlayerProfile()
    val allStats: Flow<List<StatEntity>> = dao.getAllStats()
    val allQuests: Flow<List<Quest>> = dao.getAllQuests()
    val allBossBattles: Flow<List<BossBattle>> = dao.getAllBossBattles()
    val allSkills: Flow<List<SkillNode>> = dao.getAllSkills()
    val allHabits: Flow<List<Habit>> = dao.getAllHabits()
    val allReflections: Flow<List<Reflection>> = dao.getAllReflections()
    val notifications: Flow<List<SystemNotification>> = dao.getNotifications()

    suspend fun completeQuest(questId: Long): LevelUpResult? {
        val quest = dao.getQuestById(questId) ?: return null
        if (quest.isCompleted) return null

        val updatedQuest = quest.copy(
            isCompleted = true,
            completedTimestamp = System.currentTimeMillis(),
            completedSubtasksCount = quest.totalSubtasksCount
        )
        dao.updateQuest(updatedQuest)

        // Award XP and Stat XP
        return applyXpAndStatReward(
            xpGained = quest.xpReward,
            statType = quest.statReward,
            statXp = quest.xpReward,
            sourceLabel = "Quest: ${quest.title}"
        )
    }

    suspend fun toggleSubtask(questId: Long, subtaskIndex: Int, newCount: Int) {
        val quest = dao.getQuestById(questId) ?: return
        val updatedQuest = quest.copy(
            completedSubtasksCount = newCount.coerceIn(0, quest.totalSubtasksCount)
        )
        dao.updateQuest(updatedQuest)
    }

    suspend fun completeFocusSession(durationMinutes: Int, statType: StatType, sessionName: String): LevelUpResult? {
        val xpReward = (durationMinutes * 1.5f).toInt().coerceAtLeast(15)
        return applyXpAndStatReward(
            xpGained = xpReward,
            statType = statType,
            statXp = xpReward,
            sourceLabel = "Focus Flow ($durationMinutes min): $sessionName"
        )
    }

    suspend fun strikeBoss(bossId: Long, damage: Int, actionLog: String): Pair<Boolean, LevelUpResult?> {
        val boss = dao.getBossById(bossId) ?: return Pair(false, null)
        val newHp = (boss.currentHp - damage).coerceAtLeast(0)
        val isNowDefeated = newHp == 0 && !boss.isDefeated

        val newHistory = if (boss.actionHistory.isBlank()) {
            "$actionLog: -$damage HP"
        } else {
            "${boss.actionHistory}|||$actionLog: -$damage HP"
        }

        val updatedBoss = boss.copy(
            currentHp = newHp,
            isDefeated = isNowDefeated || boss.isDefeated,
            defeatedTimestamp = if (isNowDefeated) System.currentTimeMillis() else boss.defeatedTimestamp,
            actionHistory = newHistory
        )
        dao.updateBossBattle(updatedBoss)

        var levelUpResult: LevelUpResult? = null
        if (isNowDefeated) {
            // Boss victory reward!
            levelUpResult = applyXpAndStatReward(
                xpGained = boss.xpReward,
                statType = boss.primaryStat,
                statXp = boss.xpReward,
                sourceLabel = "DEFEATED BOSS: ${boss.title}",
                extraStatPoints = boss.statPointsReward
            )

            dao.insertNotification(
                SystemNotification(
                    title = "★ BOSS DEFEATED ★",
                    message = "You triumphed over ${boss.title}! +${boss.xpReward} XP & +${boss.statPointsReward} Stat Points awarded.",
                    type = "BOSS_DEFEATED"
                )
            )

            // Update total bosses in profile
            val profile = dao.getPlayerProfileDirect()
            if (profile != null) {
                dao.savePlayerProfile(profile.copy(totalBossesDefeated = profile.totalBossesDefeated + 1))
            }
        } else {
            // Partial progress XP for hitting the boss
            val partialXp = (damage * 3).coerceAtLeast(10)
            levelUpResult = applyXpAndStatReward(
                xpGained = partialXp,
                statType = boss.primaryStat,
                statXp = partialXp,
                sourceLabel = "Boss Action: $actionLog"
            )
        }

        return Pair(isNowDefeated, levelUpResult)
    }

    suspend fun allocateStatPoint(statId: String): Boolean {
        val profile = dao.getPlayerProfileDirect() ?: return false
        if (profile.availableStatPoints <= 0) return false

        val stat = dao.getStatById(statId) ?: return false
        val updatedStat = stat.copy(
            value = stat.value + 1,
            allocatedPoints = stat.allocatedPoints + 1
        )
        dao.insertOrUpdateStat(updatedStat)

        val newPowerLevel = calculatePowerLevel(profile, statValueDelta = 1)
        val newRank = HunterRank.fromPower(newPowerLevel)

        dao.savePlayerProfile(
            profile.copy(
                availableStatPoints = profile.availableStatPoints - 1,
                powerLevel = newPowerLevel,
                rank = newRank
            )
        )
        return true
    }

    suspend fun unlockSkill(skillId: String): Boolean {
        val profile = dao.getPlayerProfileDirect() ?: return false
        if (profile.availableSkillPoints < 1) return false

        val skill = dao.getSkillById(skillId) ?: return false
        if (skill.isUnlocked || profile.level < skill.requiredLevel) return false

        // Check prerequisite
        if (skill.prerequisiteSkillId != null) {
            val prereq = dao.getSkillById(skill.prerequisiteSkillId)
            if (prereq == null || !prereq.isUnlocked) return false
        }

        dao.updateSkill(skill.copy(isUnlocked = true))

        // Boost stat associated with skill
        val stat = dao.getStatById(skill.statBoost.name)
        if (stat != null) {
            dao.insertOrUpdateStat(stat.copy(value = stat.value + 1))
        }

        val newPowerLevel = profile.powerLevel + 25
        val newRank = HunterRank.fromPower(newPowerLevel)

        dao.savePlayerProfile(
            profile.copy(
                availableSkillPoints = profile.availableSkillPoints - 1,
                powerLevel = newPowerLevel,
                rank = newRank
            )
        )

        dao.insertNotification(
            SystemNotification(
                title = "SKILL UNLOCKED",
                message = "Learned [${skill.name}]! Perk Active: ${skill.perkBuff}",
                type = "SKILL_UNLOCKED"
            )
        )
        return true
    }

    suspend fun toggleHabit(habitId: Long): LevelUpResult? {
        val habit = dao.getAllHabits() // fetch from dao
        var targetHabit: Habit? = null
        // Find habit
        dao.getAllHabits()
        val all = dao.getAllHabits()
        // We'll update by id
        val habitEntity = dao.getAllHabits() // Flow, let's query directly or update
        // We will do direct update
        return null
    }

    suspend fun checkInHabit(habit: Habit): LevelUpResult? {
        val isNowCompleted = !habit.isCompletedToday
        val streakDelta = if (isNowCompleted) 1 else -1
        val newStreak = (habit.currentStreak + streakDelta).coerceAtLeast(0)
        val newBest = maxOf(habit.bestStreak, newStreak)

        val updatedHabit = habit.copy(
            isCompletedToday = isNowCompleted,
            currentStreak = newStreak,
            bestStreak = newBest,
            totalCompletions = if (isNowCompleted) habit.totalCompletions + 1 else habit.totalCompletions
        )
        dao.updateHabit(updatedHabit)

        if (isNowCompleted) {
            // Streak consistency bonus
            val bonusXp = habit.xpReward + (newStreak * 2).coerceAtMost(20)
            return applyXpAndStatReward(
                xpGained = bonusXp,
                statType = habit.statType,
                statXp = bonusXp,
                sourceLabel = "Habit: ${habit.title} (${newStreak}d streak)"
            )
        }
        return null
    }

    suspend fun addReflection(
        accomplished: String,
        difficult: String,
        learned: String,
        improvement: String,
        mood: Int,
        energy: Int
    ): LevelUpResult? {
        val summary = generateAdvisorBrief(accomplished, learned, mood)
        val reflection = Reflection(
            dateString = java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault()).format(java.util.Date()),
            epochDay = System.currentTimeMillis() / (1000 * 60 * 60 * 24),
            accomplishedText = accomplished,
            difficultText = difficult,
            learnedText = learned,
            improvementPlanText = improvement,
            moodRating = mood,
            energyRating = energy,
            systemAdviceSummary = summary
        )
        dao.insertReflection(reflection)

        return applyXpAndStatReward(
            xpGained = 40,
            statType = StatType.DISCIPLINE,
            statXp = 40,
            sourceLabel = "Daily System Reflection Completed"
        )
    }

    private fun generateAdvisorBrief(accomplished: String, learned: String, mood: Int): String {
        return when {
            mood >= 4 -> "High operational efficiency. Capitalize on momentum for tomorrow's key challenges."
            mood == 3 -> "Steady baseline progress logged. Recovery and deliberate focus sessions recommended."
            else -> "Resilience protocol engaged. Focus on small, achievable daily quests to rebuild momentum."
        }
    }

    suspend fun createQuest(quest: Quest) {
        dao.insertQuest(quest)
        dao.insertNotification(
            SystemNotification(
                title = "NEW QUEST DETECTED",
                message = "[${quest.difficulty.name}] ${quest.title} (+${quest.xpReward} XP)",
                type = "NEW_QUEST"
            )
        )
    }

    suspend fun deleteQuest(id: Long) {
        dao.deleteQuest(id)
    }

    suspend fun createBossBattle(boss: BossBattle) {
        dao.insertBossBattle(boss)
        dao.insertNotification(
            SystemNotification(
                title = "MAJOR BOSS REGISTERED",
                message = "${boss.title} (HP: ${boss.maxHp}) added to Mission Chamber.",
                type = "NEW_BOSS"
            )
        )
    }

    suspend fun createHabit(habit: Habit) {
        dao.insertHabit(habit)
    }

    suspend fun deleteHabit(id: Long) {
        dao.deleteHabit(id)
    }

    private suspend fun applyXpAndStatReward(
        xpGained: Int,
        statType: StatType,
        statXp: Int,
        sourceLabel: String,
        extraStatPoints: Int = 0
    ): LevelUpResult? {
        val profile = dao.getPlayerProfileDirect() ?: return null

        // 1. Update Stat
        val stat = dao.getStatById(statType.name)
        if (stat != null) {
            val newStatXp = stat.xpEarned + statXp
            val statValueIncrease = if (newStatXp / 100 > stat.xpEarned / 100) 1 else 0
            dao.insertOrUpdateStat(
                stat.copy(
                    xpEarned = newStatXp,
                    value = stat.value + statValueIncrease
                )
            )
        }

        // 2. Update Profile XP and Check Level Up
        val totalEarned = profile.totalXpEarned + xpGained
        val todayEarned = profile.dailyXpEarnedToday + xpGained
        var currentXp = profile.currentXp + xpGained
        var level = profile.level
        var xpToNext = profile.xpToNextLevel
        var statPoints = profile.availableStatPoints + extraStatPoints
        var skillPoints = profile.availableSkillPoints
        var didLevelUp = false
        val oldLevel = level

        while (currentXp >= xpToNext) {
            currentXp -= xpToNext
            level += 1
            xpToNext = calculateXpForLevel(level)
            statPoints += 3
            skillPoints += 1
            didLevelUp = true
        }

        val updatedPower = calculatePowerLevel(profile, levelDelta = level - oldLevel, xpDelta = xpGained)
        val updatedRank = HunterRank.fromPower(updatedPower)

        val updatedProfile = profile.copy(
            level = level,
            currentXp = currentXp,
            xpToNextLevel = xpToNext,
            totalXpEarned = totalEarned,
            dailyXpEarnedToday = todayEarned,
            availableStatPoints = statPoints,
            availableSkillPoints = skillPoints,
            powerLevel = updatedPower,
            rank = updatedRank,
            totalQuestsCompleted = profile.totalQuestsCompleted + 1
        )
        dao.savePlayerProfile(updatedProfile)

        if (didLevelUp) {
            dao.insertNotification(
                SystemNotification(
                    title = "▲ SYSTEM LEVEL UP ▲",
                    message = "Congratulations Player! You reached Level $level. +3 Stat Points & +1 Skill Point awarded.",
                    type = "LEVEL_UP"
                )
            )
            return LevelUpResult(
                oldLevel = oldLevel,
                newLevel = level,
                statPointsGained = (level - oldLevel) * 3 + extraStatPoints,
                skillPointsGained = level - oldLevel,
                newRank = updatedRank
            )
        }

        return null
    }

    private fun calculateXpForLevel(level: Int): Int {
        return 120 + (level * 80)
    }

    private fun calculatePowerLevel(
        profile: PlayerProfile,
        levelDelta: Int = 0,
        xpDelta: Int = 0,
        statValueDelta: Int = 0
    ): Int {
        val base = (profile.level + levelDelta) * 35
        val xpWeight = (profile.totalXpEarned + xpDelta) / 10
        val statBonus = statValueDelta * 10
        return base + xpWeight + statBonus
    }
}
