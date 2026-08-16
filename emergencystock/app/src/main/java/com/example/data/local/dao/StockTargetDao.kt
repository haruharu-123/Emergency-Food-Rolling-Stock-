package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.StockTargetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StockTargetDao {
    @Query("SELECT * FROM stock_targets WHERE id = 1 LIMIT 1")
    fun getStockTarget(): Flow<StockTargetEntity?>

    @Query("SELECT * FROM stock_targets WHERE id = 1 LIMIT 1")
    suspend fun getStockTargetSync(): StockTargetEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(target: StockTargetEntity)

    @Update
    suspend fun update(target: StockTargetEntity)
}
