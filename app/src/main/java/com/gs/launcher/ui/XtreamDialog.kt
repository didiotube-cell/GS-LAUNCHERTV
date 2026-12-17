package com.gs.launcher.ui

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.tv.material3.Text
import com.gs.launcher.data.Prefs
import com.gs.launcher.ui.components.GsFocusSurface
import com.gs.launcher.ui.theme.GsColors
import androidx.compose.material3.Text as M3Text

private fun parseXtreamUrl(raw: String): Triple<String, String, String>? {
    val u = runCatching { Uri.parse(raw.trim()) }.getOrNull() ?: return null
    val user = u.getQueryParameter("username")
    val pass = u.getQueryParameter("password")
    val host = u.host
    if (user == null || pass == null || host == null) return null
    val port = if (u.port > 0) ":${u.port}" else ""
    return Triple("${u.scheme ?: "http"}://$host$port", user, pass)
}

@Composable
fun XtreamDialog(
    prefs: Prefs,
    onSave: (server: String, user: String, pass: String) -> Unit,
    onRemove: () -> Unit,
    onDismiss: () -> Unit
) {
    var server by remember { mutableStateOf(prefs.server) }
    var user by remember { mutableStateOf(prefs.user) }
    var pass by remember { mutableStateOf(prefs.pass) }
    val first = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { first.requestFocus() } }

    val colors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color.White, unfocusedTextColor = Color.White,
        focusedBorderColor = GsColors.Gold, unfocusedBorderColor = GsColors.TextSecond,
        focusedLabelColor = GsColors.Gold, unfocusedLabelColor = GsColors.TextSecond,
        cursorColor = GsColors.Gold
    )

    Dialog(onDismissRequest = onDismiss) {
        Column(
            Modifier.width(560.dp).clip(RoundedCornerShape(20.dp)).background(Color(0xFF16161A)).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Lista Xtream Codes", color = GsColors.Gold, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text("Preencha os campos ou cole o link M3U completo (get.php?username=…&password=…) no campo Servidor.",
                color = GsColors.TextSecond, fontSize = 12.sp)
            OutlinedTextField(server, { server = it }, singleLine = true, colors = colors,
                label = { M3Text("Servidor (http://host:porta)") },
                modifier = Modifier.fillMaxWidth().focusRequester(first))
            OutlinedTextField(user, { user = it }, singleLine = true, colors = colors,
                label = { M3Text("Usuário") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(pass, { pass = it }, singleLine = true, colors = colors,
                label = { M3Text("Senha") }, modifier = Modifier.fillMaxWidth())

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GsFocusSurface(onClick = {
                    var s = server.trim(); var u = user.trim(); var p = pass.trim()
                    parseXtreamUrl(s)?.let { (a, b, c) -> s = a; u = b; p = c }
                    if (s.isNotEmpty() && !s.startsWith("http")) s = "http://$s"
                    if (s.isNotEmpty() && u.isNotEmpty() && p.isNotEmpty()) onSave(s, u, p)
                }, modifier = Modifier.weight(1f)) {
                    Text("SALVAR", color = GsColors.Gold, fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(12.dp))
                }
                GsFocusSurface(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                    Text("CANCELAR", color = GsColors.TextPrimary, modifier = Modifier.padding(12.dp))
                }
                if (prefs.hasXtream) {
                    GsFocusSurface(onClick = onRemove, modifier = Modifier.weight(1f)) {
                        Text("REMOVER", color = GsColors.Live, modifier = Modifier.padding(12.dp))
                    }
                }
            }
        }
    }
}
