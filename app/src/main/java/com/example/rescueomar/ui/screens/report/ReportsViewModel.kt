package com.example.rescueomar.ui.screens.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.rescueomar.data.repository.ReportRepository
import com.example.rescueomar.data.repository.SessionRepository
import com.example.rescueomar.domain.model.PetReport
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class ReportsViewModel(
    private val reportRepository: ReportRepository,
    private val sessionRepository: SessionRepository
) : ViewModel() {

    init {
        viewModelScope.launch {
            reportRepository.refreshReports()
        }
    }

    val reports: StateFlow<List<PetReport>> = sessionRepository.observeAuthState()
        .flatMapLatest {
            reportRepository.observeMyReports()
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun observeReport(reportId: String): Flow<PetReport?> =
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