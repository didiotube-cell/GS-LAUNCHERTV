package com.gs.launcher.data

/** Estado de um jogo na programação. */
sealed class GameStatus {
    /** Em andamento. [period] ex.: "1º Tempo", [minute] ex.: "28'" */
    data class Live(val period: String, val minute: String, val homeScore: Int, val awayScore: Int) : GameStatus()
    /** Ainda vai acontecer hoje. [time] ex.: "18:30" */
    data class Upcoming(val time: String) : GameStatus()
    object Finished : GameStatus()
}

data class Game(
    val id: String,
    val home: String,
    val away: String,
    val competition: String,   // ex.: "La Liga • Rodada 12"
    val channel: String,       // nome do canal (deve bater com Channel.name para abrir ao clicar)
    val status: GameStatus
)

/** Fonte de dados dos jogos. Para plugar uma API, troque só a implementação de [today]. */
interface GamesRepository {
    suspend fun today(): List<Game>
}

/** Dados de exemplo (substitua por chamada de API depois). */
class SampleGamesRepository : GamesRepository {
    override suspend fun today(): List<Game> = SAMPLE

    companion object {
        val SAMPLE = listOf(
            Game("1", "BARCELONA", "REAL MADRID", "La Liga • El Clásico", "GS Esportes HD",
                GameStatus.Live("1º Tempo", "28'", 1, 0)),
            Game("2", "FLAMENGO", "PALMEIRAS", "Brasileirão Série A", "GS Esportes 2 HD",
                GameStatus.Live("2º Tempo", "63'", 2, 2)),
            Game("3", "MANCHESTER CITY", "LIVERPOOL", "Premier League", "GS Esportes 3 HD",
                GameStatus.Upcoming("18:30")),
            Game("4", "PSG", "MARSEILLE", "Ligue 1", "GS Esportes HD",
                GameStatus.Upcoming("20:00")),
            Game("5", "INTER", "MILAN", "Serie A • Derby della Madonnina", "GS Esportes 2 HD",
                GameStatus.Upcoming("21:45"))
        )
    }
}
