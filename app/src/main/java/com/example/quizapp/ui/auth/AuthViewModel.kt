package com.example.quizapp.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizapp.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Unauthenticated)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    init {
        checkCurrentUser()
    }

    private fun checkCurrentUser() {
        val user = authRepository.getCurrentUser()
        if (user != null) {
            _authState.value = AuthState.Authenticated
        } else {
            _authState.value = AuthState.Unauthenticated
        }
    }

    fun login(email: String, pass: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val result = authRepository.loginUser(email, pass)
            result.onSuccess {
                _authState.value = AuthState.Authenticated
            }.onFailure {
                _authState.value = AuthState.Error(it.message ?: "Erro de login")
            }
        }
    }

    fun register(email: String, pass: String, nickname: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val result = authRepository.registrarUser(email, pass)
            result.onSuccess { userId ->
                authRepository.saveUserData(nickname, email, userId).onSuccess {
                    _authState.value = AuthState.Authenticated
                }.onFailure {
                    _authState.value = AuthState.Error(it.message ?: "Erro ao salvar dados do usuário")
                }
            }.onFailure {
                _authState.value = AuthState.Error(it.message ?: "Erro no registro")
            }
        }
    }

    fun logout() {
        authRepository.logout()
        _authState.value = AuthState.Unauthenticated
    }
}

sealed class AuthState {
    object Authenticated : AuthState()
    object Unauthenticated : AuthState()
    object Loading : AuthState()
    data class Error(val message: String) : AuthState()
}