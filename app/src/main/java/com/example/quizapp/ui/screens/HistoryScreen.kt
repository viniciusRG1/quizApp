package com.example.quizapp.ui.screens

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.quizapp.ui.quiz.QuizViewModel

@Composable
fun HistoryScreen(quizViewModel: QuizViewModel) {
    val history by quizViewModel.historicoState.collectAsState()
    quizViewModel.carregarHistorico()

    LazyColumn {
        items(history) { score ->
            Text("Pontuação: ${score.score} - Em: ${java.util.Date(score.timestamp)}")
        }
    }
}