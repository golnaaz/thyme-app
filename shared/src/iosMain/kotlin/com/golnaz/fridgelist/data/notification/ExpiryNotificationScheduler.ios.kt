package com.golnaz.fridgelist.data.notification

import com.golnaz.fridgelist.data.AppDependencies
import com.golnaz.fridgelist.data.DatabaseDriverFactory
import com.golnaz.fridgelist.data.FridgeItemRepositoryImpl
import com.golnaz.fridgelist.data.SettingsRepositoryImpl
import com.golnaz.fridgelist.data.api.SpoonacularApi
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
            val settingsRepository = SettingsRepositoryImpl(db)
            val service = ExpiryNotificationService()

            val settings = settingsRepository.observe().first()
            val items = repository.observeAll().first()
            val expiring = service.findExpiringItems(items, settings.expiryNotificationDays)

            scheduleNotifications(expiring, settings.isPremium)
        }
    }

    private suspend fun scheduleNotifications(
        expiring: List<Pair<FridgeItem, Int>>,
        isPremium: Boolean,
    ) {
        val center = UNUserNotificationCenter.currentNotificationCenter()
        center.removeAllPendingNotificationRequests()

        val apiKey = AppDependencies.spoonacularApiKey
        val spoonacularApi = if (isPremium && apiKey.isNotBlank()) SpoonacularApi(apiKey) else null

        expiring.forEach { (item, daysRemaining) ->
            val baseBody = when (daysRemaining) {
                0 -> "${item.name} läuft heute ab."
                1 -> "${item.name} läuft morgen ab."
                else -> "${item.name} läuft in $daysRemaining Tagen ab."
            }

            val recipeTitle = spoonacularApi?.findByIngredients(
                ingredients = listOf(item.name),
                maxMissing = 5,
                number = 1,
            )?.firstOrNull()?.title

            val notifTitle: String
            val notifBody: String
            if (recipeTitle != null) {
                notifTitle = "Thyme — Rezeptvorschlag"
                notifBody = "$baseBody Probier: $recipeTitle"
            } else {
                notifTitle = "Thyme"
                notifBody = baseBody
            }

            val content = UNMutableNotificationContent()
            content.setTitle(notifTitle)
            content.setBody(notifBody)
            content.setSound(UNNotificationSound.defaultSound())
            if (recipeTitle != null) {
                @Suppress("UNCHECKED_CAST")
                content.setUserInfo(mapOf("open_tab" to 1) as Map<Any?, *>)
            }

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
