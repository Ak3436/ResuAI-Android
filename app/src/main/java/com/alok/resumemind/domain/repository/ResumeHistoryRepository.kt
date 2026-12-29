package com.alok.resumemind.domain.repository

import com.alok.resumemind.domain.model.ResumeHistory
import kotlinx.coroutines.flow.Flow

interface ResumeHistoryRepository {

    // Save resume analysis
    suspend fun saveHistory(history: ResumeHistory): Long

    // Observe all resume history
    fun getAllHistory(): Flow<List<ResumeHistory>>

    // Get history by ID
    suspend fun getHistoryById(id: Int): ResumeHistory?

    // Delete specific history
    suspend fun deleteHistory(id: Int)

    // Delete all history
    suspend fun deleteAllHistory()
}
