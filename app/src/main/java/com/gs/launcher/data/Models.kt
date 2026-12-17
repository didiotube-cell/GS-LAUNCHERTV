package com.gs.launcher.data

import androidx.compose.ui.graphics.Color

data class Channel(
    val streamId: Int,
    val number: Int,
    val name: String,
    val current: String,
    val categoryId: String = "",
    val iconUrl: String? = null,
    val next: String? = null,
    val progress: Float = 0.4f
)

/** Jogo da faixa "JOGOS DE HOJE". [hora] no formato HH:mm (Brasília). */
data class JogoHoje(
    val id: String,
    val hora: String,
    val aoVivo: Boolean,
    val statusTexto: String,
    val confrontos: String,
    val campeonato: String,
    val canal: String
)

data class Category(val id: String, val name: String)

data class RecentItem(
    val title: String,
    val progress: Float,
    val thumbUrl: String? = null,
    val color: Color = Color(0xFF2B3A55)
)

object SampleData {
    val recents = listOf(
        RecentItem("Vikings: Valhalla - T2:E4", 0.6f, color = Color(0xFF3A4A5E)),
        RecentItem("The Witcher", 0.4f, color = Color(0xFF4A4038)),
        RecentItem("La Casa de Papel", 0.8f, color = Color(0xFF5E2A2A)),
        RecentItem("Futebol Compacto", 0.5f, color = Color(0xFF2A5E3A)),
        RecentItem("Documentário", 0.3f, color = Color(0xFF3A3A5E))
    )
}
