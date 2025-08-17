package com.example.quizapp.ui.quiz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizapp.data.repository.AuthRepository
import com.example.quizapp.data.repository.Perguntas
import com.example.quizapp.data.repository.QuizRepository
import com.example.quizapp.data.repository.UserScore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class QuizViewModel(
    private val authRepository: AuthRepository,
    private val quizRepository: QuizRepository
) : ViewModel() {

    private val _perguntasState = MutableStateFlow<List<Perguntas>>(emptyList())
    val perguntasState: StateFlow<List<Perguntas>> = _perguntasState.asStateFlow()

    private val _historicoState = MutableStateFlow<List<UserScore>>(emptyList())
    val historicoState: StateFlow<List<UserScore>> = _historicoState.asStateFlow()

    init {
        carregarPerguntas()
    }

    private fun carregarPerguntas() {
        viewModelScope.launch {
            val perguntas = quizRepository.getPerguntas()
            _perguntasState.value = perguntas
        }
    }

    fun salvarPontuacao(pontos: Int) {
        viewModelScope.launch {
            val user = authRepository.getCurrentUser()
            if (user != null) {
                val userScore = UserScore(
                    userId = user.uid,
                    userEmail = user.email,
                    score = pontos,
                    timestamp = System.currentTimeMillis()
                )
                quizRepository.saveUserScore(userScore)
            }
        }
    }

    fun carregarHistorico() {
        val user = authRepository.getCurrentUser()
        if (user != null) {
            viewModelScope.launch {
                quizRepository.getUserHistory(user.uid).collect { historico ->
                    _historicoState.value = historico
                }
            }
        }
    }
}