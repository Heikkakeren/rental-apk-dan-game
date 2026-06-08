package com.example.apkgamerental.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.apkgamerental.data.entity.CartEntity
import com.example.apkgamerental.data.relation.AdminCartWithDetails
import com.example.apkgamerental.data.relation.CartWithProduct
import kotlinx.coroutines.flow.Flow

@Dao
interface CartDao {
    @Query("SELECT * FROM cart WHERE user_id = :userId")
    fun getCartItemsByUser(userId: Int): Flow<List<CartEntity>>

    @Query("SELECT * FROM cart WHERE user_id = :userId")
    suspend fun getCartItemsListByUser(userId: Int): List<CartEntity>

    @Query("""
        SELECT c.id AS cartId, c.user_id AS userId, c.product_id AS productId,
               p.name AS productName, p.platform AS productPlatform,
               p.description AS productDescription, p.price AS productPrice,
               p.image_uri AS productImageUri, p.product_url AS productUrl
        FROM cart c
        INNER JOIN products p ON c.product_id = p.id
        WHERE c.user_id = :userId AND p.is_deleted = 0
    """)
    fun getCartWithProducts(userId: Int): Flow<List<CartWithProduct>>

    @Query("""
        SELECT c.id AS cartId, c.user_id AS userId, u.name AS userName, u.email AS userEmail,
               c.product_id AS productId, p.name AS productName, p.price AS productPrice,
               p.platform AS productPlatform, p.image_uri AS productImageUri
        FROM cart c
        INNER JOIN products p ON c.product_id = p.id
        INNER JOIN users u ON c.user_id = u.id
        WHERE p.is_deleted = 0
        ORDER BY c.user_id ASC
    """)
    fun getAllCartsWithDetails(): Flow<List<AdminCartWithDetails>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCartItem(cart: CartEntity)

    @Delete
    suspend fun deleteCartItem(cart: CartEntity)

    @Query("DELETE FROM cart WHERE user_id = :userId")
    suspend fun clearCart(userId: Int)

    @Query("SELECT * FROM cart WHERE user_id = :userId AND product_id = :productId LIMIT 1")
    suspend fun getCartItem(userId: Int, productId: Int): CartEntity?
}
