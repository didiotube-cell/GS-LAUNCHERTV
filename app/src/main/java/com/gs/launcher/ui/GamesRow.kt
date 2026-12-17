package com.gs.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import com.gs.launcher.data.Game
import com.gs.launcher.data.GameStatus
import com.gs.launcher.ui.components.GsFocusSurface
import com.gs.launcher.ui.theme.GsColors

private val LiveRed = Color(0xFFD32F2F)

/** Seção "JOGOS DE HOJE • AO VIVO E PROGRAMAÇÃO" (substitui a RecentsRow). */
@Composable
fun GamesRow(games: List<Game>, onClick: (Game) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "JOGOS DE HOJE • AO VIVO E PROGRAMAÇÃO", color = GsColors.TextSecond,
                fontSize = 13.sp, fontWeight = FontWeight.Bold
            )
            Text(
                "OK Assistir    ◀▶ Navegar", color = GsColors.TextSecond, fontSize = 11.sp, maxLines = 1,
                modifier = Modifier.clip(RoundedCornerShape(50)).background(Color(0x66000000))
                    .padding(horizontal = 12.dp, vertical = 3.dp)
            )
        }
        Spacer(Modifier.height(2.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp)
        ) {
            items(games, key = { it.id }) { g -> GameCard(g) { onClick(g) } }
        }
    }
}

@Composable
private fun GameCard(g: Game, onClick: () -> Unit) {
    val live = g.status is GameStatus.Live
    GsFocusSurface(onClick = onClick, modifier = Modifier.size(280.dp, 104.dp)) {
        val top = if (live) Color(0xFF3A1A1A) else Color(0xFF242018)
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(top, Color(0xFF0E0E10)))))
        Column(
            Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            StatusBadge(g.status)
            Text(
                "${g.home} vs ${g.away}", color = GsColors.TextPrimary, fontSize = 15.sp,
                fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            Column {
                Text(g.competition, color = GsColors.TextSecond, fontSize = 11.sp,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("Canal: ${g.channel}", color = GsColors.Gold, fontSize = 11.sp,
                    fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun StatusBadge(s: GameStatus) {
    when (s) {
        is GameStatus.Live -> Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "● AO VIVO • ${s.period} • ${s.minute}", color = Color.White, fontSize = 10.sp,
                fontWeight = FontWeight.Bold, maxLines = 1,
                modifier = Modifier.clip(RoundedCornerShape(50)).background(LiveRed)
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            )
            Spacer(Modifier.weight(1f))
            Text(
                "${s.homeScore} - ${s.awayScore}", color = Color.White, fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
        is GameStatus.Upcoming -> Text(
            "HOJE • ${s.time}", color = Color(0xFF1A1200), fontSize = 10.sp,
            fontWeight = FontWeight.Bold, maxLines = 1,
            modifier = Modifier.clip(RoundedCornerShape(50)).background(GsColors.Gold)
                .padding(horizontal = 8.dp, vertical = 2.dp)
        )
        GameStatus.Finished -> Text(
            "ENCERRADO", color = GsColors.TextSecond, fontSize = 10.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.clip(RoundedCornerShape(50)).background(Color(0x44FFFFFF))
                .padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}
