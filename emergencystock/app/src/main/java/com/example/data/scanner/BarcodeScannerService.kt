package com.example.data.scanner

import com.example.domain.model.StockCategory
import com.example.domain.model.StockUnit

data class ScannedProductInfo(
    val barcode: String,
    val suggestedName: String,
    val suggestedCategory: StockCategory,
    val suggestedUnit: StockUnit,
    val defaultShelfLifeDays: Int
)

interface BarcodeScannerService {
    suspend fun lookupProductByBarcode(barcode: String): ScannedProductInfo?
    fun generateSimulatedBarcode(): String
}

class DefaultBarcodeScannerService : BarcodeScannerService {
    // Standard Japanese Emergency/Food Barcode lookup catalog dictionary
    private val productCatalog = mapOf(
        "4901234567890" to ScannedProductInfo(
            barcode = "4901234567890",
            suggestedName = "長期保存水 2L",
            suggestedCategory = StockCategory.WATER,
            suggestedUnit = StockUnit.LITER,
            defaultShelfLifeDays = 1825 // 5 years
        ),
        "4901777018685" to ScannedProductInfo(
            barcode = "4901777018685",
            suggestedName = "サントリー天然水 2L",
            suggestedCategory = StockCategory.WATER,
            suggestedUnit = StockUnit.LITER,
            defaultShelfLifeDays = 730 // 2 years
        ),
        "4970088140201" to ScannedProductInfo(
            barcode = "4970088140201",
            suggestedName = "尾西の白飯 (アルファ米)",
            suggestedCategory = StockCategory.STAPLE,
            suggestedUnit = StockUnit.MEAL,
            defaultShelfLifeDays = 1825 // 5 years
        ),
        "4902105016206" to ScannedProductInfo(
            barcode = "4902105016206",
            suggestedName = "日清 カップヌードル",
            suggestedCategory = StockCategory.STAPLE,
            suggestedUnit = StockUnit.MEAL,
            defaultShelfLifeDays = 180 // 6 months
        ),
        "4901901145080" to ScannedProductInfo(
            barcode = "4901901145080",
            suggestedName = "マルハニチロ さば水煮缶",
            suggestedCategory = StockCategory.SIDE_DISH,
            suggestedUnit = StockUnit.PIECE,
            defaultShelfLifeDays = 1095 // 3 years
        ),
        "4901006111669" to ScannedProductInfo(
            barcode = "4901006111669",
            suggestedName = "井村屋 えいようかん (5本入)",
            suggestedCategory = StockCategory.SNACK,
            suggestedUnit = StockUnit.PIECE,
            defaultShelfLifeDays = 1825 // 5.5 years
        )
    )

    override suspend fun lookupProductByBarcode(barcode: String): ScannedProductInfo? {
        return productCatalog[barcode] ?: ScannedProductInfo(
            barcode = barcode,
            suggestedName = "バーコード食品 ($barcode)",
            suggestedCategory = StockCategory.STAPLE,
            suggestedUnit = StockUnit.PIECE,
            defaultShelfLifeDays = 365
        )
    }

    override fun generateSimulatedBarcode(): String {
        return productCatalog.keys.random()
    }
}
