
package com.alok.resumemind.presentation.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alok.resumemind.domain.model.ResumeHistory
import com.alok.resumemind.domain.usecase.GetResumeHistoryByIdUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ResumeHistoryDetailUiState(
    val isLoading: Boolean = true,
    val history: ResumeHistory? = null,
    val errorMessage: String? = null
)

class ResumeHistoryDetailViewModel(
    private val historyId: Int,
    private val getResumeHistoryByIdUseCase: GetResumeHistoryByIdUseCase
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(ResumeHistoryDetailUiState())

    val uiState: StateFlow<ResumeHistoryDetailUiState> =
        _uiState.asStateFlow()

    init {
        loadHistory()
    }

    private fun loadHistory() {
        viewModelScope.launch {
            try {
                val result = getResumeHistoryByIdUseCase(historyId)

                _uiState.value = ResumeHistoryDetailUiState(
                    isLoading = false,
                    history = result,
                    errorMessage = if (result == null) {
                        "Resume history not found."
                    } else {
                        null
                    }
                )

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                _uiState.value = ResumeHistoryDetailUiState(
                    isLoading = false,
                    errorMessage = e.localizedMessage
                        ?: "Unable to load resume details."
                )
            }
        }
    }
}
