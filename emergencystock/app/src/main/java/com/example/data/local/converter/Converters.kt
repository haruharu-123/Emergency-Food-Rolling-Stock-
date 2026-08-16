package com.example.data.local.converter

import androidx.room.TypeConverter
import com.example.domain.model.StockCategory
import com.example.domain.model.StockUnit

class Converters {
    @TypeConverter
    fun fromCategory(category: StockCategory): String {
        return category.name
    }

    @TypeConverter
    fun toCategory(value: String): StockCategory {
        return try {
            StockCategory.valueOf(value)
        } catch (e: Exception) {
            StockCategory.OTHER
        }
    }

    @TypeConverter
    fun fromUnit(unit: StockUnit): String {
        return unit.name
    }

    @TypeConverter
    fun toUnit(value: String): StockUnit {
        return try {
            StockUnit.valueOf(value)
        } catch (e: Exception) {
            StockUnit.PIECE
        }
    }
}
