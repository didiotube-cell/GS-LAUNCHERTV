package com.gs.launcher.data

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import android.net.Uri

/** Cache em memória (máx. ~6 MB) dos ícones/banners personalizados: evita decodificar de novo a cada recomposição. */
private object BmpCache {
    private val c = object : LruCache<String, Bitmap>(6 * 1024 * 1024) {
        override fun sizeOf(k: String, v: Bitmap) = v.byteCount
    }
    fun get(path: String): Bitmap? {
        val f = java.io.File(path)
        val key = path + f.lastModified()
        return c.get(key) ?: runCatching { BitmapFactory.decodeFile(path) }.getOrNull()?.also { c.put(key, it) }
    }
}

/** Aplica nome, textos, ícone/banner, ocultos e ordem salvos em [Prefs] sobre a lista do [AppRepository]. */
fun applyPrefs(apps: List<AppInfo>, prefs: Prefs, includeHidden: Boolean = false): List<AppInfo> {
    val hidden = prefs.hidden
    val order = prefs.order
    return apps
        .filter { includeHidden || it.packageName !in hidden }
        .map { a ->
            val p = a.packageName
            val banner = prefs.customImage("banner", p)?.let { BmpCache.get(it) }
            val icon = prefs.customImage("icon", p)?.let { BmpCache.get(it) }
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
