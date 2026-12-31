package com.brain30.app.play

import com.brain30.app.content.DailyContent
import com.brain30.app.engine.GameAction
import com.brain30.app.engine.GameEngine
import com.brain30.app.engine.GameType
import com.brain30.app.game.pairmatch.PairMatchEngine
import com.brain30.app.game.pairmatch.PairMatchState
import com.brain30.app.game.speedmath.SpeedMathEngine
import com.brain30.app.game.speedmath.SpeedMathState
import com.brain30.app.game.squarefill.SquareFillEngine
import com.brain30.app.game.squarefill.SquareFillState
import com.brain30.app.game.wordrush.WordRushEngine
import com.brain30.app.game.wordrush.WordRushState

/** Açık olan oyun. Yalnızca gameType'a karşılık gelen durum doludur. */
data class PlayState(
    val dayNumber: Int,
    val gameType: GameType,
    val speedMath: SpeedMathState? = null,
    val squareFill: SquareFillState? = null,
    val wordRush: WordRushState? = null,
    val pairMatch: PairMatchState? = null
)

/** Oynanan tek bir oyun: motoru, kayıttaki hamlelerden kurar ve yeni hamleleri kayda ekler. */
class GameSession(record: PlayRecord, content: DailyContent) {

    var record: PlayRecord = record
        private set

    private val engine: GameEngine = when (record.key.gameType) {
        GameType.SPEED_MATH -> SpeedMathEngine().apply { startNewGame(content.mathQuestions) }
        GameType.SQUARE_FILL -> SquareFillEngine().apply { startNewGame(content.crosswordWords) }
        GameType.WORD_RUSH -> WordRushEngine().apply { startNewGame(content.rushWords) }
        GameType.PAIR_MATCH -> PairMatchEngine().apply { startNewGame(content.cards) }
    }

    init {
        replay(record.actionLog)
    }

    val isShowingMismatch: Boolean
        get() = (engine as? PairMatchEngine)?.state?.isProcessingMismatch == true

    fun hideMismatch() {
        (engine as? PairMatchEngine)?.clearMismatch()
    }

    /** Yalnızca görünümü değiştirir, hamle sayılmaz. */
    fun shuffleTiles() {
        (engine as? WordRushEngine)?.shuffleAvailableLetters()
    }

    fun updateElapsed(nowMs: Long) = engine.updateElapsed(elapsedSeconds(nowMs))

    /** Hamleyi uygular. true dönerse [record] değişmiştir ve kaydedilmelidir. */
    fun perform(action: GameAction, nowMs: Long): Boolean {
        if (engine.isFinished) return false

        val seconds = elapsedSeconds(nowMs)
        engine.updateElapsed(seconds)
        if (!engine.perform(action)) return false

        val entry = "$seconds ${action.encode()}"
        record = record.copy(
            actionLog = if (record.actionLog.isEmpty()) entry else "${record.actionLog};$entry",
            finishedAtMs = if (engine.isFinished) nowMs else null,
            score = if (engine.isFinished) engine.currentScore else null
        )
        return true
    }

    fun toPlayState(): PlayState = PlayState(
        dayNumber = record.key.dayNumber,
        gameType = record.key.gameType,
        speedMath = (engine as? SpeedMathEngine)?.state,
        squareFill = (engine as? SquareFillEngine)?.state,
        wordRush = (engine as? WordRushEngine)?.state,
        pairMatch = (engine as? PairMatchEngine)?.state
    )

    private fun elapsedSeconds(nowMs: Long): Int =
        ((nowMs - record.startedAtMs) / 1000).coerceIn(0L, Int.MAX_VALUE.toLong()).toInt()

    private fun replay(actionLog: String) {
        for (entry in actionLog.split(";")) {
            val seconds = entry.substringBefore(" ").toIntOrNull() ?: continue
            val action = GameAction.decode(entry.substringAfter(" ")) ?: continue
            engine.updateElapsed(seconds)
            engine.perform(action)
            // Oynarken yanlış çift kapanmadan yeni kart açılamaz.
            hideMismatch()
        }
    }
}
