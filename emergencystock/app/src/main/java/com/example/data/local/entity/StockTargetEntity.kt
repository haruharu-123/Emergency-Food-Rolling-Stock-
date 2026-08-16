package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.model.StockTarget

@Entity(tableName = "stock_targets")
data class StockTargetEntity(
    @PrimaryKey
    val id: Int = 1,
    val familyMembers: Int = 3,
    val targetDays: Int = 7,
    val waterPerPersonPerDay: Double = 3.0,
    val stapleMealsPerPersonPerDay: Double = 3.0,
    val sideDishesPerPersonPerDay: Double = 3.0
) {
    fun toDomain(): StockTarget {
        return StockTarget(
            id = id,
            familyMembers = familyMembers,
            targetDays = targetDays,
            waterPerPersonPerDay = waterPerPersonPerDay,
            stapleMealsPerPersonPerDay = stapleMealsPerPersonPerDay,
            sideDishesPerPersonPerDay = sideDishesPerPersonPerDay
        )
    }

    companion object {
        fun fromDomain(target: StockTarget): StockTargetEntity {
            return StockTargetEntity(
                id = target.id,
                familyMembers = target.familyMembers,
                targetDays = target.targetDays,
                waterPerPersonPerDay = target.waterPerPersonPerDay,
                stapleMealsPerPersonPerDay = target.stapleMealsPerPersonPerDay,
                sideDishesPerPersonPerDay = target.sideDishesPerPersonPerDay
            )
        }
    }
}
