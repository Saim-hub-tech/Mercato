package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.CartItemEntity
import com.example.data.local.OrderEntity
import com.example.data.model.CustomerCheckoutDetails
import com.example.data.model.OrderLineItem
import com.example.data.model.formatCurrency
import com.example.data.model.formatOrderDate
import com.example.ui.CartSummary
import com.example.ui.theme.SuccessGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
  cartItems: List<CartItemEntity>,
  cartSummary: CartSummary,
  isSubmitting: Boolean,
  placedOrder: OrderEntity?,
  onBack: () -> Unit,
  onPlaceOrder: (CustomerCheckoutDetails) -> Unit,
  onViewOrders: () -> Unit,
  onContinueShopping: () -> Unit,
  modifier: Modifier = Modifier
) {
  if (placedOrder != null) {
    OrderConfirmationView(
      order = placedOrder,
      onViewOrders = onViewOrders,
      onContinueShopping = onContinueShopping,
      modifier = modifier
    )
    return
  }

  var fullName by remember { mutableStateOf("") }
  var email by remember { mutableStateOf("") }
  var phone by remember { mutableStateOf("") }
  var address by remember { mutableStateOf("") }
  var city by remember { mutableStateOf("") }
  var postalCode by remember { mutableStateOf("") }
  var notes by remember { mutableStateOf("") }
  var paymentMethod by remember { mutableStateOf("Card on Delivery") }

  var showValidationErrors by remember { mutableStateOf(false) }

  val isNameValid = fullName.trim().length >= 2
  val isEmailValid = email.trim().contains("@") && email.trim().contains(".")
  val isPhoneValid = phone.trim().length >= 7
  val isAddressValid = address.trim().length >= 5
  val isCityValid = city.trim().length >= 2
  val isPostalValid = postalCode.trim().length >= 3

  val canSubmit = isNameValid && isEmailValid && isPhoneValid && isAddressValid && isCityValid && isPostalValid && cartItems.isNotEmpty()

  Scaffold(
    modifier = modifier.fillMaxSize(),
    topBar = {
      TopAppBar(
        title = { Text("Checkout & Delivery") },
        navigationIcon = {
          IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("checkout_back_button")
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back to cart"
            )
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.background
        )
      )
    },
    bottomBar = {
      Surface(
        tonalElevation = 4.dp,
        shadowElevation = 8.dp,
        color = MaterialTheme.colorScheme.surface
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text("Order Total (${cartSummary.itemCount} items)", style = MaterialTheme.typography.titleSmall)
            Text(
              text = formatCurrency(cartSummary.totalAmount),
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
              color = MaterialTheme.colorScheme.primary
            )
          }
          Button(
            onClick = {
              showValidationErrors = true
              if (canSubmit && !isSubmitting) {
                onPlaceOrder(
                  CustomerCheckoutDetails(
                    fullName = fullName,
                    email = email,
                    phone = phone,
                    shippingAddress = address,
                    city = city,
                    postalCode = postalCode,
                    deliveryNotes = notes,
                    paymentMethod = paymentMethod
                  )
                )
              }
            },
            enabled = !isSubmitting && cartItems.isNotEmpty(),
            modifier = Modifier
              .fillMaxWidth()
              .height(52.dp)
              .testTag("place_order_button"),
            shape = RoundedCornerShape(14.dp)
          ) {
            if (isSubmitting) {
              CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = MaterialTheme.colorScheme.onPrimary,
                strokeWidth = 2.dp
              )
            } else {
              Text("Place Order · ${formatCurrency(cartSummary.totalAmount)}")
            }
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
          .widthIn(max = 700.dp)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
      ) {
        // Customer Contact Section
        Surface(
          shape = MaterialTheme.shapes.large,
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            Text(
              text = "Customer Information",
              style = MaterialTheme.typography.titleMedium
            )
            OutlinedTextField(
              value = fullName,
              onValueChange = { fullName = it },
              label = { Text("Full Name *") },
              placeholder = { Text("e.g. Alex Rivera") },
              isError = showValidationErrors && !isNameValid,
              supportingText = if (showValidationErrors && !isNameValid) {
                { Text("Enter your full name") }
              } else null,
              singleLine = true,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("checkout_name_input")
            )
            OutlinedTextField(
              value = email,
              onValueChange = { email = it },
              label = { Text("Email Address *") },
              placeholder = { Text("alex@company.com") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
              isError = showValidationErrors && !isEmailValid,
              supportingText = if (showValidationErrors && !isEmailValid) {
                { Text("Enter a valid email address") }
              } else null,
              singleLine = true,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("checkout_email_input")
            )
            OutlinedTextField(
              value = phone,
              onValueChange = { phone = it },
              label = { Text("Phone Number *") },
              placeholder = { Text("+1 (555) 234-5678") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
              isError = showValidationErrors && !isPhoneValid,
              supportingText = if (showValidationErrors && !isPhoneValid) {
                { Text("Enter a valid phone number") }
              } else null,
              singleLine = true,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("checkout_phone_input")
            )
          }
        }

        // Shipping Address Section
        Surface(
          shape = MaterialTheme.shapes.large,
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            Text(
              text = "Shipping Address",
              style = MaterialTheme.typography.titleMedium
            )
            OutlinedTextField(
              value = address,
              onValueChange = { address = it },
              label = { Text("Street Address & Apt *") },
              placeholder = { Text("742 Evergreen Ave, Suite 2B") },
              isError = showValidationErrors && !isAddressValid,
              supportingText = if (showValidationErrors && !isAddressValid) {
                { Text("Enter your delivery street address") }
              } else null,
              singleLine = true,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("checkout_address_input")
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              OutlinedTextField(
                value = city,
                onValueChange = { city = it },
                label = { Text("City *") },
                isError = showValidationErrors && !isCityValid,
                singleLine = true,
                modifier = Modifier
                  .weight(1.3f)
                  .testTag("checkout_city_input")
              )
              OutlinedTextField(
                value = postalCode,
                onValueChange = { postalCode = it },
                label = { Text("Postal Code *") },
                isError = showValidationErrors && !isPostalValid,
                singleLine = true,
                modifier = Modifier
                  .weight(1f)
                  .testTag("checkout_postal_input")
              )
            }
            OutlinedTextField(
              value = notes,
              onValueChange = { notes = it },
              label = { Text("Delivery Instructions (Optional)") },
              placeholder = { Text("Gate code, concierge, preferred hours...") },
              maxLines = 2,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("checkout_notes_input")
            )
          }
        }

        // Payment Method Selector
        Surface(
          shape = MaterialTheme.shapes.large,
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            Text(
              text = "Payment Preference",
              style = MaterialTheme.typography.titleMedium
            )
            PaymentOptionRow(
              title = "Card on Delivery",
              subtitle = "Pay via contactless card terminal upon arrival",
              icon = Icons.Outlined.CreditCard,
              selected = paymentMethod == "Card on Delivery",
              onClick = { paymentMethod = "Card on Delivery" }
            )
            PaymentOptionRow(
              title = "Cash on Delivery",
              subtitle = "Settle directly with the courier",
              icon = Icons.Outlined.Payments,
              selected = paymentMethod == "Cash on Delivery",
              onClick = { paymentMethod = "Cash on Delivery" }
            )
            PaymentOptionRow(
              title = "Bank Transfer / Invoice",
              subtitle = "Receive business invoice & transfer details",
              icon = Icons.Outlined.AccountBalance,
              selected = paymentMethod == "Bank Transfer",
              onClick = { paymentMethod = "Bank Transfer" }
            )
          }
        }

        // Compact Order Review
        Surface(
          shape = MaterialTheme.shapes.large,
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Text("Items in Order (${cartSummary.itemCount})", style = MaterialTheme.typography.titleMedium)
            cartItems.forEach { item ->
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
                  text = formatCurrency(item.unitPrice * item.quantity),
                  style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                )
              }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            SummaryLine("Subtotal", formatCurrency(cartSummary.subtotal))
            SummaryLine(
              "Shipping",
              if (cartSummary.shippingFee == 0.0) "FREE" else formatCurrency(cartSummary.shippingFee)
            )
            SummaryLine("Tax (8%)", formatCurrency(cartSummary.taxAmount))
          }
        }

        Spacer(modifier = Modifier.height(12.dp))
      }
    }
  }
}

