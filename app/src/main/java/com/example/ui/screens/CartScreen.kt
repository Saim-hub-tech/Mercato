package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.CartItemEntity
import com.example.data.model.formatCurrency
import com.example.ui.CartSummary
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.ProductVisual
import com.example.ui.components.QuantityStepper

@Composable
fun CartScreen(
  cartItems: List<CartItemEntity>,
  cartSummary: CartSummary,
  onQuantityChange: (CartItemEntity, Int) -> Unit,
  onRemoveItem: (CartItemEntity) -> Unit,
  onClearCart: () -> Unit,
  onCheckoutClick: () -> Unit,
  onBrowseStoreClick: () -> Unit,
  onProductClick: (Long) -> Unit,
  modifier: Modifier = Modifier
) {
  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 760.dp)
    ) {
      // Header
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(start = 16.dp, end = 12.dp, top = 12.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text(
            text = "YOUR BAG",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary
          )
          Text(
            text = "Shopping Cart (${cartSummary.itemCount})",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
          )
        }
        if (cartItems.isNotEmpty()) {
          TextButton(
            onClick = onClearCart,
            modifier = Modifier.testTag("clear_cart_button")
          ) {
            Text("Clear All", color = MaterialTheme.colorScheme.error)
          }
        }
      }

      if (cartItems.isEmpty()) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
          contentAlignment = Alignment.Center
        ) {
          EmptyStatePanel(
            icon = Icons.Outlined.ShoppingBag,
            title = "Your shopping cart is empty",
            message = "Explore curated headphones, leather goods, watches, and studio essentials to start your order.",
            actionLabel = "Browse Catalog",
            onAction = onBrowseStoreClick
          )
        }
      } else {
        LazyColumn(
          modifier = Modifier.weight(1f),
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          // Free Shipping Progress Banner
          item {
            val progress = (cartSummary.subtotal / 150.0).toFloat().coerceIn(0f, 1f)
            Surface(
              shape = MaterialTheme.shapes.medium,
              color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
            ) {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                  Icon(
                    imageVector = Icons.Outlined.LocalShipping,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                  )
                  Text(
                    text = if (cartSummary.freeShippingRemaining <= 0.0) {
                      "Complimentary express shipping unlocked!"
                    } else {
                      "Add ${formatCurrency(cartSummary.freeShippingRemaining)} more for free shipping"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                  )
                }
                LinearProgressIndicator(
                  progress = { progress },
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                  color = MaterialTheme.colorScheme.primary,
                  trackColor = MaterialTheme.colorScheme.surface
                )
              }
            }
          }

          // Cart Item Rows
          items(cartItems, key = { it.id }) { item ->
            CartItemRow(
              item = item,
              onDecrease = { onQuantityChange(item, item.quantity - 1) },
              onIncrease = { onQuantityChange(item, item.quantity + 1) },
              onRemove = { onRemoveItem(item) },
              onItemClick = { onProductClick(item.productId) }
            )
          }

          // Summary Breakdown Card
          item {
            Spacer(modifier = Modifier.height(4.dp))
            Surface(
              shape = MaterialTheme.shapes.large,
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
              ) {
                Text(
                  text = "Order Summary",
                  style = MaterialTheme.typography.titleMedium
                )
                SummaryLine("Subtotal", formatCurrency(cartSummary.subtotal))
                SummaryLine(
                  "Shipping",
                  if (cartSummary.shippingFee == 0.0) "FREE" else formatCurrency(cartSummary.shippingFee)
                )
                SummaryLine("Estimated Tax (8%)", formatCurrency(cartSummary.taxAmount))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = "Total",
                    style = MaterialTheme.typography.titleLarge
                  )
                  Text(
                    text = formatCurrency(cartSummary.totalAmount),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                  )
                }
              }
            }
          }

          item { Spacer(modifier = Modifier.height(8.dp)) }
        }

        // Sticky Checkout CTA Bar
        Surface(
          tonalElevation = 4.dp,
          shadowElevation = 6.dp,
          color = MaterialTheme.colorScheme.surface
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column {
              Text(
                text = "Total",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
              Text(
                text = formatCurrency(cartSummary.totalAmount),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
              )
            }
            Button(
              onClick = onCheckoutClick,
              modifier = Modifier
                .height(50.dp)
                .testTag("proceed_to_checkout_button"),
              shape = RoundedCornerShape(14.dp)
            ) {
              Text("Proceed to Checkout")
              Spacer(modifier = Modifier.width(8.dp))
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun CartItemRow(
  item: CartItemEntity,
  onDecrease: () -> Unit,
  onIncrease: () -> Unit,
  onRemove: () -> Unit,
  onItemClick: () -> Unit
) {
  Surface(
    onClick = onItemClick,
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.testTag("cart_item_${item.id}")
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      ProductVisual(
        imageRef = item.imageRef,
        contentDescription = item.productName,
        modifier = Modifier
          .size(84.dp)
          .clip(RoundedCornerShape(14.dp))
      )

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(4.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Top
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = item.productName,
              style = MaterialTheme.typography.titleSmall,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis
            )
            if (item.selectedVariant.isNotBlank()) {
              Text(
                text = item.selectedVariant,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }

          IconButton(
            onClick = onRemove,
            modifier = Modifier.testTag("remove_cart_item_${item.id}")
          ) {
            Icon(
              imageVector = Icons.Outlined.DeleteOutline,
              contentDescription = "Remove ${item.productName}",
              tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          QuantityStepper(
            quantity = item.quantity,
            onDecrease = onDecrease,
            onIncrease = onIncrease,
            testTagPrefix = "cart_qty_${item.id}"
          )
          Text(
            text = formatCurrency(item.unitPrice * item.quantity),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary
          )
        }
      }
    }
  }
}

@Composable
fun SummaryLine(label: String, value: String) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Text(
      text = value,
      style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
      color = MaterialTheme.colorScheme.onSurface
    )
  }
}
