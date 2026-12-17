package com.example.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.CartScreen
import com.example.ui.screens.CheckoutScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.ProductDetailScreen

object Routes {
  const val HOME = "home"
  const val CART = "cart"
  const val ORDERS = "orders"
  const val ADMIN = "admin"
  const val CHECKOUT = "checkout"
  const val PRODUCT_DETAIL = "product/{productId}"

  fun productDetail(productId: Long): String = "product/$productId"
}

private data class TopLevelDestination(
  val route: String,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String
)

private val TopDestinations = listOf(
  TopLevelDestination(
    route = Routes.HOME,
    label = "Shop",
    selectedIcon = Icons.Filled.Storefront,
    unselectedIcon = Icons.Outlined.Storefront,
    testTag = "nav_shop"
  ),
  TopLevelDestination(
    route = Routes.CART,
    label = "Cart",
    selectedIcon = Icons.Filled.ShoppingBag,
    unselectedIcon = Icons.Outlined.ShoppingBag,
    testTag = "nav_cart"
  ),
  TopLevelDestination(
    route = Routes.ORDERS,
    label = "Orders",
    selectedIcon = Icons.AutoMirrored.Filled.ReceiptLong,
    unselectedIcon = Icons.AutoMirrored.Outlined.ReceiptLong,
    testTag = "nav_orders"
  ),
  TopLevelDestination(
    route = Routes.ADMIN,
    label = "Admin",
    selectedIcon = Icons.Filled.AdminPanelSettings,
    unselectedIcon = Icons.Outlined.AdminPanelSettings,
    testTag = "nav_admin"
  )
)

