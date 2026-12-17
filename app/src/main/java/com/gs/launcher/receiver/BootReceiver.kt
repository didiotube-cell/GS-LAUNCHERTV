package com.gs.launcher.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.gs.launcher.data.Prefs

/** Abre o launcher ao ligar a TV, se "Iniciar com a TV" estiver ligado. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        if (!Prefs(ctx).startOnBoot) return
        val pm = ctx.packageManager
        val i = pm.getLeanbackLaunchIntentForPackage(ctx.packageName)
            ?: pm.getLaunchIntentForPackage(ctx.packageName) ?: return
        runCatching { ctx.startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
    }
}
