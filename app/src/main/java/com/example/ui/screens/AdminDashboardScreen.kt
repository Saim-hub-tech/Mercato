package com.example.ui.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.OrderEntity
import com.example.data.local.ProductEntity
import com.example.data.model.OrderLineItem
import com.example.data.model.OrderStatus
import com.example.data.model.ProductImageCatalog
import com.example.data.model.StoreCategories
import com.example.data.model.formatCurrency
import com.example.data.model.formatOrderDate
import com.example.ui.AdminMetrics
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.OrderStatusBadge
import com.example.ui.components.ProductVisual
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
  metrics: AdminMetrics,
  products: List<ProductEntity>,
  orders: List<OrderEntity>,
  onSaveProduct: (ProductEntity) -> Unit,
  onDeleteProduct: (ProductEntity) -> Unit,
  onUpdateOrderStatus: (OrderEntity, OrderStatus) -> Unit,
  modifier: Modifier = Modifier
) {
  var selectedTab by remember { mutableIntStateOf(0) }
  var editingProduct by remember { mutableStateOf<ProductEntity?>(null) }
  var showProductEditor by remember { mutableStateOf(false) }
  var productPendingDelete by remember { mutableStateOf<ProductEntity?>(null) }

  var adminProductQuery by remember { mutableStateOf("") }
  var adminOrderStatusFilter by remember { mutableStateOf<OrderStatus?>(null) }

  val filteredProducts = remember(products, adminProductQuery) {
    val q = adminProductQuery.trim().lowercase()
    if (q.isEmpty()) products
    else products.filter {
      it.name.lowercase().contains(q) ||
        it.category.lowercase().contains(q) ||
        it.sku.lowercase().contains(q)
    }
  }

  val filteredOrders = remember(orders, adminOrderStatusFilter) {
    if (adminOrderStatusFilter == null) orders
    else orders.filter { OrderStatus.fromString(it.status) == adminOrderStatusFilter }
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    floatingActionButton = {
      if (selectedTab == 0) {
        FloatingActionButton(
          onClick = {
            editingProduct = null
            showProductEditor = true
          },
          containerColor = MaterialTheme.colorScheme.primary,
          contentColor = MaterialTheme.colorScheme.onPrimary,
          modifier = Modifier.testTag("admin_add_product_fab")
        ) {
          Icon(
            imageVector = Icons.Filled.Add,
            contentDescription = "Add new product"
          )
        }
      }
    }
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentAlignment = Alignment.TopCenter
    ) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 860.dp)
      ) {
        // Header
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column {
            Text(
              text = "STORE OPERATIONS",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.secondary
            )
            Text(
              text = "Admin Dashboard",
              style = MaterialTheme.typography.headlineMedium,
              color = MaterialTheme.colorScheme.onBackground
            )
          }
          Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.primaryContainer
          ) {
            Text(
              text = "Local SQLite",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
            )
          }
        }

        // KPI Metrics Strip
        LazyRow(
          contentPadding = PaddingValues(horizontal = 16.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          item {
            AdminKpiCard(
              label = "Total Revenue",
              value = formatCurrency(metrics.totalRevenue),
              subtitle = "${metrics.totalOrders} total orders",
              accentColor = MaterialTheme.colorScheme.primary
            )
          }
          item {
            AdminKpiCard(
              label = "Pending Orders",
              value = metrics.pendingOrders.toString(),
              subtitle = "Awaiting fulfillment",
              accentColor = WarningAmber
            )
          }
          item {
            AdminKpiCard(
              label = "Catalog Items",
              value = metrics.totalProducts.toString(),
              subtitle = "${metrics.lowStockProducts} low stock",
              accentColor = MaterialTheme.colorScheme.secondary
            )
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Tabs: Products | Orders
        TabRow(
          selectedTabIndex = selectedTab,
          containerColor = MaterialTheme.colorScheme.background
        ) {
          Tab(
            selected = selectedTab == 0,
            onClick = { selectedTab = 0 },
            text = { Text("Products (${products.size})") },
            modifier = Modifier.testTag("admin_products_tab")
          )
          Tab(
            selected = selectedTab == 1,
            onClick = { selectedTab = 1 },
            text = { Text("Orders (${orders.size})") },
            modifier = Modifier.testTag("admin_orders_tab")
          )
        }

        if (selectedTab == 0) {
          // Products Management Tab
          Column(modifier = Modifier.fillMaxSize()) {
            OutlinedTextField(
              value = adminProductQuery,
              onValueChange = { adminProductQuery = it },
              placeholder = { Text("Filter inventory by name, category, or SKU...") },
              leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
              trailingIcon = {
                if (adminProductQuery.isNotEmpty()) {
                  IconButton(onClick = { adminProductQuery = "" }) {
                    Icon(Icons.Filled.Close, contentDescription = "Clear filter")
                  }
                }
              },
              singleLine = true,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .testTag("admin_product_search")
            )

            if (filteredProducts.isEmpty()) {
              Box(
                modifier = Modifier
                  .fillMaxSize()
                  .padding(16.dp),
                contentAlignment = Alignment.Center
              ) {
                EmptyStatePanel(
                  icon = Icons.Outlined.Inventory2,
                  title = "No products in inventory",
                  message = "Add your first product using the + button below.",
                  actionLabel = "Add Product",
                  onAction = {
                    editingProduct = null
                    showProductEditor = true
                  }
                )
              }
            } else {
              LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
              ) {
                items(filteredProducts, key = { it.id }) { product ->
                  AdminProductRow(
                    product = product,
                    onEdit = {
                      editingProduct = product
                      showProductEditor = true
                    },
                    onDelete = { productPendingDelete = product }
                  )
                }
              }
            }
          }
        } else {
          // Orders Management Tab
          Column(modifier = Modifier.fillMaxSize()) {
            LazyRow(
              contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              item {
                FilterChip(
                  selected = adminOrderStatusFilter == null,
                  onClick = { adminOrderStatusFilter = null },
                  label = { Text("All (${orders.size})") }
                )
              }
              items(OrderStatus.entries) { status ->
                val count = orders.count { OrderStatus.fromString(it.status) == status }
                FilterChip(
                  selected = adminOrderStatusFilter == status,
                  onClick = { adminOrderStatusFilter = status },
                  label = { Text("${status.label} ($count)") }
                )
              }
            }

            if (filteredOrders.isEmpty()) {
              Box(
                modifier = Modifier
                  .fillMaxSize()
                  .padding(16.dp),
                contentAlignment = Alignment.Center
              ) {
                EmptyStatePanel(
                  icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                  title = "No orders match this filter",
                  message = "Orders placed by customers will appear here for status updates.",
                  actionLabel = if (adminOrderStatusFilter != null) "Show All" else null,
                  onAction = if (adminOrderStatusFilter != null) {
                    { adminOrderStatusFilter = null }
                  } else null
                )
              }
            } else {
              LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
              ) {
                items(filteredOrders, key = { it.id }) { order ->
                  AdminOrderCard(
                    order = order,
                    onStatusChange = { newStatus -> onUpdateOrderStatus(order, newStatus) }
                  )
                }
              }
            }
          }
        }
      }
    }
  }

  if (showProductEditor) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
      onDismissRequest = { showProductEditor = false },
      sheetState = sheetState
    ) {
      ProductEditorSheetContent(
        initialProduct = editingProduct,
        onSave = { updated ->
          onSaveProduct(updated)
          showProductEditor = false
        },
        onCancel = { showProductEditor = false }
      )
    }
  }

  productPendingDelete?.let { product ->
    AlertDialog(
      onDismissRequest = { productPendingDelete = null },
      title = { Text("Delete Product?") },
      text = { Text("Remove \"${product.name}\" from the store catalog? Existing past orders will still keep their receipt history.") },
      confirmButton = {
        TextButton(
          onClick = {
            onDeleteProduct(product)
            productPendingDelete = null
          },
          modifier = Modifier.testTag("confirm_delete_product")
        ) {
          Text("Delete", color = ErrorRed)
        }
      },
      dismissButton = {
        TextButton(onClick = { productPendingDelete = null }) {
          Text("Cancel")
        }
      }
    )
  }
}

