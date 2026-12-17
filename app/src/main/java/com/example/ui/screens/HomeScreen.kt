package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ProductEntity
import com.example.data.model.ProductSortOption
import com.example.data.model.StoreCategories
import com.example.data.model.formatCurrency
import com.example.ui.components.CategoryFilterStrip
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.ProductCard
import com.example.ui.components.ProductVisual

@Composable
fun HomeScreen(
  featuredProducts: List<ProductEntity>,
  filteredProducts: List<ProductEntity>,
  categories: List<String>,
  selectedCategory: String,
  searchQuery: String,
  sortOption: ProductSortOption,
  cartItemCount: Int,
  onSearchQueryChange: (String) -> Unit,
  onCategorySelect: (String) -> Unit,
  onSortSelect: (ProductSortOption) -> Unit,
  onProductClick: (ProductEntity) -> Unit,
  onQuickAddClick: (ProductEntity) -> Unit,
  onOpenCart: () -> Unit,
  modifier: Modifier = Modifier
) {
  var sortMenuExpanded by remember { mutableStateOf(false) }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter
  ) {
    LazyVerticalGrid(
      columns = GridCells.Adaptive(minSize = 164.dp),
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 900.dp),
      contentPadding = PaddingValues(bottom = 24.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      // Top Store Header
      item(span = { GridItemSpan(maxLineSpan) }) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 12.dp, top = 12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column {
            Text(
              text = "MERCATO ATELIER",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.secondary
            )
            Text(
              text = "Curated Goods",
              style = MaterialTheme.typography.displaySmall,
              color = MaterialTheme.colorScheme.onBackground
            )
          }

          IconButton(
            onClick = onOpenCart,
            modifier = Modifier.testTag("home_cart_button")
          ) {
            BadgedBox(
              badge = {
                if (cartItemCount > 0) {
                  Badge(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary
                  ) {
                    Text(cartItemCount.toString())
                  }
                }
              }
            ) {
              Icon(
                imageVector = Icons.Outlined.ShoppingBag,
                contentDescription = "Open shopping cart",
                tint = MaterialTheme.colorScheme.onBackground
              )
            }
          }
        }
      }

      // Search & Sort Bar
      item(span = { GridItemSpan(maxLineSpan) }) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            modifier = Modifier
              .weight(1f)
              .testTag("home_search_input"),
            placeholder = {
              Text(
                text = "Search headphones, leather, watches...",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            },
            leadingIcon = {
              Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = "Search products"
              )
            },
            trailingIcon = {
              if (searchQuery.isNotEmpty()) {
                IconButton(
                  onClick = { onSearchQueryChange("") },
                  modifier = Modifier.testTag("clear_search_button")
                ) {
                  Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Clear search"
                  )
                }
              }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
              focusedContainerColor = MaterialTheme.colorScheme.surface,
              unfocusedContainerColor = MaterialTheme.colorScheme.surface,
              focusedBorderColor = MaterialTheme.colorScheme.primary,
              unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
            )
          )

          Box {
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
              IconButton(
                onClick = { sortMenuExpanded = true },
                modifier = Modifier.testTag("sort_menu_button")
              ) {
                Icon(
                  imageVector = Icons.Outlined.Tune,
                  contentDescription = "Sort products",
                  tint = MaterialTheme.colorScheme.onSurface
                )
              }
            }

            DropdownMenu(
              expanded = sortMenuExpanded,
              onDismissRequest = { sortMenuExpanded = false }
            ) {
              ProductSortOption.entries.forEach { option ->
                DropdownMenuItem(
                  text = {
                    Text(
                      text = option.label,
                      fontWeight = if (option == sortOption) FontWeight.Bold else FontWeight.Normal,
                      color = if (option == sortOption) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    )
                  },
                  leadingIcon = {
                    Icon(
                      imageVector = Icons.Filled.Sort,
                      contentDescription = null,
                      modifier = Modifier.size(18.dp)
                    )
                  },
                  onClick = {
                    onSortSelect(option)
                    sortMenuExpanded = false
                  }
                )
              }
            }
          }
        }
      }

      // Hero Banner (shown when not actively searching)
      if (searchQuery.isBlank() && selectedCategory == StoreCategories.ALL) {
        item(span = { GridItemSpan(maxLineSpan) }) {
          HeroCollectionBanner(
            onExploreClick = {
              onCategorySelect("Workspace")
            },
            modifier = Modifier.padding(horizontal = 16.dp)
          )
        }

        // Featured Horizontal Carousel
        if (featuredProducts.isNotEmpty()) {
          item(span = { GridItemSpan(maxLineSpan) }) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = "Editor's Picks",
                  style = MaterialTheme.typography.headlineSmall,
                  color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                  text = "Free shipping over $150",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.primary
                )
              }

              LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
              ) {
                items(featuredProducts, key = { "featured_${it.id}" }) { product ->
                  FeaturedShowcaseCard(
                    product = product,
                    onClick = { onProductClick(product) }
                  )
                }
              }
            }
          }
        }
      }

      // Category Chips
      item(span = { GridItemSpan(maxLineSpan) }) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "Browse by Category",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(horizontal = 16.dp)
          )
          CategoryFilterStrip(
            categories = categories,
            selectedCategory = selectedCategory,
            onCategorySelected = onCategorySelect
          )
        }
      }

      // Catalog Section Header
      item(span = { GridItemSpan(maxLineSpan) }) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          val heading = when {
            searchQuery.isNotBlank() -> "Results for \"$searchQuery\""
            selectedCategory != StoreCategories.ALL -> selectedCategory
            else -> "All Products"
          }
          Text(
            text = heading,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
          )
          Row(verticalAlignment = Alignment.CenterVertically) {
            if (selectedCategory != StoreCategories.ALL || searchQuery.isNotBlank()) {
              TextButton(
                onClick = {
                  onCategorySelect(StoreCategories.ALL)
                  onSearchQueryChange("")
                },
                modifier = Modifier.testTag("reset_filters_button")
              ) {
                Text("Reset")
              }
            }
            Text(
              text = "${filteredProducts.size} items",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
      }

      // Product Grid or Empty State
      if (filteredProducts.isEmpty()) {
        item(span = { GridItemSpan(maxLineSpan) }) {
          EmptyStatePanel(
            icon = Icons.Outlined.SearchOff,
            title = "No matching products",
            message = "Try a different keyword or clear the active category filter to view the full catalog.",
            actionLabel = "Show All Products",
            onAction = {
              onCategorySelect(StoreCategories.ALL)
              onSearchQueryChange("")
            },
            modifier = Modifier.padding(horizontal = 16.dp)
          )
        }
      } else {
        items(filteredProducts, key = { it.id }) { product ->
          val index = filteredProducts.indexOf(product)
          val isLeft = index % 2 == 0
          ProductCard(
            product = product,
            onProductClick = { onProductClick(product) },
            onQuickAddClick = { onQuickAddClick(product) },
            modifier = Modifier.padding(
              start = if (isLeft) 16.dp else 0.dp,
              end = if (!isLeft) 16.dp else 0.dp
            )
          )
        }
      }
    }
  }
}

