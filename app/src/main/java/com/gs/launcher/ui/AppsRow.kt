package com.gs.launcher.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import com.gs.launcher.data.AppInfo
import com.gs.launcher.ui.components.GsFocusSurface
import com.gs.launcher.ui.theme.GsColors

private val TileW = 108.dp
private val TileH = 62.dp

@Composable
fun AppsRow(
    apps: List<AppInfo>,
    onAppClick: (AppInfo) -> Unit,
    onSeeAll: () -> Unit,
    onChooseApps: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically) {
            Text("SEUS APLICATIVOS", color = GsColors.TextSecond, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            GsFocusSurface(onClick = onChooseApps) {
                Text("ESCOLHER APLICATIVOS (APPS)   Adicionar +", color = GsColors.TextSecond,
                    fontSize = 12.sp, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp))
            }
        }
        Spacer(Modifier.height(2.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp)
        ) {
            items(apps, key = { it.packageName }) { app ->
                GsFocusSurface(onClick = { onAppClick(app) }, modifier = Modifier.size(TileW, TileH)) {
                    val bmp = app.icon
                    if (app.hasBanner && bmp != null) {
                        // Banner do app preenchendo o card (YouTube, Netflix, etc.)
                        Image(BitmapPainter(bmp.asImageBitmap()), app.label,
                            Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    } else {
                        Column(Modifier.fillMaxSize().padding(horizontal = 4.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally) {
                            if (bmp != null) Image(BitmapPainter(bmp.asImageBitmap()), app.label, Modifier.size(30.dp))
                            Spacer(Modifier.height(3.dp))
                            Text(app.label, color = GsColors.TextPrimary, fontSize = 11.sp,
                                maxLines = 1, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
            item {
                GsFocusSurface(onClick = onSeeAll, modifier = Modifier.size(TileW, TileH)) {
                    Box(Modifier.fillMaxSize().padding(6.dp), contentAlignment = Alignment.Center) {
                        Text("Ver Todos os Apps (${apps.size})", color = GsColors.TextPrimary, fontSize = 12.sp,
                            fontWeight = FontWeight.Bold, maxLines = 2)
                    }
                }
            }
        }
    }
}
