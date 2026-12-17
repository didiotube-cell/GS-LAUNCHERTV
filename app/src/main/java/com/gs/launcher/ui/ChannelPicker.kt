package com.gs.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.tv.material3.Text
import coil.compose.AsyncImage
import com.gs.launcher.data.Channel
import com.gs.launcher.ui.components.GsFocusSurface
import com.gs.launcher.ui.theme.GsColors

/** Lista completa de canais com filtro por categoria (botões GUIA / CATEGORIAS). */
@Composable
fun ChannelPicker(
    controller: LiveController,
    onSelect: (Channel) -> Unit,
    onDismiss: () -> Unit
) {
    var cat by remember { mutableStateOf<String?>(null) }
    val all = controller.channels
    val filtered = remember(cat, all) { if (cat == null) all else all.filter { it.categoryId == cat } }
    val firstFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { firstFocus.requestFocus() } }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Row(
            Modifier.fillMaxSize().padding(40.dp)
                .clip(RoundedCornerShape(20.dp)).background(Color(0xF2101012)).padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            LazyColumn(Modifier.width(260.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    Text("CATEGORIAS", color = GsColors.TextSecond, fontSize = 12.sp,
                        fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 6.dp))
                }
                item {
                    GsFocusSurface(onClick = { cat = null }, selected = cat == null,
                        modifier = Modifier.fillMaxWidth().focusRequester(firstFocus)) {
                        Text("Todos (${all.size})", color = GsColors.TextPrimary, fontSize = 14.sp,
                            modifier = Modifier.padding(12.dp))
                    }
                }
                items(controller.categories, key = { it.id }) { c ->
                    GsFocusSurface(onClick = { cat = c.id }, selected = cat == c.id,
                        modifier = Modifier.fillMaxWidth()) {
                        Text(c.name, color = GsColors.TextPrimary, fontSize = 14.sp, maxLines = 1,
                            modifier = Modifier.padding(12.dp))
                    }
                }
            }
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    Text("CANAIS", color = GsColors.TextSecond, fontSize = 12.sp,
                        fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 6.dp))
                }
                items(filtered, key = { it.streamId }) { ch ->
                    GsFocusSurface(
                        onClick = { onSelect(ch) },
                        selected = ch.streamId == controller.current?.streamId,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("${ch.number}", color = GsColors.TextSecond, fontSize = 13.sp,
                                modifier = Modifier.width(52.dp))
                            AsyncImage(model = ch.iconUrl, contentDescription = null,
                                modifier = Modifier.size(32.dp))
                            Spacer(Modifier.width(10.dp))
                            Text(ch.name, color = GsColors.TextPrimary, fontSize = 14.sp, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}
