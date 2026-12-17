package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.local.ProductEntity
import com.example.data.model.formatCurrency
import com.example.ui.components.ProductVisual
import com.example.ui.components.QuantityStepper
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.SuccessGreen

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProductDetailScreen(
  product: ProductEntity?,
  onBack: () -> Unit,
  onAddToCart: (ProductEntity, String, Int) -> Unit,
  onBuyNow: (ProductEntity, String, Int) -> Unit,
  modifier: Modifier = Modifier
) {
  if (product == null) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Product not found", style = MaterialTheme.typography.titleLarge)
        Button(onClick = onBack) { Text("Back to Store") }
      }
    }
    return
  }

  val variants = remember(product.variants) { product.variantList() }
  var selectedVariant by remember(product.id, variants) {
    mutableStateOf(variants.firstOrNull().orEmpty())
  }
  var quantity by remember(product.id) { mutableIntStateOf(1) }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    bottomBar = {
      Surface(
        tonalElevation = 4.dp,
        shadowElevation = 8.dp,
        color = MaterialTheme.colorScheme.surface
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          OutlinedButton(
            onClick = { onAddToCart(product, selectedVariant, quantity) },
            enabled = product.stock > 0,
            modifier = Modifier
              .weight(1f)
              .height(50.dp)
              .testTag("detail_add_to_cart_button"),
            shape = RoundedCornerShape(14.dp)
          ) {
            Icon(
              imageVector = Icons.Outlined.ShoppingBag,
              contentDescription = null,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Add to Cart")
          }

          Button(
            onClick = { onBuyNow(product, selectedVariant, quantity) },
            enabled = product.stock > 0,
            modifier = Modifier
              .weight(1f)
              .height(50.dp)
              .testTag("detail_buy_now_button"),
            shape = RoundedCornerShape(14.dp)
          ) {
            Text(
              text = if (product.stock > 0) "Buy Now · ${formatCurrency(product.price * quantity)}"
              else "Out of Stock"
            )
          }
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
          .widthIn(max = 720.dp)
          .verticalScroll(rememberScrollState())
      ) {
        // Hero Image with floating Back button
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(310.dp)
            .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
          ProductVisual(
            imageRef = product.imageRef,
            contentDescription = product.name,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
          )

          Surface(
            modifier = Modifier
              .align(Alignment.TopStart)
              .padding(12.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
            tonalElevation = 2.dp
          ) {
            IconButton(
              onClick = onBack,
              modifier = Modifier.testTag("detail_back_button")
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Navigate back"
              )
            }
          }

          if (product.sku.isNotBlank()) {
            Surface(
              modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(14.dp),
              shape = RoundedCornerShape(20.dp),
              color = Color.Black.copy(alpha = 0.65f)
            ) {
              Text(
                text = "SKU: ${product.sku}",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
              )
            }
          }
        }

        Column(
          modifier = Modifier.padding(20.dp),
          verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
          // Category + Rating Row
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Surface(
              shape = RoundedCornerShape(20.dp),
              color = MaterialTheme.colorScheme.primaryContainer
            ) {
              Text(
                text = product.category,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
              )
            }

            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
              Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                tint = Color(0xFFD99B26),
                modifier = Modifier.size(18.dp)
              )
              Text(
                text = "${product.rating} (${product.reviewCount} reviews)",
                style = MaterialTheme.typography.labelLarge
              )
            }
          }

          // Title & Price
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
              text = product.name,
              style = MaterialTheme.typography.headlineMedium,
              color = MaterialTheme.colorScheme.onBackground
            )

            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              Text(
                text = formatCurrency(product.price),
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
              )
              if (product.compareAtPrice != null && product.compareAtPrice > product.price) {
                Text(
                  text = formatCurrency(product.compareAtPrice),
                  style = MaterialTheme.typography.titleMedium.copy(
                    textDecoration = TextDecoration.LineThrough
                  ),
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }

            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = if (product.stock > 0) SuccessGreen else ErrorRed,
                modifier = Modifier.size(16.dp)
              )
              Text(
                text = if (product.stock > 0) "In Stock · ${product.stock} units ready to ship"
                else "Currently Out of Stock",
                style = MaterialTheme.typography.bodyMedium,
                color = if (product.stock > 0) SuccessGreen else ErrorRed
              )
            }
          }

          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

          // Variants Selector
          if (variants.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Text(
                text = "Finish / Option",
                style = MaterialTheme.typography.titleSmall
              )
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                variants.forEach { variant ->
                  val selected = variant == selectedVariant
                  FilterChip(
                    selected = selected,
                    onClick = { selectedVariant = variant },
                    label = { Text(variant) },
                    modifier = Modifier.testTag("variant_chip_$variant"),
                    colors = FilterChipDefaults.filterChipColors(
                      selectedContainerColor = MaterialTheme.colorScheme.primary,
                      selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    )
                  )
                }
              }
            }
          }

          // Quantity Row
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "Quantity",
              style = MaterialTheme.typography.titleSmall
            )
            QuantityStepper(
              quantity = quantity,
              maxQuantity = product.stock.coerceAtLeast(1),
              onDecrease = { if (quantity > 1) quantity-- },
              onIncrease = { if (quantity < product.stock) quantity++ },
              testTagPrefix = "detail_qty"
            )
          }

          // Description
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
              text = "Product Overview",
              style = MaterialTheme.typography.titleMedium
            )
            Text(
              text = product.description,
              style = MaterialTheme.typography.bodyLarge,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }

          // Store Guarantees Card
          Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
          ) {
            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
              ) {
                Icon(
                  imageVector = Icons.Outlined.LocalShipping,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary
                )
                Column {
                  Text("Complimentary Express Shipping", style = MaterialTheme.typography.titleSmall)
                  Text(
                    "Free insured courier delivery on orders over $150.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }
              }
              HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
              ) {
                Icon(
                  imageVector = Icons.Outlined.VerifiedUser,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary
                )
                Column {
                  Text("2-Year Atelier Warranty", style = MaterialTheme.typography.titleSmall)
                  Text(
                    "30-day hassle-free returns and dedicated support.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}
