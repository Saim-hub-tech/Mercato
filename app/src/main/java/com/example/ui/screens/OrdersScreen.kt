package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.OrderEntity
import com.example.data.model.OrderLineItem
import com.example.data.model.OrderStatus
import com.example.data.model.formatCurrency
import com.example.data.model.formatOrderDate
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.OrderStatusBadge
import com.example.ui.components.ProductVisual

@Composable
fun OrdersScreen(
  orders: List<OrderEntity>,
  onReorder: (OrderEntity) -> Unit,
  onBrowseStore: () -> Unit,
  modifier: Modifier = Modifier
) {
  var statusFilter by remember { mutableStateOf<OrderStatus?>(null) }
  val filteredOrders = remember(orders, statusFilter) {
    if (statusFilter == null) orders
    else orders.filter { OrderStatus.fromString(it.status) == statusFilter }
  }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 780.dp)
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 8.dp)
      ) {
        Text(
          text = "TRACKING & RECEIPTS",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.secondary
        )
        Text(
          text = "Order History",
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onBackground
        )
      }

      LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        item {
          FilterChip(
            selected = statusFilter == null,
            onClick = { statusFilter = null },
            label = { Text("All (${orders.size})") },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.primary,
              selectedLabelColor = MaterialTheme.colorScheme.onPrimary
            )
          )
        }
        items(OrderStatus.entries) { status ->
          val count = orders.count { OrderStatus.fromString(it.status) == status }
          FilterChip(
            selected = statusFilter == status,
            onClick = { statusFilter = status },
            label = { Text("${status.label} ($count)") },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.primary,
              selectedLabelColor = MaterialTheme.colorScheme.onPrimary
            )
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
            title = if (orders.isEmpty()) "No orders placed yet" else "No matching orders",
            message = if (orders.isEmpty()) {
              "Once you complete checkout, your order status and digital receipts will appear here."
            } else {
              "Try switching the status filter above to see all orders."
            },
            actionLabel = if (orders.isEmpty()) "Explore Products" else "Show All Orders",
            onAction = {
              if (orders.isEmpty()) onBrowseStore() else statusFilter = null
            }
          )
        }
      } else {
        LazyColumn(
          contentPadding = PaddingValues(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          items(filteredOrders, key = { it.id }) { order ->
            OrderHistoryCard(
              order = order,
              onReorder = { onReorder(order) }
            )
          }
        }
      }
    }
  }
}

@Composable
private fun OrderHistoryCard(
  order: OrderEntity,
  onReorder: () -> Unit
) {
  var expanded by remember { mutableStateOf(false) }
  val status = remember(order.status) { OrderStatus.fromString(order.status) }
  val lineItems = remember(order.itemsJson) { OrderLineItem.decodeList(order.itemsJson) }
  val itemCount = remember(lineItems) { lineItems.sumOf { it.quantity } }

  Surface(
    onClick = { expanded = !expanded },
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.testTag("order_card_${order.id}")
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
            text = order.orderNumber,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
          )
          Text(
            text = formatOrderDate(order.createdAt),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
        OrderStatusBadge(status = status)
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "$itemCount ${if (itemCount == 1) "item" else "items"} · ${order.customerName}",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = formatCurrency(order.totalAmount),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary
          )
          Spacer(modifier = Modifier.width(4.dp))
          Icon(
            imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
            contentDescription = if (expanded) "Collapse details" else "Expand details"
          )
        }
      }

      AnimatedVisibility(visible = expanded) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

          lineItems.forEach { lineItem ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              ProductVisual(
                imageRef = lineItem.imageRef,
                contentDescription = lineItem.productName,
                modifier = Modifier
                  .size(48.dp)
                  .clip(RoundedCornerShape(10.dp))
              )
              Column(modifier = Modifier.weight(1f)) {
                Text(lineItem.productName, style = MaterialTheme.typography.titleSmall)
                Text(
                  text = buildString {
                    append("Qty ${lineItem.quantity}")
                    if (lineItem.variant.isNotBlank()) append(" · ${lineItem.variant}")
                  },
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
              Text(
                text = formatCurrency(lineItem.lineTotal),
                style = MaterialTheme.typography.labelLarge
              )
            }
          }

          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              text = "Delivery to: ${order.shippingAddress}, ${order.city} ${order.postalCode}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
              text = "Contact: ${order.customerEmail} · ${order.customerPhone}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
              text = "Payment: ${order.paymentMethod}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (order.deliveryNotes.isNotBlank()) {
              Text(
                text = "Note: ${order.deliveryNotes}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }

          OutlinedButton(
            onClick = onReorder,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("reorder_button_${order.id}"),
            shape = RoundedCornerShape(12.dp)
          ) {
            Icon(
              imageVector = Icons.Outlined.Replay,
              contentDescription = null,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Reorder These Items")
          }
        }
      }
    }
  }
}
