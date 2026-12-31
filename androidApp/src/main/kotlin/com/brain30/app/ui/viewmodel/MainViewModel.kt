package com.brain30.app.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.brain30.app.profile.PlayerProfileRepository
import com.brain30.app.storage.createAndroidDataStore
import com.brain30.app.store.Brain30Store

/** Ortak [Brain30Store]'u Android yaşam döngüsüne bağlar; uygulama mantığı store'dadır. */
class MainViewModel(application: Application) : AndroidViewModel(application) {

    val store = Brain30Store(
        repository = PlayerProfileRepository(createAndroidDataStore(application)),
        scope = viewModelScope
    )
}
