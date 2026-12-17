package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val name: String,
  val category: String,
  val price: Double,
  val compareAtPrice: Double? = null,
  val description: String,
  val imageRef: String,
  val stock: Int,
  val rating: Double = 4.8,
  val reviewCount: Int = 24,
  val sku: String = "",
  val variants: String = "",
  val isFeatured: Boolean = false,
  val createdAt: Long = System.currentTimeMillis()
) {
  fun variantList(): List<String> =
    variants.split(",").map { it.trim() }.filter { it.isNotEmpty() }
}

@Entity(tableName = "cart_items")
data class CartItemEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val productId: Long,
  val productName: String,
  val productCategory: String,
  val unitPrice: Double,
  val imageRef: String,
  val selectedVariant: String,
  val quantity: Int
)

@Entity(tableName = "orders")
data class OrderEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val orderNumber: String,
  val customerName: String,
  val customerEmail: String,
  val customerPhone: String,
  val shippingAddress: String,
  val city: String,
  val postalCode: String,
  val deliveryNotes: String,
  val paymentMethod: String,
  val subtotal: Double,
  val shippingFee: Double,
  val taxAmount: Double,
  val totalAmount: Double,
  val status: String,
  val itemsJson: String,
  val createdAt: Long = System.currentTimeMillis()
)
