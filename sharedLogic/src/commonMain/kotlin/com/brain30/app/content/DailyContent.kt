package com.brain30.app.content

import com.brain30.app.game.pairmatch.CardItem
import com.brain30.app.game.speedmath.MathQuestion
import com.brain30.app.game.squarefill.WordPlacement
import com.brain30.app.game.wordrush.WordRushItem

/** Bir günün 4 oyununun içeriği. Aynı tarih için herkeste aynıdır. */
data class DailyContent(
    val mathQuestions: List<MathQuestion>,
    val crosswordWords: List<WordPlacement>,
    val rushWords: List<WordRushItem>,
    val cards: List<CardItem>
)

/** İçerik kaynağı. Sunucu gelince aylık veri setini indiren bir uygulama eklenecek. */
interface DailyContentProvider {
    /** @param seasonKey "2026-12" biçiminde sezon anahtarı */
    fun getContent(seasonKey: String, dayNumber: Int): DailyContent
}
