package com.example.quizapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.quizapp.data.repository.QuizRepository
import com.example.quizapp.ui.auth.AuthState
import com.example.quizapp.ui.auth.AuthViewModel
import com.example.quizapp.ui.auth.AuthViewModelFactory
import com.example.quizapp.ui.quiz.QuizViewModel
import com.example.quizapp.ui.quiz.QuizViewModelFactory
import com.example.quizapp.ui.screens.*
import com.example.quizapp.ui.theme.QuizAppTheme

class MainActivity : ComponentActivity() {

    private val quizViewModel: QuizViewModel by viewModels {
        QuizViewModelFactory(application)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            QuizAppTheme {
                val navController = rememberNavController()
                val authViewModel: AuthViewModel = viewModel(factory = AuthViewModelFactory())
                val authState by authViewModel.authState.collectAsState()

                NavHost(
                    navController = navController,
                    startDestination = "login"
                ) {
                    composable("login") {
                        LoginScreen(navController, authViewModel)
                    }
                    composable("register") {
                        RegisterScreen(navController, authViewModel)
                    }
                    composable("home") {
                        HomeScreen(navController, authViewModel)
                    }
                    composable("quiz") {
                        QuizScreen(navController, quizViewModel)
                    }
                    composable("history") {
                        HistoryScreen(quizViewModel)
                    }
                    composable("ranking") {
                        RankingScreen(quizRepository = QuizRepository(application))
                    }
                    composable("add_question") {
                        AddQuestionScreen(navController, quizRepository = QuizRepository(application))
                    }
                }

                LaunchedEffect(authState) {
                    if (authState is AuthState.Authenticated) {
                        navController.navigate("home") {
                            popUpTo("login") { inclusive = true }
                        }
                    } else if (authState is AuthState.Unauthenticated) {
                        navController.navigate("login") {
                            popUpTo("home") { inclusive = true }
                        }
                    }
                }
            }
        }
    }
}