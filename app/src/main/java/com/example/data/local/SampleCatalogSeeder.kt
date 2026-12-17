package com.example.data.local

import com.example.data.model.OrderLineItem
import com.example.data.model.OrderStatus

object SampleCatalogSeeder {
  fun sampleProducts(now: Long = System.currentTimeMillis()): List<ProductEntity> = listOf(
    ProductEntity(
      name = "Studio ANC Wireless Headphones",
      category = "Audio & Tech",
      price = 249.00,
      compareAtPrice = 289.00,
      description = "Precision-tuned 40mm acoustic drivers wrapped in supple lambskin ear cushions and brushed champagne aluminum yokes. Features adaptive active noise cancellation, 38-hour battery life, and multipoint Bluetooth 5.3 for seamless studio-to-commute listening.",
      imageRef = "img_prod_headphones",
      stock = 18,
      rating = 4.9,
      reviewCount = 142,
      sku = "MRC-AUD-01",
      variants = "Matte Charcoal,Warm Champagne",
      isFeatured = true,
      createdAt = now - 80_000
    ),
    ProductEntity(
      name = "Chrono Heritage Field Watch",
      category = "Watches",
      price = 315.00,
      compareAtPrice = null,
      description = "Brushed 316L surgical-grade stainless steel case paired with a sunray silver dial, sapphire crystal glass, and a vegetable-tanned Italian saddle leather strap. Water resistant to 100 meters with precision Japanese chronograph movement.",
      imageRef = "img_prod_watch",
      stock = 11,
      rating = 4.8,
      reviewCount = 87,
      sku = "MRC-WTC-02",
      variants = "Tan Leather / Silver,Espresso / Slate",
      isFeatured = true,
      createdAt = now - 70_000
    ),
    ProductEntity(
      name = "Artisan Cognac Leather Briefcase",
      category = "Leather Goods",
      price = 385.00,
      compareAtPrice = 420.00,
      description = "Handcrafted from full-grain vegetable-tanned Tuscan leather that develops a rich patina over time. Includes a padded 16-inch laptop sleeve, solid brass YKK zippers, quick-access exterior folio pocket, and detachable shoulder strap.",
      imageRef = "img_prod_leather_bag",
      stock = 7,
      rating = 4.9,
      reviewCount = 64,
      sku = "MRC-LTH-03",
      variants = "Cognac Tan,Deep Espresso",
      isFeatured = true,
      createdAt = now - 60_000
    ),
    ProductEntity(
      name = "Solstice Linen Folio & Brass Pen Set",
      category = "Workspace",
      price = 68.00,
      compareAtPrice = null,
      description = "Lay-flat bookcloth hardcover notebook with 192 numbered 120gsm archival ivory pages, paired with a balanced solid-brass rollerball pen in a deep forest finish.",
      imageRef = "img_prod_notebook",
      stock = 34,
      rating = 4.7,
      reviewCount = 53,
      sku = "MRC-WRK-04",
      variants = "Forest Green,Warm Sand",
      isFeatured = true,
      createdAt = now - 50_000
    ),
    ProductEntity(
      name = "Atelier True Wireless Earbuds",
      category = "Audio & Tech",
      price = 139.00,
      compareAtPrice = 165.00,
      description = "Pocket-sized acoustic clarity in a soft-touch mineral forest charging case. Delivers 28 hours total playback, IPX5 sweat resistance, and crystal-clear dual-beamforming call microphones.",
      imageRef = "img_prod_earbuds",
      stock = 25,
      rating = 4.6,
      reviewCount = 91,
      sku = "MRC-AUD-05",
      variants = "Forest Olive,Matte Stone",
      isFeatured = false,
      createdAt = now - 40_000
    ),
    ProductEntity(
      name = "Kyoto Stoneware Desk Mug & Vessel",
      category = "Home & Living",
      price = 44.00,
      compareAtPrice = null,
      description = "Wheel-thrown speckled stoneware mug and matching studio organizer cup with a satin bone-glaze finish. Microwave and dishwasher safe for daily studio rituals.",
      imageRef = "img_prod_ceramic",
      stock = 4,
      rating = 4.8,
      reviewCount = 39,
      sku = "MRC-HOM-06",
      variants = "Alabaster Bone,Sage Matte",
      isFeatured = false,
      createdAt = now - 30_000
    ),
    ProductEntity(
      name = "Executive Desk Mat & Atelier Bundle",
      category = "Workspace",
      price = 112.00,
      compareAtPrice = 135.00,
      description = "Full-grain pebble leather desk pad paired with a cedar & bergamot soy candle and brushed brass desk accents to anchor a calm, productive workspace.",
      imageRef = "img_hero_banner",
      stock = 14,
      rating = 4.9,
      reviewCount = 28,
      sku = "MRC-WRK-07",
      variants = "Deep Forest,Charcoal",
      isFeatured = false,
      createdAt = now - 20_000
    )
  )

  fun sampleOrders(now: Long = System.currentTimeMillis()): List<OrderEntity> {
    val order1Items = listOf(
      OrderLineItem(
        productId = 1L,
        productName = "Studio ANC Wireless Headphones",
        variant = "Matte Charcoal",
        unitPrice = 249.00,
        quantity = 1,
        imageRef = "img_prod_headphones"
      ),
      OrderLineItem(
        productId = 4L,
        productName = "Solstice Linen Folio & Brass Pen Set",
        variant = "Forest Green",
        unitPrice = 68.00,
        quantity = 1,
        imageRef = "img_prod_notebook"
      )
    )
    val order2Items = listOf(
      OrderLineItem(
        productId = 2L,
        productName = "Chrono Heritage Field Watch",
        variant = "Tan Leather / Silver",
        unitPrice = 315.00,
        quantity = 1,
        imageRef = "img_prod_watch"
      )
    )
    return listOf(
      OrderEntity(
        orderNumber = "MRC-1001",
        customerName = "Maya Lin",
        customerEmail = "maya.lin@studio.example",
        customerPhone = "+1 (415) 555-0148",
        shippingAddress = "420 Jackson St, Suite 3B",
        city = "San Francisco",
        postalCode = "94111",
        deliveryNotes = "Leave with front desk concierge.",
        paymentMethod = "Card on Delivery",
        subtotal = 317.00,
        shippingFee = 0.0,
        taxAmount = 25.36,
        totalAmount = 342.36,
        status = OrderStatus.DELIVERED.name,
        itemsJson = OrderLineItem.encodeList(order1Items),
        createdAt = now - 86_400_000L * 3
      ),
      OrderEntity(
        orderNumber = "MRC-1002",
        customerName = "Daniel Vance",
        customerEmail = "d.vance@atelier.example",
        customerPhone = "+1 (212) 555-0192",
        shippingAddress = "88 Mercer Street, Apt 4A",
        city = "New York",
        postalCode = "10012",
        deliveryNotes = "Ring buzzer #4A upon arrival.",
        paymentMethod = "Bank Transfer",
        subtotal = 315.00,
        shippingFee = 0.0,
        taxAmount = 25.20,
        totalAmount = 340.20,
        status = OrderStatus.PROCESSING.name,
        itemsJson = OrderLineItem.encodeList(order2Items),
        createdAt = now - 3_600_000L * 5
      )
    )
  }
}
