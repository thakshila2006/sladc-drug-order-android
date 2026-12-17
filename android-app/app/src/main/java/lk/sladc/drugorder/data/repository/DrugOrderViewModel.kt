package lk.sladc.drugorder.data.repository

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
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
    val isLoading: Boolean = true,
    val statusMessage: String? = null,
    val errorMessage: String? = null
)

class DrugOrderViewModel(
    private val context: Context,
    private val db: AppDatabase = AppDatabase.getInstance(context)
) : ViewModel() {

    private val dao = db.drugOrderDao()
    private val _uiState = MutableStateFlow(DrugOrderUiState())
    val uiState: StateFlow<DrugOrderUiState> = _uiState.asStateFlow()

    private var allCategories: List<CategoryEntity> = emptyList()
    private var allDrugs: List<DrugEntity> = emptyList()
    private var selectedCategoryId: Int? = null
    private var searchQuery: String = ""
    private var quantities: MutableMap<Int, Int> = mutableMapOf()
    private var isLoading: Boolean = true
    private var statusMessage: String? = null
    private var errorMessage: String? = null

    init {
        viewModelScope.launch {
            try {
                isLoading = true
                recomputeState()
                DatabaseSeeder.seedIfEmpty(context, db)
                errorMessage = null
            } catch (e: Exception) {
                errorMessage = "දත්ත ගබඩාව සකස් කිරීමේ දෝෂයකි: ${e.message ?: "Unknown error"}"
            } finally {
                isLoading = false
                recomputeState()
            }
        }
        viewModelScope.launch {
            dao.observeCategories().collect { cats ->
                allCategories = cats
                recomputeState()
            }
        }
        viewModelScope.launch {
            dao.observeDrugs(categoryId = null, query = "").collect { drugs ->
                allDrugs = drugs
                if (drugs.isNotEmpty()) isLoading = false
                recomputeState()
            }
        }
    }

    private fun recomputeState() {
        val trimmed = searchQuery.trim()
        val filtered = allDrugs.filter { drug ->
            val matchesCat = selectedCategoryId == null || drug.categoryId == selectedCategoryId
            val matchesQuery = trimmed.isEmpty() || drug.nameSi.contains(trimmed, ignoreCase = true)
            matchesCat && matchesQuery
        }

        val rows = filtered.map { drug ->
            val qty = quantities[drug.id] ?: 0
            DrugOrderRow(
                drug = drug,
                quantity = qty,
                lineTotal = drug.unitPrice * qty
            )
        }

        val totalQty = quantities.values.sum()
        val totalAmount = allDrugs.sumOf { drug ->
            val qty = quantities[drug.id] ?: 0
            drug.unitPrice * qty
        }

        _uiState.value = DrugOrderUiState(
            categories = allCategories,
            selectedCategoryId = selectedCategoryId,
            searchQuery = searchQuery,
            rows = rows,
            totalOrderedItems = totalQty,
            grandTotal = totalAmount,
            isLoading = isLoading,
            statusMessage = statusMessage,
            errorMessage = errorMessage
        )
    }

    fun selectCategory(categoryId: Int?) {
        selectedCategoryId = categoryId
        recomputeState()
    }

    fun updateSearchQuery(query: String) {
        searchQuery = query
        recomputeState()
    }

    fun clearFilters() {
        selectedCategoryId = null
        searchQuery = ""
        recomputeState()
    }

    fun retrySeed() {
        viewModelScope.launch {
            try {
                isLoading = true
                errorMessage = null
                recomputeState()
                DatabaseSeeder.seedIfEmpty(context, db)
            } catch (e: Exception) {
                errorMessage = "නැවත උත්සාහ කිරීම අසාර්ථකයි: ${e.message ?: "Unknown error"}"
            } finally {
                isLoading = false
                recomputeState()
            }
        }
    }

    fun setQuantity(drugId: Int, qty: Int) {
        val safeQty = qty.coerceAtLeast(0)
        if (safeQty == 0) {
            quantities.remove(drugId)
        } else {
            quantities[drugId] = safeQty
        }
        recomputeState()
    }

    fun incrementQuantity(drugId: Int) {
        val current = quantities[drugId] ?: 0
        setQuantity(drugId, current + 1)
    }

    fun decrementQuantity(drugId: Int) {
        val current = quantities[drugId] ?: 0
        setQuantity(drugId, (current - 1).coerceAtLeast(0))
    }

    fun saveOrder(notes: String = "") {
        viewModelScope.launch {
            val currentRows = _uiState.value.rows.filter { it.quantity > 0 }
            if (currentRows.isEmpty()) {
                statusMessage = "කරුණාකර අවම වශයෙන් එක් ඖෂධයකට හෝ ප්‍රමාණයක් ඇතුළත් කරන්න."
                recomputeState()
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
            statusMessage = "ඇණවුම සුරැකුණි ($code) | මුළු වටිනාකම: රු. ${String.format(Locale.US, "%,.2f", _uiState.value.grandTotal)}"
            recomputeState()
        }
    }

    fun clearStatusMessage() {
        statusMessage = null
        recomputeState()
    }
}
