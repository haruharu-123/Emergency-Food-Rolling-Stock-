package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.model.StockCategory
import com.example.domain.model.StockItem
import com.example.domain.model.StockUnit

@Entity(tableName = "stock_items")
data class StockItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val category: StockCategory,
    val quantity: Double,
    val unit: StockUnit,
    val expiryDate: Long,
    val storageLocation: String,
    val notes: String = "",
    val barcode: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun toDomain(): StockItem {
        return StockItem(
            id = id,
            name = name,
            category = category,
            quantity = quantity,
            unit = unit,
            expiryDate = expiryDate,
            storageLocation = storageLocation,
            notes = notes,
            barcode = barcode,
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }

    companion object {
        fun fromDomain(item: StockItem): StockItemEntity {
            return StockItemEntity(
                id = item.id,
                name = item.name,
                category = item.category,
                quantity = item.quantity,
                unit = item.unit,
                expiryDate = item.expiryDate,
                storageLocation = item.storageLocation,
                notes = item.notes,
                barcode = item.barcode,
                createdAt = item.createdAt,
                updatedAt = item.updatedAt
            )
        }
    }
}
