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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import coil.compose.AsyncImage
import com.gs.launcher.data.Channel
import com.gs.launcher.data.SampleData
import com.gs.launcher.ui.components.GsFocusSurface
import com.gs.launcher.ui.theme.GsColors

@Composable
fun RecentsRow(recents: List<Channel>, onClick: (Channel) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically) {
            Text("CONTINUAR ASSISTINDO / RECENTES", color = GsColors.TextSecond,
                fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text("OK Tela cheia    ▲▼ Trocar canal    MENU Lista de canais",
                color = GsColors.TextSecond, fontSize = 11.sp, maxLines = 1,
                modifier = Modifier.clip(RoundedCornerShape(50)).background(Color(0x66000000))
                    .padding(horizontal = 12.dp, vertical = 3.dp))
        }
        Spacer(Modifier.height(2.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp)
        ) {
            if (recents.isEmpty()) {
                items(SampleData.recents, key = { it.title }) { r ->
                    RecentCard(r.title, r.color, null, r.progress) { }
                }
            } else {
                items(recents, key = { it.streamId }) { ch ->
                    val hue = (((ch.streamId * 47) % 360) + 360) % 360
                    RecentCard(ch.name, Color.hsv(hue.toFloat(), 0.5f, 0.45f), ch.iconUrl, null) { onClick(ch) }
                }
            }
        }
    }
}

@Composable
private fun RecentCard(title: String, color: Color, iconUrl: String?, progress: Float?, onClick: () -> Unit) {
    GsFocusSurface(onClick = onClick, modifier = Modifier.size(224.dp, 92.dp)) {
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(color, Color(0xFF0E0E10)))))
        if (iconUrl != null) {
            AsyncImage(model = iconUrl, contentDescription = null, contentScale = ContentScale.Fit,
                modifier = Modifier.align(Alignment.Center).size(52.dp))
        }
        Column(
            Modifier.align(Alignment.BottomStart).fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC000000))))
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Text(title, color = GsColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            if (progress != null) {
                Spacer(Modifier.height(4.dp))
                Box(Modifier.fillMaxWidth().height(3.dp).background(GsColors.TextSecond.copy(alpha = .4f))) {
                    Box(Modifier.fillMaxWidth(progress).fillMaxHeight().background(GsColors.Live))
                }
            }
        }
    }
}
