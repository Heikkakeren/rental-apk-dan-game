package com.example.apkgamerental.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.apkgamerental.data.AppDatabase
import com.example.apkgamerental.data.relation.RentalWithDetails
import com.example.apkgamerental.data.relation.RentalWithProduct
import com.example.apkgamerental.data.repository.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RentalViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: AppRepository

    private val _userRentals = MutableStateFlow<List<RentalWithProduct>>(emptyList())
    val userRentals: StateFlow<List<RentalWithProduct>> = _userRentals.asStateFlow()

    private val _pendingRentals = MutableStateFlow<List<RentalWithDetails>>(emptyList())
    val pendingRentals: StateFlow<List<RentalWithDetails>> = _pendingRentals.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        repository = AppRepository(database)
    }

    fun loadUserRentals(userId: Int) {
        viewModelScope.launch {
            repository.getRentalsWithProduct(userId).collect { list ->
                _userRentals.value = list
            }
        }
    }

    fun loadPendingRentals() {
        viewModelScope.launch {
            repository.getPendingRentalsWithDetails().collect { list ->
                _pendingRentals.value = list
            }
        }
    }

    fun approveRental(rentalId: Int) {
        viewModelScope.launch {
            repository.approveRental(rentalId)
        }
    }
}
