package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Inventory
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.local.UserEntity
import com.example.data.local.UserRole
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.AdminCatalogScreen
import com.example.ui.screens.AdminOrdersScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CartScreen
import com.example.ui.screens.OrderTrackingDetailScreen
import com.example.ui.screens.OrdersListScreen
import com.example.ui.screens.PaymentGatewayScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.ShopHomeScreen
import com.example.ui.state.AdminViewModel
import com.example.ui.state.CustomerViewModel
import com.example.ui.state.SessionUiState
import com.example.ui.state.SessionViewModel
import com.example.ui.theme.CarnoaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CarnoaTheme {
                CarnoaRootApp()
            }
        }
    }
}

private object CustomerRoutes {
    const val SHOP = "shop"
    const val CART = "cart"
    const val ORDERS = "orders"
    const val ACCOUNT = "account"
    const val PRODUCT_DETAIL = "product_detail/{productId}"
    const val CHECKOUT = "checkout"
    const val ORDER_TRACKING = "order_tracking/{orderId}"

    fun productDetail(productId: Long) = "product_detail/$productId"
    fun orderTracking(orderId: Long) = "order_tracking/$orderId"
}

private object AdminRoutes {
    const val CATALOG = "admin_catalog"
    const val ORDERS = "admin_orders"
    const val ACCOUNT = "admin_account"
}

private data class NavTabItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val badgeCount: Int = 0
)

@Composable
fun CarnoaRootApp() {
    val sessionViewModel: SessionViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) as CarnoaApp
                SessionViewModel(app.repository)
            }
        }
    )

    val sessionState by sessionViewModel.sessionState.collectAsStateWithLifecycle()
    val hasAdminAccount by sessionViewModel.hasAdminAccount.collectAsStateWithLifecycle()
    val authFormState by sessionViewModel.authFormState.collectAsStateWithLifecycle()

    when (val state = sessionState) {
        SessionUiState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        }
        SessionUiState.Unauthenticated -> {
            AuthScreen(
                hasAdminAccount = hasAdminAccount,
                authFormState = authFormState,
                onCustomerSignIn = { email, password ->
                    sessionViewModel.signIn(email, password, UserRole.CUSTOMER)
                },
                onCustomerRegister = { name, email, phone, password ->
                    sessionViewModel.registerCustomer(name, email, phone, password)
                },
                onAdminSignIn = { email, password ->
                    sessionViewModel.signIn(email, password, UserRole.ADMIN)
                },
                onAdminClaim = { name, email, password ->
                    sessionViewModel.claimFirstAdmin(name, email, password)
                },
                onClearError = { sessionViewModel.clearAuthError() }
            )
        }
        is SessionUiState.Authenticated -> {
            val user = state.user
            key(user.id, user.role) {
                if (user.role == UserRole.ADMIN.name) {
                    AdminShell(
                        adminUser = user,
                        onSignOut = { sessionViewModel.signOut() }
                    )
                } else {
                    CustomerShell(
                        user = user,
                        onSignOut = { sessionViewModel.signOut() }
                    )
                }
            }
        }
    }
}

