package com.vladykoivan.myconverter.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.vladykoivan.myconverter.R
import com.vladykoivan.myconverter.data.AppDatabase
import com.vladykoivan.myconverter.data.BankBranch
import com.vladykoivan.myconverter.network.ApiClient
import com.vladykoivan.myconverter.repository.BranchRepository
import com.vladykoivan.myconverter.util.RateFilter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MainUiState(
    val allBranches: List<BankBranch> = emptyList(),
    val filteredBranches: List<BankBranch> = emptyList(),
    val isLoading: Boolean = false,
    val statusMessage: String = "",
    val selectedCity: String? = null,
    val selectedSettlementType: String? = null,
    val searchQuery: String = "",
    val favoritesOnly: Boolean = false,
    val isShowingBestRates: Boolean = false,
    val bestRateCurrency: String = "USD",
    val clientWantsToBuy: Boolean = true,
    val bestRatesButtonActive: Boolean = false
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val resources = application.resources
    private val repository = BranchRepository(
        AppDatabase.getDatabase(application).bankBranchDao(),
        ApiClient.instance
    )

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        loadBranches()
    }

    fun loadBranches() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, statusMessage = resources.getString(R.string.status_loading))
            }
            when (val result = repository.loadBranches()) {
                is BranchRepository.LoadResult.Success -> {
                    _uiState.update {
                        it.copy(
                            allBranches = result.branches,
                            isLoading = false,
                            statusMessage = resources.getString(R.string.status_loaded, result.branches.size)
                        )
                    }
                    applyFilters()
                }
                is BranchRepository.LoadResult.Offline -> {
                    val message = when {
                        result.isEmptyApi ->
                            resources.getString(R.string.status_empty_api)
                        result.networkError != null ->
                            formatError(result.networkError)
                        else ->
                            resources.getString(R.string.status_offline, result.branches.size)
                    }
                    _uiState.update {
                        it.copy(
                            allBranches = result.branches,
                            isLoading = false,
                            statusMessage = message
                        )
                    }
                    applyFilters()
                }
                is BranchRepository.LoadResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            statusMessage = formatError(result.error),
                            filteredBranches = emptyList()
                        )
                    }
                }
            }
        }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        applyFilters()
    }

    fun setFavoritesOnly(enabled: Boolean) {
        _uiState.update { it.copy(favoritesOnly = enabled) }
        applyFilters()
    }

    fun setBestRateCurrency(currency: String) {
        _uiState.update { it.copy(bestRateCurrency = currency) }
    }

    fun findBestRates(clientWantsToBuy: Boolean) {
        _uiState.update {
            it.copy(
                isShowingBestRates = true,
                clientWantsToBuy = clientWantsToBuy,
                bestRatesButtonActive = true
            )
        }
        applyFilters()
    }

    fun setSettlementType(type: String?) {
        _uiState.update { it.copy(selectedSettlementType = type, selectedCity = null) }
        applyFilters()
    }

    fun setCity(city: String?) {
        _uiState.update { it.copy(selectedCity = city) }
        applyFilters()
    }

    fun resetFilters() {
        _uiState.update {
            it.copy(
                selectedCity = null,
                selectedSettlementType = null,
                searchQuery = "",
                favoritesOnly = false,
                isShowingBestRates = false,
                bestRatesButtonActive = false,
                clientWantsToBuy = true
            )
        }
        applyFilters()
    }

    fun toggleFavorite(branch: BankBranch, isFavorite: Boolean) {
        viewModelScope.launch {
            repository.updateFavorite(branch.id, isFavorite)
            _uiState.update { state ->
                val updated = state.allBranches.map {
                    if (it.id == branch.id) it.copy(isFavorite = isFavorite) else it
                }
                state.copy(allBranches = updated)
            }
            applyFilters()
        }
    }

    fun getSettlementTypes(): List<String> {
        return _uiState.value.allBranches.map { it.getSettlementType() }.distinct().sorted()
    }

    fun getCities(): List<String> {
        val state = _uiState.value
        val branches = state.selectedSettlementType?.let { type ->
            state.allBranches.filter { it.getSettlementType() == type }
        } ?: state.allBranches
        return branches.map { it.settlementName }.distinct().sorted()
    }

    private fun applyFilters() {
        _uiState.update { state ->
            val filtered = RateFilter.filterBranches(
                branches = state.allBranches,
                searchQuery = state.searchQuery,
                settlementType = state.selectedSettlementType,
                city = state.selectedCity,
                favoritesOnly = state.favoritesOnly,
                showBestRates = state.isShowingBestRates,
                bestRateCurrency = state.bestRateCurrency,
                clientWantsToBuy = state.clientWantsToBuy
            )
            state.copy(
                filteredBranches = filtered,
                statusMessage = buildStatusMessage(state, filtered)
            )
        }
    }

    private fun buildStatusMessage(state: MainUiState, filtered: List<BankBranch>): String {
        if (filtered.isEmpty() && state.allBranches.isEmpty()) return state.statusMessage
        if (filtered.isEmpty()) return resources.getString(R.string.empty_state)
        return if (state.isShowingBestRates) {
            val operation = if (state.clientWantsToBuy) {
                resources.getString(R.string.operation_buying)
            } else {
                resources.getString(R.string.operation_selling)
            }
            resources.getString(R.string.status_best_rates, filtered.size, operation, state.bestRateCurrency)
        } else {
            resources.getString(R.string.status_shown, filtered.size)
        }
    }

    private fun formatError(error: BranchRepository.LoadError): String = when (error) {
        BranchRepository.LoadError.NO_INTERNET -> resources.getString(R.string.error_no_internet)
        BranchRepository.LoadError.TIMEOUT -> resources.getString(R.string.error_timeout)
        BranchRepository.LoadError.EMPTY_API -> resources.getString(R.string.status_empty_api)
        is BranchRepository.LoadError.Server ->
            resources.getString(R.string.error_server, error.code)
        is BranchRepository.LoadError.Generic ->
            resources.getString(R.string.error_generic, error.message ?: "")
    }
}
