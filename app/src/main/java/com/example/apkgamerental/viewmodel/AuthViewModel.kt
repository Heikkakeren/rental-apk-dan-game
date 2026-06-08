package com.example.apkgamerental.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.apkgamerental.data.AppDatabase
import com.example.apkgamerental.data.entity.UserEntity
import com.example.apkgamerental.data.repository.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: AppRepository

    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    private val _registerError = MutableStateFlow<String?>(null)
    val registerError: StateFlow<String?> = _registerError.asStateFlow()

    private val _registerSuccess = MutableStateFlow(false)
    val registerSuccess: StateFlow<Boolean> = _registerSuccess.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        repository = AppRepository(database)
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _loginError.value = null
            if (email.isBlank() || password.isBlank()) {
                _loginError.value = "Email dan password harus diisi"
                return@launch
            }
            val user = repository.login(email.trim(), password)
            if (user != null) {
                _currentUser.value = user
                _loginError.value = null
            } else {
                _loginError.value = "Email atau password salah"
            }
        }
    }

    fun register(name: String, email: String, password: String) {
        viewModelScope.launch {
            _registerError.value = null
            _registerSuccess.value = false
            if (name.isBlank() || email.isBlank() || password.isBlank()) {
                _registerError.value = "Semua field harus diisi"
                return@launch
            }
            if (password.length < 6) {
                _registerError.value = "Password minimal 6 karakter"
                return@launch
            }
            val existingUser = repository.getUserByEmail(email.trim())
            if (existingUser != null) {
                _registerError.value = "Email sudah terdaftar"
                return@launch
            }
            try {
                repository.registerUser(
                    UserEntity(
                        name = name.trim(),
                        email = email.trim(),
                        password = password,
                        role = "buyer"
                    )
                )
                _registerSuccess.value = true
            } catch (e: Exception) {
                _registerError.value = "Gagal mendaftar: ${e.message}"
            }
        }
    }

    fun logout() {
        _currentUser.value = null
    }

    fun clearLoginError() {
        _loginError.value = null
    }

    fun clearRegisterState() {
        _registerError.value = null
        _registerSuccess.value = false
    }
}
