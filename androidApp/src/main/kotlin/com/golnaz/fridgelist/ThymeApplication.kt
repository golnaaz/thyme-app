package com.golnaz.fridgelist

import android.app.Application
import com.golnaz.fridgelist.data.AppContextHolder
import com.golnaz.fridgelist.data.AppDependencies
import com.golnaz.fridgelist.data.DatabaseDriverFactory
import com.golnaz.fridgelist.data.notification.ExpiryNotificationScheduler

class ThymeApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AppContextHolder.context = this
        AppDependencies.initialize(DatabaseDriverFactory(this), spoonacularApiKey = BuildConfig.SPOONACULAR_API_KEY)
        ExpiryNotificationScheduler().scheduleDailyCheck()
    }
}