@Composable
private fun HeroCollectionBanner(
  onExploreClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  Surface(
    modifier = modifier
      .fillMaxWidth()
      .height(210.dp)
      .clip(MaterialTheme.shapes.extraLarge)
      .clickable(onClick = onExploreClick)
      .testTag("hero_banner"),
    shape = MaterialTheme.shapes.extraLarge,
    tonalElevation = 2.dp
  ) {
    Box(modifier = Modifier.fillMaxSize()) {
      Image(
        painter = painterResource(id = R.drawable.img_hero_banner),
        contentDescription = "Atelier Workspace Collection Banner",
        modifier = Modifier.fillMaxSize(),
        contentScale = ContentScale.Crop
      )
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(
            Brush.horizontalGradient(
              colors = listOf(
                Color(0xD912291E),
                Color(0x9912291E),
                Color(0x22000000)
              )
            )
          )
      )
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween
      ) {
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = Color(0x33FFFFFF)
        ) {
          Text(
            text = "SEASONAL EDIT · 2026",
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
          )
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = "Crafted for\nModern Work",
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White
          )
          Text(
            text = "Leather goods, acoustic audio & studio tools.",
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.88f)
          )
          Spacer(modifier = Modifier.height(2.dp))
          Button(
            onClick = onExploreClick,
            colors = ButtonDefaults.buttonColors(
              containerColor = Color.White,
              contentColor = Color(0xFF1B4332)
            ),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            modifier = Modifier.testTag("hero_shop_now_button")
          ) {
            Text("Explore Workspace", style = MaterialTheme.typography.labelLarge)
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowForward,
              contentDescription = null,
              modifier = Modifier.size(16.dp)
            )
          }
        }
      }
    }
  }
}

@Composable
private fun FeaturedShowcaseCard(
  product: ProductEntity,
  onClick: () -> Unit
) {
  Surface(
    modifier = Modifier
      .width(236.dp)
      .clip(MaterialTheme.shapes.large)
      .clickable(onClick = onClick)
      .testTag("featured_card_${product.id}"),
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
  ) {
    Row(
      modifier = Modifier.padding(10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      ProductVisual(
        imageRef = product.imageRef,
        contentDescription = product.name,
        modifier = Modifier
          .size(72.dp)
          .clip(RoundedCornerShape(14.dp))
      )
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(3.dp)
      ) {
        Text(
          text = product.category,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.secondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
        Text(
          text = product.name,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis
        )
        Text(
          text = formatCurrency(product.price),
          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
          color = MaterialTheme.colorScheme.primary
        )
      }
    }
  }
}
