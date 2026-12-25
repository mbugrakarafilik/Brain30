package com.brain30.app.game.wordrush

import kotlin.random.Random

data class WordRushItem(
    val id: Int,
    val targetWord: String,
    val hintCategory: String,
    val scrambledLetters: List<Char>
)

enum class WordRushStatus {
    IDLE,
    PLAYING,
    FINISHED
}

data class LetterTile(
    val id: Int,
    val char: Char
) {
    val text: String
        get() = char.toString()
}

data class WordRushState(
    val words: List<WordRushItem> = emptyList(),
    val currentWordIndex: Int = 0,
    val availableLetters: List<LetterTile> = emptyList(),
    val selectedLetters: List<LetterTile> = emptyList(),
    val score: Int = 0,
    val correctWordsCount: Int = 0,
    val totalWords: Int = 5,
    val timeElapsedSeconds: Int = 0,
    val status: WordRushStatus = WordRushStatus.IDLE,
    val isWrongAttempt: Boolean = false
) {
    val currentItem: WordRushItem?
        get() = words.getOrNull(currentWordIndex)

    val currentTypedString: String
        get() = selectedLetters.map { it.char }.joinToString("")
}

class WordRushEngine(
    private val random: Random
) {
    constructor() : this(Random)
    var state: WordRushState = WordRushState()
        private set

    fun startNewGame(count: Int = 5): WordRushState {
        val wordBank = getWordBank().shuffled(random).take(count)
        val items = wordBank.mapIndexed { index, pair ->
            val word = pair.first.uppercase()
            val category = pair.second
            var scrambled = word.toList().shuffled(random)
            // Ensure scrambled is not identical to target word if length > 2
            var attempts = 0
            while (scrambled.joinToString("") == word && word.length > 2 && attempts < 10) {
                scrambled = word.toList().shuffled(random)
                attempts++
            }
            WordRushItem(
                id = index + 1,
                targetWord = word,
                hintCategory = category,
                scrambledLetters = scrambled
            )
        }

        val firstItem = items.firstOrNull()
        val initialAvailable = firstItem?.scrambledLetters?.mapIndexed { idx, char ->
            LetterTile(id = idx, char = char)
        } ?: emptyList()

        state = WordRushState(
            words = items,
            currentWordIndex = 0,
            availableLetters = initialAvailable,
            selectedLetters = emptyList(),
            score = 0,
            correctWordsCount = 0,
            totalWords = count,
            timeElapsedSeconds = 0,
            status = WordRushStatus.PLAYING,
            isWrongAttempt = false
        )
        return state
    }

    fun selectAvailableLetter(tile: LetterTile): WordRushState {
        if (state.status != WordRushStatus.PLAYING) return state
        if (!state.availableLetters.contains(tile)) return state

        val newAvailable = state.availableLetters.filter { it.id != tile.id }
        val newSelected = state.selectedLetters + tile

        state = state.copy(
            availableLetters = newAvailable,
            selectedLetters = newSelected,
            isWrongAttempt = false
        )

        // Auto-check when all letters are placed
        val targetLength = state.currentItem?.targetWord?.length ?: 0
        if (newSelected.size == targetLength) {
            submitCurrentWord()
        }

        return state
    }

    fun removeSelectedLetter(tile: LetterTile): WordRushState {
        if (state.status != WordRushStatus.PLAYING) return state
        if (!state.selectedLetters.contains(tile)) return state

        val newSelected = state.selectedLetters.filter { it.id != tile.id }
        val newAvailable = state.availableLetters + tile

        state = state.copy(
            availableLetters = newAvailable,
            selectedLetters = newSelected,
            isWrongAttempt = false
        )
        return state
    }

    fun shuffleAvailableLetters(): WordRushState {
        if (state.status != WordRushStatus.PLAYING) return state
        state = state.copy(availableLetters = state.availableLetters.shuffled(random))
        return state
    }

    fun clearSelectedLetters(): WordRushState {
        if (state.status != WordRushStatus.PLAYING) return state
        val allTiles = state.selectedLetters + state.availableLetters
        state = state.copy(
            availableLetters = allTiles,
            selectedLetters = emptyList(),
            isWrongAttempt = false
        )
        return state
    }

    fun submitCurrentWord(): Boolean {
        val current = state.currentItem ?: return false
        val typed = state.currentTypedString

        if (typed == current.targetWord) {
            val nextIndex = state.currentWordIndex + 1
            val newCorrect = state.correctWordsCount + 1
            val points = 100 + maxOf(0, 40 - state.timeElapsedSeconds)
            val newScore = state.score + points
            val isFinished = nextIndex >= state.totalWords

            val nextItem = state.words.getOrNull(nextIndex)
            val nextAvailable = nextItem?.scrambledLetters?.mapIndexed { idx, char ->
                LetterTile(id = idx, char = char)
            } ?: emptyList()

            state = state.copy(
                currentWordIndex = if (isFinished) state.currentWordIndex else nextIndex,
                availableLetters = nextAvailable,
                selectedLetters = emptyList(),
                score = newScore,
                correctWordsCount = newCorrect,
                status = if (isFinished) WordRushStatus.FINISHED else WordRushStatus.PLAYING,
                isWrongAttempt = false
            )
            return true
        } else {
            state = state.copy(isWrongAttempt = true)
            return false
        }
    }

    fun onTickSecond(): WordRushState {
        if (state.status == WordRushStatus.PLAYING) {
            state = state.copy(timeElapsedSeconds = state.timeElapsedSeconds + 1)
        }
        return state
    }

    private fun getWordBank(): List<Pair<String, String>> {
        return listOf(
            Pair("KALEM", "Yazı Aracı"),
            Pair("LİMON", "Sarı Meyve"),
            Pair("GÜNEŞ", "Işık Kaynağı"),
            Pair("KİTAP", "Basılı Eser"),
            Pair("DENİZ", "Mavi Sular"),
            Pair("ORMAN", "Ağaçlık Alan"),
            Pair("RÜZGAR", "Doğal Esinti"),
            Pair("BULUT", "Gökyüzü Büyüsü"),
            Pair("YILDIZ", "Gece Işığı"),
            Pair("KAPLAN", "Yırtıcı Hayvan"),
            Pair("KAHVE", "Sıcak İçecek"),
            Pair("BAHÇE", "Yeşil Alan")
        )
    }
}
