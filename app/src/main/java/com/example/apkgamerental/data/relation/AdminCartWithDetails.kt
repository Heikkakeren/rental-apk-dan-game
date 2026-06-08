package com.example.apkgamerental.data.relation

data class AdminCartWithDetails(
    val cartId: Int,
    val userId: Int,
    val userName: String,
    val userEmail: String,
    val productId: Int,
    val productName: String,
    val productPrice: Double,
    val productPlatform: String,
    val productImageUri: String
)
