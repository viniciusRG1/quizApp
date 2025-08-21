package com.example.quizapp.data.repository

import android.content.Context
import android.util.Log
import com.example.quizapp.data.local.AppDatabase
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await

class QuizRepository(context: Context) {

    private val db = FirebaseFirestore.getInstance()
    private val quizCollection = db.collection("quiz")
    private val scoreCollection = db.collection("scores")
    private val quizDao = AppDatabase.getDatabase(context).quizDao()

    suspend fun getPerguntas(): List<Perguntas> {
        val localQuestions = quizDao.getAllQuestions()
        if (localQuestions.isNotEmpty()) {
            Log.d("QuizRepository", "Carregando ${localQuestions.size} perguntas do banco local.")
            return localQuestions
        }

        return try {
            Log.d("QuizRepository", "Banco local vazio. Buscando perguntas do Firebase.")
            val snapshot = quizCollection.get().await()
            val perguntas = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Perguntas::class.java)?.copy(id = doc.id)
            }

            if (perguntas.isNotEmpty()) {
                Log.d("QuizRepository", "Salvando ${perguntas.size} perguntas no banco local.")
                quizDao.insertQuestions(perguntas)
            }
            perguntas
        } catch (e: Exception) {
            Log.e("QuizRepository", "Erro ao buscar perguntas do Firebase.", e)
            emptyList()
        }
    }

    suspend fun addQuestion(pergunta: Perguntas): Result<Unit> {
        return try {
            quizCollection.add(pergunta).await()
            Log.d("QuizRepository", "Nova pergunta adicionada ao Firebase.")
            quizDao.clearQuestions()
            Log.d("QuizRepository", "Cache local de perguntas limpo.")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("QuizRepository", "Erro ao adicionar nova pergunta.", e)
            Result.failure(e)
        }
    }

    suspend fun saveUserScore(userScore: UserScore) {
        try {
            scoreCollection.add(userScore).await()
            Log.d("QuizRepository", "Pontuação salva no Firebase.")
            quizDao.insertScore(userScore)
            Log.d("QuizRepository", "Pontuação salva no banco de dados local.")
        } catch (e: Exception) {
            Log.e("QuizRepository", "Erro ao salvar pontuação.", e)
        }
    }

    fun getUserHistory(userId: String): Flow<List<UserScore>> {
        Log.d("QuizRepository", "Buscando histórico local para o usuário $userId.")
        return quizDao.getHistoryForUser(userId)
    }

    suspend fun getRanking(): List<UserScore> {
        return try {
            val snapshot = scoreCollection.get().await()
            val allScores = snapshot.toObjects(UserScore::class.java)

            val highestScores = allScores
                .groupBy { it.userId }
                .map { (_, scores) -> scores.maxByOrNull { it.score }!! }
                .sortedByDescending { it.score }

            highestScores
        } catch (e: Exception) {
            Log.e("QuizRepository", "Erro ao buscar ranking.", e)
            emptyList()
        }
    }
}