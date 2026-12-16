package com.unseen.app

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

// Hilt needs an Application it owns so it can build the dependency graph for the whole app.
// It also hands WorkManager the Hilt factory, which is how SyncWorker gets its API and DAOs.
@HiltAndroidApp
class UnseenApp : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()
}
