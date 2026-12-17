package com.gs.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import com.gs.launcher.data.RecentItem
import com.gs.launcher.ui.components.GsFocusSurface
import com.gs.launcher.ui.theme.GsColors

@Composable
fun RecentsRow(items: List<RecentItem>, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text("CONTINUAR ASSISTINDO / RECENTES", color = GsColors.TextSecond,
            fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp)
        ) {
            items(items, key = { it.title }) { item ->
                GsFocusSurface(onClick = { }, modifier = Modifier.size(width = 230.dp, height = 90.dp)) {
                    // Para miniaturas reais use Coil: AsyncImage(model = item.thumbUrl, ...)
                    Box(Modifier.fillMaxSize().background(item.color))
                    Column(Modifier.align(Alignment.BottomStart).padding(8.dp).fillMaxWidth()) {
                        Text(item.title, color = GsColors.TextPrimary, fontSize = 12.sp,
                            fontWeight = FontWeight.Bold, maxLines = 1)
                        Spacer(Modifier.height(4.dp))
                        Box(Modifier.fillMaxWidth().height(3.dp).background(GsColors.TextSecond.copy(alpha = .4f))) {
                            Box(Modifier.fillMaxWidth(item.progress).fillMaxHeight().background(GsColors.Live))
                        }
                    }
                }
            }
        }
    }
}
