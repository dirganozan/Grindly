package com.yazilim.grindly

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.yazilim.grindly.worker.GrindlyNotificationHelper
import com.yazilim.grindly.worker.GrindlyWorkScheduler
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class GrindlyApplication : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var notificationHelper: GrindlyNotificationHelper

    @Inject
    lateinit var workScheduler: GrindlyWorkScheduler

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        notificationHelper.ensureChannelsCreated()
        workScheduler.scheduleMidnightReset()
    }
}
