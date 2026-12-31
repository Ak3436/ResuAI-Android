package com.alok.resumemind.di


import android.content.Context
import androidx.room.Room
import com.alok.resumemind.data.remote.api.SkillLearningApiService
import com.alok.resumemind.data.repository.SkillLearningRepositoryImpl
import com.alok.resumemind.domain.repository.SkillLearningRepository
import com.alok.resumemind.domain.usecase.GetSkillLearningUseCase
import com.alok.resumemind.presentation.skilllearning.SkillLearningViewModelFactory
import com.alok.resumemind.data.local.ResumeHistoryDatabase
import com.alok.resumemind.data.pdf.ResumePdfExtractorImpl
import com.alok.resumemind.data.remote.api.RetrofitClient
import com.alok.resumemind.data.repository.ResumeHistoryRepositoryImpl
import com.alok.resumemind.data.repository.ResumeRepositoryImpl
import com.alok.resumemind.domain.network.NetworkConnectivityObserverImpl
import com.alok.resumemind.domain.repository.ResumeHistoryRepository
import com.alok.resumemind.domain.usecase.AnalyzeResumeUseCase
import com.alok.resumemind.domain.usecase.DeleteResumeHistoryUseCase
import com.alok.resumemind.domain.usecase.ExtractResumeTextUseCase
import com.alok.resumemind.domain.usecase.GetResumeHistoryByIdUseCase
import com.alok.resumemind.domain.usecase.GetResumeHistoryUseCase
import com.alok.resumemind.domain.usecase.SaveResumeHistoryUseCase
import com.alok.resumemind.presentation.analyzer.ResumeAnalyzerViewModelFactory
import com.alok.resumemind.presentation.history.ResumeHistoryViewModelFactory

class AppContainer(context: Context) {

    private val applicationContext =
        context.applicationContext

    private val pdfExtractor =
        ResumePdfExtractorImpl(applicationContext)

    private val resumeApiService =
        RetrofitClient.resumeApiService

    val resumeRepository =
        ResumeRepositoryImpl(
            pdfExtractor = pdfExtractor,
            apiService = resumeApiService
        )

    val extractResumeTextUseCase =
        ExtractResumeTextUseCase(resumeRepository)

    val analyzeResumeUseCase =
        AnalyzeResumeUseCase(resumeRepository)

    val resumeAnalyzerViewModelFactory: ResumeAnalyzerViewModelFactory by lazy {
        ResumeAnalyzerViewModelFactory(
            extractResumeTextUseCase = extractResumeTextUseCase,
            analyzeResumeUseCase = analyzeResumeUseCase,
            saveResumeHistoryUseCase = saveResumeHistoryUseCase
        )
    }
//    val resumeAnalyzerViewModelFactory =
//        ResumeAnalyzerViewModelFactory(
//            extractResumeTextUseCase = extractResumeTextUseCase,
//            analyzeResumeUseCase = analyzeResumeUseCase
//        )

    val networkConnectivityObserver =
        NetworkConnectivityObserverImpl(context)

    // Room Database

    val resumeHistoryDatabase: ResumeHistoryDatabase by lazy {
        Room.databaseBuilder(
            applicationContext,
            ResumeHistoryDatabase::class.java,
            "resume_history_database"
        )
            .addMigrations(
                ResumeHistoryDatabase.MIGRATION_1_2
            )
            .build()
    }


    // Resume History DAO
    val resumeHistoryDao by lazy {
        resumeHistoryDatabase.resumeHistoryDao()
    }

    // Resume History Repository
    val resumeHistoryRepository: ResumeHistoryRepository by lazy {
        ResumeHistoryRepositoryImpl(
            resumeHistoryDao = resumeHistoryDao
        )
    }

    // Resume History Use Cases

    val saveResumeHistoryUseCase: SaveResumeHistoryUseCase by lazy {
        SaveResumeHistoryUseCase(
            repository = resumeHistoryRepository
        )
    }

    val getResumeHistoryUseCase: GetResumeHistoryUseCase by lazy {
        GetResumeHistoryUseCase(
            repository = resumeHistoryRepository
        )
    }

    val deleteResumeHistoryUseCase: DeleteResumeHistoryUseCase by lazy {
        DeleteResumeHistoryUseCase(
            repository = resumeHistoryRepository
        )
    }

    // Resume History ViewModel Factory
    val resumeHistoryViewModelFactory: ResumeHistoryViewModelFactory by lazy {
        ResumeHistoryViewModelFactory(
            getResumeHistoryUseCase = getResumeHistoryUseCase
        )
    }

    val getResumeHistoryByIdUseCase: GetResumeHistoryByIdUseCase by lazy {
        GetResumeHistoryByIdUseCase(
            repository = resumeHistoryRepository
        )
    }
    // Skill Learning API
//    private val skillLearningApiService: SkillLearningApiService by lazy {
//        RetrofitClient.retrofit.create(SkillLearningApiService::class.java)
//    }

    // Skill Learning API
    private val skillLearningApiService: SkillLearningApiService by lazy {
        RetrofitClient.skillLearningApiService
    }

    // Skill Learning Repository
    private val skillLearningRepository: SkillLearningRepository by lazy {
        SkillLearningRepositoryImpl(
            apiService = skillLearningApiService
        )
    }

    // Skill Learning UseCase
    val getSkillLearningUseCase: GetSkillLearningUseCase by lazy {
        GetSkillLearningUseCase(
            repository = skillLearningRepository
        )
    }

    // Skill Learning ViewModel Factory
    val skillLearningViewModelFactory: SkillLearningViewModelFactory by lazy {
        SkillLearningViewModelFactory(
            getSkillLearningUseCase = getSkillLearningUseCase
        )
    }
}
