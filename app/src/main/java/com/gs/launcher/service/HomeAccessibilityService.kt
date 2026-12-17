package com.gs.launcher.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.content.pm.PackageManager
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import com.gs.launcher.MainActivity

/**
 * Faz o botão HOME abrir o Gslauncher, de duas formas:
 * 1) intercepta a tecla HOME (funciona em alguns aparelhos);
 * 2) se o launcher original do sistema aparecer na tela, abre o Gslauncher por cima.
 */
class HomeAccessibilityService : AccessibilityService() {

    private var lastLaunch = 0L
    private var systemLaunchers: Set<String> = emptySet()

    override fun onServiceConnected() {
        super.onServiceConnected()
        val i = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val found = packageManager.queryIntentActivities(i, PackageManager.MATCH_ALL)
            .map { it.activityInfo.packageName }
        systemLaunchers = (found + KNOWN_LAUNCHERS).filter { it != packageName }.toSet()
    }

    override fun onKeyEvent(event: KeyEvent): Boolean {
        if (event.keyCode == KeyEvent.KEYCODE_HOME) {
            if (event.action == KeyEvent.ACTION_UP) openLauncher()
            return true
        }
        return false
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return
        if (pkg in systemLaunchers) openLauncher()
    }

    override fun onInterrupt() { }

    private fun openLauncher() {
        val now = System.currentTimeMillis()
        if (now - lastLaunch < 800) return
        lastLaunch = now
        startActivity(
            Intent(this, MainActivity::class.java).addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
            )
        )
    }

    companion object {
        private val KNOWN_LAUNCHERS = setOf(
            "com.google.android.tvlauncher",
            "com.google.android.apps.tv.launcherx",
            "com.amazon.tv.launcher",
            "com.android.launcher",
            "com.android.launcher3"
        )
    }
}
