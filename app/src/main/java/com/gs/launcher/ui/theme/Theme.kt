package com.gs.launcher.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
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
