package com.golnaz.fridgelist.data.notification

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.golnaz.fridgelist.data.DatabaseDriverFactory
import com.golnaz.fridgelist.data.FridgeItemRepositoryImpl
import com.golnaz.fridgelist.data.SettingsRepositoryImpl
import com.golnaz.fridgelist.data.api.SpoonacularApi
import com.golnaz.fridgelist.db.ThymeDatabase
import com.golnaz.fridgelist.domain.model.FridgeItem
import com.golnaz.fridgelist.domain.service.ExpiryNotificationService
import com.golnaz.fridgelist.ui.emojiFor
import kotlinx.coroutines.flow.first

internal const val NOTIFICATION_CHANNEL_ID = "thyme_expiry"
private const val PREFS_NAME = "thyme_config"
private const val KEY_SPOONACULAR_API_KEY = "spoonacular_api_key"

class ExpiryCheckWorker(
    private val appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val db = ThymeDatabase(DatabaseDriverFactory(appContext).createDriver())
        val repository = FridgeItemRepositoryImpl(db)
        val settingsRepository = SettingsRepositoryImpl(db)
        val service = ExpiryNotificationService()

        val settings = settingsRepository.observe().first()
        val items = repository.observeAll().first()
        val expiring = service.findExpiringItems(items, settings.expiryNotificationDays)

        val canNotify = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ActivityCompat.checkSelfPermission(
                appContext, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        if (!canNotify) return Result.success()

        val notifManager = NotificationManagerCompat.from(appContext)
        val apiKey = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_SPOONACULAR_API_KEY, "") ?: ""

        expiring.forEach { (item, daysRemaining) ->
            val baseBody = expiryBody(item.name, daysRemaining)

            if (settings.isPremium && apiKey.isNotBlank()) {
                val spoonacularApi = SpoonacularApi(apiKey)
                val recipeTitle = spoonacularApi.findByIngredients(
                    ingredients = listOf(item.name),
                    maxMissing = 5,
                    number = 1,
                ).firstOrNull()?.title

                if (recipeTitle != null) {
                    val emoji = emojiFor(item.name)
                    val enhancedBody = "$emoji ${item.name} ${expiryText(daysRemaining)} — hier ist ein Rezept dafür: $recipeTitle"
                    val pendingIntent = deepLinkPendingIntent(item.id)
                    val notification = NotificationCompat.Builder(appContext, NOTIFICATION_CHANNEL_ID)
                        .setSmallIcon(android.R.drawable.ic_dialog_alert)
                        .setContentTitle("Thyme — Rezeptvorschlag")
                        .setContentText(enhancedBody)
                        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                        .setAutoCancel(true)
                        .apply { if (pendingIntent != null) setContentIntent(pendingIntent) }
                        .build()
                    notifManager.notify(item.id.toInt(), notification)
                    return@forEach
                }
            }

            notifManager.notify(item.id.toInt(), buildPlainNotification(baseBody))
        }
        return Result.success()
    }

    private fun expiryText(daysRemaining: Int) = when (daysRemaining) {
        0 -> "läuft heute ab."
        1 -> "läuft morgen ab."
        else -> "läuft in $daysRemaining Tagen ab."
    }

    private fun expiryBody(name: String, daysRemaining: Int) =
        "$name ${expiryText(daysRemaining)}"

    private fun buildPlainNotification(body: String) =
        NotificationCompat.Builder(appContext, NOTIFICATION_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("Thyme")
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

    private fun deepLinkPendingIntent(itemId: Long): PendingIntent? = try {
        val activityClass = Class.forName("com.golnaz.fridgelist.MainActivity")
        val intent = Intent(appContext, activityClass).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("open_tab", 1)
        }
        PendingIntent.getActivity(
            appContext,
            itemId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    } catch (_: ClassNotFoundException) {
        null
    }
}
