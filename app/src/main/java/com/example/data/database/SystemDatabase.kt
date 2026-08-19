package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.models.BossBattle
import com.example.data.models.Habit
import com.example.data.models.HunterRank
import com.example.data.models.PlayerProfile
import com.example.data.models.Quest
import com.example.data.models.QuestDifficulty
import com.example.data.models.QuestType
import com.example.data.models.Reflection
import com.example.data.models.SkillBranch
import com.example.data.models.SkillNode
import com.example.data.models.StatEntity
import com.example.data.models.StatType
import com.example.data.models.SystemNotification
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SystemTypeConverters {
    @TypeConverter
    fun fromHunterRank(rank: HunterRank): String = rank.name

    @TypeConverter
    fun toHunterRank(value: String): HunterRank = runCatching { HunterRank.valueOf(value) }.getOrDefault(HunterRank.E)

    @TypeConverter
    fun fromStatType(stat: StatType): String = stat.name

    @TypeConverter
    fun toStatType(value: String): StatType = runCatching { StatType.valueOf(value) }.getOrDefault(StatType.INTELLIGENCE)

    @TypeConverter
    fun fromQuestType(type: QuestType): String = type.name

    @TypeConverter
    fun toQuestType(value: String): QuestType = runCatching { QuestType.valueOf(value) }.getOrDefault(QuestType.DAILY)

    @TypeConverter
    fun fromQuestDifficulty(diff: QuestDifficulty): String = diff.name

    @TypeConverter
    fun toQuestDifficulty(value: String): QuestDifficulty = runCatching { QuestDifficulty.valueOf(value) }.getOrDefault(QuestDifficulty.E)

    @TypeConverter
    fun fromSkillBranch(branch: SkillBranch): String = branch.name

    @TypeConverter
    fun toSkillBranch(value: String): SkillBranch = runCatching { SkillBranch.valueOf(value) }.getOrDefault(SkillBranch.TECH)
}

