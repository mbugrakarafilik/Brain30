package com.brain30.app.play

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.brain30.app.engine.GameType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

interface PlayRecordRepository {
    /** Tüm oyun kayıtları; diskten okunana kadar null. */
    val records: StateFlow<Map<PlayKey, PlayRecord>?>

    /** Kayıt [records]'a hemen yansır, diske arkada yazılır. Bitmiş oyunun kaydı değişmez. */
    fun save(record: PlayRecord)
}

/** Bir sezonun gün -> oyun -> puan tablosu; yalnızca biten oyunlar. */
fun Map<PlayKey, PlayRecord>.scoresOf(seasonKey: String): Map<Int, Map<GameType, Int>> =
    values
        .filter { it.key.seasonKey == seasonKey && it.isFinished }
        .groupBy { it.key.dayNumber }
        .mapValues { (_, day) -> day.associate { it.key.gameType to (it.score ?: 0) } }

/**
 * [scope] uygulama ömrü boyunca yaşamalıdır: oyuncu son hamleden hemen sonra ekrandan
 * çıksa da (ViewModel kapansa da) kayıt tamamlanır.
 */
class DataStorePlayRecordRepository(
    private val dataStore: DataStore<Preferences>,
    scope: CoroutineScope
) : PlayRecordRepository {

    private val _records = MutableStateFlow<Map<PlayKey, PlayRecord>?>(null)
    override val records: StateFlow<Map<PlayKey, PlayRecord>?> = _records.asStateFlow()

    // Tek kuyruk: hamleler diske yapıldıkları sırayla yazılır.
    private val pendingWrites = Channel<PlayRecord>(Channel.UNLIMITED)

    init {
        scope.launch {
            val stored = loadAll()
            _records.update { current -> stored + current.orEmpty() }
            for (record in pendingWrites) write(record)
        }
    }

    override fun save(record: PlayRecord) {
        if (_records.value?.get(record.key)?.isFinished == true) return
        _records.update { it.orEmpty() + (record.key to record) }
        pendingWrites.trySend(record)
    }

    private suspend fun loadAll(): Map<PlayKey, PlayRecord> =
        dataStore.data.first().asMap()
            .mapNotNull { (key, value) ->
                if (key.name.startsWith(PlayRecord.PREFIX) && value is String) {
                    PlayRecord.decode(key.name, value)
                } else null
            }
            .associateBy { it.key }

    private suspend fun write(record: PlayRecord) {
        dataStore.edit { it[stringPreferencesKey(record.storageKey)] = record.encode() }
    }
}
