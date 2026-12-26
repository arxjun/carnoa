package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.OrderStatus
import com.example.data.local.OrderWithDetails
import com.example.data.local.ProductCategory
import com.example.data.local.ProductEntity
import com.example.data.local.SpiceLevel
import com.example.ui.components.OrderStatusPill
import com.example.ui.components.SpiceBadge
import com.example.ui.components.formatCents
import com.example.ui.components.formatTimestamp
import com.example.ui.components.productDrawableRes
import com.example.ui.theme.OliveSecondary
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import kotlin.math.roundToLong

private data class ImagePresetOption(val key: String, val label: String)

private val imagePresetOptions = listOf(
    ImagePresetOption("pickle_mango", "Mango Pickle"),
    ImagePresetOption("fermented_chutney", "Chili & Chutney"),
    ImagePresetOption("gourmet_pantry", "Olives & Lemons"),
    ImagePresetOption("hero_pantry", "Pantry Trio")
)

@Composable
fun AdminCatalogScreen(
    products: List<ProductEntity>,
    orders: List<OrderWithDetails>,
    onSaveProduct: (ProductEntity, onSuccess: () -> Unit) -> Unit,
    onQuickRestock: (ProductEntity) -> Unit,
    onDeleteProduct: (ProductEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var editingProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var showEditorDialog by remember { mutableStateOf(false) }

    val totalRevenueCents = remember(orders) { orders.sumOf { it.order.totalCents } }
    val activeOrdersCount = remember(orders) {
        orders.count { it.order.status != OrderStatus.DELIVERED.name }
    }
    val lowStockCount = remember(products) { products.count { it.stockCount <= 5 } }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingProduct = null
                    showEditorDialog = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                modifier = Modifier.testTag("admin_add_product_fab")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add new product")
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "CARNOA ADMIN",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = "Catalog & Store Metrics",
                            style = MaterialTheme.typography.headlineMedium
                        )
                    }
                }

                // KPI Grid
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AdminKpiCard(
                            title = "Revenue",
                            value = formatCents(totalRevenueCents),
                            icon = Icons.Filled.MonetizationOn,
                            accent = SuccessGreen,
                            modifier = Modifier.weight(1f)
                        )
                        AdminKpiCard(
                            title = "Active Orders",
                            value = activeOrdersCount.toString(),
                            icon = Icons.Filled.LocalShipping,
                            accent = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AdminKpiCard(
                            title = "Catalog SKUs",
                            value = products.size.toString(),
                            icon = Icons.Filled.Inventory,
                            accent = OliveSecondary,
                            modifier = Modifier.weight(1f)
                        )
                        AdminKpiCard(
                            title = "Low Stock",
                            value = lowStockCount.toString(),
                            icon = Icons.Filled.WarningAmber,
                            accent = WarningAmber,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    Text(
                        text = "Products (${products.size})",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }

                items(products, key = { it.id }) { product ->
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Image(
                                    painter = painterResource(id = productDrawableRes(product.imageKey)),
                                    contentDescription = product.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(68.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = product.name,
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = "${product.category} • ${product.weightLabel}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = formatCents(product.priceCents),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        SpiceBadge(spiceLevel = product.spiceLevel)
                                        Text(
                                            text = "${product.stockCount} in stock",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (product.stockCount <= 5) WarningAmber else OliveSecondary
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = { onQuickRestock(product) },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("+10 Stock")
                                }
                                OutlinedButton(
                                    onClick = {
                                        editingProduct = product
                                        showEditorDialog = true
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Edit")
                                }
                                IconButton(
                                    onClick = { onDeleteProduct(product) },
                                    modifier = Modifier.testTag("admin_delete_product_${product.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.DeleteOutline,
                                        contentDescription = "Delete ${product.name}",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditorDialog) {
        ProductEditorDialog(
            initialProduct = editingProduct,
            onDismiss = { showEditorDialog = false },
            onSave = { updated ->
                onSaveProduct(updated) { showEditorDialog = false }
            }
        )
    }
}

@Composable
private fun AdminKpiCard(
    title: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProductEditorDialog(
    initialProduct: ProductEntity?,
    onDismiss: () -> Unit,
    onSave: (ProductEntity) -> Unit
) {
    var name by remember(initialProduct) { mutableStateOf(initialProduct?.name ?: "") }
    var category by remember(initialProduct) {
        mutableStateOf(initialProduct?.category ?: ProductCategory.PICKLES.displayName)
    }
    var priceText by remember(initialProduct) {
        mutableStateOf(
            if (initialProduct != null) String.format("%.2f", initialProduct.priceCents / 100.0)
            else "12.50"
        )
    }
    var weightLabel by remember(initialProduct) {
        mutableStateOf(initialProduct?.weightLabel ?: "300g Glass Jar")
    }
    var stockText by remember(initialProduct) {
        mutableStateOf((initialProduct?.stockCount ?: 20).toString())
    }
    var spiceLevel by remember(initialProduct) {
        mutableStateOf(initialProduct?.spiceLevel ?: SpiceLevel.MEDIUM.label)
    }
    var imageKey by remember(initialProduct) {
        mutableStateOf(initialProduct?.imageKey ?: "pickle_mango")
    }
    var ingredients by remember(initialProduct) {
        mutableStateOf(initialProduct?.ingredients ?: "")
    }
    var description by remember(initialProduct) {
        mutableStateOf(initialProduct?.description ?: "")
    }
    var featured by remember(initialProduct) {
        mutableStateOf(initialProduct?.featured ?: false)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialProduct == null) "Add New Product" else "Edit Product",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Product Name") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_product_name_input")
                )

                Text("Category", style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ProductCategory.entries.filter { it != ProductCategory.ALL }.forEach { cat ->
                        FilterChip(
                            selected = category == cat.displayName,
                            onClick = { category = cat.displayName },
                            label = { Text(cat.displayName) }
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it },
                        label = { Text("Price ($)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("admin_product_price_input")
                    )
                    OutlinedTextField(
                        value = stockText,
                        onValueChange = { stockText = it.filter { c -> c.isDigit() } },
                        label = { Text("Stock") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(0.8f)
                            .testTag("admin_product_stock_input")
                    )
                }

                OutlinedTextField(
                    value = weightLabel,
                    onValueChange = { weightLabel = it },
                    label = { Text("Jar Weight / Volume") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Spice Level", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SpiceLevel.entries.forEach { level ->
                        FilterChip(
                            selected = spiceLevel == level.label,
                            onClick = { spiceLevel = level.label },
                            label = { Text(level.label) }
                        )
                    }
                }

                Text("Product Photo Preset", style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    imagePresetOptions.forEach { preset ->
                        FilterChip(
                            selected = imageKey == preset.key,
                            onClick = { imageKey = preset.key },
                            label = { Text(preset.label) }
                        )
                    }
                }

                OutlinedTextField(
                    value = ingredients,
                    onValueChange = { ingredients = it },
                    label = { Text("Ingredients") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Tasting Notes & Description") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Featured on Storefront", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = featured, onCheckedChange = { featured = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cents = ((priceText.toDoubleOrNull() ?: 0.0) * 100.0).roundToLong()
                    val stock = stockText.toIntOrNull() ?: 0
                    val entity = ProductEntity(
                        id = initialProduct?.id ?: 0L,
                        name = name,
                        category = category,
                        description = description.ifBlank { "Small-batch handcrafted artisanal jar." },
                        ingredients = ingredients.ifBlank { "Whole spices, cold-pressed oil, sea salt" },
                        weightLabel = weightLabel,
                        priceCents = cents,
                        stockCount = stock,
                        spiceLevel = spiceLevel,
                        imageKey = imageKey,
                        featured = featured,
                        rating = initialProduct?.rating ?: 4.9,
                        createdAt = initialProduct?.createdAt ?: System.currentTimeMillis()
                    )
                    onSave(entity)
                },
                modifier = Modifier.testTag("admin_save_product_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun AdminOrdersScreen(
    orders: List<OrderWithDetails>,
    onUpdateOrderStatus: (orderId: Long, newStatus: OrderStatus, note: String, courier: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var statusFilter by remember { mutableStateOf("ALL") }
    var selectedOrderForUpdate by remember { mutableStateOf<OrderWithDetails?>(null) }

    val filteredOrders = remember(orders, statusFilter) {
        when (statusFilter) {
            "ACTIVE" -> orders.filter { it.order.status != OrderStatus.DELIVERED.name }
            "DELIVERED" -> orders.filter { it.order.status == OrderStatus.DELIVERED.name }
            else -> orders
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Order Fulfillment",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "Advance packing, dispatch, and delivery tracking milestones in real time.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("ALL" to "All", "ACTIVE" to "Active", "DELIVERED" to "Delivered").forEach { (key, label) ->
                        FilterChip(
                            selected = statusFilter == key,
                            onClick = { statusFilter = key },
                            label = { Text(label) }
                        )
                    }
                }
            }

            if (filteredOrders.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocalShipping,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(38.dp)
                            )
                            Text("No orders in this queue", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Customer checkouts will appear here for packing & dispatch.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(filteredOrders, key = { it.order.id }) { details ->
                    val order = details.order
                    val currentStatus = OrderStatus.entries.firstOrNull { it.name == order.status }
                        ?: OrderStatus.PLACED
                    val nextStatus = currentStatus.nextStatus()

                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "${order.orderCode} • ${order.customerName}",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = "${formatTimestamp(order.createdAt)} • ${order.paymentMethodLabel}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                OrderStatusPill(statusRaw = order.status)
                            }

                            Text(
                                text = details.items.joinToString(", ") { "${it.quantity}× ${it.productName}" },
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = "Ship to: ${order.shippingAddress}, ${order.shippingCity} ${order.shippingPostalCode}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = formatCents(order.totalCents),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = { selectedOrderForUpdate = details },
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text("Edit Status")
                                    }
                                    if (nextStatus != null) {
                                        Button(
                                            onClick = {
                                                onUpdateOrderStatus(
                                                    order.id,
                                                    nextStatus,
                                                    nextStatus.summary,
                                                    order.courierName
                                                )
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.testTag("admin_advance_order_${order.id}")
                                        ) {
                                            Text("Mark ${nextStatus.label.split(" ").first()}")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    selectedOrderForUpdate?.let { details ->
        OrderStatusEditorDialog(
            orderDetails = details,
            onDismiss = { selectedOrderForUpdate = null },
            onApply = { newStatus, note, courier ->
                onUpdateOrderStatus(details.order.id, newStatus, note, courier)
                selectedOrderForUpdate = null
            }
        )
    }
}

@Composable
private fun OrderStatusEditorDialog(
    orderDetails: OrderWithDetails,
    onDismiss: () -> Unit,
    onApply: (OrderStatus, String, String) -> Unit
) {
    val initialStatus = OrderStatus.entries.firstOrNull { it.name == orderDetails.order.status }
        ?: OrderStatus.PLACED
    var selectedStatus by remember { mutableStateOf(initialStatus) }
    var note by remember { mutableStateOf(initialStatus.summary) }
    var courier by remember { mutableStateOf(orderDetails.order.courierName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Update ${orderDetails.order.orderCode}") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OrderStatus.entries.forEach { status ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selectedStatus == status) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedStatus = status
                                note = status.summary
                            }
                    ) {
                        Text(
                            text = "${status.stepIndex + 1}. ${status.label}",
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
                OutlinedTextField(
                    value = courier,
                    onValueChange = { courier = it },
                    label = { Text("Courier / Carrier") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Customer Tracking Note") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onApply(selectedStatus, note, courier) }) {
                Text("Update Tracking")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
