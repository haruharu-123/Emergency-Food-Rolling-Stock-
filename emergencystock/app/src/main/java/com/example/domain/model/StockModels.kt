package com.example.domain.model

enum class StockCategory(val displayName: String, val shortName: String) {
    WATER("お水・飲料水", "お水"),
    STAPLE("ごはん・主食 (米・パン・麺)", "主食"),
    SIDE_DISH("おかず・缶詰 (レトルト・肉魚)", "おかず"),
    SNACK("おやつ・栄養補給 (羊羹・お菓子)", "おやつ"),
    OTHER("防災用品・簡易トイレ等", "その他")
}

enum class StockUnit(val displayName: String, val symbol: String) {
    PIECE("個・缶・パック", "個"),
    LITER("リットル (L)", "L"),
    MEAL("食分", "食"),
    BOTTLE("本 (ペットボトル)", "本"),
    GRAM("グラム (g)", "g")
}

enum class StorageLocation(val displayName: String) {
    PANTRY("パントリー (食品庫)"),
    EMERGENCY_BAG("非常用持ち出しリュック"),
    KITCHEN("キッチン (台所・床下収納)"),
    LIVING_ROOM("リビング (居間)"),
    BEDROOM("寝室 (ベッド脇)"),
    BALCONY_STORAGE("玄関・物置・車内"),
    OTHER("その他")
}

enum class ExpiryStatus(
    val title: String,
    val description: String,
    val priority: Int
) {
    EXPIRED("賞味期限切れ", "すぐに消費・買い替えが必要です", 0),
    EXPIRING_SOON_7D("7日以内に期限", "今週中に食べて買い足しましょう", 1),
    EXPIRING_SOON_30D("30日以内に期限", "今月中のローリングストック対象です", 2),
    EXPIRING_SOON_90D("3ヶ月以内に期限", "定期点検の対象です", 3),
    SAFE("安心 (余裕あり)", "賞味期限まで十分な余裕があります", 4)
}

data class StockItem(
    val id: Long = 0,
    val name: String,
    val category: StockCategory,
    val quantity: Double,
    val unit: StockUnit,
    val expiryDate: Long, // Epoch timestamp in millis
    val storageLocation: String,
    val notes: String = "",
    val barcode: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun getExpiryStatus(currentMillis: Long = System.currentTimeMillis()): ExpiryStatus {
        val diffMillis = expiryDate - currentMillis
        val diffDays = diffMillis / (1000L * 60 * 60 * 24)
        return when {
            diffDays < 0 -> ExpiryStatus.EXPIRED
            diffDays <= 7 -> ExpiryStatus.EXPIRING_SOON_7D
            diffDays <= 30 -> ExpiryStatus.EXPIRING_SOON_30D
            diffDays <= 90 -> ExpiryStatus.EXPIRING_SOON_90D
            else -> ExpiryStatus.SAFE
        }
    }

    fun daysUntilExpiry(currentMillis: Long = System.currentTimeMillis()): Long {
        val diffMillis = expiryDate - currentMillis
        return diffMillis / (1000L * 60 * 60 * 24)
    }
}

data class StockTarget(
    val id: Int = 1,
    val familyMembers: Int = 3,
    val targetDays: Int = 7,
    val waterPerPersonPerDay: Double = 3.0, // 3L/person/day
    val stapleMealsPerPersonPerDay: Double = 3.0, // 3 meals/person/day
    val sideDishesPerPersonPerDay: Double = 3.0 // 3 meals/person/day
) {
    val totalWaterTarget: Double
        get() = familyMembers * targetDays * waterPerPersonPerDay

    val totalStapleMealsTarget: Double
        get() = familyMembers * targetDays * stapleMealsPerPersonPerDay

    val totalSideDishTarget: Double
        get() = familyMembers * targetDays * sideDishesPerPersonPerDay
}

data class CategoryProgress(
    val category: StockCategory,
    val currentAmount: Double,
    val targetAmount: Double,
    val unit: String,
    val progressFraction: Float,
    val isFulfilled: Boolean
)

data class DashboardSummary(
    val target: StockTarget,
    val totalItemsCount: Int,
    val totalExpiredCount: Int,
    val totalExpiring7DaysCount: Int,
    val totalExpiring30DaysCount: Int,
    val totalSafeCount: Int,
    val overallFulfillmentPercent: Int,
    val estimatedSurvivalDays: Double,
    val categoryProgressList: List<CategoryProgress>,
    val urgentItems: List<StockItem>,
    val recentlyAdded: List<StockItem>
)
