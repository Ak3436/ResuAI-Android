
package com.alok.resumemind.presentation.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alok.resumemind.domain.usecase.GetResumeHistoryUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ResumeHistoryViewModel(
    private val getResumeHistoryUseCase: GetResumeHistoryUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ResumeHistoryUiState())
    val uiState: StateFlow<ResumeHistoryUiState> = _uiState.asStateFlow()

    init {
        observeResumeHistory()
    }

    private fun observeResumeHistory() {
        viewModelScope.launch {
            try {
                getResumeHistoryUseCase().collect { historyList ->

                    _uiState.value = ResumeHistoryUiState(
                        isLoading = false,
                        historyList = historyList,
                        errorMessage = null
                    )
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                _uiState.value = ResumeHistoryUiState(
                    isLoading = false,
                    errorMessage = e.localizedMessage
                        ?: "Unable to load resume history."
                )
            }
        }
    }
}
