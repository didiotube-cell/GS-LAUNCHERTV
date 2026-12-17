package com.gs.launcher.data

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.core.graphics.drawable.toBitmap

data class AppInfo(
    val label: String,
    val packageName: String,
    val icon: Bitmap?,
    val hasBanner: Boolean,
    val description: String = "",
    val topText: String = ""
)

class AppRepository(private val context: Context) {
    private var cache: List<AppInfo> = emptyList()

    fun loadCached(): List<AppInfo> = cache

    fun load(): List<AppInfo> {
        val pm = context.packageManager
        var intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
        var list = pm.queryIntentActivities(intent, 0)
        if (list.isEmpty()) {
            intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            list = pm.queryIntentActivities(intent, 0)
        }
        cache = list
            .filter { it.activityInfo.packageName != context.packageName }
            .distinctBy { it.activityInfo.packageName }
            .map {
                val banner = runCatching { it.activityInfo.loadBanner(pm) }.getOrNull()
                val drawable = banner ?: runCatching { it.loadIcon(pm) }.getOrNull()
                val bmp = drawable?.let { d ->
                    runCatching {
                        if (banner != null) d.toBitmap(320, 180) else d.toBitmap(128, 128)
                    }.getOrNull()
                }
                AppInfo(
                    label = it.loadLabel(pm).toString(),
                    packageName = it.activityInfo.packageName,
                    icon = bmp,
                    hasBanner = banner != null && bmp != null
                )
            }
            .sortedBy { it.label.lowercase() }
        return cache
    }

    fun launch(activity: Activity, app: AppInfo) {
        val pm = activity.packageManager
        val intent = pm.getLeanbackLaunchIntentForPackage(app.packageName)
            ?: pm.getLaunchIntentForPackage(app.packageName)
        intent?.let { activity.startActivity(it) }
    }
}
