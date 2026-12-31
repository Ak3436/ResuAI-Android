package com.alok.resumemind.presentation.skilllearning

import com.alok.resumemind.domain.model.LearningResource
import com.alok.resumemind.domain.model.LearningTopic
import com.alok.resumemind.domain.model.SkillLearning
import com.alok.resumemind.domain.repository.SkillLearningRepository
import com.alok.resumemind.domain.usecase.GetSkillLearningUseCase
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SkillLearningViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var fakeRepository: FakeSkillLearningRepository
    private lateinit var viewModel: SkillLearningViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)

        fakeRepository = FakeSkillLearningRepository()

        val useCase = GetSkillLearningUseCase(fakeRepository)

        viewModel = SkillLearningViewModel(useCase)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // Test 1: Loading State
    @Test
    fun loadSkillLearning_shouldShowLoadingState() =
        runTest(testDispatcher) {

            val deferred = CompletableDeferred<Result<SkillLearning>>()
            fakeRepository.pendingResponse = deferred

            viewModel.loadSkillLearning("Kotlin")

            runCurrent()

            assertTrue(viewModel.uiState.value.isLoading)
            assertNull(viewModel.uiState.value.errorMessage)

            deferred.complete(Result.success(fakeSkillLearning))

            advanceUntilIdle()

            assertFalse(viewModel.uiState.value.isLoading)
        }

    // Test 2: Successful Response
    @Test
    fun loadSkillLearning_shouldReturnSuccessData() =
        runTest(testDispatcher) {

            fakeRepository.response = Result.success(fakeSkillLearning)

            viewModel.loadSkillLearning("Kotlin")

            advanceUntilIdle()

            val state = viewModel.uiState.value

            assertFalse(state.isLoading)
            assertNotNull(state.skillLearning)
            assertEquals("Kotlin", state.skillLearning?.skillName)
            assertNull(state.errorMessage)
        }

    // Test 3: Error Response
    @Test
    fun loadSkillLearning_shouldShowErrorMessage() =
        runTest(testDispatcher) {

            fakeRepository.response =
                Result.failure(Exception("Network error"))

            viewModel.loadSkillLearning("Kotlin")

            advanceUntilIdle()

            val state = viewModel.uiState.value

            assertFalse(state.isLoading)
            assertNull(state.skillLearning)
            assertEquals(
                "Network error",
                state.errorMessage
            )
        }

    // Test 4: Retry Functionality
    @Test
    fun retry_shouldExecuteRequestAgain() =
        runTest(testDispatcher) {

            fakeRepository.responses.add(
                Result.failure(Exception("Network error"))
            )

            fakeRepository.responses.add(
                Result.success(fakeSkillLearning)
            )

            // First request
            viewModel.loadSkillLearning("Kotlin")

            advanceUntilIdle()

            assertEquals(1, fakeRepository.callCount)
            assertNotNull(viewModel.uiState.value.errorMessage)

            // Retry request
            viewModel.retry()

            advanceUntilIdle()

            assertEquals(2, fakeRepository.callCount)
            assertNotNull(viewModel.uiState.value.skillLearning)
            assertNull(viewModel.uiState.value.errorMessage)
        }

    // Test 5: Empty Skill Name Validation
    @Test
    fun loadSkillLearning_shouldRejectEmptySkillName() =
        runTest(testDispatcher) {

            viewModel.loadSkillLearning(" ")

            advanceUntilIdle()

            val state = viewModel.uiState.value

            assertFalse(state.isLoading)
            assertEquals(
                "Skill name cannot be empty.",
                state.errorMessage
            )
            assertEquals(0, fakeRepository.callCount)
        }

    private val fakeSkillLearning = SkillLearning(
        skillName = "Kotlin",
        jobRole = "Android Developer",
        description = "Kotlin is a modern programming language used for Android development.",
        topics = listOf(
            LearningTopic(
                title = "Kotlin Basics",
                description = "Learn Kotlin fundamentals.",
                estimatedDuration = "2 hours"
            )
        ),
        resources = listOf(
            LearningResource(
                title = "Kotlin Documentation",
                description = "Official Kotlin learning documentation.",
                url = "https://kotlinlang.org/docs/home.html",
                resourceType = "Documentation",
                provider = "Kotlin"
            )
        ),
        interviewQuestions = emptyList()
    )

    // Fake Repository
    private class FakeSkillLearningRepository :
        SkillLearningRepository {

        var response: Result<SkillLearning> =
            Result.failure(Exception("No test response configured"))

        var pendingResponse: CompletableDeferred<Result<SkillLearning>>? =
            null

        val responses = mutableListOf<Result<SkillLearning>>()

        var callCount = 0
            private set

        override suspend fun getSkillLearning(
            skillName: String,
            jobRole: String
        ): Result<SkillLearning> {

            callCount++

            pendingResponse?.let {
                return it.await()
            }

            if (responses.isNotEmpty()) {
                return responses.removeAt(0)
            }

            return response
        }
    }
}