@Composable
fun MercatoApp(
  viewModel: StoreViewModel,
  modifier: Modifier = Modifier
) {
  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = navBackStackEntry?.destination?.route

  val featuredProducts by viewModel.featuredProducts.collectAsStateWithLifecycle()
  val filteredProducts by viewModel.filteredProducts.collectAsStateWithLifecycle()
  val allProducts by viewModel.allProducts.collectAsStateWithLifecycle()
  val categories by viewModel.categories.collectAsStateWithLifecycle()
  val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
  val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
  val sortOption by viewModel.sortOption.collectAsStateWithLifecycle()
  val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
  val cartSummary by viewModel.cartSummary.collectAsStateWithLifecycle()
  val orders by viewModel.orders.collectAsStateWithLifecycle()
  val adminMetrics by viewModel.adminMetrics.collectAsStateWithLifecycle()
  val checkoutInProgress by viewModel.checkoutInProgress.collectAsStateWithLifecycle()
  val lastPlacedOrder by viewModel.lastPlacedOrder.collectAsStateWithLifecycle()

  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(Unit) {
    viewModel.snackbarEvents.collect { message ->
      snackbarHostState.currentSnackbarData?.dismiss()
      snackbarHostState.showSnackbar(message = message, duration = SnackbarDuration.Short)
    }
  }

  val showTopLevelNav = currentRoute in TopDestinations.map { it.route }

  fun navigateTopLevel(route: String) {
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) {
        saveState = true
      }
      launchSingleTop = true
      restoreState = true
    }
  }

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val useNavRail = maxWidth >= 680.dp

    Scaffold(
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      bottomBar = {
        if (showTopLevelNav && !useNavRail) {
          NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp
          ) {
            TopDestinations.forEach { dest ->
              val selected = currentRoute == dest.route
              NavigationBarItem(
                selected = selected,
                onClick = { navigateTopLevel(dest.route) },
                modifier = Modifier.testTag(dest.testTag),
                icon = {
                  BadgedBox(
                    badge = {
                      if (dest.route == Routes.CART && cartSummary.itemCount > 0) {
                        Badge(
                          containerColor = MaterialTheme.colorScheme.secondary,
                          contentColor = MaterialTheme.colorScheme.onSecondary
                        ) {
                          Text(cartSummary.itemCount.toString())
                        }
                      }
                    }
                  ) {
                    Icon(
                      imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                      contentDescription = dest.label
                    )
                  }
                },
                label = { Text(dest.label) },
                colors = NavigationBarItemDefaults.colors(
                  selectedIconColor = MaterialTheme.colorScheme.primary,
                  selectedTextColor = MaterialTheme.colorScheme.primary,
                  indicatorColor = MaterialTheme.colorScheme.primaryContainer
                )
              )
            }
          }
        }
      }
    ) { innerPadding ->
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
      ) {
        if (showTopLevelNav && useNavRail) {
          NavigationRail(
            containerColor = MaterialTheme.colorScheme.surface
          ) {
            TopDestinations.forEach { dest ->
              val selected = currentRoute == dest.route
              NavigationRailItem(
                selected = selected,
                onClick = { navigateTopLevel(dest.route) },
                modifier = Modifier.testTag(dest.testTag),
                icon = {
                  BadgedBox(
                    badge = {
                      if (dest.route == Routes.CART && cartSummary.itemCount > 0) {
                        Badge(
                          containerColor = MaterialTheme.colorScheme.secondary,
                          contentColor = MaterialTheme.colorScheme.onSecondary
                        ) {
                          Text(cartSummary.itemCount.toString())
                        }
                      }
                    }
                  ) {
                    Icon(
                      imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                      contentDescription = dest.label
                    )
                  }
                },
                label = { Text(dest.label) }
              )
            }
          }
        }

        NavHost(
          navController = navController,
          startDestination = Routes.HOME,
          modifier = Modifier.weight(1f)
        ) {
          composable(Routes.HOME) {
            HomeScreen(
              featuredProducts = featuredProducts,
              filteredProducts = filteredProducts,
              categories = categories,
              selectedCategory = selectedCategory,
              searchQuery = searchQuery,
              sortOption = sortOption,
              cartItemCount = cartSummary.itemCount,
              onSearchQueryChange = viewModel::setSearchQuery,
              onCategorySelect = viewModel::selectCategory,
              onSortSelect = viewModel::setSortOption,
              onProductClick = { product ->
                navController.navigate(Routes.productDetail(product.id))
              },
              onQuickAddClick = { product ->
                viewModel.addToCart(product)
              },
              onOpenCart = { navigateTopLevel(Routes.CART) }
            )
          }

          composable(
            route = Routes.PRODUCT_DETAIL,
            arguments = listOf(navArgument("productId") { type = NavType.LongType })
          ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getLong("productId") ?: 0L
            val product by viewModel.observeProduct(productId).collectAsStateWithLifecycle(initialValue = null)
            ProductDetailScreen(
              product = product,
              onBack = { navController.popBackStack() },
              onAddToCart = { prod, variant, qty ->
                viewModel.addToCart(prod, variant, qty)
              },
              onBuyNow = { prod, variant, qty ->
                viewModel.addToCart(prod, variant, qty)
                navController.navigate(Routes.CART) {
                  popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                  }
                  launchSingleTop = true
                }
              }
            )
          }

          composable(Routes.CART) {
            CartScreen(
              cartItems = cartItems,
              cartSummary = cartSummary,
              onQuantityChange = viewModel::updateCartQuantity,
              onRemoveItem = viewModel::removeCartItem,
              onClearCart = viewModel::clearCart,
              onCheckoutClick = {
                viewModel.clearLastPlacedOrder()
                navController.navigate(Routes.CHECKOUT)
              },
              onBrowseStoreClick = { navigateTopLevel(Routes.HOME) },
              onProductClick = { productId ->
                navController.navigate(Routes.productDetail(productId))
              }
            )
          }

          composable(Routes.CHECKOUT) {
            CheckoutScreen(
              cartItems = cartItems,
              cartSummary = cartSummary,
              isSubmitting = checkoutInProgress,
              placedOrder = lastPlacedOrder,
              onBack = { navController.popBackStack() },
              onPlaceOrder = { customerDetails ->
                viewModel.placeOrder(customerDetails) {}
              },
              onViewOrders = {
                viewModel.clearLastPlacedOrder()
                navController.navigate(Routes.ORDERS) {
                  popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                  }
                  launchSingleTop = true
                }
              },
              onContinueShopping = {
                viewModel.clearLastPlacedOrder()
                navController.navigate(Routes.HOME) {
                  popUpTo(navController.graph.findStartDestination().id) {
                    inclusive = false
                  }
                  launchSingleTop = true
                }
              }
            )
          }

          composable(Routes.ORDERS) {
            OrdersScreen(
              orders = orders,
              onReorder = { order ->
                viewModel.reorder(order) {
                  navigateTopLevel(Routes.CART)
                }
              },
              onBrowseStore = { navigateTopLevel(Routes.HOME) }
            )
          }

          composable(Routes.ADMIN) {
            AdminDashboardScreen(
              metrics = adminMetrics,
              products = allProducts,
              orders = orders,
              onSaveProduct = viewModel::saveProduct,
              onDeleteProduct = viewModel::deleteProduct,
              onUpdateOrderStatus = viewModel::updateOrderStatus
            )
          }
        }
      }
    }
  }
}
