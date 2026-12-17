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

class DrugOrderViewModel(
    private val context: Context,
    private val db: AppDatabase = AppDatabase.getInstance(context)
) : ViewModel() {

    private val dao = db.drugOrderDao()
    private val selectedCategoryId = MutableStateFlow<Int?>(null)
    private val searchQuery = MutableStateFlow("")
    private val quantities = MutableStateFlow>(emptyMap())
    private val statusMessage = MutableStateFlow<String?>(null)

    init {
        viewModelScope.launch {
            DatabaseSeeder.seedIfEmpty(context, db)
        }
    }

    private val filteredDrugs = combine(selectedCategoryId, searchQuery) { catId, query ->
        Pair(catId, query)
    }.let { pairFlow ->
        // Observe all drugs via category/search filter
        kotlinx.coroutines.flow.flatMapLatest(pairFlow) { (catId, query) ->
            dao.observeDrugs(catId, query.trim())
        }
    }

    val uiState: StateFlow<DrugOrderUiState> = combine(
        dao.observeCategories(),
        selectedCategoryId,
        searchQuery,
        filteredDrugs,
        quantities,
        statusMessage
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val categories = values[0] as List<CategoryEntity>
        val catId = values[1] as Int?
        val query = values[2] as String
        val drugs = values[3] as List<DrugEntity>
        @Suppress("UNCHECKED_CAST")
        val qtyMap = values[4] as Map<Int, Int>
        val msg = values[5] as String?

        val rows = drugs.map { drug ->
            val qty = qtyMap[drug.id] ?: 0
            DrugOrderRow(
                drug = drug,
                quantity = qty,
                lineTotal = drug.unitPrice * qty
            )
        }

        val allOrderedQty = qtyMap.values.sum()
        val totalCost = rows.sumOf { it.lineTotal }

        DrugOrderUiState(
            categories = categories,
            selectedCategoryId = catId,
            searchQuery = query,
            rows = rows,
            totalOrderedItems = allOrderedQty,
            grandTotal = totalCost,
            statusMessage = msg
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DrugOrderUiState()
    )

    fun selectCategory(categoryId: Int?) {
        selectedCategoryId.value = categoryId
    }

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun setQuantity(drugId: Int, qty: Int) {
        val safeQty = qty.coerceAtLeast(0)
        val updated = quantities.value.toMutableMap()
        if (safeQty == 0) {
            updated.remove(drugId)
        } else {
            updated[drugId] = safeQty
        }
        quantities.value = updated
    }

    fun incrementQuantity(drugId: Int) {
        val current = quantities.value[drugId] ?: 0
        setQuantity(drugId, current + 1)
    }

    fun decrementQuantity(drugId: Int) {
        val current = quantities.value[drugId] ?: 0
        setQuantity(drugId, (current - 1).coerceAtLeast(0))
    }

    fun saveOrder(notes: String = "") {
        viewModelScope.launch {
            val currentRows = uiState.value.rows.filter { it.quantity > 0 }
            if (currentRows.isEmpty()) {
                statusMessage.value = "කරුණාකර අවම වශයෙන් එක් ඖෂධයකට හෝ ප්‍රමාණයක් ඇතුළත් කරන්න."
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
            statusMessage.value = "ඇණවුම සුරැකුණි ($code) | මුළු වටිනාකම: රු. ${String.format(Locale.US, "%,.2f", uiState.value.grandTotal)}"
        }
    }

    fun clearStatusMessage() {
        statusMessage.value = null
    }
}