@Composable
private fun AdminKpiCard(
  label: String,
  value: String,
  subtitle: String,
  accentColor: Color
) {
  Surface(
    modifier = Modifier.width(156.dp),
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
      Text(
        text = value,
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
        color = accentColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1
      )
    }
  }
}

@Composable
private fun AdminProductRow(
  product: ProductEntity,
  onEdit: () -> Unit,
  onDelete: () -> Unit
) {
  Surface(
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.testTag("admin_product_row_${product.id}")
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      ProductVisual(
        imageRef = product.imageRef,
        contentDescription = product.name,
        modifier = Modifier
          .size(68.dp)
          .clip(RoundedCornerShape(12.dp))
      )

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(3.dp)
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          Text(
            text = product.name,
            style = MaterialTheme.typography.titleSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
          )
          if (product.isFeatured) {
            Icon(
              imageVector = Icons.Filled.Star,
              contentDescription = "Featured",
              tint = Color(0xFFD99B26),
              modifier = Modifier.size(14.dp)
            )
          }
        }

        Text(
          text = "${product.category} · ${formatCurrency(product.price)}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        val stockColor = when {
          product.stock <= 0 -> ErrorRed
          product.stock <= 5 -> WarningAmber
          else -> SuccessGreen
        }
        Text(
          text = if (product.stock <= 0) "Out of Stock" else "Stock: ${product.stock} units",
          style = MaterialTheme.typography.labelSmall,
          color = stockColor
        )
      }

      Row {
        IconButton(
          onClick = onEdit,
          modifier = Modifier.testTag("admin_edit_product_${product.id}")
        ) {
          Icon(
            imageVector = Icons.Outlined.Edit,
            contentDescription = "Edit ${product.name}",
            tint = MaterialTheme.colorScheme.primary
          )
        }
        IconButton(
          onClick = onDelete,
          modifier = Modifier.testTag("admin_delete_product_${product.id}")
        ) {
          Icon(
            imageVector = Icons.Outlined.DeleteOutline,
            contentDescription = "Delete ${product.name}",
            tint = ErrorRed
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminOrderCard(
  order: OrderEntity,
  onStatusChange: (OrderStatus) -> Unit
) {
  val currentStatus = remember(order.status) { OrderStatus.fromString(order.status) }
  val lineItems = remember(order.itemsJson) { OrderLineItem.decodeList(order.itemsJson) }

  Surface(
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.testTag("admin_order_card_${order.id}")
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text(
            text = "${order.orderNumber} · ${order.customerName}",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
          )
          Text(
            text = formatOrderDate(order.createdAt),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
        OrderStatusBadge(status = currentStatus)
      }

      Text(
        text = "${order.shippingAddress}, ${order.city} ${order.postalCode} · ${order.phoneSummary()}",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      lineItems.forEach { item ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text(
            text = "${item.quantity}x ${item.productName}",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
          )
          Text(
            text = formatCurrency(item.lineTotal),
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text("Order Total (${order.paymentMethod})", style = MaterialTheme.typography.labelLarge)
        Text(
          text = formatCurrency(order.totalAmount),
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = MaterialTheme.colorScheme.primary
        )
      }

      Text(
        text = "Update Status",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        OrderStatus.entries.forEach { status ->
          val selected = status == currentStatus
          FilterChip(
            selected = selected,
            onClick = { if (!selected) onStatusChange(status) },
            label = { Text(status.label) },
            modifier = Modifier.testTag("admin_order_${order.id}_status_${status.name.lowercase()}"),
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.primary,
              selectedLabelColor = MaterialTheme.colorScheme.onPrimary
            )
          )
        }
      }
    }
  }
}

private fun OrderEntity.phoneSummary(): String =
  customerPhone.ifBlank { customerEmail }

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProductEditorSheetContent(
  initialProduct: ProductEntity?,
  onSave: (ProductEntity) -> Unit,
  onCancel: () -> Unit
) {
  val context = LocalContext.current
  var name by remember { mutableStateOf(initialProduct?.name ?: "") }
  var category by remember { mutableStateOf(initialProduct?.category ?: StoreCategories.defaultCategories.first()) }
  var priceText by remember { mutableStateOf(initialProduct?.price?.toString() ?: "") }
  var compareAtText by remember { mutableStateOf(initialProduct?.compareAtPrice?.toString() ?: "") }
  var stockText by remember { mutableStateOf(initialProduct?.stock?.toString() ?: "10") }
  var sku by remember { mutableStateOf(initialProduct?.sku ?: "") }
  var variants by remember { mutableStateOf(initialProduct?.variants ?: "") }
  var description by remember { mutableStateOf(initialProduct?.description ?: "") }
  var imageRef by remember { mutableStateOf(initialProduct?.imageRef ?: ProductImageCatalog.presets.first().key) }
  var isFeatured by remember { mutableStateOf(initialProduct?.isFeatured ?: false) }
  var showErrors by remember { mutableStateOf(false) }

  val photoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia()
  ) { uri: Uri? ->
    if (uri != null) {
      val localPath = copyPickedImageToInternalStorage(context, uri)
      if (localPath != null) {
        imageRef = localPath
      }
    }
  }

  val parsedPrice = priceText.toDoubleOrNull()
  val parsedCompareAt = compareAtText.toDoubleOrNull()
  val parsedStock = stockText.toIntOrNull()
  val isValid = name.trim().isNotEmpty() && parsedPrice != null && parsedPrice > 0.0 && parsedStock != null && parsedStock >= 0

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 20.dp)
      .padding(bottom = 28.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    Text(
      text = if (initialProduct == null) "Add New Product" else "Edit Product",
      style = MaterialTheme.typography.headlineSmall
    )

    OutlinedTextField(
      value = name,
      onValueChange = { name = it },
      label = { Text("Product Name *") },
      isError = showErrors && name.trim().isEmpty(),
      singleLine = true,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("editor_product_name")
    )

    Text("Category", style = MaterialTheme.typography.labelLarge)
    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      StoreCategories.defaultCategories.forEach { cat ->
        FilterChip(
          selected = category == cat,
          onClick = { category = cat },
          label = { Text(cat) }
        )
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      OutlinedTextField(
        value = priceText,
        onValueChange = { priceText = it },
        label = { Text("Price ($) *") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        isError = showErrors && (parsedPrice == null || parsedPrice <= 0.0),
        singleLine = true,
        modifier = Modifier
          .weight(1f)
          .testTag("editor_product_price")
      )
      OutlinedTextField(
        value = compareAtText,
        onValueChange = { compareAtText = it },
        label = { Text("Compare At ($)") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        modifier = Modifier.weight(1f)
      )
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      OutlinedTextField(
        value = stockText,
        onValueChange = { stockText = it },
        label = { Text("Stock Qty *") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        isError = showErrors && (parsedStock == null || parsedStock < 0),
        singleLine = true,
        modifier = Modifier
          .weight(1f)
          .testTag("editor_product_stock")
      )
      OutlinedTextField(
        value = sku,
        onValueChange = { sku = it },
        label = { Text("SKU (Optional)") },
        singleLine = true,
        modifier = Modifier.weight(1f)
      )
    }

    OutlinedTextField(
      value = variants,
      onValueChange = { variants = it },
      label = { Text("Options / Variants (comma-separated)") },
      placeholder = { Text("e.g. Matte Black, Warm Sand") },
      singleLine = true,
      modifier = Modifier.fillMaxWidth()
    )

    OutlinedTextField(
      value = description,
      onValueChange = { description = it },
      label = { Text("Description") },
      minLines = 2,
      maxLines = 4,
      modifier = Modifier.fillMaxWidth()
    )

    // Image Picker Section
    Text("Product Image", style = MaterialTheme.typography.labelLarge)
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      ProductVisual(
        imageRef = imageRef,
        contentDescription = "Selected product image",
        modifier = Modifier
          .size(64.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(MaterialTheme.colorScheme.surfaceVariant)
      )
      OutlinedButton(
        onClick = {
          photoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
          )
        },
        modifier = Modifier.testTag("editor_pick_photo_button")
      ) {
        Icon(
          imageVector = Icons.Outlined.AddPhotoAlternate,
          contentDescription = null,
          modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text("Upload Photo")
      }
    }

    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      items(ProductImageCatalog.presets, key = { it.key }) { preset ->
        val selected = imageRef == preset.key
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { imageRef = preset.key }
            .padding(2.dp)
        ) {
          ProductVisual(
            imageRef = preset.key,
            contentDescription = preset.label,
            modifier = Modifier
              .size(56.dp)
              .clip(RoundedCornerShape(10.dp))
              .border(
                width = if (selected) 2.5.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(10.dp)
              )
          )
        }
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column {
        Text("Feature on Home Screen", style = MaterialTheme.typography.titleSmall)
        Text("Display in Editor's Picks carousel", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
      Switch(
        checked = isFeatured,
        onCheckedChange = { isFeatured = it }
      )
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      OutlinedButton(
        onClick = onCancel,
        modifier = Modifier.weight(1f)
      ) {
        Text("Cancel")
      }
      Button(
        onClick = {
          showErrors = true
          if (isValid) {
            onSave(
              ProductEntity(
                id = initialProduct?.id ?: 0L,
                name = name.trim(),
                category = category,
                price = parsedPrice,
                compareAtPrice = parsedCompareAt?.takeIf { it > parsedPrice },
                description = description.trim().ifEmpty { "Curated boutique item in $category." },
                imageRef = imageRef,
                stock = parsedStock,
                rating = initialProduct?.rating ?: 4.8,
                reviewCount = initialProduct?.reviewCount ?: 12,
                sku = sku.trim().ifEmpty { "MRC-${(100..999).random()}" },
                variants = variants.trim(),
                isFeatured = isFeatured,
                createdAt = initialProduct?.createdAt ?: System.currentTimeMillis()
              )
            )
          }
        },
        modifier = Modifier
          .weight(1f)
          .testTag("editor_save_product_button")
      ) {
        Text(if (initialProduct == null) "Create Product" else "Save Changes")
      }
    }
  }
}

private fun copyPickedImageToInternalStorage(context: Context, uri: Uri): String? {
  return runCatching {
    val dir = File(context.filesDir, "product_images").apply { mkdirs() }
    val outFile = File(dir, "prod_${System.currentTimeMillis()}.jpg")
    context.contentResolver.openInputStream(uri)?.use { input ->
      FileOutputStream(outFile).use { output ->
        input.copyTo(output)
      }
    } ?: return null
    Uri.fromFile(outFile).toString()
  }.getOrNull()
}
