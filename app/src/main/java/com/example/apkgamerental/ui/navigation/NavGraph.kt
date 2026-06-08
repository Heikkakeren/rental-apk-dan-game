package com.example.apkgamerental.ui.navigation

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.apkgamerental.ui.components.BuyerBottomNavBar
import com.example.apkgamerental.ui.screen.LoginScreen
import com.example.apkgamerental.ui.screen.RegisterScreen
import com.example.apkgamerental.ui.screen.admin.AdminDashboardScreen
import com.example.apkgamerental.ui.screen.admin.AdminCartScreen
import com.example.apkgamerental.ui.screen.admin.ProductFormScreen
import com.example.apkgamerental.ui.screen.admin.ProductManagementScreen
import com.example.apkgamerental.ui.screen.admin.RentalApprovalScreen
import com.example.apkgamerental.ui.screen.buyer.CartScreen
import com.example.apkgamerental.ui.screen.buyer.CatalogScreen
import com.example.apkgamerental.ui.screen.buyer.HistoryScreen
import com.example.apkgamerental.ui.screen.buyer.HomeScreen
import com.example.apkgamerental.ui.theme.DarkBackground
import com.example.apkgamerental.viewmodel.AdminCartViewModel
import com.example.apkgamerental.viewmodel.AuthViewModel
import com.example.apkgamerental.viewmodel.CartViewModel
import com.example.apkgamerental.viewmodel.DashboardViewModel
import com.example.apkgamerental.viewmodel.ProductViewModel
import com.example.apkgamerental.viewmodel.RentalViewModel

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    
    // AuthViewModel scoped to Activity so it's shared across the whole app
    val authViewModel: AuthViewModel = viewModel(
        viewModelStoreOwner = LocalContext.current as ComponentActivity
    )
    
    val currentUser by authViewModel.currentUser.collectAsState()
    
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    
    // Show BottomNavBar only on buyer main screens
    val showBottomBar = currentRoute in listOf(
        Screen.BuyerHome.route,
        Screen.Catalog.route,
        Screen.Cart.route,
        Screen.History.route
    )

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                BuyerBottomNavBar(
                    currentRoute = currentRoute,
                    onNavigate = { route ->
                        navController.navigate(route) {
                            popUpTo(Screen.BuyerHome.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        },
        containerColor = DarkBackground
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = Screen.Login.route,
            modifier = Modifier.padding(bottom = paddingValues.calculateBottomPadding())
        ) {
            
            // GUEST ROUTES
            composable(Screen.Login.route) {
                LoginScreen(
                    authViewModel = authViewModel,
                    onNavigateToRegister = {
                        navController.navigate(Screen.Register.route)
                    },
                    onLoginSuccess = { user ->
                        if (user.role == "admin") {
                            navController.navigate(Screen.AdminDashboard.route) {
                                popUpTo(Screen.Login.route) { inclusive = true }
                            }
                        } else {
                            navController.navigate(Screen.BuyerHome.route) {
                                popUpTo(Screen.Login.route) { inclusive = true }
                            }
                        }
                    }
                )
            }
            
            composable(Screen.Register.route) {
                RegisterScreen(
                    authViewModel = authViewModel,
                    onNavigateToLogin = {
                        navController.popBackStack()
                    }
                )
            }
            
            // BUYER ROUTES
            composable(Screen.BuyerHome.route) {
                HomeScreen(
                    onCategorySelected = { platform ->
                        navController.navigate(Screen.Catalog.createRoute(platform))
                    },
                    onLogout = {
                        authViewModel.logout()
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
            
            composable(
                route = Screen.Catalog.route,
                arguments = listOf(navArgument("platform") { type = NavType.StringType })
            ) { backStackEntry ->
                val platform = backStackEntry.arguments?.getString("platform") ?: "game"
                val productViewModel: ProductViewModel = viewModel()
                val cartViewModel: CartViewModel = viewModel()
                
                CatalogScreen(
                    platform = platform,
                    userId = currentUser?.id ?: 0,
                    productViewModel = productViewModel,
                    cartViewModel = cartViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
            
            composable(Screen.Cart.route) {
                val cartViewModel: CartViewModel = viewModel()
                CartScreen(
                    userId = currentUser?.id ?: 0,
                    cartViewModel = cartViewModel,
                    onCheckoutSuccess = {
                        navController.navigate(Screen.History.route) {
                            popUpTo(Screen.BuyerHome.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
            
            composable(Screen.History.route) {
                val rentalViewModel: RentalViewModel = viewModel()
                HistoryScreen(
                    userId = currentUser?.id ?: 0,
                    rentalViewModel = rentalViewModel
                )
            }
            
            // ADMIN ROUTES
            composable(Screen.AdminDashboard.route) {
                val dashboardViewModel: DashboardViewModel = viewModel()
                AdminDashboardScreen(
                    dashboardViewModel = dashboardViewModel,
                    onNavigateToProducts = {
                        navController.navigate(Screen.ProductManagement.route)
                    },
                    onNavigateToRentals = {
                        navController.navigate(Screen.RentalApproval.route)
                    },
                    onNavigateToCarts = {
                        navController.navigate(Screen.AdminCart.route)
                    },
                    onLogout = {
                        authViewModel.logout()
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
            
            composable(Screen.ProductManagement.route) {
                val productViewModel: ProductViewModel = viewModel()
                ProductManagementScreen(
                    productViewModel = productViewModel,
                    onNavigateToForm = { productId ->
                        navController.navigate(Screen.ProductForm.createRoute(productId))
                    },
                    onBack = { navController.popBackStack() }
                )
            }
            
            composable(
                route = Screen.ProductForm.route,
                arguments = listOf(navArgument("productId") { 
                    type = NavType.IntType 
                    defaultValue = -1
                })
            ) { backStackEntry ->
                val idArg = backStackEntry.arguments?.getInt("productId") ?: -1
                val productId = if (idArg == -1) null else idArg
                val productViewModel: ProductViewModel = viewModel()
                
                ProductFormScreen(
                    productId = productId,
                    productViewModel = productViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
            
            composable(Screen.RentalApproval.route) {
                val rentalViewModel: RentalViewModel = viewModel()
                RentalApprovalScreen(
                    rentalViewModel = rentalViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
            
            composable(Screen.AdminCart.route) {
                val adminCartViewModel: AdminCartViewModel = viewModel()
                AdminCartScreen(
                    adminCartViewModel = adminCartViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
