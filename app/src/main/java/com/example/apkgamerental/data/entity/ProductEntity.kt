package com.example.apkgamerental.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val platform: String, // "game" or "android"
    val description: String,
    val price: Double,
    @ColumnInfo(name = "image_uri") val imageUri: String = "",
    @ColumnInfo(name = "product_url") val productUrl: String = "",
    @ColumnInfo(name = "is_deleted") val isDeleted: Boolean = false
)