@Composable
private fun CustomerShell(
    user: UserEntity,
    onSignOut: () -> Unit
) {
    val customerViewModel: CustomerViewModel = viewModel(
        key = "customer_${user.id}",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) as CarnoaApp
                CustomerViewModel(app.repository, user.id)
            }
        }
    )

    val products by customerViewModel.products.collectAsStateWithLifecycle()
    val filterState by customerViewModel.filterState.collectAsStateWithLifecycle()
    val cartItems by customerViewModel.cartItems.collectAsStateWithLifecycle()
    val orders by customerViewModel.orders.collectAsStateWithLifecycle()
    val checkoutState by customerViewModel.checkoutState.collectAsStateWithLifecycle()
    val toastMessage by customerViewModel.toastMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMessage) {
        toastMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            customerViewModel.clearToast()
        }
    }

    val cartBadgeCount = remember(cartItems) { cartItems.sumOf { it.cartItem.quantity } }
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val topLevelRoutes = setOf(
        CustomerRoutes.SHOP,
        CustomerRoutes.CART,
        CustomerRoutes.ORDERS,
        CustomerRoutes.ACCOUNT
    )
    val showTopLevelBar = currentRoute in topLevelRoutes

    val navItems = listOf(
        NavTabItem(
            route = CustomerRoutes.SHOP,
            label = "Shop",
            selectedIcon = Icons.Filled.Storefront,
            unselectedIcon = Icons.Outlined.Storefront
        ),
        NavTabItem(
            route = CustomerRoutes.CART,
            label = "Cart",
            selectedIcon = Icons.Filled.ShoppingBag,
            unselectedIcon = Icons.Outlined.ShoppingBag,
            badgeCount = cartBadgeCount
        ),
        NavTabItem(
            route = CustomerRoutes.ORDERS,
            label = "Orders",
            selectedIcon = Icons.Filled.LocalShipping,
            unselectedIcon = Icons.Outlined.LocalShipping
        ),
        NavTabItem(
            route = CustomerRoutes.ACCOUNT,
            label = "Account",
            selectedIcon = Icons.Filled.Person,
            unselectedIcon = Icons.Outlined.Person
        )
    )

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets.statusBars,
            bottomBar = {
                if (showTopLevelBar && !useRail) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        navItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(item.route) },
                                icon = {
                                    NavTabIcon(item = item, selected = selected)
                                },
                                label = { Text(item.label) },
                                modifier = Modifier.testTag("nav_${item.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showTopLevelBar && useRail) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                        navItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(item.route) },
                                icon = { NavTabIcon(item = item, selected = selected) },
                                label = { Text(item.label) },
                                modifier = Modifier.testTag("rail_${item.route}")
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = CustomerRoutes.SHOP,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(CustomerRoutes.SHOP) {
                        ShopHomeScreen(
                            customerName = user.fullName,
                            products = products,
                            filterState = filterState,
                            cartCount = cartBadgeCount,
                            onSearchChange = customerViewModel::setSearchQuery,
                            onSelectCategory = customerViewModel::setCategory,
                            onToggleSpice = customerViewModel::toggleSpiceFilter,
                            onOpenCart = { navigateTopLevel(CustomerRoutes.CART) },
                            onOpenProduct = { productId ->
                                navController.navigate(CustomerRoutes.productDetail(productId))
                            },
                            onQuickAdd = { productId ->
                                customerViewModel.addToCart(productId, 1)
                            }
                        )
                    }
                    composable(CustomerRoutes.CART) {
                        CartScreen(
                            cartItems = cartItems,
                            onUpdateQuantity = customerViewModel::updateCartQuantity,
                            onRemoveItem = customerViewModel::removeFromCart,
                            onProceedToCheckout = {
                                customerViewModel.clearCheckoutState()
                                navController.navigate(CustomerRoutes.CHECKOUT)
                            },
                            onBrowseShop = { navigateTopLevel(CustomerRoutes.SHOP) }
                        )
                    }
                    composable(CustomerRoutes.ORDERS) {
                        OrdersListScreen(
                            orders = orders,
                            onOpenOrder = { orderId ->
                                navController.navigate(CustomerRoutes.orderTracking(orderId))
                            },
                            onBrowseShop = { navigateTopLevel(CustomerRoutes.SHOP) }
                        )
                    }
                    composable(CustomerRoutes.ACCOUNT) {
                        AccountScreen(
                            user = user,
                            ordersCount = orders.size,
                            onSignOut = onSignOut
                        )
                    }
                    composable(
                        route = CustomerRoutes.PRODUCT_DETAIL,
                        arguments = listOf(navArgument("productId") { type = NavType.LongType })
                    ) { entry ->
                        val productId = entry.arguments?.getLong("productId") ?: 0L
                        val product by customerViewModel.observeProduct(productId)
                            .collectAsStateWithLifecycle()
                        ProductDetailScreen(
                            product = product,
                            onBack = { navController.popBackStack() },
                            onAddToCart = customerViewModel::addToCart
                        )
                    }
                    composable(CustomerRoutes.CHECKOUT) {
                        PaymentGatewayScreen(
                            user = user,
                            cartItems = cartItems,
                            checkoutState = checkoutState,
                            onBack = { navController.popBackStack() },
                            onAuthorizeAndPay = customerViewModel::submitPaymentAndOrder,
                            onViewTracking = { orderId ->
                                customerViewModel.clearCheckoutState()
                                navController.navigate(CustomerRoutes.orderTracking(orderId)) {
                                    popUpTo(CustomerRoutes.SHOP)
                                }
                            },
                            onContinueShopping = {
                                customerViewModel.clearCheckoutState()
                                navigateTopLevel(CustomerRoutes.SHOP)
                            }
                        )
                    }
                    composable(
                        route = CustomerRoutes.ORDER_TRACKING,
                        arguments = listOf(navArgument("orderId") { type = NavType.LongType })
                    ) { entry ->
                        val orderId = entry.arguments?.getLong("orderId") ?: 0L
                        val orderDetails by customerViewModel.observeOrder(orderId)
                            .collectAsStateWithLifecycle()
                        OrderTrackingDetailScreen(
                            orderDetails = orderDetails,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminShell(
    adminUser: UserEntity,
    onSignOut: () -> Unit
) {
    val adminViewModel: AdminViewModel = viewModel(
        key = "admin_${adminUser.id}",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) as CarnoaApp
                AdminViewModel(app.repository)
            }
        }
    )

    val products by adminViewModel.products.collectAsStateWithLifecycle()
    val orders by adminViewModel.orders.collectAsStateWithLifecycle()
    val adminMessage by adminViewModel.adminMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(adminMessage) {
        adminMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            adminViewModel.clearMessage()
        }
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val pendingOrdersCount = remember(orders) {
        orders.count { it.order.status != com.example.data.local.OrderStatus.DELIVERED.name }
    }

    val navItems = listOf(
        NavTabItem(
            route = AdminRoutes.CATALOG,
            label = "Catalog",
            selectedIcon = Icons.Filled.Inventory,
            unselectedIcon = Icons.Outlined.Inventory
        ),
        NavTabItem(
            route = AdminRoutes.ORDERS,
            label = "Fulfillment",
            selectedIcon = Icons.Filled.LocalShipping,
            unselectedIcon = Icons.Outlined.LocalShipping,
            badgeCount = pendingOrdersCount
        ),
        NavTabItem(
            route = AdminRoutes.ACCOUNT,
            label = "Portal",
            selectedIcon = Icons.Filled.AdminPanelSettings,
            unselectedIcon = Icons.Outlined.AdminPanelSettings
        )
    )

    fun navigateAdmin(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets.statusBars,
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        navItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateAdmin(item.route) },
                                icon = { NavTabIcon(item = item, selected = selected) },
                                label = { Text(item.label) },
                                modifier = Modifier.testTag("nav_${item.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                        navItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateAdmin(item.route) },
                                icon = { NavTabIcon(item = item, selected = selected) },
                                label = { Text(item.label) }
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = AdminRoutes.CATALOG,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(AdminRoutes.CATALOG) {
                        AdminCatalogScreen(
                            products = products,
                            orders = orders,
                            onSaveProduct = adminViewModel::saveProduct,
                            onQuickRestock = adminViewModel::quickRestock,
                            onDeleteProduct = adminViewModel::deleteProduct
                        )
                    }
                    composable(AdminRoutes.ORDERS) {
                        AdminOrdersScreen(
                            orders = orders,
                            onUpdateOrderStatus = adminViewModel::updateOrderStatus
                        )
                    }
                    composable(AdminRoutes.ACCOUNT) {
                        AccountScreen(
                            user = adminUser,
                            ordersCount = orders.size,
                            onSignOut = onSignOut
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NavTabIcon(item: NavTabItem, selected: Boolean) {
    val icon = if (selected) item.selectedIcon else item.unselectedIcon
    if (item.badgeCount > 0) {
        BadgedBox(
            badge = {
                Badge(containerColor = MaterialTheme.colorScheme.primary) {
                    Text(item.badgeCount.toString())
                }
            }
        ) {
            Icon(imageVector = icon, contentDescription = item.label)
        }
    } else {
        Icon(imageVector = icon, contentDescription = item.label)
    }
}
