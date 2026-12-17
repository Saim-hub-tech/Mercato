package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {
  @Query("SELECT * FROM products ORDER BY isFeatured DESC, createdAt DESC")
  fun observeAllProducts(): Flow<List<ProductEntity>>

  @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
  fun observeProductById(id: Long): Flow<ProductEntity?>

  @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
  suspend fun getProductById(id: Long): ProductEntity?

  @Query("SELECT COUNT(*) FROM products")
  suspend fun getProductCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertProduct(product: ProductEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertProducts(products: List<ProductEntity>)

  @Update
  suspend fun updateProduct(product: ProductEntity)

  @Delete
  suspend fun deleteProduct(product: ProductEntity)

  @Query("UPDATE products SET stock = MAX(0, stock - :quantity) WHERE id = :productId")
  suspend fun decrementStock(productId: Long, quantity: Int)
}

@Dao
interface CartDao {
  @Query("SELECT * FROM cart_items ORDER BY id DESC")
  fun observeCartItems(): Flow<List<CartItemEntity>>

  @Query("SELECT * FROM cart_items WHERE productId = :productId AND selectedVariant = :variant LIMIT 1")
  suspend fun findCartItem(productId: Long, variant: String): CartItemEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertCartItem(item: CartItemEntity): Long

  @Update
  suspend fun updateCartItem(item: CartItemEntity)

  @Query("DELETE FROM cart_items WHERE id = :id")
  suspend fun deleteCartItemById(id: Long)

  @Query("DELETE FROM cart_items")
  suspend fun clearCart()
}

@Dao
interface OrderDao {
  @Query("SELECT * FROM orders ORDER BY createdAt DESC")
  fun observeAllOrders(): Flow<List<OrderEntity>>

  @Query("SELECT * FROM orders WHERE id = :id LIMIT 1")
  fun observeOrderById(id: Long): Flow<OrderEntity?>

  @Query("SELECT COUNT(*) FROM orders")
  suspend fun getOrderCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertOrder(order: OrderEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertOrders(orders: List<OrderEntity>)

  @Query("UPDATE orders SET status = :status WHERE id = :orderId")
  suspend fun updateOrderStatus(orderId: Long, status: String)
}
