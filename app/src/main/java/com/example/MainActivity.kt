package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.QueryStats
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.FocusTimerSheet
import com.example.ui.components.LevelUpDialog
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.BossBattlesScreen
import com.example.ui.screens.HabitsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.JournalScreen
import com.example.ui.screens.QuestsScreen
import com.example.ui.screens.SkillsScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.SystemBackground
import com.example.ui.theme.SystemBorder
import com.example.ui.theme.SystemMonospace
import com.example.ui.theme.SystemSurface
import com.example.ui.theme.SystemTheme
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.SystemTab
import com.example.ui.viewmodel.SystemViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: SystemViewModel by viewModels()

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            SystemTheme {
                val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
                val profile by viewModel.playerProfile.collectAsStateWithLifecycle()
                val stats by viewModel.allStats.collectAsStateWithLifecycle()
                val quests by viewModel.allQuests.collectAsStateWithLifecycle()
                val bosses by viewModel.allBossBattles.collectAsStateWithLifecycle()
                val skills by viewModel.allSkills.collectAsStateWithLifecycle()
                val habits by viewModel.allHabits.collectAsStateWithLifecycle()
                val reflections by viewModel.allReflections.collectAsStateWithLifecycle()

                val levelUpDialogResult by viewModel.levelUpDialogState.collectAsStateWithLifecycle()
                val activeFocusTask by viewModel.activeFocusTask.collectAsStateWithLifecycle()

                val focusSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(SystemBackground),
                    topBar = {
                        SystemTopNavBar(
                            currentTab = currentTab,
                            onTabSelected = { viewModel.setTab(it) }
                        )
                    },
                    bottomBar = {
                        SystemBottomBar(
                            currentTab = currentTab,
                            onTabSelected = { viewModel.setTab(it) }
                        )
                    },
                    contentWindowInsets = WindowInsets(0, 0, 0, 0)
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .background(SystemBackground)
                    ) {
                        when (currentTab) {
                            SystemTab.STATUS -> HomeScreen(
                                profile = profile,
                                stats = stats,
                                quests = quests,
                                bosses = bosses,
                                onCompleteQuest = { viewModel.completeQuest(it) },
                                onStartFocus = { viewModel.startFocusSession(it) },
                                onNavigateTab = { viewModel.setTab(it) },
                                onOpenBossChamber = { viewModel.setTab(SystemTab.BOSSES) }
                            )
                            SystemTab.QUESTS -> QuestsScreen(
                                quests = quests,
                                onCompleteQuest = { viewModel.completeQuest(it) },
                                onToggleSubtask = { qId, c, t -> viewModel.toggleSubtask(qId, c, t) },
                                onStartFocus = { viewModel.startFocusSession(it) },
                                onCreateQuest = { title, desc, qType, diff, stat, xp, subtasks, focusMins ->
                                    viewModel.createQuest(title, desc, qType, diff, stat, xp, subtasks, focusMins)
                                },
                                onDeleteQuest = { viewModel.deleteQuest(it) }
                            )
                            SystemTab.STATS -> StatsScreen(
                                profile = profile,
                                stats = stats,
                                onAllocatePoint = { viewModel.allocateStatPoint(it) }
                            )
                            SystemTab.BOSSES -> BossBattlesScreen(
                                bosses = bosses,
                                onStrikeBoss = { bossId, dmg, act -> viewModel.strikeBoss(bossId, dmg, act) },
                                onCreateBoss = { title, sub, desc, hp, xp, stat, deadline ->
                                    viewModel.createBossBattle(title, sub, desc, hp, xp, stat, deadline)
                                }
                            )
                            SystemTab.SKILLS -> SkillsScreen(
                                profile = profile,
                                skills = skills,
                                onUnlockSkill = { viewModel.unlockSkill(it) }
                            )
                            SystemTab.HABITS -> HabitsScreen(
                                habits = habits,
                                onCheckInHabit = { viewModel.checkInHabit(it) },
                                onCreateHabit = { title, desc, stat, xp -> viewModel.createHabit(title, desc, stat, xp) },
                                onDeleteHabit = { viewModel.deleteHabit(it) }
                            )
                            SystemTab.JOURNAL -> JournalScreen(
                                reflections = reflections,
                                onSubmitReflection = { acc, diff, learn, imp, mood, energy ->
                                    viewModel.submitReflection(acc, diff, learn, imp, mood, energy)
                                }
                            )
                            SystemTab.ANALYTICS -> AnalyticsScreen(
                                profile = profile,
                                stats = stats
                            )
                        }
                    }
                }

                // Level-Up Fanfare Dialog
                levelUpDialogResult?.let { result ->
                    LevelUpDialog(
                        result = result,
                        onDismiss = { viewModel.dismissLevelUpDialog() }
                    )
                }

                // Built-in Focus Timer Sheet
                activeFocusTask?.let { task ->
                    FocusTimerSheet(
                        sheetState = focusSheetState,
                        initialMinutes = if (task.focusDurationMinutes > 0) task.focusDurationMinutes else 25,
                        taskTitle = task.title,
                        statType = task.statReward,
                        onDismiss = { viewModel.cancelFocusSession() },
                        onCompleteSession = { duration, stat, name ->
                            viewModel.completeFocusSession(duration, stat, name)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun SystemTopNavBar(
    currentTab: SystemTab,
    onTabSelected: (SystemTab) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding(),
        color = SystemSurface
    ) {
        Column {
            ScrollableTabRow(
                selectedTabIndex = currentTab.ordinal,
                containerColor = SystemSurface,
                contentColor = CyanGlow,
                edgePadding = 12.dp,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[currentTab.ordinal]),
                        color = CyanGlow,
                        height = 2.dp
                    )
                },
                divider = {
                    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(SystemBorder.copy(alpha = 0.5f)))
                }
            ) {
                SystemTab.entries.forEach { tab ->
                    val isSelected = currentTab == tab
                    Tab(
                        selected = isSelected,
                        onClick = { onTabSelected(tab) },
                        text = {
                            Text(
                                text = tab.title,
                                fontFamily = SystemMonospace,
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) CyanGlow else TextSecondary,
                                letterSpacing = 0.8.sp
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun SystemBottomBar(
    currentTab: SystemTab,
    onTabSelected: (SystemTab) -> Unit
) {
    val primaryTabs = listOf(
        Triple(SystemTab.STATUS, "HOME", Icons.Default.Dashboard),
        Triple(SystemTab.QUESTS, "QUEST", Icons.Default.Assignment),
        Triple(SystemTab.STATS, "STATS", Icons.Default.QueryStats),
        Triple(SystemTab.BOSSES, "BOSS", Icons.Default.FlashOn),
        Triple(SystemTab.SKILLS, "SKILL", Icons.Default.Stars)
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
        color = SystemSurface.copy(alpha = 0.92f),
        border = androidx.compose.foundation.BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            primaryTabs.forEach { (tab, label, icon) ->
                val isSelected = currentTab == tab
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .clickable { onTabSelected(tab) }
                        .padding(horizontal = 10.dp, vertical = 2.dp)
                        .testTag("nav_tab_${tab.name.lowercase()}"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Glowing indicator square matching Design HTML
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(ElectricBlue)
                                .drawBehind {
                                    drawRect(
                                        brush = Brush.radialGradient(
                                            colors = listOf(CyanGlow.copy(alpha = 0.8f), Color.Transparent),
                                            radius = size.maxDimension
                                        )
                                    )
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .border(1.5.dp, TextSecondary.copy(alpha = 0.5f), RoundedCornerShape(2.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                tint = TextSecondary.copy(alpha = 0.5f),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = label,
                        fontFamily = SystemMonospace,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) ElectricBlue else TextSecondary.copy(alpha = 0.5f),
                        letterSpacing = 0.5.sp
                    )
                }
            }
        }
    }
}