@Database(
    entities = [
        PlayerProfile::class,
        StatEntity::class,
        Quest::class,
        BossBattle::class,
        SkillNode::class,
        Habit::class,
        Reflection::class,
        SystemNotification::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(SystemTypeConverters::class)
abstract class SystemDatabase : RoomDatabase() {
    abstract fun systemDao(): SystemDao

    companion object {
        @Volatile
        private var INSTANCE: SystemDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): SystemDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SystemDatabase::class.java,
                    "the_system_database"
                )
                    .addCallback(SystemDatabaseCallback(scope))
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class SystemDatabaseCallback(
        private val scope: CoroutineScope
    ) : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateInitialData(database.systemDao())
                }
            }
        }

        private suspend fun populateInitialData(dao: SystemDao) {
            // 1. Initial Player Profile
            val profile = PlayerProfile(
                id = 1,
                name = "Hunter Jin",
                title = "Awakened Aspirant",
                level = 1,
                currentXp = 60,
                xpToNextLevel = 150,
                totalXpEarned = 60,
                powerLevel = 95,
                availableStatPoints = 2,
                availableSkillPoints = 1,
                rank = HunterRank.E,
                currentStreak = 3,
                bestStreak = 5,
                dailyXpEarnedToday = 60,
                dailyXpGoal = 200,
                totalQuestsCompleted = 2,
                totalBossesDefeated = 0
            )
            dao.savePlayerProfile(profile)

            // 2. Initial 8 Core Stats
            val stats = listOf(
                StatEntity(id = "INTELLIGENCE", statType = StatType.INTELLIGENCE, value = 14, xpEarned = 140, allocatedPoints = 1),
                StatEntity(id = "STRENGTH", statType = StatType.STRENGTH, value = 12, xpEarned = 120, allocatedPoints = 0),
                StatEntity(id = "AGILITY", statType = StatType.AGILITY, value = 10, xpEarned = 100, allocatedPoints = 0),
                StatEntity(id = "VITALITY", statType = StatType.VITALITY, value = 13, xpEarned = 130, allocatedPoints = 0),
                StatEntity(id = "DISCIPLINE", statType = StatType.DISCIPLINE, value = 15, xpEarned = 150, allocatedPoints = 1),
                StatEntity(id = "FOCUS", statType = StatType.FOCUS, value = 14, xpEarned = 140, allocatedPoints = 0),
                StatEntity(id = "CREATIVITY", statType = StatType.CREATIVITY, value = 11, xpEarned = 110, allocatedPoints = 0),
                StatEntity(id = "SOCIAL", statType = StatType.SOCIAL, value = 10, xpEarned = 100, allocatedPoints = 0)
            )
            dao.insertStats(stats)

            // 3. Initial Quests (Daily, Weekly, Main)
            val quests = listOf(
                Quest(
                    title = "Deep Study Session",
                    description = "Study or read technical documentation for 45 minutes without distractions.",
                    questType = QuestType.DAILY,
                    difficulty = QuestDifficulty.D,
                    statReward = StatType.INTELLIGENCE,
                    xpReward = 45,
                    statPointsBonus = 1,
                    isCompleted = false,
                    deadline = "Today, 23:59",
                    subtasksRaw = "Review Core Notes (20 min)|||Solve 3 Practice Questions (25 min)",
                    completedSubtasksCount = 0,
                    totalSubtasksCount = 2,
                    focusDurationMinutes = 45
                ),
                Quest(
                    title = "Physical Conditioning",
                    description = "Complete 30 minutes of physical workout, calisthenics, or jogging.",
                    questType = QuestType.DAILY,
                    difficulty = QuestDifficulty.E,
                    statReward = StatType.STRENGTH,
                    xpReward = 35,
                    statPointsBonus = 1,
                    isCompleted = false,
                    deadline = "Today, 20:00",
                    subtasksRaw = "15 min Cardio / Warm-up|||15 min Core & Upper Body",
                    completedSubtasksCount = 0,
                    totalSubtasksCount = 2,
                    focusDurationMinutes = 30
                ),
                Quest(
                    title = "Deep Work: Coding & Architecture",
                    description = "Write clean Kotlin code or implement a key module for your current project.",
                    questType = QuestType.DAILY,
                    difficulty = QuestDifficulty.C,
                    statReward = StatType.FOCUS,
                    xpReward = 55,
                    statPointsBonus = 1,
                    isCompleted = false,
                    deadline = "Today, 22:00",
                    subtasksRaw = "Refactor Database DAOs|||Implement UI State flows",
                    completedSubtasksCount = 0,
                    totalSubtasksCount = 2,
                    focusDurationMinutes = 50
                ),
                Quest(
                    title = "Weekly Mini Project Sprint",
                    description = "Deliver one complete end-to-end component or practical demonstration.",
                    questType = QuestType.WEEKLY,
                    difficulty = QuestDifficulty.B,
                    statReward = StatType.DISCIPLINE,
                    xpReward = 120,
                    statPointsBonus = 2,
                    isCompleted = false,
                    deadline = "Sunday, 23:59",
                    subtasksRaw = "Define Specs|||Implement Architecture|||Run Local Test Suite",
                    completedSubtasksCount = 1,
                    totalSubtasksCount = 3
                ),
                Quest(
                    title = "System Awakening: Android Architecture Course",
                    description = "Complete all core modules of Modern Android Architecture with Room and Compose.",
                    questType = QuestType.MAIN,
                    difficulty = QuestDifficulty.A,
                    statReward = StatType.INTELLIGENCE,
                    xpReward = 280,
                    statPointsBonus = 3,
                    isCompleted = false,
                    deadline = "End of Month",
                    subtasksRaw = "Compose State Basics|||Room Persistence|||Coroutines & Flow Mastery|||End-to-End Capstone",
                    completedSubtasksCount = 2,
                    totalSubtasksCount = 4
                )
            )
            dao.insertQuests(quests)

            // 4. Initial Boss Battle (Turning major real-life goals into Boss Battles)
            val bosses = listOf(
                BossBattle(
                    title = "BOSS: Semester Examination",
                    subtitle = "High-Threat Knowledge Beast",
                    description = "A formidable academic challenge standing between you and the Next Rank. Lower boss HP by completing revision milestones and practice exams.",
                    maxHp = 100,
                    currentHp = 65,
                    deadline = "Target: Next Month",
                    xpReward = 600,
                    statPointsReward = 4,
                    isDefeated = false,
                    primaryStat = StatType.INTELLIGENCE,
                    actionHistory = "Completed Module 1 Review: -15 HP|||Passed Mock Quiz 1: -20 HP"
                ),
                BossBattle(
                    title = "BOSS: First Production Portfolio Launch",
                    subtitle = "Major Career Milestone",
                    description = "Overcome fear of shipping by finalizing documentation, recording demo, and polishing GitHub portfolio.",
                    maxHp = 100,
                    currentHp = 100,
                    deadline = "Target: 60 Days",
                    xpReward = 800,
                    statPointsReward = 5,
                    isDefeated = false,
                    primaryStat = StatType.CREATIVITY,
                    actionHistory = ""
                )
            )
            dao.insertBossBattles(bosses)

            // 5. Initial Skill Nodes across 5 Branches
            val skills = listOf(
                // Tech Branch
                SkillNode(
                    id = "TECH_PROG_FOUNDATION",
                    branch = SkillBranch.TECH,
                    name = "Programming Foundations",
                    description = "Master variables, loops, object-oriented concepts, and control flows.",
                    tier = 1,
                    isUnlocked = true,
                    requiredLevel = 1,
                    perkBuff = "+10% XP from Coding Quests",
                    statBoost = StatType.FOCUS
                ),
                SkillNode(
                    id = "TECH_KOTLIN_COMPOSE",
                    branch = SkillBranch.TECH,
                    name = "Modern Jetpack Compose",
                    description = "Declarative UI engineering, state hoisting, and M3 design systems.",
                    tier = 2,
                    isUnlocked = false,
                    requiredLevel = 2,
                    prerequisiteSkillId = "TECH_PROG_FOUNDATION",
                    perkBuff = "+15% Intelligence XP",
                    statBoost = StatType.INTELLIGENCE
                ),
                SkillNode(
                    id = "TECH_ASYNC_COROUTINES",
                    branch = SkillBranch.TECH,
                    name = "Coroutines & Reactive Flow",
                    description = "Non-blocking background concurrency and event pipelines.",
                    tier = 3,
                    isUnlocked = false,
                    requiredLevel = 3,
                    prerequisiteSkillId = "TECH_KOTLIN_COMPOSE",
                    perkBuff = "Reduces Focus fatigue by 20%",
                    statBoost = StatType.FOCUS
                ),
                SkillNode(
                    id = "TECH_SYSTEM_ARCHITECT",
                    branch = SkillBranch.TECH,
                    name = "Clean Architecture & Room",
                    description = "Production repository patterns, SQLite persistence, and dependency injection.",
                    tier = 4,
                    isUnlocked = false,
                    requiredLevel = 4,
                    prerequisiteSkillId = "TECH_ASYNC_COROUTINES",
                    perkBuff = "+25% XP from Main Quests",
                    statBoost = StatType.DISCIPLINE
                ),

                // Education Branch
                SkillNode(
                    id = "EDU_ACTIVE_RECALL",
                    branch = SkillBranch.EDUCATION,
                    name = "Active Recall & Spaced Repetition",
                    description = "Evidence-based memory retention and structured flashcards.",
                    tier = 1,
                    isUnlocked = true,
                    requiredLevel = 1,
                    perkBuff = "+15% Study XP retention",
                    statBoost = StatType.INTELLIGENCE
                ),
                SkillNode(
                    id = "EDU_FEYNMAN_METHOD",
                    branch = SkillBranch.EDUCATION,
                    name = "Feynman Mental Model",
                    description = "Explain complex topics simply to diagnose knowledge gaps.",
                    tier = 2,
                    isUnlocked = false,
                    requiredLevel = 2,
                    prerequisiteSkillId = "EDU_ACTIVE_RECALL",
                    perkBuff = "+1 Extra Stat Point on Level Up",
                    statBoost = StatType.INTELLIGENCE
                ),

                // Personal Branch
                SkillNode(
                    id = "PERS_DEEP_WORK_SANCTUARY",
                    branch = SkillBranch.PERSONAL,
                    name = "Deep Work Sanctuary",
                    description = "Execute 50-minute distraction-free blocks with zero phone checks.",
                    tier = 1,
                    isUnlocked = true,
                    requiredLevel = 1,
                    perkBuff = "Focus Multiplier x1.2",
                    statBoost = StatType.FOCUS
                ),
                SkillNode(
                    id = "PERS_CIRCADIAN_ALIGNMENT",
                    branch = SkillBranch.PERSONAL,
                    name = "Circadian Rhythm Alignment",
                    description = "Consistent 7.5+ hour sleep schedule and morning sunlight protocol.",
                    tier = 2,
                    isUnlocked = false,
                    requiredLevel = 2,
                    prerequisiteSkillId = "PERS_DEEP_WORK_SANCTUARY",
                    perkBuff = "+20 Vitality XP per morning check-in",
                    statBoost = StatType.VITALITY
                ),

                // Career Branch
                SkillNode(
                    id = "CAR_PROJECT_PORTFOLIO",
                    branch = SkillBranch.CAREER,
                    name = "Proof of Work Artifacts",
                    description = "Publish real working demonstrations and clean README documentation.",
                    tier = 1,
                    isUnlocked = false,
                    requiredLevel = 1,
                    perkBuff = "+50 Power Level on Boss Defeat",
                    statBoost = StatType.CREATIVITY
                ),
                SkillNode(
                    id = "CAR_TECH_INTERVIEW_PREP",
                    branch = SkillBranch.CAREER,
                    name = "Technical Communication Mastery",
                    description = "Confident problem walk-throughs and collaborative system breakdowns.",
                    tier = 2,
                    isUnlocked = false,
                    requiredLevel = 3,
                    prerequisiteSkillId = "CAR_PROJECT_PORTFOLIO",
                    perkBuff = "+2 Social Stat points",
                    statBoost = StatType.SOCIAL
                ),

                // Creativity Branch
                SkillNode(
                    id = "CREAT_RAPID_PROTOTYPING",
                    branch = SkillBranch.CREATIVITY,
                    name = "Rapid Prototyping",
                    description = "Quick wireframing, high-velocity iterations, and visual experimentation.",
                    tier = 1,
                    isUnlocked = false,
                    requiredLevel = 1,
                    perkBuff = "+10% Creativity XP",
                    statBoost = StatType.CREATIVITY
                )
            )
            dao.insertSkills(skills)

            // 6. Initial Habits
            val habits = listOf(
                Habit(
                    title = "Morning Deep Study / Reading",
                    description = "Spend 30 minutes reading or studying before social media.",
                    statType = StatType.INTELLIGENCE,
                    xpReward = 30,
                    currentStreak = 4,
                    bestStreak = 6,
                    totalCompletions = 14,
                    isCompletedToday = true
                ),
                Habit(
                    title = "Physical Training / 10k Steps",
                    description = "Cardio, weight training, or stretching routine.",
                    statType = StatType.STRENGTH,
                    xpReward = 30,
                    currentStreak = 2,
                    bestStreak = 5,
                    totalCompletions = 8,
                    isCompletedToday = false
                ),
                Habit(
                    title = "Daily Code / Project Practice",
                    description = "Write at least one commit or clean algorithm solution.",
                    statType = StatType.FOCUS,
                    xpReward = 35,
                    currentStreak = 3,
                    bestStreak = 7,
                    totalCompletions = 12,
                    isCompletedToday = true
                ),
                Habit(
                    title = "Hydration & Sleep Routine",
                    description = "Drink 2.5L water & turn off screens 45 mins before bed.",
                    statType = StatType.VITALITY,
                    xpReward = 25,
                    currentStreak = 1,
                    bestStreak = 4,
                    totalCompletions = 9,
                    isCompletedToday = false
                )
            )
            dao.insertHabits(habits)

            // 7. Initial System Notification
            dao.insertNotification(
                SystemNotification(
                    title = "SYSTEM AWAKENING",
                    message = "Player Jin-Woo has successfully connected to the Real-Life Progression Protocol. Complete daily quests to unlock your Hunter Rank.",
                    type = "AWAKENING"
                )
            )
        }
    }
}
