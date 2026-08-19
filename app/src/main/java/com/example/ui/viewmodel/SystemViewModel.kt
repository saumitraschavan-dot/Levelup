package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.LevelUpResult
import com.example.data.database.SystemDatabase
import com.example.data.database.SystemRepository
import com.example.data.models.BossBattle
import com.example.data.models.Habit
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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class SystemTab(val title: String) {
    STATUS("STATUS"),
    QUESTS("QUESTS"),
    STATS("STATS"),
    BOSSES("BOSSES"),
    SKILLS("SKILLS"),
    HABITS("HABITS"),
    JOURNAL("JOURNAL"),
    ANALYTICS("ANALYTICS")
}

class SystemViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: SystemRepository

    init {
        val database = SystemDatabase.getDatabase(application, viewModelScope)
        repository = SystemRepository(database.systemDao())
    }

    val playerProfile: StateFlow<PlayerProfile?> = repository.playerProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allStats: StateFlow<List<StatEntity>> = repository.allStats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allQuests: StateFlow<List<Quest>> = repository.allQuests
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allBossBattles: StateFlow<List<BossBattle>> = repository.allBossBattles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSkills: StateFlow<List<SkillNode>> = repository.allSkills
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allHabits: StateFlow<List<Habit>> = repository.allHabits
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allReflections: StateFlow<List<Reflection>> = repository.allReflections
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<SystemNotification>> = repository.notifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI state
    private val _currentTab = MutableStateFlow(SystemTab.STATUS)
    val currentTab: StateFlow<SystemTab> = _currentTab.asStateFlow()

    private val _levelUpDialogState = MutableStateFlow<LevelUpResult?>(null)
    val levelUpDialogState: StateFlow<LevelUpResult?> = _levelUpDialogState.asStateFlow()

    // Focus session sheet state
    private val _activeFocusTask = MutableStateFlow<Quest?>(null)
    val activeFocusTask: StateFlow<Quest?> = _activeFocusTask.asStateFlow()

    // System Advisor Advice
    val systemAdvisorAdvice = MutableStateFlow(
        "\"Focus on consistent daily execution. Complete 3 Daily Quests today to maintain awakening momentum and elevate your Hunter Rank.\""
    )

    fun setTab(tab: SystemTab) {
        _currentTab.value = tab
    }

    fun dismissLevelUpDialog() {
        _levelUpDialogState.value = null
    }

    fun completeQuest(questId: Long) {
        viewModelScope.launch {
            val result = repository.completeQuest(questId)
            if (result != null) {
                _levelUpDialogState.value = result
            }
        }
    }

    fun toggleSubtask(questId: Long, currentCount: Int, totalCount: Int) {
        viewModelScope.launch {
            val nextCount = if (currentCount < totalCount) currentCount + 1 else 0
            repository.toggleSubtask(questId, nextCount, nextCount)
            if (nextCount == totalCount) {
                completeQuest(questId)
            }
        }
    }

    fun allocateStatPoint(statId: String) {
        viewModelScope.launch {
            repository.allocateStatPoint(statId)
        }
    }

    fun unlockSkill(skillId: String) {
        viewModelScope.launch {
            repository.unlockSkill(skillId)
        }
    }

    fun checkInHabit(habit: Habit) {
        viewModelScope.launch {
            val result = repository.checkInHabit(habit)
            if (result != null) {
                _levelUpDialogState.value = result
            }
        }
    }

    fun strikeBoss(bossId: Long, damage: Int, actionText: String) {
        viewModelScope.launch {
            val (_, levelUpResult) = repository.strikeBoss(bossId, damage, actionText)
            if (levelUpResult != null) {
                _levelUpDialogState.value = levelUpResult
            }
        }
    }

    fun startFocusSession(quest: Quest?) {
        _activeFocusTask.value = quest
    }

    fun completeFocusSession(durationMins: Int, statType: StatType, sessionName: String) {
        viewModelScope.launch {
            val result = repository.completeFocusSession(durationMins, statType, sessionName)
            _activeFocusTask.value = null
            if (result != null) {
                _levelUpDialogState.value = result
            }
        }
    }

    fun cancelFocusSession() {
        _activeFocusTask.value = null
    }

    fun createQuest(
        title: String,
        description: String,
        questType: QuestType,
        difficulty: QuestDifficulty,
        statReward: StatType,
        xpReward: Int,
        subtasks: String,
        focusMins: Int = 0
    ) {
        viewModelScope.launch {
            val subtaskList = subtasks.split("\n").filter { it.isNotBlank() }
            val quest = Quest(
                title = title,
                description = description,
                questType = questType,
                difficulty = difficulty,
                statReward = statReward,
                xpReward = xpReward,
                subtasksRaw = subtaskList.joinToString("|||"),
                completedSubtasksCount = 0,
                totalSubtasksCount = subtaskList.size,
                focusDurationMinutes = focusMins
            )
            repository.createQuest(quest)
        }
    }

    fun deleteQuest(id: Long) {
        viewModelScope.launch {
            repository.deleteQuest(id)
        }
    }

    fun createBossBattle(
        title: String,
        subtitle: String,
        description: String,
        hp: Int,
        xpReward: Int,
        statType: StatType,
        deadline: String
    ) {
        viewModelScope.launch {
            val boss = BossBattle(
                title = title,
                subtitle = subtitle,
                description = description,
                maxHp = hp,
                currentHp = hp,
                xpReward = xpReward,
                statPointsReward = (hp / 20).coerceIn(2, 8),
                primaryStat = statType,
                deadline = deadline
            )
            repository.createBossBattle(boss)
        }
    }

    fun createHabit(title: String, description: String, statType: StatType, xpReward: Int) {
        viewModelScope.launch {
            val habit = Habit(
                title = title,
                description = description,
                statType = statType,
                xpReward = xpReward
            )
            repository.createHabit(habit)
        }
    }

    fun deleteHabit(id: Long) {
        viewModelScope.launch {
            repository.deleteHabit(id)
        }
    }

    fun submitReflection(
        accomplished: String,
        difficult: String,
        learned: String,
        improvement: String,
        mood: Int,
        energy: Int
    ) {
        viewModelScope.launch {
            val result = repository.addReflection(accomplished, difficult, learned, improvement, mood, energy)
            if (result != null) {
                _levelUpDialogState.value = result
            }
        }
    }
}
