package com.example.apkgamerental.data.relation

data class CartWithProduct(
    val cartId: Int,
    val userId: Int,
    val productId: Int,
    val productName: String,
    val productPlatform: String,
    val productDescription: String,
    val productPrice: Double,
    val productImageUri: String,
    val productUrl: String
)
