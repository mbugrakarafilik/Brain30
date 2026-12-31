package com.brain30.app.content

import com.brain30.app.engine.GameType
import com.brain30.app.game.pairmatch.CardItem
import com.brain30.app.game.squarefill.WordPlacement
import com.brain30.app.game.wordrush.WordRushItem

/** Sunucu gelene kadar aylık seti tarihten üretir: aynı gün, her cihazda aynı içerik. */
class GeneratedContentProvider : DailyContentProvider {

    override fun getContent(seasonKey: String, dayNumber: Int): DailyContent {
        val seasonSeed = seasonKey.filter { it.isDigit() }.toLong()
        fun randomFor(gameType: GameType) =
            StableRandom((seasonSeed * 100 + dayNumber) * 10 + gameType.ordinal)

        return DailyContent(
            mathQuestions = MathQuestionGenerator(randomFor(GameType.SPEED_MATH)).generateQuestions(15),
            crosswordWords = CROSSWORDS[((seasonSeed + dayNumber) % CROSSWORDS.size).toInt()],
            rushWords = rushWords(seasonSeed, dayNumber, randomFor(GameType.WORD_RUSH)),
            cards = EMOJIS
                .flatMapIndexed { pairId, emoji ->
                    listOf(
                        CardItem(id = pairId * 2 + 1, pairId = pairId, emoji = emoji),
                        CardItem(id = pairId * 2 + 2, pairId = pairId, emoji = emoji)
                    )
                }
                .shuffled(randomFor(GameType.PAIR_MATCH))
        )
    }

    /** Kelimeler ay boyunca sırayla dağıtılır; böylece tekrarlar olabildiğince seyrek olur. */
    private fun rushWords(seasonSeed: Long, dayNumber: Int, random: StableRandom): List<WordRushItem> {
        val seasonOrder = WORD_BANK.shuffled(StableRandom(seasonSeed))
        return (0 until WORDS_PER_DAY).map { index ->
            val (word, category) = seasonOrder[((dayNumber - 1) * WORDS_PER_DAY + index) % seasonOrder.size]
            var scrambled = word.toList().shuffled(random)
            while (scrambled.joinToString("") == word) {
                scrambled = word.toList().shuffled(random)
            }
            WordRushItem(
                id = index + 1,
                targetWord = word,
                hintCategory = category,
                scrambledLetters = scrambled
            )
        }
    }

    private companion object {
        const val WORDS_PER_DAY = 5

        val EMOJIS = listOf("🧠", "💡", "🧩", "🚀", "🎯", "🏆", "⭐", "🔮")

        val WORD_BANK = listOf(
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

        val CROSSWORDS: List<List<WordPlacement>> = listOf(
            listOf(
                WordPlacement(1, "SINAV", "💡 Okuldaki başarı testi", startRow = 1, startCol = 1, isHorizontal = true),
                WordPlacement(2, "NOKTA", "💡 Cümle sonundaki işaret", startRow = 1, startCol = 3, isHorizontal = false),
                WordPlacement(3, "KALEM", "💡 Yazı yazma aracı", startRow = 3, startCol = 3, isHorizontal = true),
                WordPlacement(4, "LİMON", "💡 Ekşi sarı narenciye", startRow = 3, startCol = 5, isHorizontal = false),
                WordPlacement(5, "MEYVE", "💡 Bitkisel tatlı yiyecek", startRow = 3, startCol = 7, isHorizontal = false),
                WordPlacement(6, "MAYA", "💡 Hamuru kabartan madde", startRow = 5, startCol = 5, isHorizontal = true)
            ),
            listOf(
                WordPlacement(1, "DÜNYA", "💡 Üzerinde yaşadığımız gezegen", startRow = 1, startCol = 1, isHorizontal = true),
                WordPlacement(2, "NEHİR", "💡 Akarsu, ırmak", startRow = 1, startCol = 3, isHorizontal = false),
                WordPlacement(3, "ANKARA", "💡 Türkiye'nin başkenti", startRow = 1, startCol = 5, isHorizontal = false),
                WordPlacement(4, "HAKEM", "💡 Maçı yöneten kişi", startRow = 3, startCol = 3, isHorizontal = true),
                WordPlacement(5, "MEYVE", "💡 Bitkisel tatlı yiyecek", startRow = 3, startCol = 7, isHorizontal = false),
                WordPlacement(6, "ROMAN", "💡 Uzun kurgusal edebi eser", startRow = 5, startCol = 3, isHorizontal = false)
            )
        )
    }
}
