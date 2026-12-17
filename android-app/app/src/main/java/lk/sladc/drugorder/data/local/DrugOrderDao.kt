package lk.sladc.drugorder.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DrugOrderDao {

    @Query("SELECT * FROM categories ORDER BY sort_order ASC, id ASC")
    fun observeCategories(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM drugs WHERE (:categoryId IS NULL OR category_id = :categoryId) AND (:query = '' OR name_si LIKE '%' || :query || '%') ORDER BY id ASC")
    fun observeDrugs(categoryId: Int?, query: String): Flow<List<DrugEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategories(categories: List<CategoryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDrugs(drugs: List<DrugEntity>)

    @Query("SELECT COUNT(*) FROM drugs")
    suspend fun getDrugCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity): Long

    @Update
    suspend fun updateOrder(order: OrderEntity)

    @Query("SELECT * FROM orders ORDER BY id DESC")
    fun observeOrders(): Flow<List<OrderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOrderItems(items: List<OrderItemEntity>)

    @Query("SELECT * FROM order_items WHERE order_id = :orderId")
    fun observeOrderItems(orderId: Int): Flow<List<OrderItemEntity>>

    @Transaction
    suspend fun saveOrderWithItems(order: OrderEntity, items: List<OrderItemEntity>): Long {
        val totalQty = items.sumOf { it.quantity }
        val grandTotal = items.sumOf { it.lineTotal }
        val orderId = if (order.id == 0) {
            insertOrder(order.copy(totalItems = totalQty, totalAmount = grandTotal))
        } else {
            updateOrder(order.copy(totalItems = totalQty, totalAmount = grandTotal))
            order.id.toLong()
        }
        val normalized = items.filter { it.quantity > 0 }.map {
            it.copy(
                orderId = orderId.toInt(),
                lineTotal = it.unitPrice * it.quantity
            )
        }
        upsertOrderItems(normalized)
        return orderId
    }
}