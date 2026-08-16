package com.example.data.repository

import com.example.data.local.dao.StockItemDao
import com.example.data.local.dao.StockTargetDao
import com.example.data.local.entity.StockItemEntity
import com.example.data.local.entity.StockTargetEntity
import com.example.domain.model.StockItem
import com.example.domain.model.StockTarget
import com.example.domain.repository.StockRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class StockRepositoryImpl(
    private val stockItemDao: StockItemDao,
    private val stockTargetDao: StockTargetDao
) : StockRepository {

    override fun getAllStockItems(): Flow<List<StockItem>> {
        return stockItemDao.getAllStockItems().map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun getStockItemById(id: Long): StockItem? {
        return stockItemDao.getStockItemById(id)?.toDomain()
    }

    override suspend fun getStockItemByBarcode(barcode: String): StockItem? {
        return stockItemDao.getStockItemByBarcode(barcode)?.toDomain()
    }

    override suspend fun saveStockItem(item: StockItem): Long {
        val entity = StockItemEntity.fromDomain(item)
        return if (item.id == 0L) {
            stockItemDao.insertStockItem(entity)
        } else {
            stockItemDao.updateStockItem(entity)
            item.id
        }
    }

    override suspend fun deleteStockItem(item: StockItem) {
        stockItemDao.deleteStockItem(StockItemEntity.fromDomain(item))
    }

    override suspend fun deleteStockItemById(id: Long) {
        stockItemDao.deleteStockItemById(id)
    }

    override suspend fun updateQuantity(id: Long, newQuantity: Double) {
        val safeQuantity = maxOf(0.0, newQuantity)
        stockItemDao.updateQuantity(id, safeQuantity)
    }

    override suspend fun quickAdjustQuantity(id: Long, delta: Double) {
        val currentItem = stockItemDao.getStockItemById(id) ?: return
        val newQuantity = maxOf(0.0, currentItem.quantity + delta)
        stockItemDao.updateQuantity(id, newQuantity)
    }

    override fun getStockTarget(): Flow<StockTarget> {
        return stockTargetDao.getStockTarget().map { entity ->
            entity?.toDomain() ?: StockTarget()
        }
    }

    override suspend fun saveStockTarget(target: StockTarget) {
        stockTargetDao.insertOrUpdate(StockTargetEntity.fromDomain(target))
    }

    override suspend fun getItemsExpiringWithinDays(days: Int): List<StockItem> {
        val thresholdMillis = System.currentTimeMillis() + (days.toLong() * 24 * 60 * 60 * 1000)
        return stockItemDao.getItemsExpiringBefore(thresholdMillis).map { it.toDomain() }
    }
}
