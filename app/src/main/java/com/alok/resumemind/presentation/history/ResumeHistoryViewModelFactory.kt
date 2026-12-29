
package com.alok.resumemind.presentation.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.alok.resumemind.domain.usecase.GetResumeHistoryUseCase

class ResumeHistoryViewModelFactory(
    private val getResumeHistoryUseCase: GetResumeHistoryUseCase
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (modelClass.isAssignableFrom(ResumeHistoryViewModel::class.java)) {

            return ResumeHistoryViewModel(
                getResumeHistoryUseCase = getResumeHistoryUseCase
            ) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class: ${modelClass.name}"
        )
    }
}
