
package com.alok.resumemind.presentation.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.alok.resumemind.domain.usecase.GetResumeHistoryByIdUseCase

class ResumeHistoryDetailViewModelFactory(
    private val historyId: Int,
    private val getResumeHistoryByIdUseCase: GetResumeHistoryByIdUseCase
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (modelClass.isAssignableFrom(
                ResumeHistoryDetailViewModel::class.java
            )
        ) {
            return ResumeHistoryDetailViewModel(
                historyId = historyId,
                getResumeHistoryByIdUseCase = getResumeHistoryByIdUseCase
            ) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class: ${modelClass.name}"
        )
    }
}
