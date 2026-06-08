package com.example.apkgamerental.ui.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    
    // Buyer Routes
    object BuyerHome : Screen("buyer_home")
    object Catalog : Screen("catalog/{platform}") {
        fun createRoute(platform: String) = "catalog/$platform"
    }
    object Cart : Screen("cart")
    object History : Screen("history")
    
    // Admin Routes
    object AdminDashboard : Screen("admin_dashboard")
    object ProductManagement : Screen("product_management")
    object ProductForm : Screen("product_form?productId={productId}") {
        fun createRoute(productId: Int? = null): String {
            return if (productId != null) "product_form?productId=$productId"
            else "product_form"
        }
    }
    object RentalApproval : Screen("rental_approval")
    object AdminCart : Screen("admin_cart")
}
