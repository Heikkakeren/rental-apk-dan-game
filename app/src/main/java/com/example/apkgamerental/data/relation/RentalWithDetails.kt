package com.example.apkgamerental.data.relation

data class RentalWithDetails(
    val rentalId: Int,
    val userId: Int,
    val productId: Int,
    val status: String,
    val paymentMethod: String,
    val notes: String,
    val timestamp: Long,
    val productName: String,
    val productPrice: Double,
    val productPlatform: String,
    val productImageUri: String,
    val productUrl: String,
    val userName: String,
    val userEmail: String
)
