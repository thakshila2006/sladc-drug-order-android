package lk.sladc.drugorder.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface DrugOrderDao {

    @Query("SELECT * FROM categories ORDER BY sort_order ASC, id ASC")
    fun observeCategories(): Flow<List<CategoryEntity>>

    @Query(
        """
        SELECT d.*, COALESCE(c.name_si, '') AS category_name_si
        FROM drugs d
        LEFT JOIN categories c ON d.category_id = c.id
        WHERE d.is_active = 1
        ORDER BY d.category_id ASC, d.id ASC
        """
    )
    fun observeActiveDrugsWithCategory(): Flow<List<DrugWithCategory>>

    @Query("SELECT * FROM drugs WHERE (:categoryId IS NULL OR category_id = :categoryId) AND (:query = '' OR name_si LIKE '%' || :query || '%') ORDER BY id ASC")
    fun observeDrugs(categoryId: Int?, query: String): Flow<List<DrugEntity>>

    @Query("SELECT COUNT(*) FROM categories")
    suspend fun getCategoryCount(): Int

    @Query("SELECT COUNT(*) FROM drugs")
    suspend fun getDrugCount(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCategoriesIgnore(categories: List<CategoryEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertDrugsIgnore(drugs: List<DrugEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategories(categories: List<CategoryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDrugs(drugs: List<DrugEntity>)

    @Transaction
    @Query("SELECT * FROM orders ORDER BY created_at DESC, id DESC")
    fun observeOrdersWithItems(): Flow<List<OrderWithItems>>

    @Transaction
    @Query("SELECT * FROM orders WHERE id = :orderId")
    suspend fun getOrderWithItems(orderId: Long): OrderWithItems?

    @Insert
    suspend fun insertOrder(order: OrderEntity): Long

    @Insert
    suspend fun insertOrderItems(items: List<OrderItemEntity>)

    @Query("UPDATE orders SET order_number = :orderNumber WHERE id = :orderId")
    suspend fun updateOrderNumber(orderId: Long, orderNumber: String)

    @Query("DELETE FROM orders WHERE id = :orderId")
    suspend fun deleteOrderById(orderId: Long)

    @Query("UPDATE orders SET status = :status WHERE id = :orderId")
    suspend fun updateOrderStatus(orderId: Long, status: String)

    @Transaction
    suspend fun createOrderWithItems(
        order: OrderEntity,
        items: List<OrderItemEntity>
    ): Long {
        val insertedOrderId = insertOrder(order)
        val formattedNumber = "SLADC-2026-%04d".format(insertedOrderId)
        updateOrderNumber(insertedOrderId, formattedNumber)
        val itemsWithOrderId = items.map { it.copy(orderId = insertedOrderId) }
        insertOrderItems(itemsWithOrderId)
        return insertedOrderId
    }
}
