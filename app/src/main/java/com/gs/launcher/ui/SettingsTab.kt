package com.gs.launcher.ui

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.tv.material3.Text
import com.gs.launcher.ui.components.GsFocusSurface
import com.gs.launcher.ui.theme.GsColors
import com.gs.launcher.util.SetupHelper

@Composable
fun SettingsTab(
    onSetDefault: () -> Unit,
    onEnableAccessibility: () -> Unit,
    onOpenAndroidSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ctx = LocalContext.current
    var tick by remember { mutableIntStateOf(0) }
    LifecycleResumeEffect(Unit) { tick++; onPauseOrDispose { } }
    val isDefault = remember(tick) { SetupHelper.isDefaultLauncher(ctx) }
    val accOn = remember(tick) { SetupHelper.isAccessibilityEnabled(ctx) }

    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SettingRow("Launcher padrão", "Abrir o Gslauncher sempre que a TV ligar ou voltar para o início.",
            isDefault, "DEFINIR COMO PADRÃO", onSetDefault)
        SettingRow("Botão Home (Acessibilidade)",
            "O botão Home do controle abre o Gslauncher, mesmo com o launcher original da TV.",
            accOn, "ATIVAR SERVIÇO", onEnableAccessibility)
        SettingRow("Configurações do Android", "Rede, vídeo, som e outros ajustes do sistema.",
            null, "ABRIR", onOpenAndroidSettings)
        Text("Dica: para ativar a acessibilidade sem abrir menus, rode uma vez no PC:\n" +
            "adb shell pm grant com.gs.launcher android.permission.WRITE_SECURE_SETTINGS",
            color = GsColors.TextSecond, fontSize = 13.sp)
    }
}

@Composable
private fun SettingRow(title: String, desc: String, active: Boolean?, action: String, onClick: () -> Unit) {
    GsFocusSurface(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, color = GsColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(desc, color = GsColors.TextSecond, fontSize = 14.sp)
            }
            if (active != null) {
                Text(if (active) "ATIVO" else "INATIVO",
                    color = if (active) Color(0xFF4CAF50) else GsColors.TextSecond,
                    fontSize = 14.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp))
            }
            Text(action, color = GsColors.Gold, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
    }
}