@Composable
private fun PaymentOptionRow(
  title: String,
  subtitle: String,
  icon: ImageVector,
  selected: Boolean,
  onClick: () -> Unit
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(14.dp),
    color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
    border = BorderStroke(
      width = if (selected) 1.5.dp else 1.dp,
      color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
    )
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
      )
      Column(modifier = Modifier.weight(1f)) {
        Text(title, style = MaterialTheme.typography.titleSmall)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
      RadioButton(selected = selected, onClick = onClick)
    }
  }
}

@Composable
private fun OrderConfirmationView(
  order: OrderEntity,
  onViewOrders: () -> Unit,
  onContinueShopping: () -> Unit,
  modifier: Modifier = Modifier
) {
  val lineItems = remember(order.itemsJson) { OrderLineItem.decodeList(order.itemsJson) }

  Box(
    modifier = modifier
      .fillMaxSize()
      .padding(20.dp),
    contentAlignment = Alignment.Center
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 560.dp)
        .verticalScroll(rememberScrollState()),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      Box(
        modifier = Modifier
          .size(76.dp)
          .clip(CircleShape)
          .background(SuccessGreen.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = Icons.Filled.CheckCircle,
          contentDescription = "Order Confirmed",
          tint = SuccessGreen,
          modifier = Modifier.size(44.dp)
        )
      }

      Text(
        text = "Order Placed!",
        style = MaterialTheme.typography.displaySmall,
        color = MaterialTheme.colorScheme.onBackground
      )
      Text(
        text = "Thank you, ${order.customerName}. Your order ${order.orderNumber} is confirmed and awaiting processing.",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )

      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text("Order Number", style = MaterialTheme.typography.labelLarge)
            Text(order.orderNumber, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text("Date", style = MaterialTheme.typography.labelLarge)
            Text(formatOrderDate(order.createdAt), style = MaterialTheme.typography.bodySmall)
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text("Ship To", style = MaterialTheme.typography.labelLarge)
            Text("${order.shippingAddress}, ${order.city}", style = MaterialTheme.typography.bodySmall)
          }
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          lineItems.forEach { item ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Text("${item.quantity}x ${item.productName}", style = MaterialTheme.typography.bodyMedium)
              Text(formatCurrency(item.lineTotal), style = MaterialTheme.typography.bodyMedium)
            }
          }
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text("Total Paid (${order.paymentMethod})", style = MaterialTheme.typography.titleSmall)
            Text(
              text = formatCurrency(order.totalAmount),
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = MaterialTheme.colorScheme.primary
            )
          }
        }
      }

      Button(
        onClick = onViewOrders,
        modifier = Modifier
          .fillMaxWidth()
          .height(50.dp)
          .testTag("confirmation_view_orders_button"),
        shape = RoundedCornerShape(14.dp)
      ) {
        Text("View Order History")
      }
      OutlinedButton(
        onClick = onContinueShopping,
        modifier = Modifier
          .fillMaxWidth()
          .height(50.dp)
          .testTag("confirmation_continue_shopping_button"),
        shape = RoundedCornerShape(14.dp)
      ) {
        Text("Continue Shopping")
      }
    }
  }
}
