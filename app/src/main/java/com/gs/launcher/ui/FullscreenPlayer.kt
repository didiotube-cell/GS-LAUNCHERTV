package com.gs.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import kotlinx.coroutines.delay

/** Tela cheia: CIMA/BAIXO troca de canal, VOLTAR retorna à home. */
@Composable
fun FullscreenPlayer(controller: LiveController) {
    val focus = remember { FocusRequester() }
    var showInfo by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) { delay(100); runCatching { focus.requestFocus() } }
    LaunchedEffect(controller.current?.streamId) { showInfo = true; delay(3000); showInfo = false }

    Box(
        Modifier.fillMaxSize().background(Color.Black)
            .onKeyEvent { ev ->
                if (ev.type == KeyEventType.KeyDown) when (ev.key) {
                    Key.DirectionUp -> { controller.zap(-1); true }
                    Key.DirectionDown -> { controller.zap(1); true }
                    Key.DirectionCenter, Key.Enter -> { showInfo = true; true }
                    else -> false
                } else false
            }
            .focusRequester(focus)
            .focusable()
    ) {
        PlayerSurface(controller.player, fit = true, modifier = Modifier.fillMaxSize())
        if (showInfo) {
            controller.current?.let { ch ->
                Text(
                    (if (ch.number > 0) "${ch.number}  " else "") + ch.name,
                    color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.BottomStart).padding(40.dp)
                        .clip(RoundedCornerShape(10.dp)).background(Color(0xAA000000))
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }
    }
}
