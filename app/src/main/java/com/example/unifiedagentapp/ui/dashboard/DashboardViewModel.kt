package com.example.unifiedagentapp.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.unifiedagentapp.core.db.dao.UnifiedDao
import com.example.unifiedagentapp.core.model.entity.Event
import com.example.unifiedagentapp.core.model.entity.IngestItem
import com.example.unifiedagentapp.service.SimpleAIAnalyzer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class DashboardViewModel(
    private val unifiedDao: UnifiedDao,
    private val aiAnalyzer: SimpleAIAnalyzer
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    private val _recentEvents = MutableStateFlow<List<Event>>(emptyList())
    val recentEvents: StateFlow<List<Event>> = _recentEvents.asStateFlow()

    private val _recentItems = MutableStateFlow<List<IngestItem>>(emptyList())
    val recentItems: StateFlow<List<IngestItem>> = _recentItems.asStateFlow()

    init {
        loadDashboardData()
    }

    private fun loadDashboardData() {
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(isLoading = true)

                // Flow에서 첫 번째 값을 가져오기
                val events = unifiedDao.getAllEvents().let { flow ->
                    var eventList: List<Event> = emptyList()
                    flow.collect { eventList = it }
                    eventList
                }
                val items = unifiedDao.getAllIngestItems().let { flow ->
                    var itemList: List<IngestItem> = emptyList()
                    flow.collect { itemList = it }
                    itemList
                }
                
                _recentEvents.value = events.take(5) // 최근 5개
                _recentItems.value = items.take(10) // 최근 10개
                
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    totalEvents = events.size,
                    totalItems = items.size,
                    unprocessedItems = items.count { !it.processed }
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "데이터 로드 중 오류 발생"
                )
            }
        }
    }

    fun refreshData() {
        loadDashboardData()
    }

    fun startAIAnalysis() {
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(isAnalyzing = true)
                
                val success = aiAnalyzer.analyzeAllNotifications()
                
                if (success) {
                    _uiState.value = _uiState.value.copy(
                        isAnalyzing = false,
                        lastAnalysisTime = System.currentTimeMillis()
                    )
                    // 분석 완료 후 데이터 새로고침
                    loadDashboardData()
                } else {
                    _uiState.value = _uiState.value.copy(
                        isAnalyzing = false,
                        error = "AI 분석 중 오류 발생"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isAnalyzing = false,
                    error = e.message ?: "AI 분석 중 오류 발생"
                )
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun markItemAsProcessed(itemId: String) {
        viewModelScope.launch {
            try {
                unifiedDao.updateIngestItemProcessedStatus(itemId, true)
                loadDashboardData() // 데이터 새로고침
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = e.message ?: "항목 처리 중 오류 발생"
                )
            }
        }
    }
}

data class DashboardUiState(
    val isLoading: Boolean = false,
    val isAnalyzing: Boolean = false,
    val totalEvents: Int = 0,
    val totalItems: Int = 0,
    val unprocessedItems: Int = 0,
    val lastAnalysisTime: Long? = null,
    val error: String? = null
)
