package com.example.nit3213assignment.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nit3213assignment.data.repository.AppRepository
import com.example.nit3213assignment.model.AuthResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val repository: AppRepository
) : ViewModel() {

    private val _loginResult = MutableStateFlow<AuthResponse?>(null)
    val loginResult: StateFlow<AuthResponse?> = _loginResult

    private val _message = MutableStateFlow("")
    val message: StateFlow<String> = _message

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun login(username: String, password: String) {
        if (username.isBlank() || password.isBlank()) {
            _message.value = "Please fill in all fields"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = repository.login(username, password)
                if (response.keypass != null) {
                    _loginResult.value = response
                    _message.value = "SUCCESS"
                } else {
                    _message.value = "Login failed: No keypass received"
                }
            } catch (e: Exception) {
                _message.value = "Error: ${e.message ?: "Unknown error"}"
            } finally {
                _isLoading.value = false
            }
        }
    }
}
