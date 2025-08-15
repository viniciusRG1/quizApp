package com.example.quizapp.data.repository

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.tasks.await
import com.google.firebase.auth.ktx.*
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue

class AuthRepository {
    private val auth : FirebaseAuth = Firebase.auth
    private val db = FirebaseFirestore.getInstance()


    suspend fun registrarUser(email: String, password: String): Result<String>{
        return try{
            val authResultado = auth.createUserWithEmailAndPassword(email, password).await()
            val userId = authResultado.user?.uid
            if(userId != null){
                Result.success(userId)
            }else{
                Result.failure(Exception("Usuário não registrado"))
            }
        }catch(e: Exception){
            Result.failure(e)
        }
    }
    fun pegarIdAtual(): String? {
        return auth.currentUser?.uid
    }

    suspend fun saveUserData(nickname: String, email: String, userId: String): Result<Unit>{
        val userProfile = hashMapOf(
            "nickname" to nickname,
            "email" to email,
            "score" to 0
        )
        return try {
            db.collection("users").document(userId).set(userProfile).await()
            Result.success(Unit)
        }catch (e: Exception){
            Result.failure(e)
        }
    }
    suspend fun loginUser(email: String, password: String): Result<Unit>{
        return try{
            auth.signInWithEmailAndPassword(email, password).await()
            Result.success(Unit)
        } catch (e: Exception){
            Result.failure(e)

        }
    }

    fun logout(){
        auth.signOut()
    }

    suspend fun updateScore(userId: String, score: Long): Result<Unit>{
        return try {
            val userDocRef = db.collection("users").document(userId)
            userDocRef.update("score", FieldValue.increment(score)).await()
            Result.success(Unit)
        }catch(e: Exception){
            Result.failure(e)
        }
        }
    }

