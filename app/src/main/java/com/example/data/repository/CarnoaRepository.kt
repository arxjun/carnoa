package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.local.CarnoaDatabase
import com.example.data.local.CartItemEntity
import com.example.data.local.CartItemWithProduct
import com.example.data.local.OrderEntity
import com.example.data.local.OrderItemEntity
import com.example.data.local.OrderStatus
import com.example.data.local.OrderTrackingEventEntity
import com.example.data.local.OrderWithDetails
import com.example.data.local.ProductCategory
import com.example.data.local.ProductEntity
import com.example.data.local.SessionManager
import com.example.data.local.SpiceLevel
import com.example.data.local.UserEntity
import com.example.data.local.UserRole
import com.example.security.PasswordHasher
import com.example.security.PaymentMethodType
import com.example.security.PaymentValidator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

data class CheckoutRequest(
    val userId: Long,
    val customerName: String,
    val customerPhone: String,
    val shippingAddress: String,
    val shippingCity: String,
    val shippingPostalCode: String,
    val deliveryNotes: String,
    val paymentMethodType: PaymentMethodType,
    val cardNumber: String = "",
    val cardExpiry: String = "",
    val cardCvv: String = "",
    val cardHolderName: String = "",
    val upiId: String = ""
)

class CarnoaRepository(
    private val database: CarnoaDatabase,
    private val sessionManager: SessionManager
) {
    private val dao = database.carnoaDao()

    val activeUserId: Flow<Long?> = sessionManager.activeUserId
    val hasAdminAccount: Flow<Boolean> = dao.observeAdminCount().map { it > 0 }
    val allProducts: Flow<List<ProductEntity>> = dao.observeAllProducts()
    val allOrders: Flow<List<OrderWithDetails>> = dao.observeAllOrders()

    fun observeUser(userId: Long): Flow<UserEntity?> = dao.observeUserById(userId)

    fun observeProduct(productId: Long): Flow<ProductEntity?> = dao.observeProductById(productId)

    fun observeCart(userId: Long): Flow<List<CartItemWithProduct>> = dao.observeCartForUser(userId)

    fun observeUserOrders(userId: Long): Flow<List<OrderWithDetails>> = dao.observeOrdersForUser(userId)

    fun observeOrderDetails(orderId: Long): Flow<OrderWithDetails?> = dao.observeOrderById(orderId)

    suspend fun ensureSeedCatalog() {
        if (dao.getProductCount() > 0) return
        val seedProducts = listOf(
            ProductEntity(
                name = "Sun-Cured Avakaya Mango Pickle",
                category = ProductCategory.PICKLES.displayName,
                description = "Heirloom raw green mangoes cured in cold-pressed gingelly oil with hand-pounded mustard, fenugreek, and Guntur red chili.",
                ingredients = "Raw Mango, Cold-Pressed Sesame Oil, Mustard Seeds, Guntur Chili, Sea Salt, Turmeric, Garlic",
                weightLabel = "350g Glass Jar",
                priceCents = 1450L,
                stockCount = 24,
                spiceLevel = SpiceLevel.FIERY.label,
                imageKey = "pickle_mango",
                featured = true,
                rating = 4.9
            ),
            ProductEntity(
                name = "Smoky Garlic Chili Crisp",
                category = ProductCategory.OILS.displayName,
                description = "Slow-toasted crispy shallots, roasted garlic chips, and crushed Szechuan & Kashmiri chilies suspended in aromatic oil.",
                ingredients = "Roasted Garlic, Crispy Shallots, Kashmiri Chili Flakes, Sesame, Star Anise, Cold-Pressed Sunflower Oil",
                weightLabel = "220g Jar",
                priceCents = 1290L,
                stockCount = 18,
                spiceLevel = SpiceLevel.MEDIUM.label,
                imageKey = "fermented_chutney",
                featured = true,
                rating = 4.9
            ),
            ProductEntity(
                name = "Spiced Tamarind & Date Chutney",
                category = ProductCategory.CHUTNEYS.displayName,
                description = "Velvety sweet-and-tangy reduction of aged tamarind pulp, Medjool dates, roasted cumin, and jaggery.",
                ingredients = "Aged Tamarind, Medjool Dates, Palm Jaggery, Roasted Cumin, Ginger, Black Salt",
                weightLabel = "260g Jar",
                priceCents = 1050L,
                stockCount = 30,
                spiceLevel = SpiceLevel.MILD.label,
                imageKey = "fermented_chutney",
                featured = false,
                rating = 4.8
            ),
            ProductEntity(
                name = "Preserved Meyer Lemons & Bay",
                category = ProductCategory.PRESERVES.displayName,
                description = "Organic Meyer lemons lacto-fermented in sea salt, toasted coriander, peppercorns, and fresh bay leaves.",
                ingredients = "Meyer Lemons, Flaky Sea Salt, Bay Leaf, Black Peppercorns, Coriander Seeds, Lemon Juice",
                weightLabel = "400g Jar",
                priceCents = 1550L,
                stockCount = 14,
                spiceLevel = SpiceLevel.MILD.label,
                imageKey = "gourmet_pantry",
                featured = true,
                rating = 4.9
            ),
            ProductEntity(
                name = "Rosemary & Cracked Pepper Olives",
                category = ProductCategory.PRESERVES.displayName,
                description = "Kalamata and Castelvetrano olives marinated in extra-virgin olive oil with crushed garlic cloves and garden rosemary.",
                ingredients = "Castelvetrano Olives, Kalamata Olives, Extra-Virgin Olive Oil, Rosemary, Garlic, Chili Flakes",
                weightLabel = "320g Jar",
                priceCents = 1390L,
                stockCount = 20,
                spiceLevel = SpiceLevel.MILD.label,
                imageKey = "gourmet_pantry",
                featured = false,
                rating = 4.7
            ),
            ProductEntity(
                name = "Gongura Sorrel Leaf Pickle",
                category = ProductCategory.PICKLES.displayName,
                description = "Tangy red sorrel leaves slow-braised with tempered urad dal, curry leaves, and whole dried chilies.",
                ingredients = "Red Sorrel Leaves, Sesame Oil, Urad Dal, Curry Leaves, Red Chilies, Garlic, Fenugreek",
                weightLabel = "300g Jar",
                priceCents = 1350L,
                stockCount = 16,
                spiceLevel = SpiceLevel.FIERY.label,
                imageKey = "pickle_mango",
                featured = false,
                rating = 4.8
            ),
            ProductEntity(
                name = "Curry Leaf & Mustard Tempering Oil",
                category = ProductCategory.OILS.displayName,
                description = "Finishing oil infused with crisp curry leaves, crackled black mustard, and warm asafoetida for bowls and breads.",
                ingredients = "Cold-Pressed Groundnut Oil, Fresh Curry Leaves, Black Mustard Seeds, Dry Chili, Turmeric",
                weightLabel = "250ml Bottle",
                priceCents = 1190L,
                stockCount = 22,
                spiceLevel = SpiceLevel.MEDIUM.label,
                imageKey = "hero_pantry",
                featured = false,
                rating = 4.8
            ),
            ProductEntity(
                name = "Caramelized Shallot & Pepper Relish",
                category = ProductCategory.CHUTNEYS.displayName,
                description = "Deeply browned shallots simmered with Tellicherry black pepper, aged vinegar, and wildflower honey.",
                ingredients = "Shallots, Tellicherry Peppercorns, Cider Vinegar, Wildflower Honey, Mustard Seed, Sea Salt",
                weightLabel = "240g Jar",
                priceCents = 1120L,
                stockCount = 12,
                spiceLevel = SpiceLevel.MEDIUM.label,
                imageKey = "hero_pantry",
                featured = false,
                rating = 4.7
            )
        )
        dao.insertProducts(seedProducts)
    }

    suspend fun registerCustomer(
        fullName: String,
        email: String,
        phone: String,
        password: String
    ): Result<UserEntity> {
        val cleanName = fullName.trim()
        val cleanEmail = email.trim().lowercase()
        val cleanPhone = phone.trim()
        if (cleanName.length < 2) return Result.failure(IllegalArgumentException("Please enter your full name."))
        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            return Result.failure(IllegalArgumentException("Please enter a valid email address."))
        }
        if (cleanPhone.filter { it.isDigit() }.length < 7) {
            return Result.failure(IllegalArgumentException("Please enter a valid phone number."))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
        }
        if (dao.getUserByEmail(cleanEmail) != null) {
            return Result.failure(IllegalStateException("An account with this email already exists."))
        }

        val hash = PasswordHasher.hashPassword(password.toCharArray())
        val user = UserEntity(
            fullName = cleanName,
            email = cleanEmail,
            phone = cleanPhone,
            role = UserRole.CUSTOMER.name,
            passwordHash = hash
        )
        val id = dao.insertUser(user)
        val created = user.copy(id = id)
        sessionManager.saveActiveUserId(id)
        return Result.success(created)
    }

    suspend fun claimFirstAdminAccount(
        fullName: String,
        email: String,
        password: String
    ): Result<UserEntity> {
        if (dao.getAdminCount() > 0) {
            return Result.failure(IllegalStateException("Admin portal is already configured. Please sign in."))
        }
        val cleanName = fullName.trim()
        val cleanEmail = email.trim().lowercase()
        if (cleanName.length < 2) return Result.failure(IllegalArgumentException("Enter admin display name."))
        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            return Result.failure(IllegalArgumentException("Enter a valid admin email."))
        }
        if (password.length < 8) {
            return Result.failure(IllegalArgumentException("Admin password must be at least 8 characters."))
        }
        if (dao.getUserByEmail(cleanEmail) != null) {
            return Result.failure(IllegalStateException("This email is already registered as a customer. Use a dedicated admin email."))
        }

        val hash = PasswordHasher.hashPassword(password.toCharArray())
        val admin = UserEntity(
            fullName = cleanName,
            email = cleanEmail,
            phone = "",
            role = UserRole.ADMIN.name,
            passwordHash = hash
        )
        val id = dao.insertUser(admin)
        val created = admin.copy(id = id)
        sessionManager.saveActiveUserId(id)
        return Result.success(created)
    }

    suspend fun signIn(
        email: String,
        password: String,
        expectedRole: UserRole
    ): Result<UserEntity> {
        val cleanEmail = email.trim().lowercase()
        if (cleanEmail.isBlank() || password.isBlank()) {
            return Result.failure(IllegalArgumentException("Email and password are required."))
        }
        val user = dao.getUserByEmail(cleanEmail)
            ?: return Result.failure(IllegalArgumentException("Invalid email or password."))

        if (!PasswordHasher.verifyPassword(password.toCharArray(), user.passwordHash)) {
            return Result.failure(IllegalArgumentException("Invalid email or password."))
        }
        if (user.role != expectedRole.name) {
            val portalName = if (expectedRole == UserRole.ADMIN) "Admin Portal" else "Customer Shop"
            return Result.failure(IllegalStateException("This account is not authorized for the $portalName."))
        }
        sessionManager.saveActiveUserId(user.id)
        return Result.success(user)
    }

    suspend fun signOut() {
        sessionManager.clearSession()
    }

    suspend fun addToCart(userId: Long, productId: Long, delta: Int = 1): Result<Unit> {
        val product = dao.getProductById(productId)
            ?: return Result.failure(IllegalStateException("Product not found."))
        if (product.stockCount <= 0) {
            return Result.failure(IllegalStateException("This item is currently out of stock."))
        }
        val existing = dao.getCartItem(userId, productId)
        val nextQty = (existing?.quantity ?: 0) + delta
        if (nextQty <= 0) {
            if (existing != null) dao.deleteCartItem(existing.id, userId)
            return Result.success(Unit)
        }
        if (nextQty > product.stockCount) {
            return Result.failure(IllegalStateException("Only ${product.stockCount} jars available in stock."))
        }
        if (existing != null) {
            dao.updateCartItemQuantity(existing.id, userId, nextQty)
        } else {
            dao.upsertCartItem(CartItemEntity(userId = userId, productId = productId, quantity = nextQty))
        }
        return Result.success(Unit)
    }

    suspend fun updateCartItemQuantity(
        userId: Long,
        cartItemId: Long,
        productId: Long,
        newQuantity: Int
    ): Result<Unit> {
        if (newQuantity <= 0) {
            dao.deleteCartItem(cartItemId, userId)
            return Result.success(Unit)
        }
        val product = dao.getProductById(productId)
            ?: return Result.failure(IllegalStateException("Product not found."))
        if (newQuantity > product.stockCount) {
            return Result.failure(IllegalStateException("Only ${product.stockCount} jars available."))
        }
        dao.updateCartItemQuantity(cartItemId, userId, newQuantity)
        return Result.success(Unit)
    }

    suspend fun removeFromCart(userId: Long, cartItemId: Long) {
        dao.deleteCartItem(cartItemId, userId)
    }

    suspend fun placeOrderAndPay(
        request: CheckoutRequest,
        cartItems: List<CartItemWithProduct>
    ): Result<OrderEntity> {
        if (cartItems.isEmpty()) {
            return Result.failure(IllegalStateException("Your cart is empty."))
        }
        if (request.customerName.trim().length < 2) {
            return Result.failure(IllegalArgumentException("Recipient name is required."))
        }
        if (request.customerPhone.filter { it.isDigit() }.length < 7) {
            return Result.failure(IllegalArgumentException("Enter a valid contact phone number."))
        }
        if (request.shippingAddress.trim().length < 5 ||
            request.shippingCity.trim().length < 2 ||
            request.shippingPostalCode.trim().length < 3
        ) {
            return Result.failure(IllegalArgumentException("Please complete your delivery address."))
        }

        when (request.paymentMethodType) {
            PaymentMethodType.CARD -> {
                val cardCheck = PaymentValidator.validateCard(
                    cardNumber = request.cardNumber,
                    expiryMmYy = request.cardExpiry,
                    cvv = request.cardCvv,
                    cardHolderName = request.cardHolderName
                )
                if (!cardCheck.isValid) {
                    return Result.failure(IllegalArgumentException(cardCheck.errorMessage ?: "Invalid card details."))
                }
            }
            PaymentMethodType.UPI -> {
                if (!PaymentValidator.validateUpi(request.upiId)) {
                    return Result.failure(IllegalArgumentException("Enter a valid UPI ID (e.g. name@bank)."))
                }
            }
            PaymentMethodType.COD -> Unit
        }

        val maskedPayment = PaymentValidator.maskPaymentMethod(
            methodType = request.paymentMethodType,
            cardNumber = request.cardNumber,
            upiId = request.upiId
        )
        val transactionId = PaymentValidator.generateTransactionReference(request.paymentMethodType)
        val orderCode = "CRN-${UUID.randomUUID().toString().replace("-", "").take(6).uppercase()}"

        return try {
            val createdOrder = database.withTransaction {
                var subtotalCents = 0L
                val orderItems = mutableListOf<OrderItemEntity>()
                for (item in cartItems) {
                    val freshProduct = dao.getProductById(item.product.id)
                        ?: throw IllegalStateException("${item.product.name} is no longer available.")
                    if (freshProduct.stockCount < item.cartItem.quantity) {
                        throw IllegalStateException(
                            "Insufficient stock for ${freshProduct.name} (${freshProduct.stockCount} left)."
                        )
                    }
                    dao.updateProductStock(
                        freshProduct.id,
                        freshProduct.stockCount - item.cartItem.quantity
                    )
                    subtotalCents += freshProduct.priceCents * item.cartItem.quantity
                    orderItems += OrderItemEntity(
                        orderId = 0L,
                        productId = freshProduct.id,
                        productName = freshProduct.name,
                        weightLabel = freshProduct.weightLabel,
                        imageKey = freshProduct.imageKey,
                        unitPriceCents = freshProduct.priceCents,
                        quantity = item.cartItem.quantity
                    )
                }

                val deliveryFeeCents = if (subtotalCents >= 3500L) 0L else 490L
                val taxCents = (subtotalCents * 5L) / 100L
                val totalCents = subtotalCents + deliveryFeeCents + taxCents
                val now = System.currentTimeMillis()

                val order = OrderEntity(
                    orderCode = orderCode,
                    userId = request.userId,
                    customerName = request.customerName.trim(),
                    customerPhone = request.customerPhone.trim(),
                    shippingAddress = request.shippingAddress.trim(),
                    shippingCity = request.shippingCity.trim(),
                    shippingPostalCode = request.shippingPostalCode.trim(),
                    deliveryNotes = request.deliveryNotes.trim(),
                    subtotalCents = subtotalCents,
                    deliveryFeeCents = deliveryFeeCents,
                    taxCents = taxCents,
                    totalCents = totalCents,
                    paymentMethodLabel = maskedPayment,
                    paymentTransactionId = transactionId,
                    status = OrderStatus.PLACED.name,
                    trackingNote = "Payment verified ($transactionId). Preparing your small-batch jars.",
                    courierName = "Carnoa Express Cold-Chain",
                    createdAt = now,
                    updatedAt = now
                )
                val orderId = dao.insertOrder(order)
                dao.insertOrderItems(orderItems.map { it.copy(orderId = orderId) })
                dao.insertTrackingEvent(
                    OrderTrackingEventEntity(
                        orderId = orderId,
                        status = OrderStatus.PLACED.name,
                        title = OrderStatus.PLACED.label,
                        description = "Authorized via $maskedPayment ($transactionId).",
                        timestamp = now
                    )
                )
                dao.updateUserShippingDefaults(
                    userId = request.userId,
                    phone = request.customerPhone.trim(),
                    address = request.shippingAddress.trim(),
                    city = request.shippingCity.trim(),
                    postalCode = request.shippingPostalCode.trim()
                )
                dao.clearCartForUser(request.userId)
                order.copy(id = orderId)
            }
            Result.success(createdOrder)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun upsertProduct(product: ProductEntity): Result<Unit> {
        if (product.name.trim().length < 2) {
            return Result.failure(IllegalArgumentException("Product name is required."))
        }
        if (product.priceCents <= 0L) {
            return Result.failure(IllegalArgumentException("Price must be greater than zero."))
        }
        if (product.stockCount < 0) {
            return Result.failure(IllegalArgumentException("Stock count cannot be negative."))
        }
        dao.upsertProduct(
            product.copy(
                name = product.name.trim(),
                description = product.description.trim(),
                ingredients = product.ingredients.trim(),
                weightLabel = product.weightLabel.trim().ifBlank { "250g Jar" }
            )
        )
        return Result.success(Unit)
    }

    suspend fun deleteProduct(productId: Long): Result<Unit> {
        dao.deleteProductById(productId)
        return Result.success(Unit)
    }

    suspend fun updateOrderStatus(
        orderId: Long,
        newStatus: OrderStatus,
        note: String,
        courierName: String
    ): Result<Unit> {
        val existing = dao.getOrderById(orderId)
            ?: return Result.failure(IllegalStateException("Order not found."))
        val now = System.currentTimeMillis()
        val resolvedNote = note.trim().ifBlank { newStatus.summary }
        val resolvedCourier = courierName.trim().ifBlank { existing.courierName }
        database.withTransaction {
            dao.updateOrder(
                existing.copy(
                    status = newStatus.name,
                    trackingNote = resolvedNote,
                    courierName = resolvedCourier,
                    updatedAt = now
                )
            )
            dao.insertTrackingEvent(
                OrderTrackingEventEntity(
                    orderId = orderId,
                    status = newStatus.name,
                    title = newStatus.label,
                    description = resolvedNote,
                    timestamp = now
                )
            )
        }
        return Result.success(Unit)
    }
}
