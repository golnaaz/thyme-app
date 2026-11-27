package com.golnaz.fridgelist

import androidx.compose.ui.window.ComposeUIViewController
import com.golnaz.fridgelist.data.AppDependencies
import com.golnaz.fridgelist.data.DatabaseDriverFactory
import com.golnaz.fridgelist.data.notification.ExpiryNotificationScheduler

fun MainViewController() = ComposeUIViewController {
    AppDependencies.initialize(DatabaseDriverFactory())
    ExpiryNotificationScheduler().scheduleDailyCheck()
    App()
}