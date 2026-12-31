package com.brain30.app.engine

/**
 * Tüm oyun motorlarının ortak sözleşmesi. Motorlar deterministiktir: aynı içerik ve
 * aynı hamleler her zaman aynı puanı verir. Yarım kalan oyun bu sayede hamle kaydından
 * geri yüklenir; ileride sunucu da puanı aynı yolla doğrulayabilir.
 */
interface GameEngine {
    val isFinished: Boolean
    val currentScore: Int

    /** Oyun başlangıcından beri geçen süre. Geriye gitmez, oyun bitince değişmez. */
    fun updateElapsed(seconds: Int)

    /** Hamleyi uygular; durum değiştiyse true döner. */
    fun perform(action: GameAction): Boolean
}

sealed interface GameAction {
    data class Answer(val value: Int) : GameAction
    data class SelectCell(val row: Int, val col: Int) : GameAction
    data class InputLetter(val letter: Char) : GameAction
    data object DeleteLetter : GameAction
    data class PickTile(val tileId: Int) : GameAction
    data class ReturnTile(val tileId: Int) : GameAction
    data object ClearTiles : GameAction
    data class FlipCard(val cardId: Int) : GameAction

    fun encode(): String = when (this) {
        is Answer -> "A$value"
        is SelectCell -> "S$row,$col"
        is InputLetter -> "L$letter"
        DeleteLetter -> "D"
        is PickTile -> "P$tileId"
        is ReturnTile -> "R$tileId"
        ClearTiles -> "C"
        is FlipCard -> "F$cardId"
    }

    companion object {
        fun decode(text: String): GameAction? {
            val body = text.drop(1)
            return when (text.firstOrNull()) {
                'A' -> body.toIntOrNull()?.let { Answer(it) }
                'S' -> {
                    val parts = body.split(",").mapNotNull { it.toIntOrNull() }
                    if (parts.size == 2) SelectCell(parts[0], parts[1]) else null
                }
                'L' -> body.singleOrNull()?.let { InputLetter(it) }
                'D' -> DeleteLetter
                'P' -> body.toIntOrNull()?.let { PickTile(it) }
                'R' -> body.toIntOrNull()?.let { ReturnTile(it) }
                'C' -> ClearTiles
                'F' -> body.toIntOrNull()?.let { FlipCard(it) }
                else -> null
            }
        }
    }
}
