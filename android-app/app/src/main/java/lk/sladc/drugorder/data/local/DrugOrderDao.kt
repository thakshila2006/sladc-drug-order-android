package lk.sladc.drugorder.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

data class OrderDetailRow(
    val id: Int,
    val drugId: Int,
    val nameSi: String,
    val packSize: String,
    val quantity: Int,
    val unitPrice: Double,
    val lineTotal: Double
)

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

    @Query(
        """
        SELECT oi.id AS id,
               oi.drug_id AS drugId,
               d.name_si AS nameSi,
               d.pack_size AS packSize,
               oi.quantity AS quantity,
               oi.unit_price AS unitPrice,
               oi.line_total AS lineTotal
        FROM order_items oi
        INNER JOIN drugs d ON oi.drug_id = d.id
        WHERE oi.order_id = :orderId
        ORDER BY oi.id ASC
        """
    )
    fun observeOrderDetailRows(orderId: Int): Flow<List<OrderDetailRow>>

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