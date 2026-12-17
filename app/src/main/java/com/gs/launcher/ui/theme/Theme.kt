package com.gs.launcher.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.darkColorScheme

object GsColors {
    val Bg           = Color(0xFF0D0D0F)
    val Surface      = Color(0xFF1C1C20)
    val SurfaceFocus = Color(0xFF2A2518)
    val Gold         = Color(0xFFF5B83D)
    val GoldSoft     = Color(0xFFE8C26A)
    val TextPrimary  = Color(0xFFFFFFFF)
    val TextSecond   = Color(0xFFA8A8B0)
    val Live         = Color(0xFFE53935)
}

@Composable
fun GsTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            background = GsColors.Bg,
            surface = GsColors.Surface,
            primary = GsColors.Gold,
            onSurface = GsColors.TextPrimary
        ),
        content = content
    )
}

/**
 * Tela virtual de 1280x720 dp. Todos os dp/sp escalam para a resolução real da TV,
 * então o visual fica idêntico em 720p, 1080p, 4K, com qualquer densidade.
 */
@Composable
fun FixedCanvas(content: @Composable BoxScope.() -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize().background(GsColors.Bg)) {
        val scale = minOf(constraints.maxWidth / 1280f, constraints.maxHeight / 720f)
        CompositionLocalProvider(LocalDensity provides Density(scale, 1f)) {
            Box(Modifier.align(Alignment.Center).size(1280.dp, 720.dp), content = content)
        }
    }
}
