package com.example.quizapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.quizapp.data.repository.Perguntas
import com.example.quizapp.ui.quiz.QuizViewModel
import kotlinx.coroutines.delay

@Composable
fun QuizScreen(navController: NavController, quizViewModel: QuizViewModel) {
    val perguntas by quizViewModel.perguntasState.collectAsState()
    var currentQuestionIndex by remember { mutableStateOf(0) }
    var score by remember { mutableStateOf(0) }

    if (perguntas.isNotEmpty()) {
        if (currentQuestionIndex < perguntas.size) {
            val pergunta = perguntas[currentQuestionIndex]
            QuestionUI(
                pergunta = pergunta,
                questionNumber = currentQuestionIndex + 1,
                totalQuestions = perguntas.size
            ) { isCorrect ->
                if (isCorrect) {
                    score++
                }
                currentQuestionIndex++
            }
        } else {
            quizViewModel.salvarPontuacao(score)
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(text = "Quiz Finalizado!", style = MaterialTheme.typography.headlineMedium)
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = "Sua pontuação: $score", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(32.dp))
                Button(onClick = { navController.popBackStack() }) {
                    Text("Voltar para Home")
                }
            }
        }
    } else {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
            Text("Carregando perguntas...")
        }
    }
}

@Composable
fun QuestionUI(
    pergunta: Perguntas,
    questionNumber: Int,
    totalQuestions: Int,
    onAnswer: (Boolean) -> Unit
) {
    var selectedOption by remember { mutableStateOf<String?>(null) }
    val isAnswered = selectedOption != null

    var timeLeft by remember { mutableStateOf(10) }

    LaunchedEffect(key1 = pergunta) {
        timeLeft = 10
        selectedOption = null
        while (timeLeft > 0 && selectedOption == null) {
            delay(1000)
            timeLeft--
        }
        if (!isAnswered) {
            onAnswer(false)
        }
    }

    LaunchedEffect(isAnswered) {
        if (isAnswered) {
            delay(1200)
            onAnswer(selectedOption == pergunta.respostaCorreta)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Pergunta $questionNumber de $totalQuestions",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(16.dp))
        LinearProgressIndicator(
            progress = { timeLeft / 10f },
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = "$timeLeft s",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(vertical = 16.dp)
        )

        Text(
            text = pergunta.pergunta,
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(vertical = 24.dp)
        )

        pergunta.opcoes.forEach { option ->
            val isCorrect = option == pergunta.respostaCorreta
            val isSelected = option == selectedOption

            val containerColor = when {
                !isAnswered -> MaterialTheme.colorScheme.primary
                isCorrect -> Color.Green.copy(alpha = 0.8f)
                isSelected -> Color.Red.copy(alpha = 0.8f)
                else -> MaterialTheme.colorScheme.surfaceVariant
            }

            val buttonColors = ButtonDefaults.buttonColors(
                containerColor = containerColor,
                disabledContainerColor = containerColor,
                contentColor = Color.White,
                disabledContentColor = Color.White
            )

            Button(
                onClick = {
                    if (!isAnswered) {
                        selectedOption = option
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                colors = buttonColors,
                enabled = !isAnswered
            ) {
                Text(option, fontSize = 16.sp, modifier = Modifier.padding(8.dp))
            }
        }
    }
}