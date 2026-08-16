package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.StockItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StockItemDao {
    @Query("SELECT * FROM stock_items ORDER BY expiryDate ASC")
    fun getAllStockItems(): Flow<List<StockItemEntity>>

    @Query("SELECT * FROM stock_items WHERE id = :id LIMIT 1")
    suspend fun getStockItemById(id: Long): StockItemEntity?

    @Query("SELECT * FROM stock_items WHERE barcode = :barcode LIMIT 1")
    suspend fun getStockItemByBarcode(barcode: String): StockItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStockItem(item: StockItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<StockItemEntity>)

    @Update
    suspend fun updateStockItem(item: StockItemEntity)

    @Delete
    suspend fun deleteStockItem(item: StockItemEntity)

    @Query("DELETE FROM stock_items WHERE id = :id")
    suspend fun deleteStockItemById(id: Long)

    @Query("UPDATE stock_items SET quantity = :newQuantity, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateQuantity(id: Long, newQuantity: Double, updatedAt: Long = System.currentTimeMillis())

    @Query("SELECT * FROM stock_items WHERE expiryDate <= :thresholdMillis ORDER BY expiryDate ASC")
    suspend fun getItemsExpiringBefore(thresholdMillis: Long): List<StockItemEntity>

    @Query("SELECT COUNT(*) FROM stock_items")
    suspend fun getItemCount(): Int
}
