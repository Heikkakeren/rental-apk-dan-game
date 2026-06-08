package com.example.apkgamerental.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.apkgamerental.data.AppDatabase
import com.example.apkgamerental.data.entity.CartEntity
import com.example.apkgamerental.data.relation.CartWithProduct
import com.example.apkgamerental.data.repository.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CartViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: AppRepository

    private val _cartItems = MutableStateFlow<List<CartWithProduct>>(emptyList())
    val cartItems: StateFlow<List<CartWithProduct>> = _cartItems.asStateFlow()

    private val _totalPrice = MutableStateFlow(0.0)
    val totalPrice: StateFlow<Double> = _totalPrice.asStateFlow()

    private val _checkoutSuccess = MutableStateFlow(false)
    val checkoutSuccess: StateFlow<Boolean> = _checkoutSuccess.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        repository = AppRepository(database)
    }

    fun loadCart(userId: Int) {
        viewModelScope.launch {
            repository.getCartWithProducts(userId).collect { items ->
                _cartItems.value = items
                _totalPrice.value = items.sumOf { it.productPrice }
            }
        }
    }

    fun addToCart(userId: Int, productId: Int) {
        viewModelScope.launch {
            repository.addToCart(userId, productId)
        }
    }

    fun removeFromCart(cartId: Int, userId: Int, productId: Int) {
        viewModelScope.launch {
            repository.removeFromCart(CartEntity(id = cartId, userId = userId, productId = productId))
        }
    }

    fun checkout(userId: Int, paymentMethod: String, notes: String) {
        viewModelScope.launch {
            repository.checkout(userId, paymentMethod, notes)
            _checkoutSuccess.value = true
        }
    }

    fun resetCheckoutSuccess() {
        _checkoutSuccess.value = false
    }
}
