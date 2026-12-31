package com.brain30.app.presentation

import com.brain30.app.content.DailyContentProvider
import com.brain30.app.engine.GameAction
import com.brain30.app.engine.GameType
import com.brain30.app.engine.SeasonEngine
import com.brain30.app.play.GameSession
import com.brain30.app.play.PlayKey
import com.brain30.app.play.PlayRecord
import com.brain30.app.play.PlayRecordRepository
import com.brain30.app.play.PlayState
import com.brain30.app.time.TimeProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

data class DayPlayUiState(
    /** Oyun hazırlanana kadar null. */
    val play: PlayState? = null,
    /** true olunca ekran kapanmalıdır: gün bitti ya da bu gün oynanamaz. */
    val isClosed: Boolean = false
)

/**
 * Bir günün 4 oyununu sırayla oynatır. Oyun açıldığı anda hak kullanılmış sayılır;
 * yarım kalan oyun kaldığı yerden sürer ve süresi arada işlemeye devam eder.
 */
class DayPlayViewModel(
    private val seasonKey: String,
    private val dayNumber: Int,
    private val playRecordRepository: PlayRecordRepository,
    private val contentProvider: DailyContentProvider,
    private val timeProvider: TimeProvider,
    scope: CoroutineScope
) : BaseViewModel(scope) {

    private val _state = MutableStateFlow(DayPlayUiState())
    val state: StateFlow<DayPlayUiState> = _state.asStateFlow()

    private var session: GameSession? = null

    init {
        scope.launch {
            playRecordRepository.records.filterNotNull().first()
            if (isPlayable()) openNextGame() else close()
        }
        // Süre yalnızca ekran dinlerken güncellenir.
        scope.launch {
            _state.subscriptionCount.map { it > 0 }.distinctUntilChanged().collectLatest { isObserved ->
                while (isObserved) {
                    session?.updateElapsed(timeProvider.nowMs())
                    publish()
                    delay(1000L)
                }
            }
        }
    }

    /** Biten oyundan sonrakine geçer; gün bittiyse ekranı kapatır. */
    fun continueToNextGame() {
        if (session?.record?.isFinished == true) openNextGame()
    }

    fun submitAnswer(answer: Int) = perform(GameAction.Answer(answer))

    fun selectCell(row: Int, col: Int) = perform(GameAction.SelectCell(row, col))

    fun inputLetter(letter: String) {
        letter.singleOrNull()?.let { perform(GameAction.InputLetter(it)) }
    }

    fun deleteLetter() = perform(GameAction.DeleteLetter)

    fun pickTile(tileId: Int) = perform(GameAction.PickTile(tileId))

    fun returnTile(tileId: Int) = perform(GameAction.ReturnTile(tileId))

    fun clearTiles() = perform(GameAction.ClearTiles)

    fun shuffleTiles() {
        session?.shuffleTiles()
        publish()
    }

    fun flipCard(cardId: Int) = perform(GameAction.FlipCard(cardId))

    private fun perform(action: GameAction) {
        val current = session ?: return
        if (current.perform(action, timeProvider.nowMs())) {
            playRecordRepository.save(current.record)
            if (current.isShowingMismatch) {
                scope.launch {
                    delay(MISMATCH_VISIBLE_MS)
                    current.hideMismatch()
                    publish()
                }
            }
        }
        publish()
    }

    /** Yalnızca içinde bulunulan ayın bugüne kadarki günleri açılabilir. */
    private fun isPlayable(): Boolean {
        val today = timeProvider.today()
        return seasonKey == SeasonEngine.getSeasonKey(today.year, today.monthNumber) &&
            dayNumber in 1..today.dayOfMonth
    }

    private fun openNextGame() {
        val records = playRecordRepository.records.value.orEmpty()
        val key = GameType.entries
            .map { PlayKey(seasonKey, dayNumber, it) }
            .firstOrNull { records[it]?.isFinished != true }
            ?: return close()

        val record = records[key]
            ?: PlayRecord(key = key, startedAtMs = timeProvider.nowMs()).also(playRecordRepository::save)

        session = GameSession(record, contentProvider.getContent(seasonKey, dayNumber))
            .also { it.updateElapsed(timeProvider.nowMs()) }
        publish()
    }

    private fun publish() {
        val current = session ?: return
        _state.value = DayPlayUiState(play = current.toPlayState())
    }

    private fun close() {
        session = null
        _state.value = DayPlayUiState(isClosed = true)
    }

    private companion object {
        const val MISMATCH_VISIBLE_MS = 800L
    }
}
