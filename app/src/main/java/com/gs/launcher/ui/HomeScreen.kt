package com.gs.launcher.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Text
import com.gs.launcher.data.AppInfo
import com.gs.launcher.data.applyPrefs
import com.gs.launcher.data.JogoHoje
import com.gs.launcher.data.JogosRepository
import com.gs.launcher.data.Prefs
import com.gs.launcher.ui.theme.GsColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    apps: List<AppInfo>,
    dateText: String,
    timeText: String,
    homeSignal: Int,
    controller: LiveController,
    prefs: Prefs,
    onAppClick: (AppInfo) -> Unit,
    onSetDefault: () -> Unit,
    onEnableAccessibility: () -> Unit,
    onOpenAndroidSettings: () -> Unit
) {
    var tab by remember { mutableIntStateOf(0) }
    var fullscreen by remember { mutableStateOf(false) }
    var showPicker by remember { mutableStateOf(false) }
    var showXtream by remember { mutableStateOf(false) }
    val previewFocus = remember { FocusRequester() }
    val scope = rememberCoroutineScope()
    var appsRev by remember { mutableIntStateOf(0) }
    val shownApps = remember(apps, appsRev) { applyPrefs(apps, prefs) }
    var jogos by remember { mutableStateOf(emptyList<JogoHoje>()) }
    LaunchedEffect(Unit) { jogos = JogosRepository.hoje() }

    // Ao abrir: retoma o último canal e atualiza a lista
    LaunchedEffect(Unit) { controller.load() }

    // Botão Home pressionado com o launcher já aberto: volta ao início
    LaunchedEffect(homeSignal) {
        if (homeSignal > 0) { tab = 0; fullscreen = false; showPicker = false }
    }

    // Foco inicial na prévia ao vivo (não no logo escondido)
    LaunchedEffect(fullscreen, homeSignal) {
        if (!fullscreen) { delay(200); runCatching { previewFocus.requestFocus() } }
    }

    BackHandler(enabled = fullscreen) { fullscreen = false }

    Box(
        Modifier.fillMaxSize().onPreviewKeyEvent { ev ->
            // Tecla MENU do controle abre a lista de canais
            if (ev.type == KeyEventType.KeyDown && ev.key == Key.Menu && controller.channels.isNotEmpty()) {
                showPicker = true; true
            } else false
        }
    ) {
        if (fullscreen) {
            FullscreenPlayer(controller)
        } else {
            Column(
                Modifier.fillMaxSize()
                    .background(Brush.verticalGradient(listOf(GsColors.Bg, Color(0xFF17130A))))
                    .padding(start = 48.dp, end = 48.dp, top = 20.dp, bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Header(tab, { tab = it }, dateText, timeText, onSecret = { showXtream = true })

                when (tab) {
                    0 -> {
                        LiveSection(
                            controller, previewFocus,
                            onFullscreen = { if (controller.current != null) fullscreen = true },
                            onOpenPicker = { if (controller.channels.isNotEmpty()) showPicker = true },
                            modifier = Modifier.fillMaxWidth().weight(1f)
                        )
                        AppsRow(shownApps, onAppClick, onSeeAll = {}, onChooseApps = {})
                        RecentsRow(jogos, onClick = { g ->
                            // "Canal GOAT / BandSports" -> tenta cada nome na lista de canais
                            val nomes = g.canal.split("/").map { it.trim().removePrefix("Canal ").trim() }
                            controller.channels.firstOrNull { ch -> nomes.any { ch.name.contains(it, ignoreCase = true) } }
                                ?.let { controller.play(it) }
                        })
                    }
                    1 -> SettingsTab(onSetDefault, onEnableAccessibility, onOpenAndroidSettings)
                    2 -> PersonalizeTab(
                        allApps = apps, prefs = prefs,
                        onChanged = { appsRev++ },
                        onSetDefault = onSetDefault,
                        onXtream = { showXtream = true },
                        onClose = { tab = 0 },
                        modifier = Modifier.fillMaxWidth().weight(1f)
                    )
                }
            }
        }

        if (showPicker) {
            ChannelPicker(
                controller,
                onSelect = { controller.play(it); showPicker = false },
                onDismiss = { showPicker = false }
            )
        }

        if (showXtream) {
            XtreamDialog(
                prefs = prefs,
                onSave = { s, u, p ->
                    prefs.server = s; prefs.user = u; prefs.pass = p
                    showXtream = false
                    scope.launch { controller.reset(); controller.load() }
                },
                onRemove = { controller.clearAll(); showXtream = false },
                onDismiss = { showXtream = false }
            )
        }
    }
}
