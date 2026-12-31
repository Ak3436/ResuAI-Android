
package com.alok.resumemind.data.repository

import com.alok.resumemind.data.local.ResumeHistoryDao
import com.alok.resumemind.data.local.ResumeHistoryEntity
import com.alok.resumemind.domain.model.ResumeHistory
import com.alok.resumemind.domain.repository.ResumeHistoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ResumeHistoryRepositoryImpl(
    private val resumeHistoryDao: ResumeHistoryDao
) : ResumeHistoryRepository {

    override suspend fun saveHistory(
        history: ResumeHistory
    ): Long {

        val entity = history.toEntity()

        return resumeHistoryDao.insertHistory(entity)
    }

    override fun getAllHistory(): Flow<List<ResumeHistory>> {

        return resumeHistoryDao.getAllHistory()
            .map { entities ->
                entities.map { it.toDomain() }
            }
    }

    override suspend fun getHistoryById(
        id: Int
    ): ResumeHistory? {

        return resumeHistoryDao.getHistoryById(id)
            ?.toDomain()
    }

    override suspend fun deleteHistory(id: Int) {

        resumeHistoryDao.deleteHistoryById(id)
    }

    override suspend fun deleteAllHistory() {

        resumeHistoryDao.deleteAllHistory()
    }

    // Entity to Domain Model
    private fun ResumeHistoryEntity.toDomain(): ResumeHistory {

        return ResumeHistory(
            id = id,
            fileName = fileName,
            score = score,
            summary = summary,
            strengths = strengths,
            technicalSkills = technicalSkills,
            missingSkills = missingSkills,
            suggestions = suggestions,
            jobDescription = jobDescription,
            targetJobRole = targetJobRole,
            analyzedAt = analyzedAt
        )
    }

    // Domain Model to Entity
    private fun ResumeHistory.toEntity(): ResumeHistoryEntity {

        return ResumeHistoryEntity(
            id = id,
            fileName = fileName,
            score = score,
            summary = summary,
            strengths = strengths,
            technicalSkills = technicalSkills,
            missingSkills = missingSkills,
            suggestions = suggestions,
            jobDescription = jobDescription,
            targetJobRole = targetJobRole,
            analyzedAt = analyzedAt
        )
    }
}
