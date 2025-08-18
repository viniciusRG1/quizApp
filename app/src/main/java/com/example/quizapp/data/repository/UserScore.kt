package com.example.quizapp.data.repository

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quiz_history")
data class UserScore(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: String = "",
    val score: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val userEmail: String? = ""
) {
    constructor() : this(0, "", 0, 0L, "")
}