package com.example.apkgamerental.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.apkgamerental.data.AppDatabase
import com.example.apkgamerental.data.repository.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: AppRepository

    private val _totalUsers = MutableStateFlow(0)
    val totalUsers: StateFlow<Int> = _totalUsers.asStateFlow()

    private val _totalProducts = MutableStateFlow(0)
    val totalProducts: StateFlow<Int> = _totalProducts.asStateFlow()

    private val _totalPending = MutableStateFlow(0)
    val totalPending: StateFlow<Int> = _totalPending.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        repository = AppRepository(database)
        loadStats()
    }

    private fun loadStats() {
        viewModelScope.launch {
            repository.getTotalUsersFlow().collect { _totalUsers.value = it }
        }
        viewModelScope.launch {
            repository.getTotalProductsFlow().collect { _totalProducts.value = it }
        }
        viewModelScope.launch {
            repository.getTotalPendingFlow().collect { _totalPending.value = it }
        }
    }
}
