package com.golnaz.fridgelist.data.notification

expect class ExpiryNotificationScheduler {
    fun requestPermission()
    fun scheduleDailyCheck()
}
