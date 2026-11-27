package com.golnaz.fridgelist.data.notification

import android.Manifest
import android.content.Context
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
import com.golnaz.fridgelist.db.ThymeDatabase
import com.golnaz.fridgelist.domain.service.ExpiryNotificationService
import kotlinx.coroutines.flow.first

internal const val NOTIFICATION_CHANNEL_ID = "thyme_expiry"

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

        val notifManager = NotificationManagerCompat.from(appContext)
        expiring.forEach { (item, daysRemaining) ->
            val body = when (daysRemaining) {
                0 -> "${item.name} läuft heute ab."
                1 -> "${item.name} läuft morgen ab."
                else -> "${item.name} läuft in $daysRemaining Tagen ab."
            }
            val notification = NotificationCompat.Builder(appContext, NOTIFICATION_CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_alert)
                .setContentTitle("Thyme")
                .setContentText(body)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .build()

            val canNotify = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ActivityCompat.checkSelfPermission(
                    appContext, Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            if (canNotify) {
                notifManager.notify(item.id.toInt(), notification)
            }
        }
        return Result.success()
    }
}
