package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.WishlistStore
import com.example.domain.ArchiveCatalog
import com.example.domain.Destination
import com.example.domain.HotelStay
import com.example.domain.RouteExpedition
import com.example.ui.theme.CategoryAtmosphere
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ArchiveSortOrder(val labelEs: String) {
    RECOMMENDED("Recomendados"),
    PRICE_ASC("Menor tarifa"),
    RATING_DESC("Mejor valorados"),
}

enum class CatalogMode(val labelEs: String) {
    EXPEDITIONS("Expediciones"),
    HOTELS("Estancias Base"),
}

data class ArchiveUiState(
    val activeFilter: CategoryAtmosphere = CategoryAtmosphere.BASE,
    val detailAtmosphereOverride: CategoryAtmosphere? = null,
    val searchQuery: String = "",
    val protocolLevelFilter: Int? = null,
    val maxBudgetUsd: Int = 1500,
    val sortOrder: ArchiveSortOrder = ArchiveSortOrder.RECOMMENDED,
    val catalogMode: CatalogMode = CatalogMode.EXPEDITIONS,
    val savedIds: Set<String> = emptySet(),
) {
    val effectiveAtmosphere: CategoryAtmosphere
        get() = detailAtmosphereOverride ?: activeFilter

    val activeFilterCount: Int
        get() {
            var count = 0
            if (activeFilter != CategoryAtmosphere.BASE) count++
            if (protocolLevelFilter != null) count++
            if (maxBudgetUsd < 1500) count++
            if (sortOrder != ArchiveSortOrder.RECOMMENDED) count++
            return count
        }

    val filteredDestinations: List<Destination>
        get() {
            val q = searchQuery.trim()
            val filtered = ArchiveCatalog.filterByAtmosphere(activeFilter).filter { dest ->
                val matchesQuery = q.isEmpty() ||
                    dest.title.contains(q, ignoreCase = true) ||
                    dest.region.contains(q, ignoreCase = true) ||
                    dest.country.contains(q, ignoreCase = true) ||
                    dest.classificationCode.contains(q, ignoreCase = true)
                val matchesLevel = protocolLevelFilter == null || dest.accessProtocolLevel == protocolLevelFilter
                val matchesBudget = dest.startingPackageUsd <= maxBudgetUsd
                matchesQuery && matchesLevel && matchesBudget
            }
            return when (sortOrder) {
                ArchiveSortOrder.RECOMMENDED -> filtered
                ArchiveSortOrder.PRICE_ASC -> filtered.sortedBy { it.startingPackageUsd }
                ArchiveSortOrder.RATING_DESC -> filtered.sortedByDescending { it.rating }
            }
        }

    val savedDestinations: List<Destination>
        get() = ArchiveCatalog.destinations.filter { it.id in savedIds }

    val filteredExpeditions: List<Pair<Destination, RouteExpedition>>
        get() = ArchiveCatalog.allExpeditions.filter { (dest, exp) ->
            val categoryOk = activeFilter == CategoryAtmosphere.BASE || dest.atmosphere == activeFilter
            val levelOk = protocolLevelFilter == null || dest.accessProtocolLevel == protocolLevelFilter
            val budgetOk = exp.priceUsd <= maxBudgetUsd
            categoryOk && levelOk && budgetOk
        }

    val filteredHotels: List<Pair<Destination, HotelStay>>
        get() = ArchiveCatalog.allHotels.filter { (dest, _) ->
            val categoryOk = activeFilter == CategoryAtmosphere.BASE || dest.atmosphere == activeFilter
            val levelOk = protocolLevelFilter == null || dest.accessProtocolLevel == protocolLevelFilter
            categoryOk && levelOk
        }
}

class ArchiveViewModel(
    private val wishlistStore: WishlistStore,
) : ViewModel() {
    private val _uiState = MutableStateFlow(ArchiveUiState())
    val uiState: StateFlow<ArchiveUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            wishlistStore.savedDestinationIds.collect { ids ->
                _uiState.update { it.copy(savedIds = ids) }
            }
        }
    }

    fun selectCategory(atmosphere: CategoryAtmosphere) {
        _uiState.update { it.copy(activeFilter = atmosphere) }
    }

    fun setDetailAtmosphereOverride(atmosphere: CategoryAtmosphere?) {
        _uiState.update { it.copy(detailAtmosphereOverride = atmosphere) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun toggleProtocolLevelFilter(level: Int?) {
        _uiState.update { state ->
            val next = if (state.protocolLevelFilter == level) null else level
            state.copy(protocolLevelFilter = next)
        }
    }

    fun applyFilters(
        atmosphere: CategoryAtmosphere,
        protocolLevel: Int?,
        maxBudgetUsd: Int,
        sortOrder: ArchiveSortOrder,
    ) {
        _uiState.update {
            it.copy(
                activeFilter = atmosphere,
                protocolLevelFilter = protocolLevel,
                maxBudgetUsd = maxBudgetUsd,
                sortOrder = sortOrder,
            )
        }
    }

    fun resetFilters() {
        _uiState.update {
            it.copy(
                activeFilter = CategoryAtmosphere.BASE,
                protocolLevelFilter = null,
                maxBudgetUsd = 1500,
                sortOrder = ArchiveSortOrder.RECOMMENDED,
            )
        }
    }

    fun selectCatalogMode(mode: CatalogMode) {
        _uiState.update { it.copy(catalogMode = mode) }
    }

    fun toggleSaved(destinationId: String) {
        viewModelScope.launch {
            wishlistStore.toggleDestination(destinationId)
        }
    }
}
