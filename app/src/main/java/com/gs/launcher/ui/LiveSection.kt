package com.gs.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Icon
import androidx.tv.material3.Text
import coil.compose.AsyncImage
import com.gs.launcher.ui.components.GsFocusSurface
import com.gs.launcher.ui.theme.GsColors

@Composable
fun LiveSection(
    controller: LiveController,
    previewFocus: FocusRequester,
    onFullscreen: () -> Unit,
    onOpenPicker: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(24.dp)) {
        LivePreview(controller, onFullscreen,
            Modifier.weight(1.85f).fillMaxHeight().focusRequester(previewFocus))
        NowOnTvCard(controller, onOpenPicker, Modifier.weight(1f).fillMaxHeight())
    }
}

@Composable
private fun LivePreview(controller: LiveController, onFullscreen: () -> Unit, modifier: Modifier) {
    GsFocusSurface(onClick = onFullscreen, modifier = modifier, shape = RoundedCornerShape(14.dp)) {
        val cur = controller.current
        Box(Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(Color(0xFF1E4D2B), Color(0xFF0F2A17)))))
        if (cur != null) {
            PlayerSurface(controller.player, fit = false, modifier = Modifier.fillMaxSize())
        }

        val err = controller.errorMsg
        val msg = when {
            err != null -> err
            cur == null -> "Carregando canais…"
            else -> null
        }
        msg?.let {
            Text(it, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Center).clip(RoundedCornerShape(8.dp))
                    .background(Color(0x99000000)).padding(horizontal = 14.dp, vertical = 8.dp))
        }

        if (cur != null) {
            Row(Modifier.padding(14.dp)) { Badge("LIVE", GsColors.Live) }
            Column(Modifier.align(Alignment.TopEnd).padding(14.dp), horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(cur.name, color = GsColors.TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold,
                    maxLines = 1)
                Badge("AO VIVO", GsColors.Live)
            }
        }
    }
}

@Composable
private fun Badge(text: String, color: Color) {
    Text(
        text, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold,
        modifier = Modifier.clip(RoundedCornerShape(4.dp)).background(color)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    )
}

@Composable
private fun NowOnTvCard(controller: LiveController, onOpenPicker: () -> Unit, modifier: Modifier) {
    val list = controller.channels
    val cur = controller.current
    var start by remember { mutableIntStateOf(0) }
    val idx = list.indexOfFirst { it.streamId == cur?.streamId }
    LaunchedEffect(idx) { if (idx >= 0 && (idx < start || idx >= start + 4)) start = idx }

    val shown = if (list.isEmpty()) listOfNotNull(cur)
                else list.drop(start.coerceIn(0, list.size - 1)).take(4)

    Column(
        modifier = modifier.clip(RoundedCornerShape(16.dp)).background(Color(0xFF16161A)).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("AGORA NA TV", color = GsColors.TextSecond, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text("● AO VIVO", color = GsColors.Live, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
        shown.forEach { ch ->
            key(ch.streamId) {
                GsFocusSurface(
                    onClick = { if (ch.streamId != LiveController.DEMO_ID) controller.play(ch) },
                    selected = ch.streamId == cur?.streamId,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Text(if (ch.number > 0) "${ch.number}" else "•", color = GsColors.TextPrimary,
                            fontSize = 18.sp, modifier = Modifier.width(26.dp))
                        AsyncImage(
                            model = ch.iconUrl, contentDescription = null, contentScale = ContentScale.Fit,
                            modifier = Modifier.size(40.dp).clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF26262B))
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(ch.name, color = GsColors.TextPrimary, fontSize = 15.sp,
                                fontWeight = FontWeight.Bold, maxLines = 1)
                            if (ch.current.isNotBlank())
                                Text(ch.current, color = GsColors.TextSecond, fontSize = 13.sp, maxLines = 1)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.weight(1f))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            QuickButton("GUIA DE CANAIS (EPG)", Icons.Filled.List, onOpenPicker, Modifier.weight(1f))
            QuickButton("CATEGORIAS DE CANAIS", Icons.Filled.Label, onOpenPicker, Modifier.weight(1f))
        }
    }
}

@Composable
private fun QuickButton(label: String, icon: ImageVector, onClick: () -> Unit, modifier: Modifier) {
    GsFocusSurface(onClick = onClick, modifier = modifier) {
        Row(Modifier.padding(horizontal = 8.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = GsColors.TextSecond, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(6.dp))
            Text(label, color = GsColors.TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold,
                maxLines = 1, softWrap = false)
        }
    }
}
