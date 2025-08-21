package com.example.quizapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.quizapp.data.repository.Perguntas
import com.example.quizapp.data.repository.UserScore
import kotlinx.coroutines.flow.Flow

@Dao
interface QuizDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestions(questions: List<Perguntas>)

    @Query("SELECT * FROM questions")
    suspend fun getAllQuestions(): List<Perguntas>

    @Query("DELETE FROM questions")
    suspend fun clearQuestions()

    @Insert
    suspend fun insertScore(score: UserScore)

    @Query("SELECT * FROM quiz_history WHERE userId = :userId ORDER BY timestamp DESC")
    fun getHistoryForUser(userId: String): Flow<List<UserScore>>
}