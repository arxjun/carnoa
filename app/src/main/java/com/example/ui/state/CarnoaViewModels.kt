package com.example.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.CartItemWithProduct
import com.example.data.local.OrderEntity
import com.example.data.local.OrderStatus
import com.example.data.local.OrderWithDetails
import com.example.data.local.ProductCategory
import com.example.data.local.ProductEntity
import com.example.data.local.UserEntity
import com.example.data.local.UserRole
import com.example.data.repository.CarnoaRepository
import com.example.data.repository.CheckoutRequest
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface SessionUiState {
    data object Loading : SessionUiState
    data object Unauthenticated : SessionUiState
    data class Authenticated(val user: UserEntity) : SessionUiState
}

data class AuthFormState(
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null
)

class SessionViewModel(
    private val repository: CarnoaRepository
) : ViewModel() {

    @OptIn(ExperimentalCoroutinesApi::class)
    val sessionState: StateFlow<SessionUiState> = repository.activeUserId
        .flatMapLatest { userId ->
            if (userId == null) {
                flowOf(SessionUiState.Unauthenticated)
            } else {
                repository.observeUser(userId).map { user ->
                    if (user == null) SessionUiState.Unauthenticated
                    else SessionUiState.Authenticated(user)
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = SessionUiState.Loading
        )

    val hasAdminAccount: StateFlow<Boolean> = repository.hasAdminAccount
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = true
        )

    private val _authFormState = MutableStateFlow(AuthFormState())
    val authFormState: StateFlow<AuthFormState> = _authFormState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeedCatalog()
        }
    }

    fun clearAuthError() {
        _authFormState.update { it.copy(errorMessage = null) }
    }

    fun signIn(email: String, password: String, expectedRole: UserRole) {
        viewModelScope.launch {
            _authFormState.value = AuthFormState(isSubmitting = true)
            val result = repository.signIn(email, password, expectedRole)
            _authFormState.value = AuthFormState(
                isSubmitting = false,
                errorMessage = result.exceptionOrNull()?.message
            )
        }
    }

    fun registerCustomer(fullName: String, email: String, phone: String, password: String) {
        viewModelScope.launch {
            _authFormState.value = AuthFormState(isSubmitting = true)
            val result = repository.registerCustomer(fullName, email, phone, password)
            _authFormState.value = AuthFormState(
                isSubmitting = false,
                errorMessage = result.exceptionOrNull()?.message
            )
        }
    }

    fun claimFirstAdmin(fullName: String, email: String, password: String) {
        viewModelScope.launch {
            _authFormState.value = AuthFormState(isSubmitting = true)
            val result = repository.claimFirstAdminAccount(fullName, email, password)
            _authFormState.value = AuthFormState(
                isSubmitting = false,
                errorMessage = result.exceptionOrNull()?.message
            )
        }
    }

    fun signOut() {
        viewModelScope.launch {
            repository.signOut()
            _authFormState.value = AuthFormState()
        }
    }
}

data class ShopFilterState(
    val searchQuery: String = "",
    val selectedCategory: ProductCategory = ProductCategory.ALL,
    val selectedSpice: String? = null
)

data class CheckoutUiState(
    val isAuthorizingPayment: Boolean = false,
    val paymentError: String? = null,
    val completedOrder: OrderEntity? = null
)

