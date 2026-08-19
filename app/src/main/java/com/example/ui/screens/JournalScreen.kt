package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.SentimentSatisfied
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.Reflection
import com.example.ui.components.SystemHoloCard
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ShadowPurple
import com.example.ui.theme.SoftBlue
import com.example.ui.theme.SystemBackground
import com.example.ui.theme.SystemBorder
import com.example.ui.theme.SystemMonospace
import com.example.ui.theme.SystemSurface
import com.example.ui.theme.SystemSurfaceCard
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.Typography

@Composable
fun JournalScreen(
    reflections: List<Reflection>,
    onSubmitReflection: (String, String, String, String, Int, Int) -> Unit
) {
    var accomplished by remember { mutableStateOf("") }
    var difficult by remember { mutableStateOf("") }
    var learned by remember { mutableStateOf("") }
    var improvement by remember { mutableStateOf("") }
    var mood by remember { mutableIntStateOf(4) }
    var energy by remember { mutableIntStateOf(4) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SystemBackground)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "◆ DAILY SYSTEM REFLECTION ◆",
                fontFamily = SystemMonospace,
                style = Typography.titleMedium,
                color = CyanGlow
            )
        }

        // Active Daily Reflection Form Card
        item {
            SystemHoloCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = CyanGlow,
                glowColor = ElectricBlue.copy(alpha = 0.15f)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Create,
                            contentDescription = null,
                            tint = CyanGlow,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "TODAY'S OPERATIONAL DEBRIEF (+40 XP)",
                            fontFamily = SystemMonospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = CyanGlow
                        )
                    }

                    OutlinedTextField(
                        value = accomplished,
                        onValueChange = { accomplished = it },
                        label = { Text("What did you accomplish today?") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyanGlow,
                            unfocusedBorderColor = SystemBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )

                    OutlinedTextField(
                        value = difficult,
                        onValueChange = { difficult = it },
                        label = { Text("What was difficult or encountered friction?") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyanGlow,
                            unfocusedBorderColor = SystemBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )

                    OutlinedTextField(
                        value = learned,
                        onValueChange = { learned = it },
                        label = { Text("What key insight did you learn?") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyanGlow,
                            unfocusedBorderColor = SystemBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )

                    OutlinedTextField(
                        value = improvement,
                        onValueChange = { improvement = it },
                        label = { Text("What should you improve tomorrow?") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyanGlow,
                            unfocusedBorderColor = SystemBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )

                    // Mood & Energy Rating
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "OPERATIONAL MOOD",
                                fontFamily = SystemMonospace,
                                fontSize = 9.sp,
                                color = SoftBlue
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                (1..5).forEach { rate ->
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(if (mood == rate) ElectricBlue else SystemSurface)
                                            .border(1.dp, if (mood == rate) CyanGlow else SystemBorder, RoundedCornerShape(4.dp))
                                            .clickable { mood = rate },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "$rate",
                                            fontFamily = SystemMonospace,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }

                        Column {
                            Text(
                                text = "ENERGY BATTERY",
                                fontFamily = SystemMonospace,
                                fontSize = 9.sp,
                                color = SoftBlue
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                (1..5).forEach { rate ->
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(if (energy == rate) ShadowPurple else SystemSurface)
                                            .border(1.dp, if (energy == rate) CyanGlow else SystemBorder, RoundedCornerShape(4.dp))
                                            .clickable { energy = rate },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "$rate",
                                            fontFamily = SystemMonospace,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = {
                            if (accomplished.isNotBlank() || learned.isNotBlank()) {
                                onSubmitReflection(accomplished, difficult, learned, improvement, mood, energy)
                                accomplished = ""
                                difficult = ""
                                learned = ""
                                improvement = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "RECORD REFLECTION (+40 XP)",
                            fontFamily = SystemMonospace,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Historic Reflections
        item {
            Text(
                text = "● SYSTEM DEBRIEF ARCHIVES",
                fontFamily = SystemMonospace,
                style = Typography.titleMedium,
                color = SoftBlue
            )
        }

        if (reflections.isEmpty()) {
            item {
                Text(
                    text = "No recorded reflections yet. Complete today's debrief above to train the System Advisor.",
                    style = Typography.bodySmall,
                    color = TextSecondary
                )
            }
        } else {
            items(reflections) { ref ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, SystemBorder, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = SystemSurfaceCard)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = ref.dateString,
                                fontFamily = SystemMonospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = CyanGlow
                            )
                            Text(
                                text = "Mood: ${ref.moodRating}/5 • Energy: ${ref.energyRating}/5",
                                fontFamily = SystemMonospace,
                                fontSize = 10.sp,
                                color = TextSecondary
                            )
                        }

                        if (ref.accomplishedText.isNotBlank()) {
                            Text(
                                text = "Accomplished: ${ref.accomplishedText}",
                                style = Typography.bodyMedium,
                                color = TextPrimary
                            )
                        }

                        if (ref.learnedText.isNotBlank()) {
                            Text(
                                text = "Learned: ${ref.learnedText}",
                                style = Typography.bodySmall,
                                color = SoftBlue
                            )
                        }

                        if (ref.improvementPlanText.isNotBlank()) {
                            Text(
                                text = "Tomorrow: ${ref.improvementPlanText}",
                                style = Typography.bodySmall,
                                color = TextSecondary
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(SystemSurface)
                                .padding(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = CyanGlow,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "System Advisor: ${ref.systemAdviceSummary}",
                                    fontFamily = SystemMonospace,
                                    fontSize = 10.sp,
                                    color = CyanGlow
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(32.dp)) }
    }
}
