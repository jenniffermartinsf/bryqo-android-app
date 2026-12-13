package com.jenniffermartinsf.bryqo.core.data.reminder

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.jenniffermartinsf.bryqo.core.data.R
import com.jenniffermartinsf.bryqo.domain.reminder.DailyReminder
import com.jenniffermartinsf.bryqo.domain.repository.ProgressRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import java.time.Clock
import java.time.LocalDate
import kotlinx.coroutines.flow.first

/** Às 19h confere a sequência e só avisa se ela ainda não foi mantida hoje. */
class DailyReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface Dependencies {
        fun progressRepository(): ProgressRepository

        fun clock(): Clock
    }

    override suspend fun doWork(): Result {
        val dependencies = EntryPointAccessors.fromApplication(applicationContext, Dependencies::class.java)
        val progress = dependencies.progressRepository().userState.first().progress
        if (DailyReminder.shouldNotify(progress, LocalDate.now(dependencies.clock())) && canNotify()) {
            notify(progress.streakDays)
        }
        return Result.success()
    }

    private fun canNotify(): Boolean {
        val granted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(applicationContext, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        return granted && NotificationManagerCompat.from(applicationContext).areNotificationsEnabled()
    }

    @Suppress("MissingPermission") // conferida em canNotify()
    private fun notify(streakDays: Int) {
        val context = applicationContext
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.core_data_reminder_channel),
                NotificationManager.IMPORTANCE_DEFAULT,
            ),
        )
        // Abre direto a trilha, pelo mesmo deep link do app iOS.
        val open = Intent(Intent.ACTION_VIEW, "bryqo://learn".toUri()).setPackage(context.packageName)
        val pendingIntent =
            PendingIntent.getActivity(
                context,
                0,
                open,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.core_data_ic_reminder)
            .setContentTitle(context.getString(R.string.core_data_reminder_title))
            .setContentText(
                context.resources.getQuantityString(R.plurals.core_data_reminder_text, streakDays, streakDays),
            )
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
    }

    private companion object {
        const val CHANNEL_ID = "daily_reminder"
        const val NOTIFICATION_ID = 19
    }
}
