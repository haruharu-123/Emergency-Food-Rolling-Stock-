package com.example.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.data.local.database.EmergencyStockDatabase
import com.example.domain.model.ExpiryStatus

class ExpiryNotificationWorker(
    private val context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val database = EmergencyStockDatabase.getInstance(context)
            val now = System.currentTimeMillis()

            // Find items expiring within 30 days
            val thirtyDaysAhead = now + (30L * 24 * 60 * 60 * 1000)
            val entities = database.stockItemDao().getItemsExpiringBefore(thirtyDaysAhead)
            val items = entities.map { it.toDomain() }

            val expiredList = items.filter { it.getExpiryStatus(now) == ExpiryStatus.EXPIRED }
            val weekList = items.filter { it.getExpiryStatus(now) == ExpiryStatus.EXPIRING_SOON_7D }
            val monthList = items.filter { it.getExpiryStatus(now) == ExpiryStatus.EXPIRING_SOON_30D }

            if (expiredList.isNotEmpty()) {
                NotificationHelper.showExpiryAlertNotification(
                    context = context,
                    notificationId = 1001,
                    title = "【至急】賞味期限切れの備蓄品があります！",
                    message = "${expiredList.size}件の食品が期限切れです。ローリングストックで消費・買い足しを行いましょう。",
                    urgentItems = expiredList
                )
            } else if (weekList.isNotEmpty()) {
                NotificationHelper.showExpiryAlertNotification(
                    context = context,
                    notificationId = 1002,
                    title = "【1週間以内】賞味期限が迫っている備蓄品",
                    message = "${weekList.size}件の食品がまもなく賞味期限を迎えます。",
                    urgentItems = weekList
                )
            } else if (monthList.isNotEmpty()) {
                NotificationHelper.showExpiryAlertNotification(
                    context = context,
                    notificationId = 1003,
                    title = "【30日以内】今月のローリングストック確認",
                    message = "${monthList.size}件の食品が1ヶ月以内に賞味期限となります。",
                    urgentItems = monthList
                )
            }

            Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
            Result.retry()
        }
    }
}
