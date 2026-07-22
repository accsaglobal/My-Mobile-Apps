package com.example.data

import kotlinx.coroutines.flow.Flow

class QuizRepository(private val quizDao: QuizDao) {
    val allResults: Flow<List<QuizResult>> = quizDao.getAllResults()

    suspend fun insertResult(result: QuizResult) {
        quizDao.insertResult(result)
    }

    suspend fun clearHistory() {
        quizDao.clearAllHistory()
    }
}
