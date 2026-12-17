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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import com.gs.launcher.data.AppInfo
import com.gs.launcher.ui.components.GsFocusSurface
import com.gs.launcher.ui.theme.GsColors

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
            Text("SEUS APLICATIVOS", color = GsColors.TextSecond, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            GsFocusSurface(onClick = onChooseApps) {
                Text("ESCOLHER APLICATIVOS (APPS)   Adicionar +", color = GsColors.TextSecond,
                    fontSize = 11.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
            }
        }
        Spacer(Modifier.height(8.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp)
        ) {
            items(apps, key = { it.packageName }) { app ->
                GsFocusSurface(onClick = { onAppClick(app) }, modifier = Modifier.size(width = 112.dp, height = 64.dp)) {
                    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        app.icon?.let {
                            Image(BitmapPainter(it.asImageBitmap()), app.label, Modifier.size(36.dp))
                        }
                        Text(app.label, color = GsColors.TextPrimary, fontSize = 10.sp, maxLines = 1)
                    }
                }
            }
            item {
                GsFocusSurface(onClick = onSeeAll, modifier = Modifier.size(width = 112.dp, height = 64.dp)) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Ver Todos os Apps", color = GsColors.TextPrimary, fontSize = 11.sp,
                            fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
