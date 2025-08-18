package com.example.quizapp.ui.screens

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.example.quizapp.data.repository.QuizRepository
import com.example.quizapp.data.repository.UserScore

@Composable
fun RankingScreen(quizRepository: QuizRepository) {
    val rankingList = remember { mutableStateOf<List<UserScore>>(emptyList()) }

    LaunchedEffect(Unit) {
        rankingList.value = quizRepository.getRanking()
    }

    LazyColumn {
        items(rankingList.value) { user ->
            Text("${user.userEmail}: ${user.score} pontos")
        }
    }
}