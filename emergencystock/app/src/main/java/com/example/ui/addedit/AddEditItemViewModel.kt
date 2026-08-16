package com.example.ui.addedit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.EmergencyStockApplication
import com.example.data.scanner.BarcodeScannerService
import com.example.domain.model.StockCategory
import com.example.domain.model.StockItem
import com.example.domain.model.StockUnit
import com.example.domain.model.StorageLocation
import com.example.domain.usecase.DeleteStockItemUseCase
import com.example.domain.usecase.GetStockItemsUseCase
import com.example.domain.usecase.SaveStockItemUseCase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.util.Calendar

data class AddEditItemUiState(
    val itemId: Long = 0L,
    val name: String = "",
    val category: StockCategory = StockCategory.STAPLE,
    val quantityText: String = "1",
    val unit: StockUnit = StockUnit.PIECE,
    val expiryDate: Long = System.currentTimeMillis() + (365L * 24 * 60 * 60 * 1000), // Default 1 year ahead
    val storageLocation: String = StorageLocation.PANTRY.displayName,
    val notes: String = "",
    val barcode: String? = null,
    val isEditMode: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null
)

sealed interface AddEditEvent {
    data object SaveSuccess : AddEditEvent
    data object DeleteSuccess : AddEditEvent
    data class ShowToast(val message: String) : AddEditEvent
}

class AddEditItemViewModel(
    private val saveStockItemUseCase: SaveStockItemUseCase,
    private val deleteStockItemUseCase: DeleteStockItemUseCase,
    private val getStockItemsUseCase: GetStockItemsUseCase,
    private val barcodeScannerService: BarcodeScannerService
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddEditItemUiState())
    val uiState: StateFlow<AddEditItemUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<AddEditEvent>()
    val events: SharedFlow<AddEditEvent> = _events.asSharedFlow()

    fun loadItem(itemId: Long) {
        if (itemId <= 0L) {
            // New item mode with standard defaults
            _uiState.value = AddEditItemUiState()
            return
        }

        viewModelScope.launch {
            val allItems = getStockItemsUseCase().firstOrNull() ?: emptyList()
            val existing = allItems.find { it.id == itemId }
            if (existing != null) {
                _uiState.value = AddEditItemUiState(
                    itemId = existing.id,
                    name = existing.name,
                    category = existing.category,
                    quantityText = if (existing.quantity % 1.0 == 0.0) existing.quantity.toInt().toString() else existing.quantity.toString(),
                    unit = existing.unit,
                    expiryDate = existing.expiryDate,
                    storageLocation = existing.storageLocation,
                    notes = existing.notes,
                    barcode = existing.barcode,
                    isEditMode = true
                )
            }
        }
    }

    fun onNameChanged(name: String) {
        _uiState.value = _uiState.value.copy(name = name, errorMessage = null)
    }

    fun onCategoryChanged(category: StockCategory) {
        _uiState.value = _uiState.value.copy(category = category)
    }

    fun onQuantityChanged(quantityText: String) {
        _uiState.value = _uiState.value.copy(quantityText = quantityText)
    }

    fun onUnitChanged(unit: StockUnit) {
        _uiState.value = _uiState.value.copy(unit = unit)
    }

    fun onExpiryDateChanged(timestamp: Long) {
        _uiState.value = _uiState.value.copy(expiryDate = timestamp)
    }

    fun onQuickExpiryPreset(years: Int, months: Int = 0) {
        val cal = Calendar.getInstance()
        cal.timeInMillis = System.currentTimeMillis()
        if (years > 0) cal.add(Calendar.YEAR, years)
        if (months > 0) cal.add(Calendar.MONTH, months)
        _uiState.value = _uiState.value.copy(expiryDate = cal.timeInMillis)
    }

    fun onStorageLocationChanged(location: String) {
        _uiState.value = _uiState.value.copy(storageLocation = location)
    }

    fun onNotesChanged(notes: String) {
        _uiState.value = _uiState.value.copy(notes = notes)
    }

    fun applyPreset(name: String, category: StockCategory, unit: StockUnit, defaultQuantity: Double, shelfYears: Int) {
        val cal = Calendar.getInstance()
        cal.timeInMillis = System.currentTimeMillis()
        cal.add(Calendar.YEAR, shelfYears)
        _uiState.value = _uiState.value.copy(
            name = name,
            category = category,
            unit = unit,
            quantityText = if (defaultQuantity % 1.0 == 0.0) defaultQuantity.toInt().toString() else defaultQuantity.toString(),
            expiryDate = cal.timeInMillis
        )
    }

    fun onBarcodeScanned(barcode: String) {
        viewModelScope.launch {
            val productInfo = barcodeScannerService.lookupProductByBarcode(barcode)
            if (productInfo != null) {
                val cal = Calendar.getInstance()
                cal.timeInMillis = System.currentTimeMillis()
                cal.add(Calendar.DAY_OF_YEAR, productInfo.defaultShelfLifeDays)

                _uiState.value = _uiState.value.copy(
                    barcode = productInfo.barcode,
                    name = if (_uiState.value.name.isBlank()) productInfo.suggestedName else _uiState.value.name,
                    category = productInfo.suggestedCategory,
                    unit = productInfo.suggestedUnit,
                    expiryDate = cal.timeInMillis
                )
                _events.emit(AddEditEvent.ShowToast("バーコード情報を読み込みました: ${productInfo.suggestedName}"))
            }
        }
    }

    fun saveItem() {
        val currentState = _uiState.value
        if (currentState.name.trim().isBlank()) {
            _uiState.value = currentState.copy(errorMessage = "食品名を入力してください")
            return
        }

        val quantity = currentState.quantityText.toDoubleOrNull() ?: 1.0
        if (quantity <= 0) {
            _uiState.value = currentState.copy(errorMessage = "数量は0より大きい数値を入力してください")
            return
        }

        viewModelScope.launch {
            _uiState.value = currentState.copy(isSaving = true)
            val stockItem = StockItem(
                id = currentState.itemId,
                name = currentState.name.trim(),
                category = currentState.category,
                quantity = quantity,
                unit = currentState.unit,
                expiryDate = currentState.expiryDate,
                storageLocation = currentState.storageLocation.trim().ifBlank { StorageLocation.PANTRY.displayName },
                notes = currentState.notes.trim(),
                barcode = currentState.barcode,
                updatedAt = System.currentTimeMillis()
            )
            saveStockItemUseCase(stockItem)
            _events.emit(AddEditEvent.SaveSuccess)
        }
    }

    fun deleteItem() {
        val currentState = _uiState.value
        if (currentState.itemId > 0L) {
            viewModelScope.launch {
                deleteStockItemUseCase(currentState.itemId)
                _events.emit(AddEditEvent.DeleteSuccess)
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val app = EmergencyStockApplication.instance
                return AddEditItemViewModel(
                    saveStockItemUseCase = app.saveStockItemUseCase,
                    deleteStockItemUseCase = app.deleteStockItemUseCase,
                    getStockItemsUseCase = app.getStockItemsUseCase,
                    barcodeScannerService = app.barcodeScannerService
                ) as T
            }
        }
    }
}
