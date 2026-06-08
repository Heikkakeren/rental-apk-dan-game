package com.example.apkgamerental.data.repository

import com.example.apkgamerental.data.AppDatabase
import com.example.apkgamerental.data.entity.CartEntity
import com.example.apkgamerental.data.entity.ProductEntity
import com.example.apkgamerental.data.entity.RentalEntity
import com.example.apkgamerental.data.entity.UserEntity
import com.example.apkgamerental.data.relation.AdminCartWithDetails
import com.example.apkgamerental.data.relation.CartWithProduct
import com.example.apkgamerental.data.relation.RentalWithDetails
import com.example.apkgamerental.data.relation.RentalWithProduct
import kotlinx.coroutines.flow.Flow

class AppRepository(private val database: AppDatabase) {

    private val userDao = database.userDao()
    private val productDao = database.productDao()
    private val cartDao = database.cartDao()
    private val rentalDao = database.rentalDao()

    // ===== User Operations =====
    suspend fun login(email: String, password: String): UserEntity? {
        return userDao.getUserByEmailAndPassword(email, password)
    }

    suspend fun getUserByEmail(email: String): UserEntity? {
        return userDao.getUserByEmail(email)
    }

    suspend fun registerUser(user: UserEntity) {
        userDao.insertUser(user)
    }

    fun getTotalUsersFlow(): Flow<Int> = userDao.getTotalUsersFlow()

    // ===== Product Operations =====
    fun getAllProducts(): Flow<List<ProductEntity>> = productDao.getAllProducts()

    fun getProductsByPlatform(platform: String): Flow<List<ProductEntity>> =
        productDao.getProductsByPlatform(platform)

    fun searchProducts(query: String): Flow<List<ProductEntity>> =
        productDao.searchProducts(query)

    fun searchProductsByPlatform(platform: String, query: String): Flow<List<ProductEntity>> =
        productDao.searchProductsByPlatform(platform, query)

    suspend fun getProductById(id: Int): ProductEntity? = productDao.getProductById(id)

    suspend fun insertProduct(product: ProductEntity) = productDao.insertProduct(product)

    suspend fun updateProduct(product: ProductEntity) = productDao.updateProduct(product)

    suspend fun softDeleteProduct(id: Int) = productDao.softDeleteProduct(id)

    fun getTotalProductsFlow(): Flow<Int> = productDao.getTotalProductsFlow()

    // ===== Cart Operations =====
    fun getCartWithProducts(userId: Int): Flow<List<CartWithProduct>> =
        cartDao.getCartWithProducts(userId)

    fun getAllCartsWithDetails(): Flow<List<AdminCartWithDetails>> =
        cartDao.getAllCartsWithDetails()

    suspend fun addToCart(userId: Int, productId: Int) {
        val existing = cartDao.getCartItem(userId, productId)
        if (existing == null) {
            cartDao.insertCartItem(CartEntity(userId = userId, productId = productId))
        }
    }

    suspend fun removeFromCart(cartItem: CartEntity) = cartDao.deleteCartItem(cartItem)

    suspend fun clearCart(userId: Int) = cartDao.clearCart(userId)

    // ===== Rental Operations =====
    fun getRentalsWithProduct(userId: Int): Flow<List<RentalWithProduct>> =
        rentalDao.getRentalsWithProduct(userId)

    fun getPendingRentalsWithDetails(): Flow<List<RentalWithDetails>> =
        rentalDao.getPendingRentalsWithDetails()

    suspend fun createRental(rental: RentalEntity) = rentalDao.insertRental(rental)

    suspend fun approveRental(rentalId: Int) =
        rentalDao.updateRentalStatus(rentalId, "active")

    fun getTotalPendingFlow(): Flow<Int> = rentalDao.getTotalPendingFlow()

    suspend fun checkout(userId: Int, paymentMethod: String, notes: String) {
        val cartItems = cartDao.getCartItemsListByUser(userId)
        for (item in cartItems) {
            rentalDao.insertRental(
                RentalEntity(
                    userId = userId,
                    productId = item.productId,
                    status = "pending",
                    paymentMethod = paymentMethod,
                    notes = notes,
                    timestamp = System.currentTimeMillis()
                )
            )
        }
        cartDao.clearCart(userId)
    }
}
