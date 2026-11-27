package com.golnaz.fridgelist.data.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.golnaz.fridgelist.data.AppContextHolder
import java.util.concurrent.TimeUnit

actual class ExpiryNotificationScheduler {
    private val context get() = AppContextHolder.context

    actual fun requestPermission() {
        createNotificationChannel()
        // POST_NOTIFICATIONS (Android 13+) must be requested from an Activity via
        // rememberLauncherForActivityResult — the Application context cannot show dialogs.
    }

    actual fun scheduleDailyCheck() {
        createNotificationChannel()
        val request = PeriodicWorkRequestBuilder<ExpiryCheckWorker>(1, TimeUnit.DAYS)
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
                    .build()
            )
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "thyme_expiry_check",
            ExistingPeriodicWorkPolicy.UPDATE,
            request,
        )
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                NOTIFICATION_CHANNEL_ID,
                "Ablauf-Erinnerungen",
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = "Benachrichtigungen über bald ablaufende Lebensmittel"
            }
            context.getSystemService(NotificationManager::class.java)
                .createNotificationChannel(channel)
        }
    }
}
