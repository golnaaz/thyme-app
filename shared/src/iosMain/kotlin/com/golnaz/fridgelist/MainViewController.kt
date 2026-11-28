package com.golnaz.fridgelist

import androidx.compose.ui.window.ComposeUIViewController
import com.golnaz.fridgelist.data.AppDependencies
import com.golnaz.fridgelist.data.DatabaseDriverFactory
import com.golnaz.fridgelist.data.notification.ExpiryNotificationScheduler
import platform.Foundation.NSBundle

fun MainViewController() = ComposeUIViewController {
    val spoonacularKey =
        NSBundle.mainBundle.objectForInfoDictionaryKey("SPOONACULAR_API_KEY") as? String ?: ""
    AppDependencies.initialize(DatabaseDriverFactory(), spoonacularApiKey = spoonacularKey)
    ExpiryNotificationScheduler().scheduleDailyCheck()
    App()
}