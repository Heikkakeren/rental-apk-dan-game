package com.example.apkgamerental.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "rentals")
data class RentalEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo(name = "user_id") val userId: Int,
    @ColumnInfo(name = "product_id") val productId: Int,
    val status: String, // "pending", "active", "expired"
    @ColumnInfo(name = "payment_method") val paymentMethod: String,
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
