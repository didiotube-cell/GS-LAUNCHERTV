package com.gs.launcher.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Border
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Surface
import com.gs.launcher.ui.theme.GsColors

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun GsFocusSurface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(12.dp),
    onLongClick: (() -> Unit)? = null,
    selected: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val idle = if (selected) BorderStroke(2.dp, GsColors.Gold.copy(alpha = 0.7f))
               else BorderStroke(1.dp, GsColors.Surface)
    Surface(
        onClick = onClick,
        onLongClick = onLongClick,
        modifier = modifier,
        shape = ClickableSurfaceDefaults.shape(shape, focusedShape = shape),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = GsColors.Surface,
            focusedContainerColor = GsColors.SurfaceFocus
        ),
        border = ClickableSurfaceDefaults.border(
            border = Border(idle, shape = shape),
            focusedBorder = Border(BorderStroke(3.dp, GsColors.Gold), shape = shape)
        ),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.06f)
    ) {
        Box(content = content)
    }
}
