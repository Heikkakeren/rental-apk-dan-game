package com.example.apkgamerental.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.apkgamerental.data.entity.ProductEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {
    @Query("SELECT * FROM products WHERE is_deleted = 0")
    fun getAllProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE platform = :platform AND is_deleted = 0")
    fun getProductsByPlatform(platform: String): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE name LIKE '%' || :query || '%' AND is_deleted = 0")
    fun searchProducts(query: String): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE id = :id")
    suspend fun getProductById(id: Int): ProductEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: ProductEntity)

    @Update
    suspend fun updateProduct(product: ProductEntity)

    @Query("UPDATE products SET is_deleted = 1 WHERE id = :id")
    suspend fun softDeleteProduct(id: Int)

    @Query("SELECT COUNT(*) FROM products WHERE is_deleted = 0")
    fun getTotalProductsFlow(): Flow<Int>

    @Query("SELECT * FROM products WHERE platform = :platform AND name LIKE '%' || :query || '%' AND is_deleted = 0")
    fun searchProductsByPlatform(platform: String, query: String): Flow<List<ProductEntity>>
}
