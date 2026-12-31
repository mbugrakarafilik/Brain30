package com.brain30.app.storage

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences

private var instance: DataStore<Preferences>? = null

/** Aynı dosya için ikinci bir DataStore açmak çökmeye yol açar; bu yüzden süreç boyunca tektir. */
@Synchronized
fun createAndroidDataStore(context: Context): DataStore<Preferences> {
    val filesDir = context.applicationContext.filesDir
    return instance ?: createDataStore(
        producePath = { filesDir.resolve("brain30_prefs.preferences_pb").absolutePath }
    ).also { instance = it }
}
