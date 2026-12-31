package com.brain30.app.store

import com.brain30.app.content.DailyContentProvider
import com.brain30.app.content.GeneratedContentProvider
import com.brain30.app.engine.GameAction
import com.brain30.app.engine.GameEngine
import com.brain30.app.engine.GameType
import com.brain30.app.engine.SeasonEngine
import com.brain30.app.engine.SeasonState
import com.brain30.app.game.pairmatch.PairMatchEngine
import com.brain30.app.game.pairmatch.PairMatchState
import com.brain30.app.game.speedmath.SpeedMathEngine
import com.brain30.app.game.speedmath.SpeedMathState
import com.brain30.app.game.squarefill.SquareFillEngine
import com.brain30.app.game.squarefill.SquareFillState
import com.brain30.app.game.wordrush.WordRushEngine
import com.brain30.app.game.wordrush.WordRushState
import com.brain30.app.profile.PlayerProfile
import com.brain30.app.profile.PlayerProfileRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate

data class AppState(
    val isLoading: Boolean = true,
    val profile: PlayerProfile = PlayerProfile(),
    val season: SeasonState? = null,
    /** null ise panel gösterilir. */
    val play: PlayState? = null
)

/** Açık olan oyun. Yalnızca gameType'a karşılık gelen durum doludur. */
data class PlayState(
    val dayNumber: Int,
    val gameType: GameType,
    val speedMath: SpeedMathState? = null,
    val squareFill: SquareFillState? = null,
    val wordRush: WordRushState? = null,
    val pairMatch: PairMatchState? = null
)

/** Swift tarafının state akışını dinlemeyi bırakabilmesi için. */
class StoreSubscription internal constructor(private val job: Job) {
    fun cancel() = job.cancel()
}

/**
 * Uygulamanın tüm akışı: profil, sezon, günün oyunları ve kayıt.
 * Ekranlar yalnızca [state]'i çizer ve buradaki fonksiyonları çağırır.
 * [scope] tek iş parçacıklı (Main) olmalıdır.
 */
