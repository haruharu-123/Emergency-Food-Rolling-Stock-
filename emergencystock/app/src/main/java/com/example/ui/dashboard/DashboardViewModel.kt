package com.example.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.EmergencyStockApplication
import com.example.domain.model.DashboardSummary
import com.example.domain.model.StockTarget
import com.example.domain.usecase.GetDashboardSummaryUseCase
import com.example.domain.usecase.QuickAdjustStockQuantityUseCase
import com.example.domain.usecase.SaveStockTargetUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface DashboardUiState {
    data object Loading : DashboardUiState
    data class Success(val summary: DashboardSummary) : DashboardUiState
    data class Error(val message: String) : DashboardUiState
}

class DashboardViewModel(
    private val getDashboardSummaryUseCase: GetDashboardSummaryUseCase,
    private val quickAdjustStockQuantityUseCase: QuickAdjustStockQuantityUseCase,
    private val saveStockTargetUseCase: SaveStockTargetUseCase
) : ViewModel() {

    val uiState: StateFlow<DashboardUiState> = getDashboardSummaryUseCase()
        .map<DashboardSummary, DashboardUiState> { summary ->
            DashboardUiState.Success(summary)
        }
        .catch { error ->
            emit(DashboardUiState.Error(error.message ?: "読み込みに失敗しました"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = DashboardUiState.Loading
        )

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

    fun updateStockTarget(target: StockTarget) {
        viewModelScope.launch {
            saveStockTargetUseCase(target)
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val app = EmergencyStockApplication.instance
                return DashboardViewModel(
                    getDashboardSummaryUseCase = app.getDashboardSummaryUseCase,
                    quickAdjustStockQuantityUseCase = app.quickAdjustStockQuantityUseCase,
                    saveStockTargetUseCase = app.saveStockTargetUseCase
                ) as T
            }
        }
    }
}
