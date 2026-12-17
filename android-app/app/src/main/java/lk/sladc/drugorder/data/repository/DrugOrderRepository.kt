package lk.sladc.drugorder.data.repository

import android.content.Context
import kotlinx.coroutines.flow.Flow
import lk.sladc.drugorder.data.local.AppDatabase
import lk.sladc.drugorder.data.local.CategoryEntity
import lk.sladc.drugorder.data.local.DatabaseSeeder
import lk.sladc.drugorder.data.local.DrugWithCategory
import lk.sladc.drugorder.data.local.OrderEntity
import lk.sladc.drugorder.data.local.OrderItemEntity
import lk.sladc.drugorder.data.local.OrderWithItems
import lk.sladc.drugorder.data.local.SeedResult

class DrugOrderRepository(
    private val database: AppDatabase,
    private val appContext: Context
) {
    private val dao = database.drugOrderDao()

    val categories: Flow<List<CategoryEntity>> = dao.observeCategories()
    val activeDrugs: Flow<List<DrugWithCategory>> = dao.observeActiveDrugsWithCategory()
    val savedOrders: Flow<List<OrderWithItems>> = dao.observeOrdersWithItems()

    suspend fun seedIfEmpty(): SeedResult = DatabaseSeeder.seedIfEmpty(database, appContext)

    suspend fun saveOrder(
        selectedDrugs: List<Pair<DrugWithCategory, Int>>,
        notes: String = ""
    ): Long {
        require(selectedDrugs.isNotEmpty()) { "Order must contain at least one drug" }

        val validLines = selectedDrugs.filter { (_, qty) -> qty > 0 }
        require(validLines.isNotEmpty()) { "Order quantities must be greater than zero" }

        val totalItems = validLines.size
        val totalUnits = validLines.sumOf { (_, qty) -> qty }
        val grandTotal = validLines.sumOf { (item, qty) -> item.drug.unitPrice * qty }

        val order = OrderEntity(
            orderNumber = "SLADC-2026-PENDING",
            createdAt = System.currentTimeMillis(),
            totalItems = totalItems,
            totalUnits = totalUnits,
            grandTotal = grandTotal,
            status = "SAVED",
            notes = notes.trim()
        )

        val orderItems = validLines.map { (item, qty) ->
            OrderItemEntity(
                orderId = 0L,
                drugId = item.drug.id,
                drugNameSi = item.drug.nameSi,
                packSize = item.drug.packSize,
                quantity = qty,
                unitPrice = item.drug.unitPrice,
                lineTotal = item.drug.unitPrice * qty
            )
        }

        return dao.createOrderWithItems(order, orderItems)
    }

    suspend fun deleteOrder(orderId: Long) {
        dao.deleteOrderById(orderId)
    }

    suspend fun updateOrderStatus(orderId: Long, status: String) {
        dao.updateOrderStatus(orderId, status)
    }
}
