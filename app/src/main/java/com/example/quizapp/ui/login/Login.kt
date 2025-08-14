package com.example.quizapp.ui.login

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizapp.data.repository.AuthRepository
import kotlinx.coroutines.launch

sealed class LoginState {
    object Loading : LoginState()
    object Success : LoginState()
    data class Error(val message: String) : LoginState()
}

class LoginViewModel : ViewModel() {
    private val repository = AuthRepository()

    private val _loginState = MutableLiveData<LoginState>()
    val loginState: LiveData<LoginState> = _loginState

    fun onLoginButtonClicked(email: String, password: String) {
        if (email.isBlank()|| password.isBlank()){
            _loginState.value = LoginState.Error("Preencha todos os campos")
            return
        }
        _loginState.value = LoginState.Loading
        viewModelScope.launch {
            val result = repository.loginUser(email,password)
            result.onSuccess{
                _loginState.postValue(LoginState.Success)
            }.onFailure { exception ->
                _loginState.postValue(LoginState.Error(exception.message ?: "Erro desconhecido"))
            }
        }
    }
}