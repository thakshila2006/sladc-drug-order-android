package lk.sladc.drugorder.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import lk.sladc.drugorder.data.local.AppDatabase
import lk.sladc.drugorder.data.local.CategoryEntity
import lk.sladc.drugorder.data.local.DrugWithCategory
import lk.sladc.drugorder.data.local.OrderWithItems
import lk.sladc.drugorder.data.local.SeedResult
import lk.sladc.drugorder.data.repository.DrugOrderRepository

data class DrugOrderUiState(
    val isSeeding: Boolean = true,
    val isSavingOrder: Boolean = false,
    val errorMessage: String? = null,
    val categories: List<CategoryEntity> = emptyList(),
    val filteredDrugs: List<DrugWithCategory> = emptyList(),
    val totalCategoryCount: Int = 0,
    val totalDrugCount: Int = 0,
    val searchQuery: String = "",
    val selectedCategoryId: Int? = null,
    val quantities: Map<Int, Int> = emptyMap(),
    val selectedItemCount: Int = 0,
    val totalOrderedUnits: Int = 0,
    val grandTotal: Double = 0.0,
    val savedOrders: List<OrderWithItems> = emptyList(),
    val selectedOrderForDetail: OrderWithItems? = null
) {
    val hasActiveFilters: Boolean
        get() = searchQuery.isNotBlank() || selectedCategoryId != null
}

sealed interface OrderUiEvent {
    data class ShowSnackbar(val message: String) : OrderUiEvent
}

private data class FilterAndCartState(
    val searchQuery: String,
    val selectedCategoryId: Int?,
    val quantities: Map<Int, Int>,
    val isSeeding: Boolean,
    val isSavingOrder: Boolean,
    val errorMessage: String?,
    val selectedOrderIdForDetail: Long?
)

class DrugOrderViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getInstance(application.applicationContext)
    private val repository = DrugOrderRepository(database, application.applicationContext)

    private val searchQueryFlow = MutableStateFlow("")
    private val selectedCategoryIdFlow = MutableStateFlow<Int?>(null)
    private val quantitiesFlow = MutableStateFlow>(emptyMap())
    private val isSeedingFlow = MutableStateFlow(true)
    private val isSavingOrderFlow = MutableStateFlow(false)
    private val errorMessageFlow = MutableStateFlow<String?>(null)
    private val selectedOrderIdForDetailFlow = MutableStateFlow<Long?>(null)
    private val cachedAllDrugs = MutableStateFlow<List<DrugWithCategory>>(emptyList())

    private val _events = MutableSharedFlow<OrderUiEvent>(extraBufferCapacity = 4)
    val events: SharedFlow<OrderUiEvent> = _events.asSharedFlow()

    private val filterAndCartFlow = combine(
        searchQueryFlow,
        selectedCategoryIdFlow,
        quantitiesFlow,
        isSeedingFlow,
        isSavingOrderFlow,
        errorMessageFlow,
        selectedOrderIdForDetailFlow
    ) { values ->
        FilterAndCartState(
            searchQuery = values[0] as String,
            selectedCategoryId = values[1] as Int?,
            quantities = @Suppress("UNCHECKED_CAST") (values[2] as Map<Int, Int>),
            isSeeding = values[3] as Boolean,
            isSavingOrder = values[4] as Boolean,
            errorMessage = values[5] as String?,
            selectedOrderIdForDetail = values[6] as Long?
        )
    }

    val uiState: StateFlow<DrugOrderUiState> = combine(
        repository.categories,
        repository.activeDrugs,
        repository.savedOrders,
        filterAndCartFlow
    ) { categories, allDrugs, savedOrders, controls ->
        val query = controls.searchQuery.trim()
        val selectedCatId = controls.selectedCategoryId
        val quantities = controls.quantities

        val filteredDrugs = allDrugs.filter { item ->
            val matchesCategory = selectedCatId == null || item.drug.categoryId == selectedCatId
            val matchesQuery = query.isEmpty() ||
                item.drug.nameSi.contains(query, ignoreCase = true) ||
                item.categoryNameSi.contains(query, ignoreCase = true) ||
                item.drug.packSize.contains(query, ignoreCase = true)
            matchesCategory && matchesQuery
        }

        val drugsById = allDrugs.associateBy { it.drug.id }
        var selectedItems = 0
        var totalUnits = 0
        var grandTotal = 0.0

        for ((drugId, qty) in quantities) {
            if (qty > 0) {
                val drug = drugsById[drugId] ?: continue
                selectedItems++
                totalUnits += qty
                grandTotal += drug.drug.unitPrice * qty
            }
        }

        val detailOrder = controls.selectedOrderIdForDetail?.let { detailId ->
            savedOrders.firstOrNull { it.order.id == detailId }
        }

        DrugOrderUiState(
            isSeeding = controls.isSeeding,
            isSavingOrder = controls.isSavingOrder,
            errorMessage = controls.errorMessage,
            categories = categories,
            filteredDrugs = filteredDrugs,
            totalCategoryCount = categories.size,
            totalDrugCount = allDrugs.size,
            searchQuery = controls.searchQuery,
            selectedCategoryId = selectedCatId,
            quantities = quantities,
            selectedItemCount = selectedItems,
            totalOrderedUnits = totalUnits,
            grandTotal = grandTotal,
            savedOrders = savedOrders,
            selectedOrderForDetail = detailOrder
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DrugOrderUiState()
    )

    init {
        runSeed()
        viewModelScope.launch {
            repository.activeDrugs.collect { drugs ->
                cachedAllDrugs.value = drugs
            }
        }
    }

    fun retrySeed() {
        runSeed()
    }

    private fun runSeed() {
        viewModelScope.launch {
            isSeedingFlow.value = true
            errorMessageFlow.value = null
            when (val result = repository.seedIfEmpty()) {
                is SeedResult.Success -> {
                    isSeedingFlow.value = false
                    errorMessageFlow.value = null
                }

                is SeedResult.Error -> {
                    isSeedingFlow.value = false
                    errorMessageFlow.value = result.messageSi
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        searchQueryFlow.value = query
    }

    fun onCategorySelected(categoryId: Int?) {
        selectedCategoryIdFlow.value = categoryId
    }

    fun resetFilters() {
        searchQueryFlow.value = ""
        selectedCategoryIdFlow.value = null
    }

    fun incrementQuantity(drugId: Int) {
        val current = quantitiesFlow.value[drugId] ?: 0
        setQuantity(drugId, current + 1)
    }

    fun decrementQuantity(drugId: Int) {
        val current = quantitiesFlow.value[drugId] ?: 0
        setQuantity(drugId, (current - 1).coerceAtLeast(0))
    }

    fun setQuantity(drugId: Int, quantity: Int) {
        val sanitized = quantity.coerceIn(0, MAX_QUANTITY_PER_DRUG)
        val updated = quantitiesFlow.value.toMutableMap()
        if (sanitized <= 0) {
            updated.remove(drugId)
        } else {
            updated[drugId] = sanitized
        }
        quantitiesFlow.value = updated
    }

    fun clearOrderSelection() {
        quantitiesFlow.value = emptyMap()
    }

    fun saveCurrentOrder(notes: String = "") {
        val currentState = uiState.value
        if (currentState.isSavingOrder) return

        val currentQuantities = quantitiesFlow.value
        if (currentQuantities.isEmpty()) return

        viewModelScope.launch {
            isSavingOrderFlow.value = true
            errorMessageFlow.value = null
            try {
                val selectedPairs = buildSelectedPairs(currentQuantities)
                if (selectedPairs.isEmpty()) {
                    isSavingOrderFlow.value = false
                    return@launch
                }
                val orderId = repository.saveOrder(selectedPairs, notes)
                quantitiesFlow.value = emptyMap()
                isSavingOrderFlow.value = false
                _events.tryEmit(
                    OrderUiEvent.ShowSnackbar(
                        "ඇණවුම #SLADC-2026-%04d සාර්ථකව සුරකින ලදී".format(orderId)
                    )
                )
            } catch (t: Throwable) {
                isSavingOrderFlow.value = false
                val msg = "ඇණවුම සුරැකීමේ දෝෂයකි: ${t.localizedMessage ?: "නැවත උත්සාහ කරන්න"}"
                errorMessageFlow.value = msg
                _events.tryEmit(OrderUiEvent.ShowSnackbar(msg))
            }
        }
    }

    private fun buildSelectedPairs(quantities: Map<Int, Int>): List<Pair<DrugWithCategory, Int>> {
        val byId = cachedAllDrugs.value.associateBy { it.drug.id }
        return quantities.mapNotNull { (drugId, qty) ->
            if (qty > 0) byId[drugId]?.let { it to qty } else null
        }
    }

    fun openOrderDetail(orderId: Long) {
        selectedOrderIdForDetailFlow.value = orderId
    }

    fun closeOrderDetail() {
        selectedOrderIdForDetailFlow.value = null
    }

    fun toggleOrderStatus(order: OrderWithItems) {
        viewModelScope.launch {
            val nextStatus = if (order.order.status == "SUBMITTED") "SAVED" else "SUBMITTED"
            repository.updateOrderStatus(order.order.id, nextStatus)
        }
    }

    fun deleteOrder(orderId: Long) {
        viewModelScope.launch {
            if (selectedOrderIdForDetailFlow.value == orderId) {
                selectedOrderIdForDetailFlow.value = null
            }
            repository.deleteOrder(orderId)
            _events.tryEmit(OrderUiEvent.ShowSnackbar("ඇණවුම මකා දමන ලදී"))
        }
    }

    fun dismissError() {
        errorMessageFlow.value = null
    }

    companion object {
        private const val MAX_QUANTITY_PER_DRUG = 99_999
    }
}
