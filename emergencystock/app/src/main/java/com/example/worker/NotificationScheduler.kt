package com.example.worker

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object NotificationScheduler {
    private const val PERIODIC_WORK_TAG = "emergency_stock_daily_check"

    fun scheduleDailyExpiryCheck(context: Context) {
        try {
            val constraints = Constraints.Builder()
                .setRequiresBatteryNotLow(false)
                .build()

            // Daily periodic work request
            val periodicRequest = PeriodicWorkRequestBuilder<ExpiryNotificationWorker>(
                24, TimeUnit.HOURS,
                1, TimeUnit.HOURS // Flex interval
            )
                .setConstraints(constraints)
                .addTag(PERIODIC_WORK_TAG)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                PERIODIC_WORK_TAG,
                ExistingPeriodicWorkPolicy.KEEP,
                periodicRequest
            )
        } catch (e: Exception) {
            // WorkManager may not be initialized in test environments
            e.printStackTrace()
        }
    }

    fun triggerImmediateCheck(context: Context) {
        try {
            val oneTimeRequest = OneTimeWorkRequestBuilder<ExpiryNotificationWorker>()
                .build()
            WorkManager.getInstance(context).enqueue(oneTimeRequest)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
