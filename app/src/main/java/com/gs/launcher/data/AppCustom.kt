package com.gs.launcher.data

import android.app.Activity
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri

/** Aplica nome, textos, ícone/banner, ocultos e ordem salvos em [Prefs] sobre a lista do [AppRepository]. */
fun applyPrefs(apps: List<AppInfo>, prefs: Prefs, includeHidden: Boolean = false): List<AppInfo> {
    val hidden = prefs.hidden
    val order = prefs.order
    return apps
        .filter { includeHidden || it.packageName !in hidden }
        .map { a ->
            val p = a.packageName
            val banner = prefs.customImage("banner", p)?.let { runCatching { BitmapFactory.decodeFile(it) }.getOrNull() }
            val icon = prefs.customImage("icon", p)?.let { runCatching { BitmapFactory.decodeFile(it) }.getOrNull() }
            a.copy(
                label = prefs.appName(p) ?: a.label,
                description = prefs.appDesc(p).orEmpty(),
                topText = prefs.appTop(p).orEmpty(),
                icon = banner ?: icon ?: a.icon,
                hasBanner = if (banner != null) true else if (icon != null) false else a.hasBanner
            )
        }
        .sortedBy { a -> order.indexOf(a.packageName).let { if (it < 0) Int.MAX_VALUE else it } }
}

/** Abre o diálogo do sistema para desinstalar. */
fun uninstallApp(activity: Activity, app: AppInfo) {
    runCatching {
        activity.startActivity(Intent(Intent.ACTION_DELETE, Uri.parse("package:${app.packageName}")))
    }
}
