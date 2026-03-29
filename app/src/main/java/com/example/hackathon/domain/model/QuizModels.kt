package com.example.hackathon.domain.model

data class QuizQuestion(
    val id: Int,
    val question: String,
    val options: List<String>,
    val correctAnswerIndex: Int,
    val explanation: String? = null
)

data class QuizResult(
    val score: Int,
    val totalQuestions: Int,
    val percentage: Float
)
