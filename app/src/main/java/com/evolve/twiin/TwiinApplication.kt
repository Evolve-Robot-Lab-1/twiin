package com.evolve.twiin

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class TwiinApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    companion object {
        lateinit var instance: TwiinApplication
            private set
    }
}