class Brain30Store(
    private val repository: PlayerProfileRepository,
    private val scope: CoroutineScope,
    private val contentProvider: DailyContentProvider = GeneratedContentProvider(),
    private val nowMs: () -> Long = { Clock.System.now().toEpochMilliseconds() },
    private val today: () -> LocalDate = { SeasonEngine.getCurrentToday() }
) {
    private class ActivePlay(var record: PlayRecord, val engine: GameEngine)

    private val _state = MutableStateFlow(AppState())
    val state: StateFlow<AppState> = _state.asStateFlow()

    private var isLoaded = false
    private var profile = PlayerProfile()
    private val records = mutableMapOf<PlayKey, PlayRecord>()
    private var active: ActivePlay? = null

    init {
        scope.launch {
            repository.loadRecords().forEach { records[it.key] = it }
            repository.playerProfileFlow.collect {
                profile = it
                isLoaded = true
                publish()
            }
        }
        // Süre ve gece yarısı geçişi yalnızca ekran dinlerken güncellenir.
        scope.launch {
            _state.subscriptionCount.map { it > 0 }.distinctUntilChanged().collectLatest { isObserved ->
                while (isObserved) {
                    if (isLoaded) {
                        updateElapsed()
                        publish()
                    }
                    delay(1000L)
                }
            }
        }
    }

    fun watch(onChange: (AppState) -> Unit): StoreSubscription =
        StoreSubscription(scope.launch { state.collect { onChange(it) } })

    // region Profil

    fun savePlayerName(name: String) {
        scope.launch { repository.savePlayerName(name) }
    }

    fun updateProfile(name: String, slogan: String) {
        scope.launch { repository.updateProfile(name, slogan) }
    }

    // endregion

    // region Gün akışı

    /** Günün sıradaki bitmemiş oyununu açar; yarım kalan oyun kaldığı yerden sürer. */
    fun openDay(dayNumber: Int) {
        val date = today()
        if (!isLoaded || active != null || dayNumber !in 1..date.dayOfMonth) return
        openNextGame(SeasonEngine.getSeasonKey(date.year, date.monthNumber), dayNumber)
    }

    /** Biten oyundan sonrakine geçer; gün bittiyse panele döner. */
    fun continueToNextGame() {
        val key = active?.takeIf { it.record.isFinished }?.record?.key ?: return
        openNextGame(key.seasonKey, key.dayNumber)
    }

    /** Panele döner. Hak geri verilmez, başlamış oyunun süresi işlemeye devam eder. */
    fun closeDay() {
        active = null
        publish()
    }

    private fun openNextGame(seasonKey: String, dayNumber: Int) {
        val key = GameType.entries
            .map { PlayKey(seasonKey, dayNumber, it) }
            .firstOrNull { records[it]?.isFinished != true }

        active = key?.let {
            val record = records[it] ?: PlayRecord(key = it, startedAtMs = nowMs()).also(::save)
            ActivePlay(record, restoreEngine(record))
        }
        updateElapsed()
        publish()
    }

    // endregion

    // region Hamleler

    fun submitAnswer(answer: Int) = perform(GameAction.Answer(answer))

    fun selectCell(row: Int, col: Int) = perform(GameAction.SelectCell(row, col))

    fun inputLetter(letter: String) {
        letter.singleOrNull()?.let { perform(GameAction.InputLetter(it)) }
    }

    fun deleteLetter() = perform(GameAction.DeleteLetter)

    fun pickTile(tileId: Int) = perform(GameAction.PickTile(tileId))

    fun returnTile(tileId: Int) = perform(GameAction.ReturnTile(tileId))

    fun clearTiles() = perform(GameAction.ClearTiles)

    /** Yalnızca görünümü değiştirir, hamle sayılmaz. */
    fun shuffleTiles() {
        (active?.engine as? WordRushEngine)?.shuffleAvailableLetters()
        publish()
    }

    fun flipCard(cardId: Int) = perform(GameAction.FlipCard(cardId))

    private fun perform(action: GameAction) {
        val play = active ?: return
        if (play.engine.isFinished) return

        val seconds = elapsedSeconds(play.record)
        play.engine.updateElapsed(seconds)
        if (play.engine.perform(action)) {
            val entry = "$seconds ${action.encode()}"
            val log = play.record.actionLog
            play.record = play.record.copy(
                actionLog = if (log.isEmpty()) entry else "$log;$entry",
                finishedAtMs = if (play.engine.isFinished) nowMs() else null,
                score = if (play.engine.isFinished) play.engine.currentScore else null
            )
            save(play.record)

            val engine = play.engine
            if (engine is PairMatchEngine && engine.state.isProcessingMismatch) {
                scope.launch {
                    delay(MISMATCH_VISIBLE_MS)
                    engine.clearMismatch()
                    publish()
                }
            }
        }
        publish()
    }

    // endregion

    private fun save(record: PlayRecord) {
        records[record.key] = record
        scope.launch { repository.saveRecord(record) }
    }

    private fun elapsedSeconds(record: PlayRecord): Int =
        ((nowMs() - record.startedAtMs) / 1000).coerceIn(0L, Int.MAX_VALUE.toLong()).toInt()

    private fun updateElapsed() {
        active?.let { it.engine.updateElapsed(elapsedSeconds(it.record)) }
    }

    private fun restoreEngine(record: PlayRecord): GameEngine {
        val content = contentProvider.getContent(record.key.seasonKey, record.key.dayNumber)
        val engine: GameEngine = when (record.key.gameType) {
            GameType.SPEED_MATH -> SpeedMathEngine().apply { startNewGame(content.mathQuestions) }
            GameType.SQUARE_FILL -> SquareFillEngine().apply { startNewGame(content.crosswordWords) }
            GameType.WORD_RUSH -> WordRushEngine().apply { startNewGame(content.rushWords) }
            GameType.PAIR_MATCH -> PairMatchEngine().apply { startNewGame(content.cards) }
        }
        for (entry in record.actionLog.split(";")) {
            val seconds = entry.substringBefore(" ").toIntOrNull() ?: continue
            val action = GameAction.decode(entry.substringAfter(" ")) ?: continue
            engine.updateElapsed(seconds)
            engine.perform(action)
            // Oynarken yanlış çift kapanmadan yeni kart açılamaz.
            (engine as? PairMatchEngine)?.clearMismatch()
        }
        return engine
    }

    private fun publish() {
        if (!isLoaded) return
        val date = today()
        val seasonKey = SeasonEngine.getSeasonKey(date.year, date.monthNumber)
        val gameScores = records.values
            .filter { it.key.seasonKey == seasonKey && it.isFinished }
            .groupBy { it.key.dayNumber }
            .mapValues { (_, dayRecords) -> dayRecords.associate { it.key.gameType to (it.score ?: 0) } }

        _state.value = AppState(
            isLoading = false,
            profile = profile.copy(totalScore = records.values.sumOf { it.score ?: 0 }),
            season = SeasonEngine.generateSeasonState(today = date, gameScores = gameScores),
            play = active?.let { play ->
                PlayState(
                    dayNumber = play.record.key.dayNumber,
                    gameType = play.record.key.gameType,
                    speedMath = (play.engine as? SpeedMathEngine)?.state,
                    squareFill = (play.engine as? SquareFillEngine)?.state,
                    wordRush = (play.engine as? WordRushEngine)?.state,
                    pairMatch = (play.engine as? PairMatchEngine)?.state
                )
            }
        )
    }

    private companion object {
        const val MISMATCH_VISIBLE_MS = 800L
    }
}
