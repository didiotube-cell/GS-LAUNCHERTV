package com.gs.launcher.ui

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.text.InputType
import android.widget.EditText
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import com.gs.launcher.data.*
import com.gs.launcher.ui.components.GsFocusSurface
import com.gs.launcher.ui.theme.GsColors
import com.gs.launcher.util.SetupHelper
import java.io.File

private class Entry(val label: String, val action: () -> Unit)

/**
 * Aba "Personalizar". [allApps] = lista crua do AppRepository.
 * [onChanged] avisa o HomeScreen para reaplicar applyPrefs na fileira de apps.
 */
@Composable
fun PersonalizeTab(
    allApps: List<AppInfo>,
    prefs: Prefs,
    onChanged: () -> Unit,
    onSetDefault: () -> Unit,
    onXtream: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ctx = LocalContext.current
    val act = ctx as Activity
    var rev by remember { mutableIntStateOf(0) }
    var selPkg by remember { mutableStateOf<String?>(null) }
    var moving by remember { mutableStateOf(false) }
    var pickKind by remember { mutableStateOf("icon") }
    val rowState = rememberLazyListState()

    fun changed() { rev++; onChanged() }
    val visible = remember(allApps, rev) { applyPrefs(allApps, prefs) }
    val sel = visible.firstOrNull { it.packageName == selPkg } ?: visible.firstOrNull()

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val app = sel
        if (uri != null && app != null) {
            val path = saveCustomImage(ctx, uri, app.packageName, pickKind)
            if (path != null) { prefs.setCustomImage(pickKind, app.packageName, path); changed() }
        }
    }

    BackHandler(moving) { moving = false }

    fun move(d: Int) {
        val pkgs = visible.map { it.packageName }.toMutableList()
        val i = pkgs.indexOf(sel?.packageName)
        val j = i + d
        if (i < 0 || j !in pkgs.indices) return
        java.util.Collections.swap(pkgs, i, j)
        prefs.order = pkgs
        changed()
        // mantém o app em movimento visível na fileira
        // (rowState é atualizado após a recomposição)
    }
    LaunchedEffect(sel?.packageName, rev) {
        val i = visible.indexOfFirst { it.packageName == sel?.packageName }
        if (i >= 0) runCatching { rowState.animateScrollToItem(i) }
    }

    fun ask(title: String, cur: String, hint: String, onOk: (String) -> Unit) {
        val et = EditText(act).apply { setText(cur); setSelection(cur.length); this.hint = hint; inputType = InputType.TYPE_CLASS_TEXT }
        AlertDialog.Builder(act).setTitle(title).setView(et)
            .setPositiveButton("Salvar") { _, _ -> onOk(et.text.toString()) }
            .setNegativeButton("Cancelar", null).show()
    }

    fun hiddenDialog() {
        val hid = allApps.filter { it.packageName in prefs.hidden }
        if (hid.isEmpty()) {
            AlertDialog.Builder(act).setTitle("Apps ocultos").setMessage("Nenhum app oculto.")
                .setPositiveButton("OK", null).show(); return
        }
        val checked = BooleanArray(hid.size) { true }
        AlertDialog.Builder(act).setTitle("Apps ocultos (desmarque para mostrar)")
            .setMultiChoiceItems(hid.map { prefs.appName(it.packageName) ?: it.label }.toTypedArray(), checked) { _, i, c -> checked[i] = c }
            .setPositiveButton("Salvar") { _, _ ->
                prefs.hidden = prefs.hidden - hid.filterIndexed { i, _ -> !checked[i] }.map { it.packageName }.toSet()
                changed()
            }.setNegativeButton("Cancelar", null).show()
    }

    val xtream = Entry("Lista Xtream Codes...") { onXtream() }
    val entries: List<Entry> = if (sel == null) listOf(xtream, Entry("Fechar") { moving = false; onClose() }) else listOf(
        xtream,
        Entry("Imagem do ícone...") { pickKind = "icon"; picker.launch(arrayOf("image/*")) },
        Entry("Banner (foto ou vídeo)...") { pickKind = "banner"; picker.launch(arrayOf("image/*", "video/*")) },
        Entry("Renomear app...") { ask("Renomear app", prefs.appName(sel.packageName) ?: sel.label, "Nome") { prefs.setAppText('n', sel.packageName, it); changed() } },
        Entry("Descrição do app...") { ask("Descrição do app", sel.description, "Descrição") { prefs.setAppText('d', sel.packageName, it); changed() } },
        Entry("Texto pequeno acima do nome...") { ask("Texto acima do nome", sel.topText, "Ex.: NOVO") { prefs.setAppText('t', sel.packageName, it); changed() } },
        Entry("Ocultar este app da tela") { prefs.hidden = prefs.hidden + sel.packageName; selPkg = null; changed() },
        Entry("Desinstalar este app...") { uninstallApp(act, sel) },
        Entry("Apps ocultos... (${prefs.hidden.size})") { hiddenDialog() },
        Entry(if (moving) "Mover este app: ◀ ▶ move, OK confirma" else "Mover este app (você vê ele andando)...") { moving = !moving },
        Entry("Fundo animado: ${if (prefs.animatedBg) "ligado" else "desligado"}") { prefs.animatedBg = !prefs.animatedBg; changed() },
        Entry("Iniciar com a TV: ${if (prefs.startOnBoot) "ligado" else "desligado"}") { prefs.startOnBoot = !prefs.startOnBoot; changed() },
        Entry("Definir como launcher padrão") { onSetDefault() },
        Entry("Permissões do app...") { SetupHelper.openAppPermissions(ctx, sel.packageName) },
        Entry("Fechar") { moving = false; onClose() }
    )

    Column(
        modifier.fillMaxSize().onPreviewKeyEvent { ev ->
            if (!moving || ev.type != KeyEventType.KeyDown) false
            else when (ev.key) {
                Key.DirectionLeft -> { move(-1); true }
                Key.DirectionRight -> { move(1); true }
                Key.DirectionCenter, Key.Enter -> { moving = false; true }
                else -> false
            }
        },
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("PERSONALIZAR  •  ${sel?.label ?: "nenhum app"}", color = GsColors.Gold, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        if (sel != null && sel.description.isNotBlank())
            Text(sel.description, color = GsColors.TextSecond, fontSize = 12.sp, maxLines = 1)

        LazyRow(state = rowState, horizontalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(horizontal = 4.dp)) {
            items(visible, key = { it.packageName }) { a ->
                val on = a.packageName == sel?.packageName
                GsFocusSurface(onClick = { selPkg = a.packageName; moving = false }, shape = RoundedCornerShape(10.dp)) {
                    Text(
                        (if (on && moving) "◀ ${a.label} ▶" else a.label),
                        color = if (on) GsColors.Gold else GsColors.TextPrimary, fontSize = 13.sp,
                        fontWeight = if (on) FontWeight.Bold else FontWeight.Normal, maxLines = 1,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
            items(entries) { e ->
                GsFocusSurface(onClick = e.action, modifier = Modifier.fillMaxWidth(0.6f), shape = RoundedCornerShape(10.dp)) {
                    Text(e.label, color = GsColors.TextPrimary, fontSize = 15.sp, maxLines = 1,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp))
                }
            }
        }
    }
}

/** Copia a imagem (ou um quadro do vídeo) para o armazenamento do app e devolve o caminho. */
private fun saveCustomImage(ctx: Context, uri: Uri, pkg: String, kind: String): String? = runCatching {
    val isVideo = ctx.contentResolver.getType(uri)?.startsWith("video") == true
    val bmp: Bitmap = if (isVideo) {
        val r = MediaMetadataRetriever()
        r.setDataSource(ctx, uri)
        val f = r.getFrameAtTime(1_000_000) ?: r.getFrameAtTime(0)
        r.release(); f!!
    } else ctx.contentResolver.openInputStream(uri)!!.use { BitmapFactory.decodeStream(it) }!!
    val max = if (kind == "banner") 640 else 256
    val sc = minOf(1f, max / maxOf(bmp.width, bmp.height).toFloat())
    val out = if (sc < 1f) Bitmap.createScaledBitmap(bmp, (bmp.width * sc).toInt(), (bmp.height * sc).toInt(), true) else bmp
    val f = File(File(ctx.filesDir, "custom").apply { mkdirs() }, "${pkg}_$kind.jpg")
    f.outputStream().use { out.compress(Bitmap.CompressFormat.JPEG, 88, it) }
    f.absolutePath
}.getOrNull()
