package com.gs.launcher.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/** Cliente simples da API Xtream Codes (player_api.php). */
class XtreamRepository(private val context: Context, private val prefs: Prefs) {

    private fun enc(s: String) = URLEncoder.encode(s, "UTF-8")
    private fun base() = prefs.server.trim().trimEnd('/')
    private fun api(action: String) =
        "${base()}/player_api.php?username=${enc(prefs.user)}&password=${enc(prefs.pass)}&action=$action"

    fun streamUrl(streamId: Int, ext: String = "m3u8") =
        "${base()}/live/${enc(prefs.user)}/${enc(prefs.pass)}/$streamId.$ext"

    private val catFile get() = File(context.filesDir, "xt_categories.json")
    private val chFile get() = File(context.filesDir, "xt_channels.json")

    fun clearCache() {
        catFile.delete(); chFile.delete()
    }

    /** Lê o cache em disco (abertura rápida). Chamar fora da main thread. */
    fun loadCache(): Pair<List<Channel>, List<Category>>? = try {
        if (!catFile.exists() || !chFile.exists()) null
        else {
            val cats = parseCategories(catFile.readText())
            parseChannels(chFile.readText(), cats) to cats
        }
    } catch (e: Exception) {
        null
    }

    suspend fun refresh(): Pair<List<Channel>, List<Category>> = withContext(Dispatchers.IO) {
        val catsRaw = http(api("get_live_categories"))
        val chRaw = http(api("get_live_streams"))
        val cats = parseCategories(catsRaw)
        val channels = parseChannels(chRaw, cats)   // valida antes de gravar o cache
        catFile.writeText(catsRaw)
        chFile.writeText(chRaw)
        channels to cats
    }

    private fun parseCategories(text: String): List<Category> {
        val arr = JSONArray(text)
        return List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            Category(o.optString("category_id"), o.optString("category_name"))
        }
    }

    private fun parseChannels(text: String, cats: List<Category>): List<Channel> {
        val names = cats.associate { it.id to it.name }
        val arr = JSONArray(text)
        return List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            val catId = o.optString("category_id")
            Channel(
                streamId = o.optInt("stream_id"),
                number = o.optInt("num", i + 1),
                name = o.optString("name"),
                current = names[catId] ?: "Ao vivo",
                categoryId = catId,
                iconUrl = o.optString("stream_icon").ifBlank { null }
            )
        }
    }

    private fun http(url: String): String {
        val c = URL(url).openConnection() as HttpURLConnection
        c.connectTimeout = 15000
        c.readTimeout = 60000
        c.instanceFollowRedirects = true
        c.setRequestProperty("User-Agent", "Gslauncher/1.1")
        try {
            if (c.responseCode !in 200..299) error("HTTP ${c.responseCode}")
            return c.inputStream.bufferedReader().use { it.readText() }
        } finally {
            c.disconnect()
        }
    }
}
