package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.StatType
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ShadowPurple
import com.example.ui.theme.SystemBorder
import com.example.ui.theme.SystemMonospace
import com.example.ui.theme.SystemSurface
import com.example.ui.theme.SystemSurfaceCard
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.Typography
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FocusTimerSheet(
    sheetState: SheetState,
    initialMinutes: Int = 25,
    taskTitle: String = "Deep Work Session",
    statType: StatType = StatType.FOCUS,
    onDismiss: () -> Unit,
    onCompleteSession: (durationMinutes: Int, statType: StatType, sessionName: String) -> Unit
) {
    var totalSeconds by remember { mutableIntStateOf(initialMinutes * 60) }
    var secondsRemaining by remember { mutableIntStateOf(initialMinutes * 60) }
    var isRunning by remember { mutableStateOf(false) }
    var selectedMinutes by remember { mutableIntStateOf(initialMinutes) }

    LaunchedEffect(isRunning, secondsRemaining) {
        if (isRunning && secondsRemaining > 0) {
            delay(1000L)
            secondsRemaining -= 1
            if (secondsRemaining <= 0) {
                isRunning = false
                val completedMins = (totalSeconds / 60).coerceAtLeast(1)
                onCompleteSession(completedMins, statType, taskTitle)
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SystemSurface,
        scrimColor = Color.Black.copy(alpha = 0.7f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "● SYSTEM FOCUS PROTOCOL ●",
                fontFamily = SystemMonospace,
                style = Typography.labelMedium,
                color = CyanGlow
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = taskTitle,
                style = Typography.titleLarge,
                color = TextPrimary
            )

            Text(
                text = "Target Stat: ${statType.displayName} XP",
                style = Typography.bodyMedium,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Circular Timer
            val progress = if (totalSeconds > 0) {
                1f - (secondsRemaining.toFloat() / totalSeconds.toFloat())
            } else 0f

            Box(
                modifier = Modifier.size(200.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    progress = { 1f },
                    modifier = Modifier.size(190.dp),
                    color = SystemBorder,
                    strokeWidth = 6.dp,
                )
                CircularProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.size(190.dp),
                    color = CyanGlow,
                    strokeWidth = 8.dp,
                )

                val mins = secondsRemaining / 60
                val secs = secondsRemaining % 60
                val timeString = "%02d:%02d".format(mins, secs)

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = timeString,
                        fontFamily = SystemMonospace,
                        fontSize = 38.sp,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold,
                        color = TextPrimary
                    )
                    Text(
                        text = if (isRunning) "FLOW STATE ACTIVE" else "STANDBY",
                        fontFamily = SystemMonospace,
                        fontSize = 10.sp,
                        color = if (isRunning) CyanGlow else TextMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Duration selector buttons (when not running)
            if (!isRunning && secondsRemaining == totalSeconds) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(bottom = 16.dp)
                ) {
                    listOf(15, 25, 45, 60).forEach { mins ->
                        val isSelected = selectedMinutes == mins
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isSelected) ElectricBlue else SystemSurfaceCard)
                                .border(1.dp, if (isSelected) CyanGlow else SystemBorder, RoundedCornerShape(6.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "${mins}m",
                                style = Typography.labelMedium,
                                color = if (isSelected) Color.White else TextSecondary,
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                    }
                }
            }

            // Controls
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Reset
                IconButton(
                    onClick = {
                        isRunning = false
                        secondsRemaining = totalSeconds
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(SystemSurfaceCard)
                        .border(1.dp, SystemBorder, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Reset",
                        tint = TextSecondary
                    )
                }

                // Play / Pause
                Button(
                    onClick = { isRunning = !isRunning },
                    modifier = Modifier
                        .height(56.dp)
                        .width(140.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isRunning) ShadowPurple else ElectricBlue
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isRunning) "Pause" else "Start",
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isRunning) "PAUSE" else "START",
                        fontFamily = SystemMonospace,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                        color = Color.White
                    )
                }

                // Finish early & claim XP
                IconButton(
                    onClick = {
                        isRunning = false
                        val elapsedSeconds = totalSeconds - secondsRemaining
                        val completedMins = (elapsedSeconds / 60).coerceAtLeast(1)
                        onCompleteSession(completedMins, statType, taskTitle)
                        onDismiss()
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(SystemSurfaceCard)
                        .border(1.dp, SystemBorder, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Stop,
                        contentDescription = "Finish Session",
                        tint = CyanGlow
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
