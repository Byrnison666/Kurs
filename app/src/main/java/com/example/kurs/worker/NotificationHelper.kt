package com.example.kurs.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.util.concurrent.TimeUnit

object NotificationHelper {
    const val CHANNEL_ID = "dose_reminders"
    const val CHANNEL_NAME = "Напоминания о приёме"

    fun createNotificationChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Напоминания о времени приёма препаратов"
        }
        context.getSystemService(NotificationManager::class.java)
            .createNotificationChannel(channel)
    }

    fun scheduleReminder(
        context: Context,
        doseId: Long,
        medicationName: String,
        delayMillis: Long
    ) {
        val data = workDataOf(
            DoseReminderWorker.KEY_DOSE_ID to doseId,
            DoseReminderWorker.KEY_MEDICATION_NAME to medicationName
        )
        val request = OneTimeWorkRequestBuilder<DoseReminderWorker>()
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .setInputData(data)
            .addTag("dose_$doseId")
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            "reminder_$doseId",
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    fun cancelReminder(context: Context, doseId: Long) {
        WorkManager.getInstance(context).cancelAllWorkByTag("dose_$doseId")
    }
}
