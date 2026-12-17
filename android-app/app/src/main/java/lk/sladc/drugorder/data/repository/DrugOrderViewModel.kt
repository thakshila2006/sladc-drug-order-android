package lk.sladc.drugorder.data.repository

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import lk.sladc.drugorder.data.local.AppDatabase
import lk.sladc.drugorder.data.local.CategoryEntity
import lk.sladc.drugorder.data.local.DatabaseSeeder
import lk.sladc.drugorder.data.local.DrugEntity
import lk.sladc.drugorder.data.local.OrderEntity
import lk.sladc.drugorder.data.local.OrderItemEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class DrugOrderRow(
    val drug: DrugEntity,
    val quantity: Int,
    val lineTotal: Double
)

data class DrugOrderUiState(
    val categories: List<CategoryEntity> = emptyList(),
    val selectedCategoryId: Int? = null,
    val searchQuery: String = "",
    val rows: List<DrugOrderRow> = emptyList(),
    val totalOrderedItems: Int = 0,
    val grandTotal: Double = 0.0,
    val statusMessage: String? = null
)

private data class OrderInputSnapshot(
    val selectedCategoryId: Int?,
    val searchQuery: String,
    val quantities: Map<Int, Int>,
    val statusMessage: String?
)

class DrugOrderViewModel(
    private val context: Context,
    private val db: AppDatabase = AppDatabase.getInstance(context)
) : ViewModel() {

    private val dao = db.drugOrderDao()
    private val selectedCategoryFlow: MutableStateFlow<Int?> = MutableStateFlow(null)
    private val searchQueryFlow: MutableStateFlow<String> = MutableStateFlow("")
    private val quantitiesFlow: MutableStateFlow> = MutableStateFlow(emptyMap())
    private val statusMessageFlow: MutableStateFlow<String?> = MutableStateFlow(null)

    init {
        viewModelScope.launch {
            DatabaseSeeder.seedIfEmpty(context, db)
        }
    }

    private val inputSnapshotFlow = combine(
        selectedCategoryFlow,
        searchQueryFlow,
        quantitiesFlow,
        statusMessageFlow
    ) { catId, query, qtyMap, msg ->
        OrderInputSnapshot(
            selectedCategoryId = catId,
            searchQuery = query,
            quantities = qtyMap,
            statusMessage = msg
        )
    }

    val uiState: StateFlow<DrugOrderUiState> = combine(
        dao.observeCategories(),
        dao.observeDrugs(categoryId = null, query = ""),
        inputSnapshotFlow
    ) { categories, allDrugs, snapshot ->
        val trimmedQuery = snapshot.searchQuery.trim()
        val filteredDrugs = allDrugs.filter { drug ->
            val matchesCategory = snapshot.selectedCategoryId == null || drug.categoryId == snapshot.selectedCategoryId
            val matchesQuery = trimmedQuery.isEmpty() || drug.nameSi.contains(trimmedQuery, ignoreCase = true)
            matchesCategory && matchesQuery
        }

        val rows = filteredDrugs.map { drug ->
            val qty = snapshot.quantities[drug.id] ?: 0
            DrugOrderRow(
                drug = drug,
                quantity = qty,
                lineTotal = drug.unitPrice * qty
            )
        }

        val allOrderedQty = snapshot.quantities.values.sum()
        val totalCost = allDrugs.sumOf { drug ->
            val qty = snapshot.quantities[drug.id] ?: 0
            drug.unitPrice * qty
        }

        DrugOrderUiState(
            categories = categories,
            selectedCategoryId = snapshot.selectedCategoryId,
            searchQuery = snapshot.searchQuery,
            rows = rows,
            totalOrderedItems = allOrderedQty,
            grandTotal = totalCost,
            statusMessage = snapshot.statusMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DrugOrderUiState()
    )

    fun selectCategory(categoryId: Int?) {
        selectedCategoryFlow.value = categoryId
    }

    fun updateSearchQuery(query: String) {
        searchQueryFlow.value = query
    }

    fun setQuantity(drugId: Int, qty: Int) {
        val safeQty = qty.coerceAtLeast(0)
        val updated = quantitiesFlow.value.toMutableMap()
        if (safeQty == 0) {
            updated.remove(drugId)
        } else {
            updated[drugId] = safeQty
        }
        quantitiesFlow.value = updated
    }

    fun incrementQuantity(drugId: Int) {
        val current = quantitiesFlow.value[drugId] ?: 0
        setQuantity(drugId, current + 1)
    }

    fun decrementQuantity(drugId: Int) {
        val current = quantitiesFlow.value[drugId] ?: 0
        setQuantity(drugId, (current - 1).coerceAtLeast(0))
    }

    fun saveOrder(notes: String = "") {
        viewModelScope.launch {
            val currentRows = uiState.value.rows.filter { it.quantity > 0 }
            if (currentRows.isEmpty()) {
                statusMessageFlow.value = "කරුණාකර අවම වශයෙන් එක් ඖෂධයකට හෝ ප්‍රමාණයක් ඇතුළත් කරන්න."
                return@launch
            }

            val code = "ORD-" + SimpleDateFormat("yyyyMMdd-HHmmss", Locale.getDefault()).format(Date())
            val dateStr = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())

            val orderEntity = OrderEntity(
                orderCode = code,
                orderDate = dateStr,
                status = "SAVED",
                notes = notes
            )

            val orderItems = currentRows.map { row ->
                OrderItemEntity(
                    orderId = 0,
                    drugId = row.drug.id,
                    quantity = row.quantity,
                    unitPrice = row.drug.unitPrice,
                    lineTotal = row.lineTotal
                )
            }

            dao.saveOrderWithItems(orderEntity, orderItems)
            statusMessageFlow.value = "ඇණවුම සුරැකුණි ($code) | මුළු වටිනාකම: රු. ${String.format(Locale.US, "%,.2f", uiState.value.grandTotal)}"
        }
    }

    fun clearStatusMessage() {
        statusMessageFlow.value = null
    }
}