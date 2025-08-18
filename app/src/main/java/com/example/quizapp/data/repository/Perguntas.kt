package com.example.quizapp.data.repository

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "questions")
data class Perguntas(
    @PrimaryKey
    val id: String = "",
    val pergunta: String = "",
    val opcoes: List<String> = emptyList(),
    val respostaCorreta: String = ""
) {
    constructor() : this("", "", emptyList(), "")
}
