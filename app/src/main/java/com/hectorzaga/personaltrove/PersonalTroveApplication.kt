package com.hectorzaga.personaltrove

import android.app.Application
import com.hectorzaga.personaltrove.data.CatalogRepository
import com.hectorzaga.personaltrove.data.CatalogSyncWorker
import com.hectorzaga.personaltrove.data.PreferencesStore
import com.hectorzaga.personaltrove.data.SecureTokenStore

class PersonalTroveApplication : Application() {

    lateinit var tokenStore: SecureTokenStore
        private set
    lateinit var prefsStore: PreferencesStore
        private set
    lateinit var repository: CatalogRepository
        private set

    override fun onCreate() {
        super.onCreate()
        tokenStore = SecureTokenStore(this)
        prefsStore = PreferencesStore(this)
        repository = CatalogRepository(
            context = this,
            tokenStore = tokenStore,
            prefsStore = prefsStore
        )
        CatalogSyncWorker.schedule(this, prefsStore.syncConfig.value)
    }
}
