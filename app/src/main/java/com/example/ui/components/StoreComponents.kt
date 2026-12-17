package com.example.ui.components

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Chair
import androidx.compose.material.icons.outlined.Desk
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Watch
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.ProductEntity
import com.example.data.model.OrderStatus
import com.example.data.model.ProductImageCatalog
import com.example.data.model.StoreCategories
import com.example.data.model.formatCurrency
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber

@Composable
fun ProductVisual(
  imageRef: String,
  contentDescription: String,
  modifier: Modifier = Modifier,
  contentScale: ContentScale = ContentScale.Crop
) {
  val bundledResId = ProductImageCatalog.drawableForKey(imageRef)
  if (bundledResId != null) {
    Image(
      painter = painterResource(id = bundledResId),
      contentDescription = contentDescription,
      modifier = modifier,
      contentScale = contentScale
    )
  } else if (imageRef.startsWith("content://") || imageRef.startsWith("file://") || imageRef.startsWith("http")) {
    AsyncImage(
      model = Uri.parse(imageRef),
      contentDescription = contentDescription,
      modifier = modifier,
      contentScale = contentScale,
      placeholder = painterResource(id = R.drawable.img_hero_banner),
      error = painterResource(id = R.drawable.img_hero_banner)
    )
  } else {
    Image(
      painter = painterResource(id = R.drawable.img_hero_banner),
      contentDescription = contentDescription,
      modifier = modifier,
      contentScale = contentScale
    )
  }
}

fun categoryIconFor(category: String): ImageVector = when (category) {
  "Audio & Tech" -> Icons.Outlined.Headphones
  "Watches" -> Icons.Outlined.Watch
  "Leather Goods" -> Icons.Outlined.ShoppingBag
  "Workspace" -> Icons.Outlined.Desk
  "Home & Living" -> Icons.Outlined.Chair
  else -> Icons.Outlined.Category
}

@Composable
fun CategoryFilterStrip(
  categories: List<String>,
  selectedCategory: String,
  onCategorySelected: (String) -> Unit,
  modifier: Modifier = Modifier
) {
  LazyRow(
    modifier = modifier.fillMaxWidth(),
    contentPadding = PaddingValues(horizontal = 16.dp),
    horizontalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    items(categories, key = { it }) { category ->
      val isSelected = category == selectedCategory
      FilterChip(
        selected = isSelected,
        onClick = { onCategorySelected(category) },
        modifier = Modifier.testTag("category_chip_${category.lowercase().replace(" ", "_")}"),
        leadingIcon = if (category != StoreCategories.ALL) {
          {
            Icon(
              imageVector = categoryIconFor(category),
              contentDescription = null,
              modifier = Modifier.size(18.dp)
            )
          }
        } else null,
        label = {
          Text(
            text = category,
            style = MaterialTheme.typography.labelLarge
          )
        },
        shape = RoundedCornerShape(24.dp),
        colors = FilterChipDefaults.filterChipColors(
          selectedContainerColor = MaterialTheme.colorScheme.primary,
          selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
          selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
          containerColor = MaterialTheme.colorScheme.surface,
          labelColor = MaterialTheme.colorScheme.onSurface
        ),
        border = FilterChipDefaults.filterChipBorder(
          enabled = true,
          selected = isSelected,
          borderColor = MaterialTheme.colorScheme.outlineVariant
        )
      )
    }
  }
}

