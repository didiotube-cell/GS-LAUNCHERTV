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

    // ---------- Personalização de apps ----------
    private fun getSet(k: String): Set<String> = sp.getStringSet(k, emptySet())?.toSet() ?: emptySet()

    fun appName(pkg: String) = sp.getString("n_$pkg", null)
    fun appDesc(pkg: String) = sp.getString("d_$pkg", null)
    fun appTop(pkg: String) = sp.getString("t_$pkg", null)
    /** Salva texto; vazio/branco remove a personalização. */
    fun setAppText(kind: Char, pkg: String, v: String) {
        val k = "${kind}_$pkg"
        sp.edit().apply { if (v.isBlank()) remove(k) else putString(k, v.trim()) }.apply()
    }

    /** Caminho do arquivo de imagem personalizado (kind = "icon" ou "banner"). */
    fun customImage(kind: String, pkg: String) = sp.getString("img_${kind}_$pkg", null)
    fun setCustomImage(kind: String, pkg: String, path: String?) {
        sp.edit().apply { if (path == null) remove("img_${kind}_$pkg") else putString("img_${kind}_$pkg", path) }.apply()
    }

    var hidden: Set<String>
        get() = getSet("hidden")
        set(v) = sp.edit().putStringSet("hidden", v).apply()

    /** Ordem dos apps (pacotes separados por vírgula). */
    var order: List<String>
        get() = (sp.getString("order", "") ?: "").split(',').filter { it.isNotBlank() }
        set(v) = sp.edit().putString("order", v.joinToString(",")).apply()

    var animatedBg: Boolean
        get() = sp.getBoolean("animated_bg", true)
        set(v) = sp.edit().putBoolean("animated_bg", v).apply()

    var startOnBoot: Boolean
        get() = sp.getBoolean("start_on_boot", false)
        set(v) = sp.edit().putBoolean("start_on_boot", v).apply()
}
