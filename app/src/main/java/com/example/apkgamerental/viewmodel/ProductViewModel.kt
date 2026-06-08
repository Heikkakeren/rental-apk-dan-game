package com.example.apkgamerental.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.apkgamerental.data.AppDatabase
import com.example.apkgamerental.data.entity.ProductEntity
import com.example.apkgamerental.data.repository.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProductViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: AppRepository

    private val _products = MutableStateFlow<List<ProductEntity>>(emptyList())
    val products: StateFlow<List<ProductEntity>> = _products.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedProduct = MutableStateFlow<ProductEntity?>(null)
    val selectedProduct: StateFlow<ProductEntity?> = _selectedProduct.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        repository = AppRepository(database)
    }

    fun loadAllProducts() {
        viewModelScope.launch {
            repository.getAllProducts().collect { list ->
                _products.value = list
            }
        }
    }

    fun loadProductsByPlatform(platform: String) {
        viewModelScope.launch {
            repository.getProductsByPlatform(platform).collect { list ->
                _products.value = list
            }
        }
    }

    fun searchProducts(query: String) {
        _searchQuery.value = query
        viewModelScope.launch {
            repository.searchProducts(query).collect { list ->
                _products.value = list
            }
        }
    }

    fun searchProductsByPlatform(platform: String, query: String) {
        _searchQuery.value = query
        viewModelScope.launch {
            if (query.isBlank()) {
                repository.getProductsByPlatform(platform).collect { list ->
                    _products.value = list
                }
            } else {
                repository.searchProductsByPlatform(platform, query).collect { list ->
                    _products.value = list
                }
            }
        }
    }

    fun loadProductById(id: Int) {
        viewModelScope.launch {
            _selectedProduct.value = repository.getProductById(id)
        }
    }

    fun addProduct(product: ProductEntity) {
        viewModelScope.launch {
            repository.insertProduct(product)
        }
    }

    fun updateProduct(product: ProductEntity) {
        viewModelScope.launch {
            repository.updateProduct(product)
        }
    }

    fun deleteProduct(productId: Int) {
        viewModelScope.launch {
            repository.softDeleteProduct(productId)
        }
    }

    fun clearSelectedProduct() {
        _selectedProduct.value = null
    }
}
