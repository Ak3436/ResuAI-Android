
package com.alok.resumemind.presentation.analyzer

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alok.resumemind.domain.model.Resource
import com.alok.resumemind.domain.model.Resume
import com.alok.resumemind.domain.model.ResumeHistory
import com.alok.resumemind.domain.usecase.AnalyzeResumeUseCase
import com.alok.resumemind.domain.usecase.ExtractResumeTextUseCase
import com.alok.resumemind.domain.usecase.SaveResumeHistoryUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

class ResumeAnalyzerViewModel(
    private val extractResumeTextUseCase: ExtractResumeTextUseCase,
    private val analyzeResumeUseCase: AnalyzeResumeUseCase,
    private val saveResumeHistoryUseCase: SaveResumeHistoryUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ResumeAnalyzerUiState())
    val uiState = _uiState.asStateFlow()

    // Step 1: PDF selected
    fun onResumeSelected(resume: Resume) {
        _uiState.update {
            it.copy(
                selectedResume = resume,
                extractedText = null,
                analysisResult = null,
                errorMessage = null,
                analysisError = null,
                historySaveMessage = null
            )
        }

        extractResumeText(resume.uri)
    }

    // Step 2: Extract PDF text
    private fun extractResumeText(uri: Uri) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }

            try {
                val text = extractResumeTextUseCase(uri)

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        extractedText = text
                    )
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message
                            ?: "Unable to extract PDF text"
                    )
                }
            }
        }
    }

    // Step 3: Update Target Job Role
    fun onTargetJobRoleChanged(value: String) {
        _uiState.update {
            it.copy(targetJobRole = value)
        }
    }

    // Step 4: Update Job Description
    fun onJobDescriptionChanged(value: String) {
        _uiState.update {
            it.copy(jobDescription = value)
        }
    }

    // Step 5: Analyze resume
    fun analyzeResume() {
        val currentState = _uiState.value
        val resumeText = currentState.extractedText
        val targetJobRole = currentState.targetJobRole.trim()

        if (resumeText.isNullOrBlank()) {
            _uiState.update {
                it.copy(
                    analysisError = "Please select a valid resume first."
                )
            }
            return
        }

        if (targetJobRole.isBlank()) {
            _uiState.update {
                it.copy(
                    analysisError = "Target Job Role is required. Please enter your target role."
                )
            }
            return
        }

        if (currentState.isAnalyzing) return

        val selectedResume = currentState.selectedResume

        if (selectedResume == null) {
            _uiState.update {
                it.copy(
                    analysisError = "Please select a resume first."
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isAnalyzing = true,
                    analysisError = null,
                    analysisResult = null,
                    historySaveMessage = null
                )
            }

            try {
                Log.d(
                    "ResumeAnalyzerVM",
                    "Analyzing resume with targetJobRole='$targetJobRole', jobDescriptionLength=${currentState.jobDescription.length}"
                )

                when (
                    val result = analyzeResumeUseCase(
                        resumeText = resumeText,
                        targetJobRole = targetJobRole,
                        jobDescription = currentState.jobDescription
                            .takeIf { it.isNotBlank() }
                    )
                ) {
                    is Resource.Success -> {
                        _uiState.update {
                            it.copy(
                                isAnalyzing = false,
                                analysisResult = result.data,
                                analysisError = null
                            )
                        }

                        try {
                            val history = ResumeHistory(
                                fileName = selectedResume.fileName,
                                score = result.data.score,
                                summary = result.data.summary,
                                strengths = result.data.strengths,
                                technicalSkills = result.data.technicalSkills,
                                missingSkills = result.data.missingSkills,
                                suggestions = result.data.suggestions,
                                jobDescription = currentState.jobDescription
                                    .takeIf { it.isNotBlank() },
                                targetJobRole = targetJobRole,
                                analyzedAt = System.currentTimeMillis()
                            )

                            saveResumeHistoryUseCase(history)

                            _uiState.update {
                                it.copy(
                                    historySaveMessage = "Analysis saved to history."
                                )
                            }

                        } catch (e: CancellationException) {
                            throw e

                        } catch (e: Exception) {
                            Log.e("ResumeAnalyzerVM", "Failed to save history", e)
                            _uiState.update {
                                it.copy(
                                    historySaveMessage =
                                        "Analysis completed, but history could not be saved: " +
                                                (e.localizedMessage
                                                    ?: "Unknown database error")
                                )
                            }
                        }
                    }

                    is Resource.Error -> {
                        Log.e("ResumeAnalyzerVM", "Analysis error: ${result.message}")
                        _uiState.update {
                            it.copy(
                                isAnalyzing = false,
                                analysisError = result.message
                            )
                        }
                    }

                    is Resource.Loading -> {
                        _uiState.update {
                            it.copy(isAnalyzing = true)
                        }
                    }
                }

            } catch (e: CancellationException) {
                _uiState.update { it.copy(isAnalyzing = false) }
                throw e

            } catch (e: Exception) {
                Log.e("ResumeAnalyzerVM", "Unhandled Exception in analyzeResume", e)
                _uiState.update {
                    it.copy(
                        isAnalyzing = false,
                        analysisError = e.localizedMessage
                            ?: "An unexpected error occurred"
                    )
                }
            }
        }
    }
}
