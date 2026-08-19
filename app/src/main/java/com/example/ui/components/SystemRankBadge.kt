package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.HunterRank
import com.example.ui.theme.RankAColor
import com.example.ui.theme.RankBColor
import com.example.ui.theme.RankCColor
import com.example.ui.theme.RankDColor
import com.example.ui.theme.RankEColor
import com.example.ui.theme.RankSColor
import com.example.ui.theme.SystemMonospace
import com.example.ui.theme.Typography

@Composable
fun SystemRankBadge(
    rank: HunterRank,
    modifier: Modifier = Modifier,
    isLarge: Boolean = false
) {
    val rankColor = when (rank) {
        HunterRank.E -> RankEColor
        HunterRank.D -> RankDColor
        HunterRank.C -> RankCColor
        HunterRank.B -> RankBColor
        HunterRank.A -> RankAColor
        HunterRank.S -> RankSColor
    }

    val shape = RoundedCornerShape(6.dp)

    Box(
        modifier = modifier
            .clip(shape)
            .background(rankColor.copy(alpha = 0.15f))
            .border(1.dp, rankColor.copy(alpha = 0.6f), shape)
            .padding(
                horizontal = if (isLarge) 12.dp else 8.dp,
                vertical = if (isLarge) 6.dp else 3.dp
            ),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (rank == HunterRank.S || rank == HunterRank.A) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = rankColor,
                    modifier = Modifier
                        .size(if (isLarge) 16.dp else 12.dp)
                        .padding(end = 3.dp)
                )
            }
            Text(
                text = "${rank.name}-RANK",
                fontFamily = SystemMonospace,
                fontSize = if (isLarge) 14.sp else 11.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                color = rankColor,
                letterSpacing = 0.8.sp
            )
        }
    }
}
