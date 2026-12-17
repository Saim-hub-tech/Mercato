package com.example.data.repository

import com.example.data.local.CartDao
import com.example.data.local.CartItemEntity
import com.example.data.local.OrderDao
import com.example.data.local.OrderEntity
import com.example.data.local.ProductDao
import com.example.data.local.ProductEntity
import com.example.data.local.SampleCatalogSeeder
import com.example.data.model.CustomerCheckoutDetails
import com.example.data.model.OrderLineItem
import com.example.data.model.OrderStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.math.roundToInt

/**
 * Abstraction for all store data operations.
 * Currently backed by [LocalShopRepository] (Room SQLite).
 * To connect a cloud database (e.g., Firebase Firestore or REST API),
 * create another implementation of [ShopRepository] and swap it in [MercatoAppContainer].
 */
interface ShopRepository {
  val products: Flow<List<ProductEntity>>
  val cartItems: Flow<List<CartItemEntity>>
  val orders: Flow<List<OrderEntity>>

  suspend fun ensureInitialData()
  fun observeProduct(productId: Long): Flow<ProductEntity?>

  suspend fun addToCart(product: ProductEntity, variant: String, quantity: Int = 1)
  suspend fun updateCartQuantity(cartItem: CartItemEntity, newQuantity: Int)
  suspend fun removeCartItem(cartItemId: Long)
  suspend fun clearCart()

  suspend fun placeOrder(
    customer: CustomerCheckoutDetails,
    cartItems: List<CartItemEntity>
  ): OrderEntity

  suspend fun reorderItems(order: OrderEntity)

  // Admin operations
  suspend fun saveProduct(product: ProductEntity): Long
  suspend fun deleteProduct(product: ProductEntity)
  suspend fun updateOrderStatus(orderId: Long, status: OrderStatus)
}

class LocalShopRepository(
  private val productDao: ProductDao,
  private val cartDao: CartDao,
  private val orderDao: OrderDao
) : ShopRepository {

  private val seedMutex = Mutex()
  private var seeded = false

  override val products: Flow<List<ProductEntity>> = productDao.observeAllProducts()
  override val cartItems: Flow<List<CartItemEntity>> = cartDao.observeCartItems()
  override val orders: Flow<List<OrderEntity>> = orderDao.observeAllOrders()

  override suspend fun ensureInitialData() {
    if (seeded) return
    seedMutex.withLock {
      if (seeded) return
      if (productDao.getProductCount() == 0) {
        productDao.insertProducts(SampleCatalogSeeder.sampleProducts())
      }
      if (orderDao.getOrderCount() == 0) {
        orderDao.insertOrders(SampleCatalogSeeder.sampleOrders())
      }
      seeded = true
    }
  }

  override fun observeProduct(productId: Long): Flow<ProductEntity?> =
    productDao.observeProductById(productId)

  override suspend fun addToCart(product: ProductEntity, variant: String, quantity: Int) {
    val normalizedVariant = variant.ifBlank { product.variantList().firstOrNull().orEmpty() }
    val existing = cartDao.findCartItem(product.id, normalizedVariant)
    if (existing != null) {
      val updatedQty = (existing.quantity + quantity).coerceAtMost(product.stock.coerceAtLeast(1))
      cartDao.updateCartItem(existing.copy(quantity = updatedQty))
    } else {
      cartDao.insertCartItem(
        CartItemEntity(
          productId = product.id,
          productName = product.name,
          productCategory = product.category,
          unitPrice = product.price,
          imageRef = product.imageRef,
          selectedVariant = normalizedVariant,
          quantity = quantity.coerceAtLeast(1)
        )
      )
    }
  }

  override suspend fun updateCartQuantity(cartItem: CartItemEntity, newQuantity: Int) {
    if (newQuantity <= 0) {
      cartDao.deleteCartItemById(cartItem.id)
    } else {
      cartDao.updateCartItem(cartItem.copy(quantity = newQuantity))
    }
  }

  override suspend fun removeCartItem(cartItemId: Long) {
    cartDao.deleteCartItemById(cartItemId)
  }

  override suspend fun clearCart() {
    cartDao.clearCart()
  }

  override suspend fun placeOrder(
    customer: CustomerCheckoutDetails,
    cartItems: List<CartItemEntity>
  ): OrderEntity {
    val lineItems = cartItems.map {
      OrderLineItem(
        productId = it.productId,
        productName = it.productName,
        variant = it.selectedVariant,
        unitPrice = it.unitPrice,
        quantity = it.quantity,
        imageRef = it.imageRef
      )
    }
    val subtotal = lineItems.sumOf { it.lineTotal }
    val shippingFee = if (subtotal >= 150.0 || subtotal == 0.0) 0.0 else 12.0
    val taxAmount = ((subtotal * 0.08) * 100.0).roundToInt() / 100.0
    val totalAmount = ((subtotal + shippingFee + taxAmount) * 100.0).roundToInt() / 100.0
    val nextNumber = 1001 + orderDao.getOrderCount()

    val order = OrderEntity(
      orderNumber = "MRC-$nextNumber",
      customerName = customer.fullName.trim(),
      customerEmail = customer.email.trim(),
      customerPhone = customer.phone.trim(),
      shippingAddress = customer.shippingAddress.trim(),
      city = customer.city.trim(),
      postalCode = customer.postalCode.trim(),
      deliveryNotes = customer.deliveryNotes.trim(),
      paymentMethod = customer.paymentMethod,
      subtotal = subtotal,
      shippingFee = shippingFee,
      taxAmount = taxAmount,
      totalAmount = totalAmount,
      status = OrderStatus.PENDING.name,
      itemsJson = OrderLineItem.encodeList(lineItems),
      createdAt = System.currentTimeMillis()
    )

    val insertedId = orderDao.insertOrder(order)
    cartItems.forEach { cartItem ->
      productDao.decrementStock(cartItem.productId, cartItem.quantity)
    }
    cartDao.clearCart()
    return order.copy(id = insertedId)
  }

  override suspend fun reorderItems(order: OrderEntity) {
    val items = OrderLineItem.decodeList(order.itemsJson)
    items.forEach { lineItem ->
      val currentProduct = productDao.getProductById(lineItem.productId)
      if (currentProduct != null && currentProduct.stock > 0) {
        addToCart(currentProduct, lineItem.variant, lineItem.quantity.coerceAtMost(currentProduct.stock))
      }
    }
  }

  override suspend fun saveProduct(product: ProductEntity): Long {
    return if (product.id == 0L) {
      productDao.insertProduct(product.copy(createdAt = System.currentTimeMillis()))
    } else {
      productDao.updateProduct(product)
      product.id
    }
  }

  override suspend fun deleteProduct(product: ProductEntity) {
    productDao.deleteProduct(product)
  }

  override suspend fun updateOrderStatus(orderId: Long, status: OrderStatus) {
    orderDao.updateOrderStatus(orderId, status.name)
  }
}
