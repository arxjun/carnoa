package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.local.CartItemWithProduct
import com.example.data.local.OrderEntity
import com.example.data.local.UserEntity
import com.example.data.repository.CheckoutRequest
import com.example.security.PaymentMethodType
import com.example.security.PaymentValidator
import com.example.ui.components.formatCents
import com.example.ui.components.productDrawableRes
import com.example.ui.state.CheckoutUiState
import com.example.ui.theme.OliveSecondary
import com.example.ui.theme.SuccessGreen

@Composable
fun CartScreen(
    cartItems: List<CartItemWithProduct>,
    onUpdateQuantity: (cartItemId: Long, productId: Long, newQty: Int) -> Unit,
    onRemoveItem: (cartItemId: Long) -> Unit,
    onProceedToCheckout: () -> Unit,
    onBrowseShop: () -> Unit,
    modifier: Modifier = Modifier
) {
    val subtotalCents = remember(cartItems) {
        cartItems.sumOf { it.product.priceCents * it.cartItem.quantity }
    }
    val freeShippingThresholdCents = 3500L
    val deliveryFeeCents = if (subtotalCents == 0L || subtotalCents >= freeShippingThresholdCents) 0L else 490L
    val taxCents = (subtotalCents * 5L) / 100L
    val totalCents = subtotalCents + deliveryFeeCents + taxCents

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        if (cartItems.isEmpty()) {
            Column(
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(84.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.ShoppingBag,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(22.dp)
                    )
                }
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = "Your Carnoa basket is empty",
                    style = MaterialTheme.typography.headlineSmall
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Add small-batch mango pickles, chili crisp, or preserved lemons to start your order.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = onBrowseShop,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("empty_cart_browse_button")
                ) {
                    Text("Explore Pantry")
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize()
            ) {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            text = "Your Pantry Basket",
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        // Free shipping progress indicator
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val remaining = (freeShippingThresholdCents - subtotalCents).coerceAtLeast(0L)
                                Text(
                                    text = if (remaining == 0L) {
                                        "Free cold-chain delivery unlocked!"
                                    } else {
                                        "Add ${formatCents(remaining)} more for free delivery"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (remaining == 0L) SuccessGreen else MaterialTheme.colorScheme.onSurface
                                )
                                LinearProgressIndicator(
                                    progress = {
                                        (subtotalCents.toFloat() / freeShippingThresholdCents.toFloat())
                                            .coerceIn(0f, 1f)
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(50)),
                                    color = if (remaining == 0L) SuccessGreen else MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    items(cartItems, key = { it.cartItem.id }) { entry ->
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Image(
                                    painter = painterResource(id = productDrawableRes(entry.product.imageKey)),
                                    contentDescription = entry.product.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(76.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = entry.product.name,
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = entry.product.weightLabel,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = formatCents(entry.product.priceCents * entry.cartItem.quantity),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    IconButton(onClick = { onRemoveItem(entry.cartItem.id) }) {
                                        Icon(
                                            imageVector = Icons.Filled.DeleteOutline,
                                            contentDescription = "Remove ${entry.product.name}",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = {
                                                onUpdateQuantity(
                                                    entry.cartItem.id,
                                                    entry.product.id,
                                                    entry.cartItem.quantity - 1
                                                )
                                            },
                                            modifier = Modifier.size(34.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Remove,
                                                contentDescription = "Decrease quantity",
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Text(
                                            text = entry.cartItem.quantity.toString(),
                                            style = MaterialTheme.typography.titleSmall,
                                            modifier = Modifier.padding(horizontal = 6.dp)
                                        )
                                        IconButton(
                                            onClick = {
                                                onUpdateQuantity(
                                                    entry.cartItem.id,
                                                    entry.product.id,
                                                    entry.cartItem.quantity + 1
                                                )
                                            },
                                            modifier = Modifier.size(34.dp)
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
                        }
                    }

                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SummaryPriceRow("Subtotal", formatCents(subtotalCents))
                                SummaryPriceRow(
                                    "Cold-Chain Delivery",
                                    if (deliveryFeeCents == 0L) "FREE" else formatCents(deliveryFeeCents)
                                )
                                SummaryPriceRow("Estimated Tax (5%)", formatCents(taxCents))
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                SummaryPriceRow("Total", formatCents(totalCents), bold = true)
                            }
                        }
                    }
                }

                Surface(
                    tonalElevation = 4.dp,
                    shadowElevation = 6.dp,
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Button(
                        onClick = onProceedToCheckout,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp)
                            .height(54.dp)
                            .testTag("proceed_to_checkout_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Secure Checkout • ${formatCents(totalCents)}",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentGatewayScreen(
    user: UserEntity,
    cartItems: List<CartItemWithProduct>,
    checkoutState: CheckoutUiState,
    onBack: () -> Unit,
    onAuthorizeAndPay: (CheckoutRequest) -> Unit,
    onViewTracking: (orderId: Long) -> Unit,
    onContinueShopping: () -> Unit,
    modifier: Modifier = Modifier
) {
    val completedOrder = checkoutState.completedOrder
    if (completedOrder != null) {
        OrderConfirmationReceipt(
            order = completedOrder,
            onTrackOrder = { onViewTracking(completedOrder.id) },
            onContinueShopping = onContinueShopping,
            modifier = modifier
        )
        return
    }

    val subtotalCents = remember(cartItems) {
        cartItems.sumOf { it.product.priceCents * it.cartItem.quantity }
    }
    val deliveryFeeCents = if (subtotalCents >= 3500L) 0L else 490L
    val taxCents = (subtotalCents * 5L) / 100L
    val totalCents = subtotalCents + deliveryFeeCents + taxCents

    var recipientName by rememberSaveable(user.id) { mutableStateOf(user.fullName) }
    var phone by rememberSaveable(user.id) { mutableStateOf(user.phone) }
    var streetAddress by rememberSaveable(user.id) { mutableStateOf(user.savedAddress) }
    var city by rememberSaveable(user.id) { mutableStateOf(user.savedCity) }
    var postalCode by rememberSaveable(user.id) { mutableStateOf(user.savedPostalCode) }
    var deliveryNotes by rememberSaveable { mutableStateOf("") }

    var paymentMethod by rememberSaveable { mutableStateOf(PaymentMethodType.CARD) }
    var cardHolderName by rememberSaveable(user.id) { mutableStateOf(user.fullName) }
    var cardNumber by rememberSaveable { mutableStateOf("") }
    var cardExpiry by rememberSaveable { mutableStateOf("") }
    var cardCvv by rememberSaveable { mutableStateOf("") }
    var upiId by rememberSaveable { mutableStateOf("") }

    val detectedBrand = remember(cardNumber) { PaymentValidator.detectCardBrand(cardNumber) }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
        topBar = {
            TopAppBar(
                title = { Text("Secure Payment Gateway") },
                navigationIcon = {
                    IconButton(onClick = onBack, enabled = !checkoutState.isAuthorizingPayment) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to cart")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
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
                    .widthIn(max = 600.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Encryption & Security Header Banner
                Surface(
                    color = OliveSecondary.copy(alpha = 0.13f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, OliveSecondary.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = null,
                            tint = OliveSecondary,
                            modifier = Modifier.size(26.dp)
                        )
                        Column {
                            Text(
                                text = "Carnoa Encrypted Checkout",
                                style = MaterialTheme.typography.titleSmall,
                                color = OliveSecondary
                            )
                            Text(
                                text = "Card numbers & CVV are validated in-memory and tokenized; raw card data is never stored.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Shipping Address Card
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.Home, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("Delivery Address", style = MaterialTheme.typography.titleMedium)
                        }

                        OutlinedTextField(
                            value = recipientName,
                            onValueChange = { recipientName = it },
                            label = { Text("Recipient Full Name") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("checkout_name_input")
                        )
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("Contact Phone") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("checkout_phone_input")
                        )
                        OutlinedTextField(
                            value = streetAddress,
                            onValueChange = { streetAddress = it },
                            label = { Text("Street Address & Apt") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("checkout_address_input")
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = city,
                                onValueChange = { city = it },
                                label = { Text("City") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("checkout_city_input")
                            )
                            OutlinedTextField(
                                value = postalCode,
                                onValueChange = { postalCode = it },
                                label = { Text("Postal Code") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier
                                    .weight(0.8f)
                                    .testTag("checkout_postal_input")
                            )
                        }
                        OutlinedTextField(
                            value = deliveryNotes,
                            onValueChange = { deliveryNotes = it },
                            label = { Text("Gate code or drop-off note (optional)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Payment Method Gateway Card
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.CreditCard, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("Payment Method", style = MaterialTheme.typography.titleMedium)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PaymentMethodType.entries.forEach { method ->
                                val selected = paymentMethod == method
                                val icon = when (method) {
                                    PaymentMethodType.CARD -> Icons.Filled.CreditCard
                                    PaymentMethodType.UPI -> Icons.Filled.AccountBalance
                                    PaymentMethodType.COD -> Icons.Filled.Payments
                                }
                                FilterChip(
                                    selected = selected,
                                    onClick = { paymentMethod = method },
                                    label = {
                                        Text(
                                            when (method) {
                                                PaymentMethodType.CARD -> "Card"
                                                PaymentMethodType.UPI -> "UPI"
                                                PaymentMethodType.COD -> "COD"
                                            }
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                        selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    modifier = Modifier.testTag("payment_method_${method.name}")
                                )
                            }
                        }

                        AnimatedVisibility(visible = paymentMethod == PaymentMethodType.CARD) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = cardHolderName,
                                    onValueChange = { cardHolderName = it },
                                    label = { Text("Name on Card") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("card_holder_input")
                                )
                                OutlinedTextField(
                                    value = cardNumber,
                                    onValueChange = { cardNumber = PaymentValidator.formatCardNumber(it) },
                                    label = { Text("Card Number") },
                                    trailingIcon = {
                                        if (cardNumber.isNotBlank()) {
                                            Surface(
                                                color = MaterialTheme.colorScheme.primaryContainer,
                                                shape = RoundedCornerShape(6.dp),
                                                modifier = Modifier.padding(end = 8.dp)
                                            ) {
                                                Text(
                                                    text = detectedBrand,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Number,
                                        imeAction = ImeAction.Next
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("card_number_input")
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedTextField(
                                        value = cardExpiry,
                                        onValueChange = { cardExpiry = PaymentValidator.formatExpiry(it) },
                                        label = { Text("MM/YY") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("card_expiry_input")
                                    )
                                    OutlinedTextField(
                                        value = cardCvv,
                                        onValueChange = { cardCvv = it.filter { c -> c.isDigit() }.take(4) },
                                        label = { Text("CVV") },
                                        singleLine = true,
                                        visualTransformation = PasswordVisualTransformation(),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("card_cvv_input")
                                    )
                                }
                            }
                        }

                        AnimatedVisibility(visible = paymentMethod == PaymentMethodType.UPI) {
                            OutlinedTextField(
                                value = upiId,
                                onValueChange = { upiId = it },
                                label = { Text("UPI ID (e.g. arjun@okaxis)") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("upi_id_input")
                            )
                        }

                        AnimatedVisibility(visible = paymentMethod == PaymentMethodType.COD) {
                            Text(
                                text = "Pay via cash or UPI QR when your cushioned Carnoa parcel arrives at your doorstep.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Order Totals Card
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SummaryPriceRow("Items (${cartItems.sumOf { it.cartItem.quantity }})", formatCents(subtotalCents))
                        SummaryPriceRow(
                            "Cold-Chain Delivery",
                            if (deliveryFeeCents == 0L) "FREE" else formatCents(deliveryFeeCents)
                        )
                        SummaryPriceRow("Estimated Tax (5%)", formatCents(taxCents))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        SummaryPriceRow("Total Payable", formatCents(totalCents), bold = true)
                    }
                }

                if (checkoutState.paymentError != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = checkoutState.paymentError,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }

                Button(
                    onClick = {
                        onAuthorizeAndPay(
                            CheckoutRequest(
                                userId = user.id,
                                customerName = recipientName,
                                customerPhone = phone,
                                shippingAddress = streetAddress,
                                shippingCity = city,
                                shippingPostalCode = postalCode,
                                deliveryNotes = deliveryNotes,
                                paymentMethodType = paymentMethod,
                                cardNumber = cardNumber,
                                cardExpiry = cardExpiry,
                                cardCvv = cardCvv,
                                cardHolderName = cardHolderName,
                                upiId = upiId
                            )
                        )
                    },
                    enabled = !checkoutState.isAuthorizingPayment && cartItems.isNotEmpty(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("authorize_pay_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    if (checkoutState.isAuthorizingPayment) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Authorizing Encrypted Payment...")
                    } else {
                        Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Authorize & Pay ${formatCents(totalCents)}")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun OrderConfirmationReceipt(
    order: OrderEntity,
    onTrackOrder: () -> Unit,
    onContinueShopping: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = SuccessGreen.copy(alpha = 0.14f),
                modifier = Modifier.size(88.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "Payment Confirmed",
                    tint = SuccessGreen,
                    modifier = Modifier.padding(20.dp)
                )
            }
            Text(
                text = "Order Confirmed!",
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = "Your Carnoa small-batch order is locked in and queued for kitchen packing.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SummaryPriceRow("Order Code", order.orderCode, bold = true)
                    SummaryPriceRow("Gateway Ref", order.paymentTransactionId)
                    SummaryPriceRow("Payment Method", order.paymentMethodLabel)
                    SummaryPriceRow("Total Paid", formatCents(order.totalCents), bold = true)
                }
            }

            Button(
                onClick = onTrackOrder,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("receipt_track_order_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Filled.LocalShipping, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Track Live Order")
            }

            OutlinedButton(
                onClick = onContinueShopping,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Back to Pantry")
            }
        }
    }
}

@Composable
internal fun SummaryPriceRow(label: String, value: String, bold: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            color = if (bold) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = if (bold) {
                MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            } else {
                MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
            },
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
