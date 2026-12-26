package com.example.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

enum class UserRole {
    CUSTOMER,
    ADMIN
}

enum class ProductCategory(val displayName: String) {
    ALL("All"),
    PICKLES("Pickles"),
    CHUTNEYS("Chutneys & Relishes"),
    OILS("Infused Oils"),
    PRESERVES("Pantry Preserves")
}

enum class SpiceLevel(val label: String) {
    MILD("Mild"),
    MEDIUM("Medium"),
    FIERY("Fiery")
}

enum class OrderStatus(
    val stepIndex: Int,
    val label: String,
    val summary: String
) {
    PLACED(0, "Order Placed", "Payment authorized and order received by Carnoa kitchen."),
    PACKING(1, "Packing & Sealing", "Jars are hand-packed in cushioned eco-sleeves."),
    DISPATCHED(2, "Quality Checked & Dispatched", "Sealed batch cleared quality check and handed to carrier."),
    OUT_FOR_DELIVERY(3, "Out for Delivery", "Courier is en route to your delivery address."),
    DELIVERED(4, "Delivered", "Order delivered safely. Enjoy your Carnoa pantry!");

    fun nextStatus(): OrderStatus? = entries.getOrNull(ordinal + 1)
}

@Entity(
    tableName = "users",
    indices = [Index(value = ["email"], unique = true)]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fullName: String,
    val email: String,
    val phone: String,
    val role: String,
    val passwordHash: String,
    val savedAddress: String = "",
    val savedCity: String = "",
    val savedPostalCode: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String,
    val description: String,
    val ingredients: String,
    val weightLabel: String,
    val priceCents: Long,
    val stockCount: Int,
    val spiceLevel: String,
    val imageKey: String,
    val featured: Boolean = false,
    val rating: Double = 4.8,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "cart_items",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ProductEntity::class,
            parentColumns = ["id"],
            childColumns = ["productId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["userId", "productId"], unique = true), Index(value = ["productId"])]
)
data class CartItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val productId: Long,
    val quantity: Int
)

data class CartItemWithProduct(
    @Embedded val cartItem: CartItemEntity,
    @Relation(
        parentColumn = "productId",
        entityColumn = "id"
    )
    val product: ProductEntity
)

@Entity(
    tableName = "orders",
    indices = [Index(value = ["userId"]), Index(value = ["orderCode"], unique = true)]
)
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderCode: String,
    val userId: Long,
    val customerName: String,
    val customerPhone: String,
    val shippingAddress: String,
    val shippingCity: String,
    val shippingPostalCode: String,
    val deliveryNotes: String,
    val subtotalCents: Long,
    val deliveryFeeCents: Long,
    val taxCents: Long,
    val totalCents: Long,
    val paymentMethodLabel: String,
    val paymentTransactionId: String,
    val status: String,
    val trackingNote: String,
    val courierName: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "order_items",
    foreignKeys = [
        ForeignKey(
            entity = OrderEntity::class,
            parentColumns = ["id"],
            childColumns = ["orderId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["orderId"])]
)
data class OrderItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderId: Long,
    val productId: Long,
    val productName: String,
    val weightLabel: String,
    val imageKey: String,
    val unitPriceCents: Long,
    val quantity: Int
)

@Entity(
    tableName = "order_tracking_events",
    foreignKeys = [
        ForeignKey(
            entity = OrderEntity::class,
            parentColumns = ["id"],
            childColumns = ["orderId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["orderId"])]
)
data class OrderTrackingEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderId: Long,
    val status: String,
    val title: String,
    val description: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class OrderWithDetails(
    @Embedded val order: OrderEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "orderId"
    )
    val items: List<OrderItemEntity>,
    @Relation(
        parentColumn = "id",
        entityColumn = "orderId"
    )
    val trackingEvents: List<OrderTrackingEventEntity>
)
