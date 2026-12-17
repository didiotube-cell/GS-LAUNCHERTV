package com.gs.launcher

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.gs.launcher.data.AppRepository
import com.gs.launcher.data.Prefs
import com.gs.launcher.data.XtreamRepository
import com.gs.launcher.ui.HomeScreen
import com.gs.launcher.ui.LiveController
import com.gs.launcher.ui.theme.FixedCanvas
import com.gs.launcher.ui.theme.GsTheme
import com.gs.launcher.util.SetupHelper
import com.gs.launcher.util.rememberClock

class MainActivity : ComponentActivity() {

    private lateinit var controller: LiveController
    private var homeSignal by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = Prefs(applicationContext)
        val repo = AppRepository(applicationContext)
        controller = LiveController(applicationContext, prefs, XtreamRepository(applicationContext, prefs))

        setContent {
            GsTheme {
              FixedCanvas {
                val clock = rememberClock()
                var apps by remember { mutableStateOf(repo.loadCached()) }

                LifecycleResumeEffect(Unit) {
                    apps = repo.load()
                    onPauseOrDispose { }
                }

                // Launcher não fecha com "Voltar"
                BackHandler(enabled = true) { }

                HomeScreen(
                    apps = apps,
                    dateText = clock.date,
                    timeText = clock.time,
                    homeSignal = homeSignal,
                    controller = controller,
                    prefs = prefs,
                    onAppClick = { repo.launch(this@MainActivity, it) },
                    onSetDefault = { SetupHelper.requestDefaultLauncher(this@MainActivity) },
                    onEnableAccessibility = {
                        if (!SetupHelper.enableAccessibilityAuto(this@MainActivity)) SetupHelper.openAccessibilitySettings(this@MainActivity)
                    },
                    onOpenAndroidSettings = { SetupHelper.openAndroidSettings(this@MainActivity) }
                )
              }
            }
        }
    }

    // Botão Home apertado com o launcher já aberto
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        homeSignal++
    }

    // Sempre que o launcher aparece, volta a tocar o último canal
    override fun onResume() {
        super.onResume()
        controller.resumePlayback()
    }

    // Ao abrir outro app, para o vídeo (sem som em segundo plano)
    override fun onPause() {
        controller.pausePlayback()
        super.onPause()
    }

    override fun onDestroy() {
        controller.release()
        super.onDestroy()
    }
}
