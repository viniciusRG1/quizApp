package com.example.quizapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.quizapp.data.repository.Perguntas
import com.example.quizapp.ui.quiz.QuizViewModel

@Composable
fun QuizScreen(navController: NavController, quizViewModel: QuizViewModel) {
    val perguntas by quizViewModel.perguntasState.collectAsState()
    var currentQuestionIndex by remember { mutableStateOf(0) }
    var score by remember { mutableStateOf(0) }

    if (perguntas.isNotEmpty()) {
        if (currentQuestionIndex < perguntas.size) {
            val pergunta = perguntas[currentQuestionIndex]
            QuestionUI(pergunta = pergunta) { isCorrect ->
                if (isCorrect) {
                    score++
                }
                currentQuestionIndex++
            }
        } else {
            quizViewModel.salvarPontuacao(score)
            // Tela de resultado
            Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Text(text = "Quiz Finalizado! Sua pontuação: $score")
                Button(onClick = { navController.popBackStack() }) {
                    Text("Voltar para Home")
                }
            }
        }
    } else {
        Text("Carregando perguntas...")
    }
}

@Composable
fun QuestionUI(pergunta: Perguntas, onAnswer: (Boolean) -> Unit) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text(text = pergunta.pergunta)
        Spacer(modifier = Modifier.height(16.dp))
        pergunta.opcoes.forEach { option ->
            Button(onClick = { onAnswer(option == pergunta.respostaCorreta) }) {
                Text(option)
            }
        }
    }
}