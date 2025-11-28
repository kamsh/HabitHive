package com.kamsh.habithive

import android.app.Application
import com.kamsh.habithive.util.Logger

class HabitHiveApplication : Application() {
    override fun onCreate() {
        try {
            Logger.d("Application onCreate starting")
            super.onCreate()
            Logger.d("Application onCreate completed successfully")
        } catch (e: Exception) {
            Logger.e("Application onCreate failed", e)
            throw e
        }
    }
}