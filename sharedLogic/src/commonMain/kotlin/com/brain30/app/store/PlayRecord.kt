package com.brain30.app.store

import com.brain30.app.engine.GameType

data class PlayKey(
    val seasonKey: String,
    val dayNumber: Int,
    val gameType: GameType
)

/**
 * Bir oyunun tek hakkının kaydı; oyun başladığı anda oluşur.
 * finishedAtMs, geçmiş günlerin sıralamaya alınmaması için saklanır.
 */
data class PlayRecord(
    val key: PlayKey,
    val startedAtMs: Long,
    val finishedAtMs: Long? = null,
    val score: Int? = null,
    /** "saniye hamle" çiftleri, ";" ile ayrılır. */
    val actionLog: String = ""
) {
    val isFinished: Boolean get() = score != null

    internal val storageKey: String
        get() = "$PREFIX${key.seasonKey}|${key.dayNumber}|${key.gameType.name}"

    internal fun encode(): String = "$startedAtMs|${finishedAtMs ?: ""}|${score ?: ""}|$actionLog"

    internal companion object {
        const val PREFIX = "play|"

        fun decode(storageKey: String, value: String): PlayRecord? {
            val keyParts = storageKey.removePrefix(PREFIX).split("|")
            val parts = value.split("|", limit = 4)
            if (keyParts.size != 3 || parts.size != 4) return null
            return PlayRecord(
                key = PlayKey(
                    seasonKey = keyParts[0],
                    dayNumber = keyParts[1].toIntOrNull() ?: return null,
                    gameType = GameType.entries.firstOrNull { it.name == keyParts[2] } ?: return null
                ),
                startedAtMs = parts[0].toLongOrNull() ?: return null,
                finishedAtMs = parts[1].toLongOrNull(),
                score = parts[2].toIntOrNull(),
                actionLog = parts[3]
            )
        }
    }
}