class CustomerViewModel(
    private val repository: CarnoaRepository,
    val userId: Long
) : ViewModel() {

    private val _filterState = MutableStateFlow(ShopFilterState())
    val filterState: StateFlow<ShopFilterState> = _filterState.asStateFlow()

    private val _checkoutState = MutableStateFlow(CheckoutUiState())
    val checkoutState: StateFlow<CheckoutUiState> = _checkoutState.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    val products: StateFlow<List<ProductEntity>> = combine(
        repository.allProducts,
        _filterState
    ) { all, filter ->
        all.filter { product ->
            val matchesCategory = filter.selectedCategory == ProductCategory.ALL ||
                product.category == filter.selectedCategory.displayName
            val matchesSpice = filter.selectedSpice == null ||
                product.spiceLevel.equals(filter.selectedSpice, ignoreCase = true)
            val q = filter.searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                product.name.contains(q, ignoreCase = true) ||
                product.description.contains(q, ignoreCase = true) ||
                product.ingredients.contains(q, ignoreCase = true)
            matchesCategory && matchesSpice && matchesQuery
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = emptyList()
    )

    val cartItems: StateFlow<List<CartItemWithProduct>> = repository.observeCart(userId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    val orders: StateFlow<List<OrderWithDetails>> = repository.observeUserOrders(userId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    fun observeProduct(productId: Long): StateFlow<ProductEntity?> =
        repository.observeProduct(productId).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = null
        )

    fun observeOrder(orderId: Long): StateFlow<OrderWithDetails?> =
        repository.observeOrderDetails(orderId).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = null
        )

    fun setSearchQuery(query: String) {
        _filterState.update { it.copy(searchQuery = query) }
    }

    fun setCategory(category: ProductCategory) {
        _filterState.update { it.copy(selectedCategory = category) }
    }

    fun toggleSpiceFilter(spice: String) {
        _filterState.update {
            it.copy(selectedSpice = if (it.selectedSpice == spice) null else spice)
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun addToCart(productId: Long, quantity: Int = 1) {
        viewModelScope.launch {
            val result = repository.addToCart(userId, productId, quantity)
            _toastMessage.value = result.fold(
                onSuccess = { "Added to your Carnoa cart" },
                onFailure = { it.message ?: "Unable to add item" }
            )
        }
    }

    fun updateCartQuantity(cartItemId: Long, productId: Long, newQuantity: Int) {
        viewModelScope.launch {
            val result = repository.updateCartItemQuantity(userId, cartItemId, productId, newQuantity)
            result.onFailure { err ->
                _toastMessage.value = err.message ?: "Could not update quantity"
            }
        }
    }

    fun removeFromCart(cartItemId: Long) {
        viewModelScope.launch {
            repository.removeFromCart(userId, cartItemId)
        }
    }

    fun submitPaymentAndOrder(request: CheckoutRequest) {
        viewModelScope.launch {
            _checkoutState.value = CheckoutUiState(isAuthorizingPayment = true)
            delay(900L) // Brief simulated gateway authorization step
            val result = repository.placeOrderAndPay(request, cartItems.value)
            result.fold(
                onSuccess = { order ->
                    _checkoutState.value = CheckoutUiState(
                        isAuthorizingPayment = false,
                        completedOrder = order
                    )
                },
                onFailure = { err ->
                    _checkoutState.value = CheckoutUiState(
                        isAuthorizingPayment = false,
                        paymentError = err.message ?: "Payment authorization failed."
                    )
                }
            )
        }
    }

    fun clearCheckoutState() {
        _checkoutState.value = CheckoutUiState()
    }
}

class AdminViewModel(
    private val repository: CarnoaRepository
) : ViewModel() {

    val products: StateFlow<List<ProductEntity>> = repository.allProducts
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    val orders: StateFlow<List<OrderWithDetails>> = repository.allOrders
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    private val _adminMessage = MutableStateFlow<String?>(null)
    val adminMessage: StateFlow<String?> = _adminMessage.asStateFlow()

    fun clearMessage() {
        _adminMessage.value = null
    }

    fun saveProduct(product: ProductEntity, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            val result = repository.upsertProduct(product)
            result.fold(
                onSuccess = {
                    _adminMessage.value = if (product.id == 0L) "Product added to catalog" else "Product updated"
                    onSuccess()
                },
                onFailure = { err ->
                    _adminMessage.value = err.message ?: "Failed to save product"
                }
            )
        }
    }

    fun quickRestock(product: ProductEntity, additionalUnits: Int = 10) {
        viewModelScope.launch {
            val updated = product.copy(stockCount = product.stockCount + additionalUnits)
            repository.upsertProduct(updated)
            _adminMessage.value = "Added $additionalUnits jars to ${product.name}"
        }
    }

    fun deleteProduct(product: ProductEntity) {
        viewModelScope.launch {
            repository.deleteProduct(product.id)
            _adminMessage.value = "Removed ${product.name}"
        }
    }

    fun updateOrderStatus(
        orderId: Long,
        newStatus: OrderStatus,
        note: String,
        courierName: String
    ) {
        viewModelScope.launch {
            val result = repository.updateOrderStatus(orderId, newStatus, note, courierName)
            _adminMessage.value = result.fold(
                onSuccess = { "Order updated to ${newStatus.label}" },
                onFailure = { it.message ?: "Could not update order" }
            )
        }
    }
}
