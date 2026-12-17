package com.example

import com.example.data.local.CartDao
import com.example.data.local.CartItemEntity
import com.example.data.local.OrderDao
import com.example.data.local.OrderEntity
import com.example.data.local.ProductDao
import com.example.data.local.ProductEntity
import com.example.data.model.CustomerCheckoutDetails
import com.example.data.model.OrderLineItem
import com.example.data.model.OrderStatus
import com.example.data.repository.LocalShopRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class StoreRepositoryUnitTest {

  private lateinit var repo: LocalShopRepository

  @Before
  fun setUp() {
    repo = LocalShopRepository(FakeProductDao(), FakeCartDao(), FakeOrderDao())
  }

  @Test
  fun seedCatalog_addToCart_placeOrder_andUpdateStatus() = runBlocking {
    repo.ensureInitialData()
    val products = repo.products.first()
    assertTrue("Expected seeded sample products", products.size >= 7)

    val firstProduct = products.first()
    val startingStock = firstProduct.stock
    repo.addToCart(firstProduct, firstProduct.variantList().firstOrNull().orEmpty(), 2)

    val cart = repo.cartItems.first()
    assertEquals(1, cart.size)
    assertEquals(2, cart.first().quantity)

    val placed = repo.placeOrder(
      customer = CustomerCheckoutDetails(
        fullName = "Jordan Lee",
        email = "jordan@example.com",
        phone = "555-123-4567",
        shippingAddress = "100 Market St",
        city = "San Francisco",
        postalCode = "94105",
        paymentMethod = "Card on Delivery"
      ),
      cartItems = cart
    )

    assertEquals(OrderStatus.PENDING.name, placed.status)
    assertTrue(repo.cartItems.first().isEmpty())

    val updatedProduct = repo.observeProduct(firstProduct.id).first()!!
    assertEquals(startingStock - 2, updatedProduct.stock)

    repo.updateOrderStatus(placed.id, OrderStatus.SHIPPED)
    val orders = repo.orders.first()
    assertEquals(OrderStatus.SHIPPED.name, orders.first { it.id == placed.id }.status)
  }

  @Test
  fun adminProductCrud_savesUpdatesAndDeletes() = runBlocking {
    repo.ensureInitialData()
    val newId = repo.saveProduct(
      ProductEntity(
        name = "Brass Desk Lamp",
        category = "Workspace",
        price = 179.0,
        description = "Warm dimmable architectural lamp.",
        imageRef = "img_hero_banner",
        stock = 12
      )
    )
    assertTrue(newId > 0)

    val created = repo.observeProduct(newId).first()!!
    assertEquals("Brass Desk Lamp", created.name)

    repo.saveProduct(created.copy(price = 159.0, stock = 9))
    val edited = repo.observeProduct(newId).first()!!
    assertEquals(159.0, edited.price, 0.01)
    assertEquals(9, edited.stock)

    repo.deleteProduct(edited)
    assertTrue(repo.products.first().none { it.id == newId })
  }

  @Test
  fun orderLineItemJson_roundTripPreservesData() {
    val items = listOf(
      OrderLineItem(1L, "Headphones", "Matte Charcoal", 249.0, 2, "img_prod_headphones")
    )
    val encoded = OrderLineItem.encodeList(items)
    val decoded = OrderLineItem.decodeList(encoded)
    assertEquals(items, decoded)
  }

  private class FakeProductDao : ProductDao {
    private val state = MutableStateFlow<List<ProductEntity>>(emptyList())
    private var nextId = 1L

    override fun observeAllProducts(): Flow<List<ProductEntity>> = state
    override fun observeProductById(id: Long): Flow<ProductEntity?> =
      state.map { list -> list.firstOrNull { it.id == id } }

    override suspend fun getProductById(id: Long): ProductEntity? =
      state.value.firstOrNull { it.id == id }

    override suspend fun getProductCount(): Int = state.value.size

    override suspend fun insertProduct(product: ProductEntity): Long {
      val id = if (product.id == 0L) nextId++ else product.id
      val saved = product.copy(id = id)
      state.value = state.value.filterNot { it.id == id } + saved
      return id
    }

    override suspend fun insertProducts(products: List<ProductEntity>) {
      products.forEach { insertProduct(it) }
    }

    override suspend fun updateProduct(product: ProductEntity) {
      state.value = state.value.map { if (it.id == product.id) product else it }
    }

    override suspend fun deleteProduct(product: ProductEntity) {
      state.value = state.value.filterNot { it.id == product.id }
    }

    override suspend fun decrementStock(productId: Long, quantity: Int) {
      state.value = state.value.map {
        if (it.id == productId) it.copy(stock = (it.stock - quantity).coerceAtLeast(0)) else it
      }
    }
  }

  private class FakeCartDao : CartDao {
    private val state = MutableStateFlow<List<CartItemEntity>>(emptyList())
    private var nextId = 1L

    override fun observeCartItems(): Flow<List<CartItemEntity>> = state

    override suspend fun findCartItem(productId: Long, variant: String): CartItemEntity? =
      state.value.firstOrNull { it.productId == productId && it.selectedVariant == variant }

    override suspend fun insertCartItem(item: CartItemEntity): Long {
      val id = if (item.id == 0L) nextId++ else item.id
      state.value = state.value + item.copy(id = id)
      return id
    }

    override suspend fun updateCartItem(item: CartItemEntity) {
      state.value = state.value.map { if (it.id == item.id) item else it }
    }

    override suspend fun deleteCartItemById(id: Long) {
      state.value = state.value.filterNot { it.id == id }
    }

    override suspend fun clearCart() {
      state.value = emptyList()
    }
  }

  private class FakeOrderDao : OrderDao {
    private val state = MutableStateFlow<List<OrderEntity>>(emptyList())
    private var nextId = 1L

    override fun observeAllOrders(): Flow<List<OrderEntity>> = state
    override fun observeOrderById(id: Long): Flow<OrderEntity?> =
      state.map { list -> list.firstOrNull { it.id == id } }

    override suspend fun getOrderCount(): Int = state.value.size

    override suspend fun insertOrder(order: OrderEntity): Long {
      val id = if (order.id == 0L) nextId++ else order.id
      state.value = listOf(order.copy(id = id)) + state.value
      return id
    }

    override suspend fun insertOrders(orders: List<OrderEntity>) {
      orders.forEach { insertOrder(it) }
    }

    override suspend fun updateOrderStatus(orderId: Long, status: String) {
      state.value = state.value.map { if (it.id == orderId) it.copy(status = status) else it }
    }
  }
}
