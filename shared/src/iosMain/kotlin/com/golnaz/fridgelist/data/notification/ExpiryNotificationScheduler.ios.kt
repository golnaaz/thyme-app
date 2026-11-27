package com.golnaz.fridgelist.data.notification

import com.golnaz.fridgelist.data.DatabaseDriverFactory
import com.golnaz.fridgelist.data.FridgeItemRepositoryImpl
import com.golnaz.fridgelist.db.ThymeDatabase
import com.golnaz.fridgelist.domain.model.FridgeItem
import com.golnaz.fridgelist.domain.service.ExpiryNotificationService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNNotificationSound
import platform.UserNotifications.UNTimeIntervalNotificationTrigger
import platform.UserNotifications.UNUserNotificationCenter

actual class ExpiryNotificationScheduler {

    actual fun requestPermission() {
        UNUserNotificationCenter.currentNotificationCenter().requestAuthorizationWithOptions(
            UNAuthorizationOptionAlert.or(UNAuthorizationOptionSound)
        ) { _, _ -> }
    }

    actual fun scheduleDailyCheck() {
        requestPermission()
        CoroutineScope(Dispatchers.Default).launch {
            val db = ThymeDatabase(DatabaseDriverFactory().createDriver())
            val repository = FridgeItemRepositoryImpl(db)
            val service = ExpiryNotificationService()
            val items = repository.observeAll().first()
            val expiring = service.findExpiringItems(items)
            scheduleNotifications(expiring)
        }
    }

    private fun scheduleNotifications(expiring: List<Pair<FridgeItem, Int>>) {
        val center = UNUserNotificationCenter.currentNotificationCenter()
        center.removeAllPendingNotificationRequests()
        expiring.forEach { (item, daysRemaining) ->
            val content = UNMutableNotificationContent()
            content.title = "Thyme"
            content.body = when (daysRemaining) {
                0 -> "${item.name} läuft heute ab."
                1 -> "${item.name} läuft morgen ab."
                else -> "${item.name} läuft in $daysRemaining Tagen ab."
            }
            content.sound = UNNotificationSound.defaultSound()
            // Fire 10 seconds after scheduling for demonstration; in production use
            // UNCalendarNotificationTrigger at 9am on (expiryDate - threshold) day.
            val trigger = UNTimeIntervalNotificationTrigger.triggerWithTimeInterval(10.0, false)
            val request = UNNotificationRequest.requestWithIdentifier(
                "thyme_expiry_${item.id}",
                content,
                trigger,
            )
            center.addNotificationRequest(request) { _ -> }
        }
    }
}
