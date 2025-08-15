package com.example.quizapp.data.repository

data class Perguntas(
    val texto: String,
    val opcoes: List<String> = emptyList(),
    val opcaoCorreta: Int = -1
)
