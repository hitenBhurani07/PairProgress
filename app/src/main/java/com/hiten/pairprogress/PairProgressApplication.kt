package com.hiten.pairprogress

import android.app.Application
import androidx.work.Configuration
import com.hiten.pairprogress.workers.PairProgressWorkerFactory
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class PairProgressApplication : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: PairProgressWorkerFactory

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()
}
