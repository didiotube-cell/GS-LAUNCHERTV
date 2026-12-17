package com.gs.launcher.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Icon
import androidx.tv.material3.Text
import com.gs.launcher.ui.components.GsFocusSurface
import com.gs.launcher.ui.theme.GsColors

val TABS = listOf("Início", "Configurações", "Personalizar")

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Header(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    dateText: String,
    timeText: String,
    onSecret: () -> Unit,
    weatherText: String = "24°C • Caetité",
    userName: String = "Giovanisntos",
    modifier: Modifier = Modifier
) {
    var clicks by remember { mutableIntStateOf(0) }
    var lastClick by remember { mutableLongStateOf(0L) }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Logo = botão ESCONDIDO da lista Xtream (segurar OK, ou apertar OK 5x rápido)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .weight(1f)
                .combinedClickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onLongClick = onSecret,
                    onClick = {
                        val now = System.currentTimeMillis()
                        clicks = if (now - lastClick < 2000) clicks + 1 else 1
                        lastClick = now
                        if (clicks >= 5) { clicks = 0; onSecret() }
                    }
                )
        ) {
            Icon(Icons.Filled.LiveTv, null, tint = GsColors.Gold, modifier = Modifier.size(32.dp))
            Spacer(Modifier.width(10.dp))
            Text("Gslauncher", color = GsColors.GoldSoft, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }

        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(GsColors.Surface)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            TABS.forEachIndexed { i, label ->
                GsFocusSurface(onClick = { onTabSelected(i) }, shape = RoundedCornerShape(50)) {
                    Text(
                        label,
                        color = if (i == selectedTab) GsColors.Gold else GsColors.TextSecond,
                        fontSize = 14.sp,
                        fontWeight = if (i == selectedTab) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.End)
        ) {
            Icon(Icons.Filled.WbSunny, null, tint = GsColors.Gold, modifier = Modifier.size(18.dp))
            Text(weatherText, color = GsColors.TextPrimary, fontSize = 13.sp)
            Icon(Icons.Filled.Wifi, null, tint = GsColors.TextPrimary, modifier = Modifier.size(18.dp))
            Text("$dateText • $timeText", color = GsColors.TextPrimary, fontSize = 13.sp)
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(GsColors.Surface)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(22.dp).clip(CircleShape).background(GsColors.Gold))
                Spacer(Modifier.width(8.dp))
                Text(userName, color = GsColors.TextPrimary, fontSize = 13.sp)
            }
        }
    }
}
