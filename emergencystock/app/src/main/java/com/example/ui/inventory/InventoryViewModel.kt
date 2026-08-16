package com.example.ui.inventory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.EmergencyStockApplication
import com.example.domain.model.ExpiryStatus
import com.example.domain.model.StockCategory
import com.example.domain.model.StockItem
import com.example.domain.usecase.DeleteStockItemUseCase
import com.example.domain.usecase.GetStockItemsUseCase
import com.example.domain.usecase.QuickAdjustStockQuantityUseCase
import com.example.domain.usecase.SortOrder
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class InventoryUiState(
    val items: List<StockItem> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: StockCategory? = null,
    val selectedStatus: ExpiryStatus? = null,
    val selectedLocation: String? = null,
    val sortOrder: SortOrder = SortOrder.EXPIRY_ASC,
    val isLoading: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class InventoryViewModel(
    private val getStockItemsUseCase: GetStockItemsUseCase,
    private val quickAdjustStockQuantityUseCase: QuickAdjustStockQuantityUseCase,
    private val deleteStockItemUseCase: DeleteStockItemUseCase
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedCategory = MutableStateFlow<StockCategory?>(null)
    private val _selectedStatus = MutableStateFlow<ExpiryStatus?>(null)
    private val _selectedLocation = MutableStateFlow<String?>(null)
    private val _sortOrder = MutableStateFlow(SortOrder.EXPIRY_ASC)

    private val filterParams = combine(
        _searchQuery,
        _selectedCategory,
        _selectedStatus,
        _selectedLocation,
        _sortOrder
    ) { query, category, status, location, sort ->
        FilterParams(query, category, status, location, sort)
    }

    val uiState: StateFlow<InventoryUiState> = filterParams
        .flatMapLatest { params ->
            getStockItemsUseCase(
                searchQuery = params.query,
                categoryFilter = params.category,
                statusFilter = params.status,
                storageLocationFilter = params.location,
                sortOrder = params.sort
            ).combine(filterParams) { items, currentParams ->
                InventoryUiState(
                    items = items,
                    searchQuery = currentParams.query,
                    selectedCategory = currentParams.category,
                    selectedStatus = currentParams.status,
                    selectedLocation = currentParams.location,
                    sortOrder = currentParams.sort,
                    isLoading = false
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = InventoryUiState(isLoading = true)
        )

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun onCategoryFilterSelected(category: StockCategory?) {
        _selectedCategory.value = category
    }

    fun onStatusFilterSelected(status: ExpiryStatus?) {
        _selectedStatus.value = status
    }

    fun onLocationFilterSelected(location: String?) {
        _selectedLocation.value = location
    }

    fun onSortOrderChanged(sortOrder: SortOrder) {
        _sortOrder.value = sortOrder
    }

    fun quickConsume(itemId: Long) {
        viewModelScope.launch {
            quickAdjustStockQuantityUseCase(itemId, -1.0)
        }
    }

    fun quickRestock(itemId: Long) {
        viewModelScope.launch {
            quickAdjustStockQuantityUseCase(itemId, 1.0)
        }
    }

    fun deleteItem(item: StockItem) {
        viewModelScope.launch {
            deleteStockItemUseCase(item)
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val app = EmergencyStockApplication.instance
                return InventoryViewModel(
                    getStockItemsUseCase = app.getStockItemsUseCase,
                    quickAdjustStockQuantityUseCase = app.quickAdjustStockQuantityUseCase,
                    deleteStockItemUseCase = app.deleteStockItemUseCase
                ) as T
            }
        }
    }
}

private data class FilterParams(
    val query: String,
    val category: StockCategory?,
    val status: ExpiryStatus?,
    val location: String?,
    val sort: SortOrder
)
