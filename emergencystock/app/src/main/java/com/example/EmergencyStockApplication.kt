package com.example

import android.app.Application
import com.example.data.local.database.EmergencyStockDatabase
import com.example.data.repository.StockRepositoryImpl
import com.example.data.scanner.BarcodeScannerService
import com.example.data.scanner.DefaultBarcodeScannerService
import com.example.domain.repository.StockRepository
import com.example.domain.usecase.DeleteStockItemUseCase
import com.example.domain.usecase.GetDashboardSummaryUseCase
import com.example.domain.usecase.GetStockItemsUseCase
import com.example.domain.usecase.GetStockTargetUseCase
import com.example.domain.usecase.QuickAdjustStockQuantityUseCase
import com.example.domain.usecase.SaveStockItemUseCase
import com.example.domain.usecase.SaveStockTargetUseCase
import com.example.worker.NotificationHelper
import com.example.worker.NotificationScheduler

class EmergencyStockApplication : Application() {

    lateinit var database: EmergencyStockDatabase
        private set

    lateinit var repository: StockRepository
        private set

    lateinit var barcodeScannerService: BarcodeScannerService
        private set

    // UseCases
    lateinit var getDashboardSummaryUseCase: GetDashboardSummaryUseCase
        private set
    lateinit var getStockItemsUseCase: GetStockItemsUseCase
        private set
    lateinit var saveStockItemUseCase: SaveStockItemUseCase
        private set
    lateinit var deleteStockItemUseCase: DeleteStockItemUseCase
        private set
    lateinit var quickAdjustStockQuantityUseCase: QuickAdjustStockQuantityUseCase
        private set
    lateinit var getStockTargetUseCase: GetStockTargetUseCase
        private set
    lateinit var saveStockTargetUseCase: SaveStockTargetUseCase
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this

        // Database and Repositories
        database = EmergencyStockDatabase.getInstance(this)
        repository = StockRepositoryImpl(
            stockItemDao = database.stockItemDao(),
            stockTargetDao = database.stockTargetDao()
        )
        barcodeScannerService = DefaultBarcodeScannerService()

        // Use Cases
        getDashboardSummaryUseCase = GetDashboardSummaryUseCase(repository)
        getStockItemsUseCase = GetStockItemsUseCase(repository)
        saveStockItemUseCase = SaveStockItemUseCase(repository)
        deleteStockItemUseCase = DeleteStockItemUseCase(repository)
        quickAdjustStockQuantityUseCase = QuickAdjustStockQuantityUseCase(repository)
        getStockTargetUseCase = GetStockTargetUseCase(repository)
        saveStockTargetUseCase = SaveStockTargetUseCase(repository)

        // Notification Channels & Background Worker
        NotificationHelper.createNotificationChannel(this)
        NotificationScheduler.scheduleDailyExpiryCheck(this)
    }

    companion object {
        lateinit var instance: EmergencyStockApplication
            private set
    }
}
