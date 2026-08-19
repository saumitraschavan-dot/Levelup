package com.example.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.models.BossBattle
import com.example.data.models.Habit
import com.example.data.models.PlayerProfile
import com.example.data.models.Quest
import com.example.data.models.Reflection
import com.example.data.models.SkillNode
import com.example.data.models.StatEntity
import com.example.data.models.SystemNotification
import kotlinx.coroutines.flow.Flow

@Dao
interface SystemDao {
    // Player Profile
    @Query("SELECT * FROM player_profile WHERE id = 1")
    fun getPlayerProfile(): Flow<PlayerProfile?>

    @Query("SELECT * FROM player_profile WHERE id = 1")
    suspend fun getPlayerProfileDirect(): PlayerProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun savePlayerProfile(profile: PlayerProfile)

    // Stats
    @Query("SELECT * FROM player_stats")
    fun getAllStats(): Flow<List<StatEntity>>

    @Query("SELECT * FROM player_stats WHERE id = :id")
    suspend fun getStatById(id: String): StatEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStats(stats: List<StatEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateStat(stat: StatEntity)

    // Quests
    @Query("SELECT * FROM quests ORDER BY isCompleted ASC, id DESC")
    fun getAllQuests(): Flow<List<Quest>>

    @Query("SELECT * FROM quests WHERE questType = :type ORDER BY isCompleted ASC, id DESC")
    fun getQuestsByType(type: String): Flow<List<Quest>>

    @Query("SELECT * FROM quests WHERE id = :id")
    suspend fun getQuestById(id: Long): Quest?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuest(quest: Quest): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuests(quests: List<Quest>)

    @Update
    suspend fun updateQuest(quest: Quest)

    @Query("DELETE FROM quests WHERE id = :id")
    suspend fun deleteQuest(id: Long)

    // Boss Battles
    @Query("SELECT * FROM boss_battles ORDER BY isDefeated ASC, id DESC")
    fun getAllBossBattles(): Flow<List<BossBattle>>

    @Query("SELECT * FROM boss_battles WHERE id = :id")
    suspend fun getBossById(id: Long): BossBattle?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBossBattle(boss: BossBattle): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBossBattles(bosses: List<BossBattle>)

    @Update
    suspend fun updateBossBattle(boss: BossBattle)

    // Skills
    @Query("SELECT * FROM skills ORDER BY branch ASC, tier ASC")
    fun getAllSkills(): Flow<List<SkillNode>>

    @Query("SELECT * FROM skills WHERE id = :id")
    suspend fun getSkillById(id: String): SkillNode?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSkills(skills: List<SkillNode>)

    @Update
    suspend fun updateSkill(skill: SkillNode)

    // Habits
    @Query("SELECT * FROM habits ORDER BY id ASC")
    fun getAllHabits(): Flow<List<Habit>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabits(habits: List<Habit>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: Habit): Long

    @Update
    suspend fun updateHabit(habit: Habit)

    @Query("DELETE FROM habits WHERE id = :id")
    suspend fun deleteHabit(id: Long)

    // Reflections
    @Query("SELECT * FROM reflections ORDER BY epochDay DESC")
    fun getAllReflections(): Flow<List<Reflection>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReflection(reflection: Reflection)

    // System Notifications
    @Query("SELECT * FROM system_notifications ORDER BY timestamp DESC LIMIT 20")
    fun getNotifications(): Flow<List<SystemNotification>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: SystemNotification)
}
