
package com.alok.resumemind.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ResumeHistoryDao {

    // Insert a new resume analysis
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(
        history: ResumeHistoryEntity,
    ): Long

    // Get all history records, newest first
    @Query("SELECT * FROM resume_history ORDER BY analyzedAt DESC")
    fun getAllHistory(): Flow<List<ResumeHistoryEntity>>

    // Get a specific history record by ID
    @Query("SELECT * FROM resume_history WHERE id = :historyId")
    suspend fun getHistoryById(
        historyId: Int,
    ): ResumeHistoryEntity?

    // Delete a specific history record
    @Delete
    suspend fun deleteHistory(
        history: ResumeHistoryEntity,
    )

    // Delete a history record using its ID
    @Query("DELETE FROM resume_history WHERE id = :historyId")
    suspend fun deleteHistoryById(
        historyId: Int,
    )

    // Delete all history records
    @Query("DELETE FROM resume_history")
    suspend fun deleteAllHistory()
}
