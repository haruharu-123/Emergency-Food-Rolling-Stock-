package com.example.domain.usecase

import com.example.domain.model.CategoryProgress
import com.example.domain.model.DashboardSummary
import com.example.domain.model.ExpiryStatus
import com.example.domain.model.StockCategory
import com.example.domain.model.StockItem
import com.example.domain.model.StockTarget
import com.example.domain.repository.StockRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class GetDashboardSummaryUseCase(private val repository: StockRepository) {
    operator fun invoke(): Flow<DashboardSummary> {
        return combine(
            repository.getAllStockItems(),
            repository.getStockTarget()
        ) { items, target ->
            val now = System.currentTimeMillis()
            var expiredCount = 0
            var expiring7dCount = 0
            var expiring30dCount = 0
            var safeCount = 0

            var totalWaterLiters = 0.0
            var totalStapleMeals = 0.0
            var totalSideDishes = 0.0
            var totalSnacks = 0.0

            for (item in items) {
                when (item.getExpiryStatus(now)) {
                    ExpiryStatus.EXPIRED -> expiredCount++
                    ExpiryStatus.EXPIRING_SOON_7D -> expiring7dCount++
                    ExpiryStatus.EXPIRING_SOON_30D -> expiring30dCount++
                    ExpiryStatus.EXPIRING_SOON_90D, ExpiryStatus.SAFE -> safeCount++
                }

                when (item.category) {
                    StockCategory.WATER -> totalWaterLiters += item.quantity
                    StockCategory.STAPLE -> totalStapleMeals += item.quantity
                    StockCategory.SIDE_DISH -> totalSideDishes += item.quantity
                    StockCategory.SNACK -> totalSnacks += item.quantity
                    StockCategory.OTHER -> { /* Non-caloric emergency kit */ }
                }
            }

            val waterProgress = (totalWaterLiters / maxOf(1.0, target.totalWaterTarget)).toFloat()
            val stapleProgress = (totalStapleMeals / maxOf(1.0, target.totalStapleMealsTarget)).toFloat()
            val sideDishProgress = (totalSideDishes / maxOf(1.0, target.totalSideDishTarget)).toFloat()
            val snackProgress = minOf(1.0f, (totalSnacks / maxOf(1.0, (target.familyMembers * target.targetDays * 1.0))).toFloat())

            val categoryProgressList = listOf(
                CategoryProgress(
                    category = StockCategory.WATER,
                    currentAmount = totalWaterLiters,
                    targetAmount = target.totalWaterTarget,
                    unit = "L",
                    progressFraction = waterProgress.coerceIn(0f, 1f),
                    isFulfilled = totalWaterLiters >= target.totalWaterTarget
                ),
                CategoryProgress(
                    category = StockCategory.STAPLE,
                    currentAmount = totalStapleMeals,
                    targetAmount = target.totalStapleMealsTarget,
                    unit = "食",
                    progressFraction = stapleProgress.coerceIn(0f, 1f),
                    isFulfilled = totalStapleMeals >= target.totalStapleMealsTarget
                ),
                CategoryProgress(
                    category = StockCategory.SIDE_DISH,
                    currentAmount = totalSideDishes,
                    targetAmount = target.totalSideDishTarget,
                    unit = "品/食",
                    progressFraction = sideDishProgress.coerceIn(0f, 1f),
                    isFulfilled = totalSideDishes >= target.totalSideDishTarget
                ),
                CategoryProgress(
                    category = StockCategory.SNACK,
                    currentAmount = totalSnacks,
                    targetAmount = (target.familyMembers * target.targetDays).toDouble(),
                    unit = "個",
                    progressFraction = snackProgress.coerceIn(0f, 1f),
                    isFulfilled = totalSnacks >= (target.familyMembers * target.targetDays)
                )
            )

            // Overall fulfillment is calculated across vital essentials (Water 40%, Staple 35%, Side 25%)
            val overallPercent = ((waterProgress.coerceAtMost(1f) * 0.40f +
                    stapleProgress.coerceAtMost(1f) * 0.35f +
                    sideDishProgress.coerceAtMost(1f) * 0.25f) * 100).toInt().coerceIn(0, 100)

            // Calculate estimated days the family can survive based on bottleneck (Water and Staple)
            val waterDays = if (target.familyMembers > 0) totalWaterLiters / (target.familyMembers * target.waterPerPersonPerDay) else 0.0
            val foodDays = if (target.familyMembers > 0) totalStapleMeals / (target.familyMembers * target.stapleMealsPerPersonPerDay) else 0.0
            val estimatedDays = minOf(waterDays, foodDays)

            // Urgent items sorted by expiry date ascending
            val urgentList = items.filter {
                val status = it.getExpiryStatus(now)
                status == ExpiryStatus.EXPIRED || status == ExpiryStatus.EXPIRING_SOON_7D || status == ExpiryStatus.EXPIRING_SOON_30D
            }.sortedBy { it.expiryDate }

            val recentlyAddedList = items.sortedByDescending { it.createdAt }.take(5)

            DashboardSummary(
                target = target,
                totalItemsCount = items.size,
                totalExpiredCount = expiredCount,
                totalExpiring7DaysCount = expiring7dCount,
                totalExpiring30DaysCount = expiring30dCount,
                totalSafeCount = safeCount,
                overallFulfillmentPercent = overallPercent,
                estimatedSurvivalDays = ((estimatedDays * 10).toInt() / 10.0),
                categoryProgressList = categoryProgressList,
                urgentItems = urgentList,
                recentlyAdded = recentlyAddedList
            )
        }
    }
}

