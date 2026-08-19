package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.data.models.StatEntity
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ShadowPurple
import com.example.ui.theme.SystemBorder
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun StatRadarView(
    stats: List<StatEntity>,
    modifier: Modifier = Modifier
) {
    if (stats.isEmpty()) return

    Box(
        modifier = modifier.size(240.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(24.dp)) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = size.minDimension / 2f
            val count = stats.size.coerceAtLeast(3)
            val angleStep = (2 * Math.PI / count).toFloat()

            // Draw concentric background webs (25%, 50%, 75%, 100%)
            val webSteps = 4
            for (step in 1..webSteps) {
                val stepRadius = radius * (step.toFloat() / webSteps)
                val webPath = Path()
                for (i in 0 until count) {
                    val angle = i * angleStep - (Math.PI / 2).toFloat()
                    val x = center.x + stepRadius * cos(angle)
                    val y = center.y + stepRadius * sin(angle)
                    if (i == 0) webPath.moveTo(x, y) else webPath.lineTo(x, y)
                }
                webPath.close()
                drawPath(
                    path = webPath,
                    color = SystemBorder.copy(alpha = if (step == webSteps) 0.8f else 0.4f),
                    style = Stroke(width = if (step == webSteps) 1.5f else 1f)
                )
            }

            // Draw radial spoke lines from center to outer vertices
            for (i in 0 until count) {
                val angle = i * angleStep - (Math.PI / 2).toFloat()
                val x = center.x + radius * cos(angle)
                val y = center.y + radius * sin(angle)
                drawLine(
                    color = SystemBorder.copy(alpha = 0.5f),
                    start = center,
                    end = Offset(x, y),
                    strokeWidth = 1f
                )
            }

            // Calculate polygon vertices based on actual stat values (max normalized around 30)
            val statPath = Path()
            val maxStatValue = 25f

            stats.forEachIndexed { i, stat ->
                val normalized = (stat.value.toFloat() / maxStatValue).coerceIn(0.15f, 1.0f)
                val statRadius = radius * normalized
                val angle = i * angleStep - (Math.PI / 2).toFloat()
                val x = center.x + statRadius * cos(angle)
                val y = center.y + statRadius * sin(angle)

                if (i == 0) statPath.moveTo(x, y) else statPath.lineTo(x, y)
            }
            statPath.close()

            // Draw filled stat radar
            drawPath(
                path = statPath,
                color = ElectricBlue.copy(alpha = 0.35f)
            )

            // Draw glowing perimeter stroke
            drawPath(
                path = statPath,
                color = CyanGlow,
                style = Stroke(width = 2.5f)
            )

            // Draw glowing points on vertices
            stats.forEachIndexed { i, stat ->
                val normalized = (stat.value.toFloat() / maxStatValue).coerceIn(0.15f, 1.0f)
                val statRadius = radius * normalized
                val angle = i * angleStep - (Math.PI / 2).toFloat()
                val x = center.x + statRadius * cos(angle)
                val y = center.y + statRadius * sin(angle)

                drawCircle(
                    color = CyanGlow,
                    radius = 4f,
                    center = Offset(x, y)
                )
            }
        }
    }
}
