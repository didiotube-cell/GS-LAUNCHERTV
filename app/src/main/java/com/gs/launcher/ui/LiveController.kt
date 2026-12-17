package com.gs.launcher.ui

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import com.gs.launcher.data.Category
import com.gs.launcher.data.Channel
import com.gs.launcher.data.Prefs
import com.gs.launcher.data.XtreamRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

/** Estado do canal ao vivo: lista, canal atual (lembrado entre aberturas), recentes e o ExoPlayer. */
@OptIn(UnstableApi::class)
class LiveController(
    context: Context,
    private val prefs: Prefs,
    private val repo: XtreamRepository
) {
    val player: ExoPlayer = ExoPlayer.Builder(context)
        .setMediaSourceFactory(
            DefaultMediaSourceFactory(
                DefaultHttpDataSource.Factory()
                    .setUserAgent("Gslauncher/1.2")
                    .setAllowCrossProtocolRedirects(true)
            )
        )
        .build()
        .apply { playWhenReady = true; volume = PREVIEW_VOLUME }

    var channels by mutableStateOf<List<Channel>>(emptyList())
    var categories by mutableStateOf<List<Category>>(emptyList())
    var current by mutableStateOf<Channel?>(null)
    var configured by mutableStateOf(prefs.hasXtream)
    var errorMsg by mutableStateOf<String?>(null)
    var recents by mutableStateOf(loadRecents())

    private var triedTs = false

    init {
        player.addListener(object : Player.Listener {
            override fun onPlayerError(error: PlaybackException) {
                val ch = current ?: return
                if (ch.streamId == DEMO_ID) {
                    errorMsg = "Sem conexão com o vídeo de demonstração."
                    return
                }
                if (!triedTs) {            // alguns painéis só entregam .ts
                    triedTs = true
                    startUrl(repo.streamUrl(ch.streamId, "ts"))
                } else {
                    errorMsg = "Não foi possível reproduzir este canal."
                }
            }

            override fun onPlaybackStateChanged(state: Int) {
                if (state == Player.STATE_READY) errorMsg = null
            }
        })
    }

    private fun startUrl(url: String) {
        player.setMediaItem(MediaItem.fromUri(url))
        player.prepare()
        player.play()
    }

    /** Vídeo de demonstração, usado enquanto nenhuma lista Xtream estiver configurada. */
    fun playDemo() {
        triedTs = false
        errorMsg = null
        current = Channel(DEMO_ID, 0, "Gslauncher Demo", "Adicione sua lista Xtream")
        startUrl(DEMO_URL)
    }

    /** Toca o canal, grava como "último assistido" e adiciona aos recentes. */
    fun play(ch: Channel) {
        triedTs = false
        errorMsg = null
        current = ch
        prefs.lastStreamId = ch.streamId
        prefs.lastName = ch.name

        val icon = ch.iconUrl ?: recents.firstOrNull { it.streamId == ch.streamId }?.iconUrl
        val entry = ch.copy(iconUrl = icon)
        recents = (listOf(entry) + recents.filter { it.streamId != ch.streamId }).take(8)
        saveRecents()

        startUrl(repo.streamUrl(ch.streamId, "m3u8"))
    }

    fun zap(delta: Int) {
        val list = channels
        if (list.isEmpty()) return
        val idx = list.indexOfFirst { it.streamId == current?.streamId }
        val next = if (idx < 0) 0 else Math.floorMod(idx + delta, list.size)
        play(list[next])
    }

    /** Chamado ao abrir o app: retoma o último canal na hora e atualiza a lista em segundo plano. */
    suspend fun load() {
        configured = prefs.hasXtream
        if (!configured) {
            if (current == null) playDemo()
            return
        }
        errorMsg = null

        if ((current == null || current?.streamId == DEMO_ID) && prefs.lastStreamId != 0) {
            play(Channel(prefs.lastStreamId, 0, prefs.lastName, ""))
        }
        withContext(Dispatchers.IO) { repo.loadCache() }?.let { (c, cat) ->
            channels = c; categories = cat; syncCurrent()
        }
        try {
            val (c, cat) = repo.refresh()
            channels = c; categories = cat; syncCurrent()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (channels.isEmpty()) errorMsg = "Falha ao carregar a lista. Verifique servidor, usuário e senha."
        }
        if ((current == null || current?.streamId == DEMO_ID)) channels.firstOrNull()?.let { play(it) }
    }

    private fun syncCurrent() {
        val id = current?.streamId ?: return
        channels.firstOrNull { it.streamId == id }?.let { current = it }
    }

    fun reset() {
        player.stop(); player.clearMediaItems()
        current = null; channels = emptyList(); categories = emptyList(); errorMsg = null
        recents = emptyList(); prefs.recentsJson = "[]"
        prefs.lastStreamId = 0; prefs.lastName = ""
        repo.clearCache()
        configured = prefs.hasXtream
    }

    fun clearAll() {
        reset()
        prefs.clearXtream()
        configured = false
        playDemo()
    }

    private fun loadRecents(): List<Channel> = try {
        val a = JSONArray(prefs.recentsJson)
        List(a.length()) {
            val o = a.getJSONObject(it)
            Channel(o.getInt("id"), 0, o.getString("name"), "",
                iconUrl = o.optString("icon").ifBlank { null })
        }
    } catch (e: Exception) {
        emptyList()
    }

    private fun saveRecents() {
        val a = JSONArray()
        recents.forEach {
            a.put(JSONObject().put("id", it.streamId).put("name", it.name).put("icon", it.iconUrl ?: ""))
        }
        prefs.recentsJson = a.toString()
    }

    fun resumePlayback() {
        if (player.mediaItemCount > 0) {
            player.prepare()
            player.seekToDefaultPosition()
            player.play()
        }
    }

    fun pausePlayback() {
        if (player.mediaItemCount > 0) player.stop()
    }

    fun release() = player.release()

    companion object {
        /** 0f = prévia muda; 1f = com som. */
        const val PREVIEW_VOLUME = 1f
        const val DEMO_ID = -1
        const val DEMO_URL = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"
    }
}
