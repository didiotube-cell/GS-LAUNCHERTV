package com.gs.launcher.data

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.core.graphics.drawable.toBitmap

data class AppInfo(
    val label: String,
    val packageName: String,
    val icon: Bitmap?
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
                val drawable = runCatching { it.activityInfo.loadBanner(pm) ?: it.loadIcon(pm) }.getOrNull()
                AppInfo(
                    label = it.loadLabel(pm).toString(),
                    packageName = it.activityInfo.packageName,
                    icon = drawable?.let { d -> runCatching { d.toBitmap(160, 90) }.getOrNull() }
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
