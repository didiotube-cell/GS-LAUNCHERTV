package com.gs.launcher.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Fonte dos jogos. Para usar uma API JSON gratuita, crie outra implementação e troque em [JogosRepository.fonte]. */
interface JogosFonte {
    suspend fun carregar(): List<JogoHoje>
}

/** Jogos de hoje (17/12/2026, horário de Brasília), fixos até plugar a API. */
object JogosLocalFonte : JogosFonte {
    private fun j(id: String, h: String, vivo: Boolean, conf: String, camp: String, canal: String) =
        JogoHoje(id, h, vivo, if (vivo) "AO VIVO" else "HOJE • $h", conf, camp, canal)

    override suspend fun carregar() = listOf(
        j("1", "14:30", true, "Al-Hilal x Abha", "Liga Saudita", "GOAT / BandSports"),
        j("2", "15:00", false, "Cádiz x Sporting Gijón", "Copa do Rei", "Disney+ Premium"),
        j("3", "15:00", false, "Andorra x Tenerife", "Copa do Rei", "Disney+ Premium"),
        j("4", "16:00", false, "União de Leiria x Porto", "Taça de Portugal", "UOL Play"),
        j("5", "17:00", false, "Real Ávila x Real Madrid", "Copa do Rei", "ESPN / Disney+"),
        j("6", "17:00", false, "Fleetwood x Everton", "Copa da Liga Inglesa", "ESPN 4 / Disney+"),
        j("7", "17:00", false, "Ajax x Getafe", "Conference League", "CazéTV"),
        j("8", "17:00", false, "Panathinaikos x Brighton", "Conference League", "CazéTV"),
        j("9", "17:45", false, "Benfica x Tondela", "Taça de Portugal", "UOL Play"),
        j("10", "20:00", false, "Ceará x ABC/União", "Copa Maria Bonita", "GOAT")
    )
}

/** Carrega fora da thread principal e guarda em memória (navegar com o D-pad não recarrega nada). */
object JogosRepository {
    @Volatile var fonte: JogosFonte = JogosLocalFonte
    @Volatile private var cache: List<JogoHoje>? = null

    suspend fun hoje(forcar: Boolean = false): List<JogoHoje> {
        if (!forcar) cache?.let { return it }
        return withContext(Dispatchers.IO) {
            // ao vivo primeiro, depois por horário
            fonte.carregar().sortedWith(compareByDescending<JogoHoje> { it.aoVivo }.thenBy { it.hora })
        }.also { cache = it }
    }
}
