package com.example.unifiedagentapp.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.unifiedagentapp.core.db.dao.UnifiedDao
import com.example.unifiedagentapp.service.SimpleOpenAIClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ChatViewModel(
    private val unifiedDao: UnifiedDao,
    private val openAIClient: SimpleOpenAIClient
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    init {
        // 초기 환영 메시지 추가
        addSystemMessage("안녕하세요! UnifiedAgentApp AI 어시스턴트입니다. 무엇을 도와드릴까요?")
    }

    fun sendMessage(text: String) {
        if (text.isBlank()) return

        // 사용자 메시지 추가
        val userMessage = ChatMessage(
            id = System.currentTimeMillis().toString(),
            text = text,
            isFromUser = true,
            timestamp = System.currentTimeMillis()
        )
        
        _messages.value = _messages.value + userMessage
        _uiState.value = _uiState.value.copy(isLoading = true)

        // AI 응답 생성
        viewModelScope.launch {
            try {
                val response = generateAIResponse(text)
                
                val aiMessage = ChatMessage(
                    id = (System.currentTimeMillis() + 1).toString(),
                    text = response,
                    isFromUser = false,
                    timestamp = System.currentTimeMillis()
                )
                
                _messages.value = _messages.value + aiMessage
                _uiState.value = _uiState.value.copy(isLoading = false)
                
            } catch (e: Exception) {
                val errorMessage = ChatMessage(
                    id = (System.currentTimeMillis() + 1).toString(),
                    text = "죄송합니다. 응답 생성 중 오류가 발생했습니다: ${e.message}",
                    isFromUser = false,
                    timestamp = System.currentTimeMillis(),
                    isError = true
                )
                
                _messages.value = _messages.value + errorMessage
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }

    private suspend fun generateAIResponse(userMessage: String): String {
        // 컨텍스트 정보 수집
        val context = buildContextForAI()
        
        // AI 프롬프트 구성
        val prompt = buildPrompt(userMessage, context)
        
        // OpenAI API 호출
        return openAIClient.generateResponse(prompt) ?: "죄송합니다. 응답을 생성할 수 없습니다."
    }

    private suspend fun buildContextForAI(): String {
        return try {
            // Flow에서 첫 번째 값을 가져오기
            val recentEvents = unifiedDao.getAllEvents().let { flow ->
                var events: List<com.example.unifiedagentapp.core.model.entity.Event> = emptyList()
                flow.collect { events = it }
                events
            }
            val recentItems = unifiedDao.getAllIngestItems().let { flow ->
                var items: List<com.example.unifiedagentapp.core.model.entity.IngestItem> = emptyList()
                flow.collect { items = it }
                items
            }
            
            val eventsInfo = recentEvents.take(3).joinToString("\n") { 
                "- ${it.title} (${it.eventType})"
            }
            val itemsInfo = recentItems.take(5).joinToString("\n") { 
                "- ${it.title} (${it.source})"
            }
            
            """
            최근 이벤트:
            $eventsInfo
            
            최근 수집된 항목:
            $itemsInfo
            """.trimIndent()
        } catch (e: Exception) {
            "컨텍스트 정보를 가져올 수 없습니다."
        }
    }

    private fun buildPrompt(userMessage: String, context: String): String {
        return """
        당신은 UnifiedAgentApp의 AI 어시스턴트입니다. 
        사용자의 일정, 알림, 이벤트를 관리하는 데 도움을 드립니다.
        
        현재 컨텍스트:
        $context
        
        사용자 질문: $userMessage
        
        다음을 고려하여 도움이 되는 응답을 해주세요:
        1. 일정 관리 및 이벤트 생성
        2. 알림 분석 및 분류
        3. 시간 관리 조언
        4. 앱 기능 안내
        
        응답은 친근하고 도움이 되는 톤으로 작성해주세요.
        """.trimIndent()
    }

    private fun addSystemMessage(text: String) {
        val systemMessage = ChatMessage(
            id = System.currentTimeMillis().toString(),
            text = text,
            isFromUser = false,
            timestamp = System.currentTimeMillis(),
            isSystem = true
        )
        _messages.value = _messages.value + systemMessage
    }

    fun clearChat() {
        _messages.value = emptyList()
        addSystemMessage("채팅이 초기화되었습니다. 무엇을 도와드릴까요?")
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}

data class ChatUiState(
    val isLoading: Boolean = false,
    val error: String? = null
)

data class ChatMessage(
    val id: String,
    val text: String,
    val isFromUser: Boolean,
    val timestamp: Long,
    val isSystem: Boolean = false,
    val isError: Boolean = false
)
