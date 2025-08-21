package com.example.quizapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.quizapp.data.repository.Perguntas
import com.example.quizapp.data.repository.QuizRepository
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddQuestionScreen(navController: NavController, quizRepository: QuizRepository) {
    var pergunta by remember { mutableStateOf("") }
    var opcao1 by remember { mutableStateOf("") }
    var opcao2 by remember { mutableStateOf("") }
    var opcao3 by remember { mutableStateOf("") }
    var opcao4 by remember { mutableStateOf("") }

    var isSaving by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val clearFields = {
        pergunta = ""
        opcao1 = ""
        opcao2 = ""
        opcao3 = ""
        opcao4 = ""
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Adicionar Nova Pergunta", style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = pergunta,
                onValueChange = { pergunta = it },
                label = { Text("Texto da Pergunta") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = opcao1,
                onValueChange = { opcao1 = it },
                label = { Text("Opção 1 (Resposta Correta)") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = opcao2,
                onValueChange = { opcao2 = it },
                label = { Text("Opção 2") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = opcao3,
                onValueChange = { opcao3 = it },
                label = { Text("Opção 3") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = opcao4,
                onValueChange = { opcao4 = it },
                label = { Text("Opção 4") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    val opcoes = listOf(opcao1, opcao2, opcao3, opcao4).filter { it.isNotBlank() }
                    if (pergunta.isNotBlank() && opcoes.size > 1 && opcao1.isNotBlank()) {

                        isSaving = true

                        val novaPergunta = Perguntas(
                            pergunta = pergunta,
                            opcoes = opcoes.shuffled(),
                            respostaCorreta = opcao1
                        )

                        scope.launch {
                            val result = quizRepository.addQuestion(novaPergunta)
                            val message = if (result.isSuccess) {
                                clearFields()
                                "Pergunta salva com sucesso!"
                            } else {
                                "Erro ao salvar: ${result.exceptionOrNull()?.message}"
                            }
                            snackbarHostState.showSnackbar(message)

                            isSaving = false
                        }
                    } else {
                        scope.launch {
                            snackbarHostState.showSnackbar("Preencha a pergunta e pelo menos duas opções.")
                        }
                    }
                },
                enabled = !isSaving,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Salvar Pergunta")
                }
            }
        }
    }
}