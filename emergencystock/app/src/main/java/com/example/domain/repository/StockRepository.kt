package com.example.domain.repository

import com.example.domain.model.StockItem
import com.example.domain.model.StockTarget
import kotlinx.coroutines.flow.Flow

interface StockRepository {
    fun getAllStockItems(): Flow<List<StockItem>>
    suspend fun getStockItemById(id: Long): StockItem?
    suspend fun getStockItemByBarcode(barcode: String): StockItem?
    suspend fun saveStockItem(item: StockItem): Long
    suspend fun deleteStockItem(item: StockItem)
    suspend fun deleteStockItemById(id: Long)
    suspend fun updateQuantity(id: Long, newQuantity: Double)
    suspend fun quickAdjustQuantity(id: Long, delta: Double)
    
    fun getStockTarget(): Flow<StockTarget>
    suspend fun saveStockTarget(target: StockTarget)
    suspend fun getItemsExpiringWithinDays(days: Int): List<StockItem>
}
