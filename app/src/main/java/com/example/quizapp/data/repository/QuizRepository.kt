package com.example.quizapp.data.repository

import android.R
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.auth.User
import com.google.firebase.firestore.toObjects
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.tasks.await

class QuizRepository {

    private val db = FirebaseFirestore.getInstance()
    private val usersCollection = db.collection("users")
    fun RankingRealtime(): Flow<List<UserScore>> {
        return callbackFlow {
            val listagem = usersCollection.orderBy("score",
                Query.Direction.DESCENDING).limit(20)
                .addSnapshotListener { snapshot, error ->
                    if (error != null)
                        { close(error)
                return@addSnapshotListener}
                if (snapshot != null){
                    val rankingList = snapshot.toObjects<UserScore>(UserScore::class.java)
                    trySend(rankingList).isSuccess
                }
                }
            awaitClose {
                listagem.remove()
            }
        }
        }
    suspend fun buscarPerguntas(): Result<List<Perguntas>>{
        return try{
            val TodasPerguntas = db.collection("perguntas")
            val snapshot = TodasPerguntas.get().await()
            val listaDePerguntas = snapshot.toObjects<Perguntas>()
            Result.success(listaDePerguntas.shuffled())
        }catch(e: Exception){
            Result.failure(e)
        }
    }

    suspend fun addPerguntar(perguntaNova: Perguntas): Result<Unit>{
        return try{
            db.collection("perguntas").add(perguntaNova).await()
            Result.success(Unit)
        }catch(e: Exception){
            Result.failure(e)
        }
        }
}
