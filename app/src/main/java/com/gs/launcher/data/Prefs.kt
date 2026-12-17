package com.gs.launcher.data

import android.content.Context

/** Guarda a lista Xtream Codes e o último canal assistido. */
class Prefs(context: Context) {
    private val sp = context.getSharedPreferences("gslauncher", Context.MODE_PRIVATE)

    var server: String
        get() = sp.getString("server", "") ?: ""
        set(v) = sp.edit().putString("server", v).apply()

    var user: String
        get() = sp.getString("user", "") ?: ""
        set(v) = sp.edit().putString("user", v).apply()

    var pass: String
        get() = sp.getString("pass", "") ?: ""
        set(v) = sp.edit().putString("pass", v).apply()

    var lastStreamId: Int
        get() = sp.getInt("last_stream_id", 0)
        set(v) = sp.edit().putInt("last_stream_id", v).apply()

    var lastName: String
        get() = sp.getString("last_name", "") ?: ""
        set(v) = sp.edit().putString("last_name", v).apply()

    var recentsJson: String
        get() = sp.getString("recents", "[]") ?: "[]"
        set(v) = sp.edit().putString("recents", v).apply()

    val hasXtream: Boolean
        get() = server.isNotBlank() && user.isNotBlank() && pass.isNotBlank()

    fun clearXtream() {
        sp.edit().remove("server").remove("user").remove("pass")
            .remove("last_stream_id").remove("last_name").apply()
    }
}