enum class SortOrder {
    EXPIRY_ASC,
    EXPIRY_DESC,
    NAME_ASC,
    QUANTITY_DESC,
    CREATED_DESC
}

class GetStockItemsUseCase(private val repository: StockRepository) {
    operator fun invoke(
        searchQuery: String = "",
        categoryFilter: StockCategory? = null,
        statusFilter: ExpiryStatus? = null,
        storageLocationFilter: String? = null,
        sortOrder: SortOrder = SortOrder.EXPIRY_ASC
    ): Flow<List<StockItem>> {
        return repository.getAllStockItems().map { allItems ->
            val now = System.currentTimeMillis()
            allItems.asSequence()
                .filter { item ->
                    if (searchQuery.isBlank()) true
                    else item.name.contains(searchQuery, ignoreCase = true) ||
                            item.storageLocation.contains(searchQuery, ignoreCase = true) ||
                            item.notes.contains(searchQuery, ignoreCase = true) ||
                            (item.barcode != null && item.barcode.contains(searchQuery))
                }
                .filter { item ->
                    categoryFilter == null || item.category == categoryFilter
                }
                .filter { item ->
                    statusFilter == null || item.getExpiryStatus(now) == statusFilter
                }
                .filter { item ->
                    storageLocationFilter == null || storageLocationFilter == "すべて" || item.storageLocation == storageLocationFilter
                }
                .sortedWith { a, b ->
                    when (sortOrder) {
                        SortOrder.EXPIRY_ASC -> a.expiryDate.compareTo(b.expiryDate)
                        SortOrder.EXPIRY_DESC -> b.expiryDate.compareTo(a.expiryDate)
                        SortOrder.NAME_ASC -> a.name.compareTo(b.name, ignoreCase = true)
                        SortOrder.QUANTITY_DESC -> b.quantity.compareTo(a.quantity)
                        SortOrder.CREATED_DESC -> b.createdAt.compareTo(a.createdAt)
                    }
                }
                .toList()
        }
    }
}

class SaveStockItemUseCase(private val repository: StockRepository) {
    suspend operator fun invoke(item: StockItem): Long {
        return repository.saveStockItem(item)
    }
}

class DeleteStockItemUseCase(private val repository: StockRepository) {
    suspend operator fun invoke(item: StockItem) {
        repository.deleteStockItem(item)
    }

    suspend operator fun invoke(id: Long) {
        repository.deleteStockItemById(id)
    }
}

class QuickAdjustStockQuantityUseCase(private val repository: StockRepository) {
    suspend operator fun invoke(id: Long, delta: Double) {
        repository.quickAdjustQuantity(id, delta)
    }
}

class GetStockTargetUseCase(private val repository: StockRepository) {
    operator fun invoke(): Flow<StockTarget> = repository.getStockTarget()
}

class SaveStockTargetUseCase(private val repository: StockRepository) {
    suspend operator fun invoke(target: StockTarget) = repository.saveStockTarget(target)
}
