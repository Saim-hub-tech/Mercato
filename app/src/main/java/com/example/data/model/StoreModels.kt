package com.example.data.model

import androidx.annotation.DrawableRes
import com.example.R
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class OrderStatus(val label: String) {
  PENDING("Pending"),
  PROCESSING("Processing"),
  SHIPPED("Shipped"),
  DELIVERED("Delivered"),
  CANCELLED("Cancelled");

  companion object {
    fun fromString(value: String): OrderStatus =
      entries.firstOrNull { it.name.equals(value, ignoreCase = true) || it.label.equals(value, ignoreCase = true) }
        ?: PENDING
  }
}

enum class ProductSortOption(val label: String) {
  FEATURED("Featured"),
  PRICE_LOW_HIGH("Price: Low to High"),
  PRICE_HIGH_LOW("Price: High to Low"),
  TOP_RATED("Top Rated")
}

object StoreCategories {
  const val ALL = "All"
  val defaultCategories = listOf(
    "Audio & Tech",
    "Watches",
    "Leather Goods",
    "Workspace",
    "Home & Living"
  )
}

data class BundledImagePreset(
  val key: String,
  val label: String,
  @DrawableRes val resId: Int
)

object ProductImageCatalog {
  val presets = listOf(
    BundledImagePreset("img_prod_headphones", "Studio Headphones", R.drawable.img_prod_headphones),
    BundledImagePreset("img_prod_watch", "Chronograph Watch", R.drawable.img_prod_watch),
    BundledImagePreset("img_prod_leather_bag", "Leather Briefcase", R.drawable.img_prod_leather_bag),
    BundledImagePreset("img_prod_notebook", "Linen Folio & Pen", R.drawable.img_prod_notebook),
    BundledImagePreset("img_prod_earbuds", "Wireless Earbuds", R.drawable.img_prod_earbuds),
    BundledImagePreset("img_prod_ceramic", "Ceramic Studio Cup", R.drawable.img_prod_ceramic),
    BundledImagePreset("img_hero_banner", "Atelier Collection", R.drawable.img_hero_banner)
  )

  @DrawableRes
  fun drawableForKey(key: String): Int? =
    presets.firstOrNull { it.key == key }?.resId
}

@JsonClass(generateAdapter = true)
data class OrderLineItem(
  val productId: Long,
  val productName: String,
  val variant: String,
  val unitPrice: Double,
  val quantity: Int,
  val imageRef: String
) {
  val lineTotal: Double get() = unitPrice * quantity

  companion object {
    private val moshi = Moshi.Builder().build()
    private val listType = Types.newParameterizedType(List::class.java, OrderLineItem::class.java)
    private val adapter = moshi.adapter<List<OrderLineItem>>(listType)

    fun encodeList(items: List<OrderLineItem>): String =
      adapter.toJson(items)

    fun decodeList(json: String): List<OrderLineItem> {
      if (json.isBlank()) return emptyList()
      return runCatching { adapter.fromJson(json) }.getOrNull().orEmpty()
    }
  }
}

data class CustomerCheckoutDetails(
  val fullName: String = "",
  val email: String = "",
  val phone: String = "",
  val shippingAddress: String = "",
  val city: String = "",
  val postalCode: String = "",
  val deliveryNotes: String = "",
  val paymentMethod: String = "Card on Delivery"
)

fun formatCurrency(amount: Double): String {
  val formatter = NumberFormat.getCurrencyInstance(Locale.US)
  return formatter.format(amount)
}

fun formatOrderDate(timestamp: Long): String {
  val formatter = SimpleDateFormat("MMM dd, yyyy · h:mm a", Locale.US)
  return formatter.format(Date(timestamp))
}
