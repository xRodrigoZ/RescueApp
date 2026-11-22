package com.example.rescueomar.ui.screens.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.rescueomar.data.repository.ReportRepository
import com.example.rescueomar.data.repository.SessionRepository
import com.example.rescueomar.model.PetReport
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

@OptIn(ExperimentalCoroutinesApi::class)
class ReportsViewModel(
    private val reportRepository: ReportRepository,
    private val sessionRepository: SessionRepository
) : ViewModel() {

    val reports: StateFlow<List<PetReport>> = sessionRepository.currentUser
        .flatMapLatest { user ->
            val email = user?.email ?: SessionRepository.TEST_USER_1_EMAIL
            reportRepository.observeReportsByUser(email)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun observeReport(reportId: Int): Flow<PetReport?> =
        reportRepository.observeReportById(reportId)

    class Factory(
        private val reportRepository: ReportRepository,
        private val sessionRepository: SessionRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ReportsViewModel(reportRepository, sessionRepository) as T
        }
    }
}