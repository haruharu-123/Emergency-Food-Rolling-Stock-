package com.example.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.local.converter.Converters
import com.example.data.local.dao.StockItemDao
import com.example.data.local.dao.StockTargetDao
import com.example.data.local.entity.StockItemEntity
import com.example.data.local.entity.StockTargetEntity
import com.example.domain.model.StockCategory
import com.example.domain.model.StockUnit
import com.example.domain.model.StorageLocation
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar

@Database(
    entities = [StockItemEntity::class, StockTargetEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class EmergencyStockDatabase : RoomDatabase() {
    abstract fun stockItemDao(): StockItemDao
    abstract fun stockTargetDao(): StockTargetDao

    companion object {
        @Volatile
        private var INSTANCE: EmergencyStockDatabase? = null

        fun getInstance(context: Context): EmergencyStockDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    EmergencyStockDatabase::class.java,
                    "emergency_stock.db"
                )
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                populateInitialData(getInstance(context))
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private suspend fun populateInitialData(database: EmergencyStockDatabase) {
            val now = System.currentTimeMillis()
            val cal = Calendar.getInstance()

            // Default Stock Target: 3 people, 7 days
            database.stockTargetDao().insertOrUpdate(
                StockTargetEntity(
                    id = 1,
                    familyMembers = 3,
                    targetDays = 7,
                    waterPerPersonPerDay = 3.0,
                    stapleMealsPerPersonPerDay = 3.0,
                    sideDishesPerPersonPerDay = 3.0
                )
            )

            // Seed initial realistic emergency items with varying expiry dates
            fun getExpiryMillis(daysFromNow: Int): Long {
                cal.timeInMillis = now
                cal.add(Calendar.DAY_OF_YEAR, daysFromNow)
                return cal.timeInMillis
            }

            val seedItems = listOf(
                StockItemEntity(
                    name = "保存用長期水 2L (6本箱)",
                    category = StockCategory.WATER,
                    quantity = 36.0,
                    unit = StockUnit.LITER,
                    expiryDate = getExpiryMillis(1825), // 5 years
                    storageLocation = StorageLocation.PANTRY.displayName,
                    notes = "パントリー下段に保管。5年保存水",
                    barcode = "4901234567890"
                ),
                StockItemEntity(
                    name = "飲料水 500ml",
                    category = StockCategory.WATER,
                    quantity = 6.0,
                    unit = StockUnit.LITER,
                    expiryDate = getExpiryMillis(180), // 6 months
                    storageLocation = StorageLocation.EMERGENCY_BAG.displayName,
                    notes = "リュック常備用"
                ),
                StockItemEntity(
                    name = "尾西のアルファ米 (白飯・五目)",
                    category = StockCategory.STAPLE,
                    quantity = 24.0,
                    unit = StockUnit.MEAL,
                    expiryDate = getExpiryMillis(1460), // 4 years
                    storageLocation = StorageLocation.PANTRY.displayName,
                    notes = "水やお湯で食べられる長期保存食"
                ),
                StockItemEntity(
                    name = "パックご飯 (サトウのごはん)",
                    category = StockCategory.STAPLE,
                    quantity = 15.0,
                    unit = StockUnit.MEAL,
                    expiryDate = getExpiryMillis(5), // Expiring in 5 days (Alert!)
                    storageLocation = StorageLocation.KITCHEN.displayName,
                    notes = "ローリングストック用。今週中に食べて買い足し！"
                ),
                StockItemEntity(
                    name = "カップヌードル ローリングストック",
                    category = StockCategory.STAPLE,
                    quantity = 8.0,
                    unit = StockUnit.MEAL,
                    expiryDate = getExpiryMillis(25), // Expiring in 25 days (30d alert)
                    storageLocation = StorageLocation.PANTRY.displayName,
                    notes = "月1回入れ替え対象"
                ),
                StockItemEntity(
                    name = "サバ缶 (味噌煮・水煮)",
                    category = StockCategory.SIDE_DISH,
                    quantity = 18.0,
                    unit = StockUnit.PIECE,
                    expiryDate = getExpiryMillis(730), // 2 years
                    storageLocation = StorageLocation.PANTRY.displayName,
                    notes = "DHA・タンパク質補給"
                ),
                StockItemEntity(
                    name = "温めずに食べられるカレー",
                    category = StockCategory.SIDE_DISH,
                    quantity = 12.0,
                    unit = StockUnit.MEAL,
                    expiryDate = getExpiryMillis(1095), // 3 years
                    storageLocation = StorageLocation.PANTRY.displayName,
                    notes = "火が使えない時でも常温で美味しい"
                ),
                StockItemEntity(
                    name = "えいようかん (長期保存羊羹)",
                    category = StockCategory.SNACK,
                    quantity = 10.0,
                    unit = StockUnit.PIECE,
                    expiryDate = getExpiryMillis(1800), // ~5 years
                    storageLocation = StorageLocation.EMERGENCY_BAG.displayName,
                    notes = "高カロリー補給・リュック用"
                ),
                StockItemEntity(
                    name = "フルーツ缶詰 (みかん・白桃)",
                    category = StockCategory.SNACK,
                    quantity = 6.0,
                    unit = StockUnit.PIECE,
                    expiryDate = getExpiryMillis(-3), // Expired 3 days ago (Expired alert!)
                    storageLocation = StorageLocation.KITCHEN.displayName,
                    notes = "賞味期限が切れています！要交換"
                ),
                StockItemEntity(
                    name = "携帯簡易トイレ (50回分)",
                    category = StockCategory.OTHER,
                    quantity = 50.0,
                    unit = StockUnit.PIECE,
                    expiryDate = getExpiryMillis(3650), // 10 years
                    storageLocation = StorageLocation.EMERGENCY_BAG.displayName,
                    notes = "断水時に必須"
                )
            )

            database.stockItemDao().insertAll(seedItems)
        }
    }
}