@Composable
fun ProductCard(
  product: ProductEntity,
  onProductClick: () -> Unit,
  onQuickAddClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  Surface(
    modifier = modifier
      .fillMaxWidth()
      .clip(MaterialTheme.shapes.large)
      .clickable(onClick = onProductClick)
      .testTag("product_card_${product.id}"),
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 1.dp,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
  ) {
    Column {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(156.dp)
          .background(MaterialTheme.colorScheme.surfaceVariant)
      ) {
        ProductVisual(
          imageRef = product.imageRef,
          contentDescription = product.name,
          modifier = Modifier.fillMaxSize()
        )

        // Category or discount pill
        if (product.compareAtPrice != null && product.compareAtPrice > product.price) {
          val pct = (((product.compareAtPrice - product.price) / product.compareAtPrice) * 100).toInt()
          Surface(
            modifier = Modifier
              .align(Alignment.TopStart)
              .padding(10.dp),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.secondary
          ) {
            Text(
              text = "-$pct%",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSecondary,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
          }
        } else if (product.stock in 1..5) {
          Surface(
            modifier = Modifier
              .align(Alignment.TopStart)
              .padding(10.dp),
            shape = RoundedCornerShape(20.dp),
            color = WarningAmber.copy(alpha = 0.92f)
          ) {
            Text(
              text = "Only ${product.stock} left",
              style = MaterialTheme.typography.labelSmall,
              color = Color.White,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
          }
        } else if (product.stock == 0) {
          Surface(
            modifier = Modifier
              .align(Alignment.TopStart)
              .padding(10.dp),
            shape = RoundedCornerShape(20.dp),
            color = Color.Black.copy(alpha = 0.72f)
          ) {
            Text(
              text = "Sold Out",
              style = MaterialTheme.typography.labelSmall,
              color = Color.White,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
          }
        }

        // Quick Add Button with full 48dp touch target
        Surface(
          modifier = Modifier
            .align(Alignment.BottomEnd)
            .padding(4.dp),
          shape = CircleShape,
          color = Color.Transparent
        ) {
          IconButton(
            onClick = onQuickAddClick,
            enabled = product.stock > 0,
            modifier = Modifier.testTag("quick_add_${product.id}")
          ) {
            Box(
              modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(
                  if (product.stock > 0) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.surfaceVariant
                ),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = "Add ${product.name} to cart",
                tint = if (product.stock > 0) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
              )
            }
          }
        }
      }

      Column(
        modifier = Modifier.padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
      ) {
        Text(
          text = product.category.uppercase(),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
        Text(
          text = product.name,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
          minLines = 2
        )
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          Icon(
            imageVector = Icons.Filled.Star,
            contentDescription = null,
            tint = Color(0xFFD99B26),
            modifier = Modifier.size(14.dp)
          )
          Text(
            text = "${product.rating}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = "(${product.reviewCount})",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          modifier = Modifier.padding(top = 2.dp)
        ) {
          Text(
            text = formatCurrency(product.price),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary
          )
          if (product.compareAtPrice != null && product.compareAtPrice > product.price) {
            Text(
              text = formatCurrency(product.compareAtPrice),
              style = MaterialTheme.typography.bodySmall.copy(
                textDecoration = TextDecoration.LineThrough
              ),
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
      }
    }
  }
}

@Composable
fun QuantityStepper(
  quantity: Int,
  maxQuantity: Int = 99,
  onDecrease: () -> Unit,
  onIncrease: () -> Unit,
  testTagPrefix: String = "stepper",
  modifier: Modifier = Modifier
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(24.dp),
    color = MaterialTheme.colorScheme.surfaceVariant,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically
    ) {
      IconButton(
        onClick = onDecrease,
        modifier = Modifier.testTag("${testTagPrefix}_decrease")
      ) {
        Icon(
          imageVector = Icons.Filled.Remove,
          contentDescription = "Decrease quantity",
          modifier = Modifier.size(18.dp)
        )
      }
      Text(
        text = quantity.toString(),
        style = MaterialTheme.typography.titleSmall,
        modifier = Modifier.padding(horizontal = 4.dp)
      )
      IconButton(
        onClick = onIncrease,
        enabled = quantity < maxQuantity,
        modifier = Modifier.testTag("${testTagPrefix}_increase")
      ) {
        Icon(
          imageVector = Icons.Filled.Add,
          contentDescription = "Increase quantity",
          modifier = Modifier.size(18.dp)
        )
      }
    }
  }
}

@Composable
fun OrderStatusBadge(
  status: OrderStatus,
  modifier: Modifier = Modifier
) {
  val (bgColor, textColor) = when (status) {
    OrderStatus.PENDING -> WarningAmber.copy(alpha = 0.14f) to WarningAmber
    OrderStatus.PROCESSING -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.primary
    OrderStatus.SHIPPED -> Color(0xFF1E5F8A).copy(alpha = 0.14f) to Color(0xFF1E5F8A)
    OrderStatus.DELIVERED -> SuccessGreen.copy(alpha = 0.14f) to SuccessGreen
    OrderStatus.CANCELLED -> ErrorRed.copy(alpha = 0.12f) to ErrorRed
  }

  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(20.dp),
    color = bgColor
  ) {
    Text(
      text = status.label,
      style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
      color = textColor,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
    )
  }
}

@Composable
fun EmptyStatePanel(
  icon: ImageVector,
  title: String,
  message: String,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null,
  modifier: Modifier = Modifier
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(32.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Box(
        modifier = Modifier
          .size(64.dp)
          .clip(CircleShape)
          .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(30.dp)
        )
      }
      Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface
      )
      Text(
        text = message,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
      if (actionLabel != null && onAction != null) {
        Spacer(modifier = Modifier.height(4.dp))
        Button(
          onClick = onAction,
          modifier = Modifier.testTag("empty_state_action_button")
        ) {
          Text(actionLabel)
        }
      }
    }
  }
}
