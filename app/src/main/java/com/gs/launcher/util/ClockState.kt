package com.gs.launcher.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import kotlinx.coroutines.delay
import java.util.Calendar

data class ClockState(val date: String, val time: String)

private val DIAS = arrayOf("Dom", "Seg", "Ter", "Qua", "Qui", "Sex", "Sáb")
private val MESES = arrayOf("Jan", "Fev", "Mar", "Abr", "Mai", "Jun", "Jul", "Ago", "Set", "Out", "Nov", "Dez")

private fun now(): ClockState {
    val c = Calendar.getInstance()
    val date = "${DIAS[c.get(Calendar.DAY_OF_WEEK) - 1]}, ${c.get(Calendar.DAY_OF_MONTH)} de ${MESES[c.get(Calendar.MONTH)]}"
    val time = "%02d:%02d".format(c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE))
    return ClockState(date, time)
}

@Composable
fun rememberClock(): ClockState {
    val state: State<ClockState> = produceState(initialValue = now()) {
        while (true) {
            value = now()
            delay(1000L)
        }
    }
    return state.value
}
