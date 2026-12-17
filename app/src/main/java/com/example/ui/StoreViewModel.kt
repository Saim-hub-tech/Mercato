package com.example.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.CartItemEntity
import com.example.data.local.MercatoDatabase
import com.example.data.local.OrderEntity
import com.example.data.local.ProductEntity
import com.example.data.model.CustomerCheckoutDetails
import com.example.data.model.OrderStatus
import com.example.data.model.ProductSortOption
import com.example.data.model.StoreCategories
import com.example.data.repository.LocalShopRepository
import com.example.data.repository.ShopRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

data class CartSummary(
  val itemCount: Int = 0,
  val subtotal: Double = 0.0,
  val shippingFee: Double = 0.0,
  val taxAmount: Double = 0.0,
  val totalAmount: Double = 0.0,
  val freeShippingRemaining: Double = 150.0
)

data class AdminMetrics(
  val totalRevenue: Double = 0.0,
  val totalOrders: Int = 0,
  val pendingOrders: Int = 0,
  val totalProducts: Int = 0,
  val lowStockProducts: Int = 0
)

class StoreViewModel(
  private val repository: ShopRepository
) : ViewModel() {

  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  private val _selectedCategory = MutableStateFlow(StoreCategories.ALL)
  val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

  private val _sortOption = MutableStateFlow(ProductSortOption.FEATURED)
  val sortOption: StateFlow<ProductSortOption> = _sortOption.asStateFlow()

  private val _lastPlacedOrder = MutableStateFlow<OrderEntity?>(null)
  val lastPlacedOrder: StateFlow<OrderEntity?> = _lastPlacedOrder.asStateFlow()

  private val _checkoutInProgress = MutableStateFlow(false)
  val checkoutInProgress: StateFlow<Boolean> = _checkoutInProgress.asStateFlow()

  private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
  val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

  init {
    viewModelScope.launch {
      repository.ensureInitialData()
    }
  }

  val allProducts: StateFlow<List<ProductEntity>> = repository.products
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val categories: StateFlow<List<String>> = allProducts
    .map { products ->
      val dynamicCategories = products.map { it.category }.distinct()
      val merged = (StoreCategories.defaultCategories + dynamicCategories).distinct()
      listOf(StoreCategories.ALL) + merged
    }
    .stateIn(
      viewModelScope,
      SharingStarted.WhileSubscribed(5000),
      listOf(StoreCategories.ALL) + StoreCategories.defaultCategories
    )

  val featuredProducts: StateFlow<List<ProductEntity>> = allProducts
    .map { list -> list.filter { it.isFeatured }.ifEmpty { list.take(4) } }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val filteredProducts: StateFlow<List<ProductEntity>> = combine(
    allProducts,
    _searchQuery,
    _selectedCategory,
    _sortOption
  ) { products, query, category, sort ->
    val q = query.trim().lowercase()
    val matching = products.filter { product ->
      val matchesCategory = category == StoreCategories.ALL || product.category.equals(category, ignoreCase = true)
      val matchesQuery = q.isEmpty() ||
        product.name.lowercase().contains(q) ||
        product.category.lowercase().contains(q) ||
        product.description.lowercase().contains(q) ||
        product.sku.lowercase().contains(q)
      matchesCategory && matchesQuery
    }
    when (sort) {
      ProductSortOption.FEATURED -> matching.sortedByDescending { it.isFeatured }
      ProductSortOption.PRICE_LOW_HIGH -> matching.sortedBy { it.price }
      ProductSortOption.PRICE_HIGH_LOW -> matching.sortedByDescending { it.price }
      ProductSortOption.TOP_RATED -> matching.sortedByDescending { it.rating }
    }
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val cartItems: StateFlow<List<CartItemEntity>> = repository.cartItems
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val cartSummary: StateFlow<CartSummary> = cartItems
    .map { items ->
      val count = items.sumOf { it.quantity }
      val subtotal = items.sumOf { it.unitPrice * it.quantity }
      val shipping = if (subtotal >= 150.0 || subtotal == 0.0) 0.0 else 12.0
      val tax = ((subtotal * 0.08) * 100.0).roundToInt() / 100.0
      val total = ((subtotal + shipping + tax) * 100.0).roundToInt() / 100.0
      val remaining = (150.0 - subtotal).coerceAtLeast(0.0)
      CartSummary(
        itemCount = count,
        subtotal = subtotal,
        shippingFee = shipping,
        taxAmount = tax,
        totalAmount = total,
        freeShippingRemaining = remaining
      )
    }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CartSummary())

  val orders: StateFlow<List<OrderEntity>> = repository.orders
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val adminMetrics: StateFlow<AdminMetrics> = combine(allProducts, orders) { products, orderList ->
    val activeOrders = orderList.filter { OrderStatus.fromString(it.status) != OrderStatus.CANCELLED }
    val revenue = activeOrders.sumOf { it.totalAmount }
    val pending = orderList.count {
      val st = OrderStatus.fromString(it.status)
      st == OrderStatus.PENDING || st == OrderStatus.PROCESSING
    }
    val lowStock = products.count { it.stock <= 5 }
    AdminMetrics(
      totalRevenue = revenue,
      totalOrders = orderList.size,
      pendingOrders = pending,
      totalProducts = products.size,
      lowStockProducts = lowStock
    )
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AdminMetrics())

  fun observeProduct(productId: Long): Flow<ProductEntity?> = repository.observeProduct(productId)

  fun setSearchQuery(query: String) {
    _searchQuery.value = query
  }

  fun selectCategory(category: String) {
    _selectedCategory.value = category
  }

  fun setSortOption(option: ProductSortOption) {
    _sortOption.value = option
  }

  fun addToCart(product: ProductEntity, variant: String = "", quantity: Int = 1) {
    if (product.stock <= 0) {
      _snackbarEvents.tryEmit("${product.name} is currently out of stock")
      return
    }
    viewModelScope.launch {
      repository.addToCart(product, variant, quantity)
      _snackbarEvents.tryEmit("Added ${product.name} to cart")
    }
  }

  fun updateCartQuantity(item: CartItemEntity, newQuantity: Int) {
    viewModelScope.launch {
      repository.updateCartQuantity(item, newQuantity)
    }
  }

  fun removeCartItem(item: CartItemEntity) {
    viewModelScope.launch {
      repository.removeCartItem(item.id)
      _snackbarEvents.tryEmit("Removed ${item.productName}")
    }
  }

  fun clearCart() {
    viewModelScope.launch {
      repository.clearCart()
      _snackbarEvents.tryEmit("Cart cleared")
    }
  }

  fun placeOrder(
    customerDetails: CustomerCheckoutDetails,
    onSuccess: (OrderEntity) -> Unit
  ) {
    val currentCart = cartItems.value
    if (currentCart.isEmpty() || _checkoutInProgress.value) return
    viewModelScope.launch {
      _checkoutInProgress.value = true
      try {
        val created = repository.placeOrder(customerDetails, currentCart)
        _lastPlacedOrder.value = created
        onSuccess(created)
      } finally {
        _checkoutInProgress.value = false
      }
    }
  }

  fun clearLastPlacedOrder() {
    _lastPlacedOrder.value = null
  }

  fun reorder(order: OrderEntity, onComplete: () -> Unit) {
    viewModelScope.launch {
      repository.reorderItems(order)
      _snackbarEvents.tryEmit("Items from ${order.orderNumber} added to cart")
      onComplete()
    }
  }

  fun saveProduct(product: ProductEntity, onDone: () -> Unit = {}) {
    viewModelScope.launch {
      val isNew = product.id == 0L
      repository.saveProduct(product)
      _snackbarEvents.tryEmit(if (isNew) "Product created" else "Product updated")
      onDone()
    }
  }

  fun deleteProduct(product: ProductEntity) {
    viewModelScope.launch {
      repository.deleteProduct(product)
      _snackbarEvents.tryEmit("Deleted ${product.name}")
    }
  }

  fun updateOrderStatus(order: OrderEntity, newStatus: OrderStatus) {
    viewModelScope.launch {
      repository.updateOrderStatus(order.id, newStatus)
      _snackbarEvents.tryEmit("${order.orderNumber} marked ${newStatus.label}")
    }
  }

  companion object {
    fun provideFactory(context: Context): ViewModelProvider.Factory =
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          val db = MercatoDatabase.getInstance(context.applicationContext)
          val repo = LocalShopRepository(
            productDao = db.productDao(),
            cartDao = db.cartDao(),
            orderDao = db.orderDao()
          )
          return StoreViewModel(repo) as T
        }
      }
  }
}
