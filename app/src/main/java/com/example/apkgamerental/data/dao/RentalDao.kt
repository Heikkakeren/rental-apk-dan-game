package com.example.apkgamerental.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.apkgamerental.data.entity.RentalEntity
import com.example.apkgamerental.data.relation.RentalWithDetails
import com.example.apkgamerental.data.relation.RentalWithProduct
import kotlinx.coroutines.flow.Flow

@Dao
interface RentalDao {
    @Query("SELECT * FROM rentals WHERE user_id = :userId ORDER BY timestamp DESC")
    fun getRentalsByUser(userId: Int): Flow<List<RentalEntity>>

    @Query("""
        SELECT r.id AS rentalId, r.user_id AS userId, r.product_id AS productId,
               r.status, r.payment_method AS paymentMethod, r.notes, r.timestamp,
               p.name AS productName, p.price AS productPrice,
               p.platform AS productPlatform, p.image_uri AS productImageUri,
               p.product_url AS productUrl
        FROM rentals r
        INNER JOIN products p ON r.product_id = p.id
        WHERE r.user_id = :userId
        ORDER BY r.timestamp DESC
    """)
    fun getRentalsWithProduct(userId: Int): Flow<List<RentalWithProduct>>

    @Query("""
        SELECT r.id AS rentalId, r.user_id AS userId, r.product_id AS productId,
               r.status, r.payment_method AS paymentMethod, r.notes, r.timestamp,
               p.name AS productName, p.price AS productPrice,
               p.platform AS productPlatform, p.image_uri AS productImageUri,
               p.product_url AS productUrl,
               u.name AS userName, u.email AS userEmail
        FROM rentals r
        INNER JOIN products p ON r.product_id = p.id
        INNER JOIN users u ON r.user_id = u.id
        WHERE r.status = 'pending'
        ORDER BY r.timestamp DESC
    """)
    fun getPendingRentalsWithDetails(): Flow<List<RentalWithDetails>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRental(rental: RentalEntity)

    @Query("UPDATE rentals SET status = :status WHERE id = :id")
    suspend fun updateRentalStatus(id: Int, status: String)

    @Query("SELECT COUNT(*) FROM rentals WHERE status = 'pending'")
    fun getTotalPendingFlow(): Flow<Int>
}
