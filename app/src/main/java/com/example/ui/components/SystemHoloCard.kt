package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.SystemBorder
import com.example.ui.theme.SystemSurfaceCard

@Composable
fun SystemHoloCard(
    modifier: Modifier = Modifier,
    borderColor: Color = ElectricBlue.copy(alpha = 0.3f),
    glowColor: Color = ElectricBlue.copy(alpha = 0.15f),
    accentBarColor: Color? = null,
    cornerCut: Dp = 4.dp,
    showCornerAccents: Boolean = false,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(cornerCut)
    Surface(
        modifier = modifier
            .clip(shape)
            .border(
                BorderStroke(
                    1.dp,
                    borderColor
                ),
                shape = shape
            )
            .drawBehind {
                if (showCornerAccents) {
                    val strokeW = 1.5.dp.toPx()
                    val lineLen = 10.dp.toPx()
                    // Top-Left corner bracket
                    drawLine(
                        color = CyanGlow,
                        start = Offset(0f, lineLen),
                        end = Offset(0f, 0f),
                        strokeWidth = strokeW
                    )
                    drawLine(
                        color = CyanGlow,
                        start = Offset(0f, 0f),
                        end = Offset(lineLen, 0f),
                        strokeWidth = strokeW
                    )
                    // Bottom-Right corner bracket
                    drawLine(
                        color = CyanGlow,
                        start = Offset(size.width - lineLen, size.height),
                        end = Offset(size.width, size.height),
                        strokeWidth = strokeW
                    )
                    drawLine(
                        color = CyanGlow,
                        start = Offset(size.width, size.height - lineLen),
                        end = Offset(size.width, size.height),
                        strokeWidth = strokeW
                    )
                }
            },
        color = SystemSurfaceCard.copy(alpha = 0.6f),
        shape = shape
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            glowColor,
                            Color.Transparent
                        )
                    )
                )
        ) {
            Row(modifier = Modifier.padding(14.dp)) {
                if (accentBarColor != null) {
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(2.dp))
                            .background(accentBarColor)
                    )
                }
                Box(modifier = Modifier.weight(1f)) {
                    content()
                }
            }
        }
    }
}
