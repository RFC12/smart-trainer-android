package com.smarttrainer.app

import android.app.Application
import com.smarttrainer.app.platform.Notifications
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class SmartTrainerApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Notifications.createChannels(this)
    }
}
