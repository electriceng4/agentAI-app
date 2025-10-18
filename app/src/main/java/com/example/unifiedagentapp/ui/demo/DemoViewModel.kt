package com.example.unifiedagentapp.ui.demo

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavHostController
import com.example.unifiedagentapp.core.model.demo.DemoScenarioType
import com.example.unifiedagentapp.core.model.demo.DemoStep
import com.example.unifiedagentapp.core.util.DemoLogManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class DemoScenarioJson(
    val type: String,
    val name: String,
    val description: String,
    val steps: List<DemoStepJson>
)

@Serializable
data class DemoStepJson(
    val id: Int,
    val screen: String,
    val description: String,
    val delayMs: Long
)

class DemoViewModel(
    private val context: Context
) : ViewModel() {

    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    private val _currentStep = MutableStateFlow<DemoStep?>(null)
    val currentStep: StateFlow<DemoStep?> = _currentStep.asStateFlow()

    private val _currentStepIndex = MutableStateFlow(0)
    val currentStepIndex: StateFlow<Int> = _currentStepIndex.asStateFlow()

    private val _progress = MutableStateFlow(0f)
    val progress: StateFlow<Float> = _progress.asStateFlow()

    private val _demoLog = MutableStateFlow("")
    val demoLog: StateFlow<String> = _demoLog.asStateFlow()

    private val _savedLogFileName = MutableStateFlow<String?>(null)
    val savedLogFileName: StateFlow<String?> = _savedLogFileName.asStateFlow()

    private val _steps = MutableStateFlow<List<DemoStep>>(emptyList())
    val steps: StateFlow<List<DemoStep>> = _steps.asStateFlow()

    private var demoJob: Job? = null
    private var demoStartTime: Long = 0
    private var currentScenarioType: String = "DEFAULT"

    fun startDemo(
        scope: kotlinx.coroutines.CoroutineScope,
        navController: NavHostController
    ) {
        if (_steps.value.isEmpty()) return

        _isRunning.value = true
        _currentStepIndex.value = 0
        _progress.value = 0f
        _demoLog.value = "데모 시작 중..."
        demoStartTime = System.currentTimeMillis()

        // 데모 시작 로그 기록
        DemoLogManager.recordDemoStart(currentScenarioType, _steps.value.size)

        demoJob = scope.launch {
            val totalSteps = _steps.value.size

            for ((index, step) in _steps.value.withIndex()) {
                if (!_isRunning.value) break

                _currentStep.value = step
                _currentStepIndex.value = index
                _progress.value = index.toFloat() / totalSteps
                _demoLog.value = "실행 중: ${step.screen}"

                val stepStartTime = System.currentTimeMillis()

                // 액션 실행
                step.action()

                // 지연 시간 대기
                delay(step.delayMs)

                val stepEndTime = System.currentTimeMillis()

                // 단계 실행 로그 기록
                DemoLogManager.recordStep(step, stepStartTime, stepEndTime)
            }

            // 데모 완료 로그 기록
            val totalDuration = System.currentTimeMillis() - demoStartTime
            DemoLogManager.recordDemoComplete(totalDuration)

            _demoLog.value = "✅ 데모 완료"

            // 로그 파일 저장
            val savedFileName = DemoLogManager.saveToFile(context, currentScenarioType)
            _savedLogFileName.value = savedFileName

            // 1초 대기 후 Intro 화면으로 복귀
            delay(1000)

            // Intro 화면으로 이동 (스택 초기화)
            navController.navigate("intro") {
                popUpTo("dashboard") { inclusive = true }
            }

            // 데모 완료
            _isRunning.value = false
            _currentStep.value = null
            _progress.value = 1f
        }
    }

    fun stopDemo() {
        _isRunning.value = false
        demoJob?.cancel()
        
        // 데모 중단 로그 기록
        DemoLogManager.recordDemoStop("사용자 중단")
        
        _demoLog.value = "⏹️ 데모 중단됨"
    }

    fun loadDefaultSteps(navController: NavHostController) {
        currentScenarioType = "DEFAULT"
        _steps.value = createDefaultSteps(navController)
    }

    fun loadScenarioFromJson(jsonContent: String, navController: NavHostController) {
        try {
            val json = Json { ignoreUnknownKeys = true }
            val scenario = json.decodeFromString<DemoScenarioJson>(jsonContent)
            
            currentScenarioType = scenario.type
            _steps.value = scenario.steps.map { stepJson ->
                DemoStep(
                    id = stepJson.id,
                    screen = stepJson.screen,
                    description = stepJson.description,
                    delayMs = stepJson.delayMs,
                    action = { createActionForScreen(stepJson.screen, navController) }
                )
            }
        } catch (e: Exception) {
            _demoLog.value = "❌ JSON 파싱 오류: ${e.message}"
        }
    }

    private fun createDefaultSteps(navController: NavHostController): List<DemoStep> {
        return listOf(
            DemoStep(
                id = 1,
                screen = "Dashboard",
                description = "대시보드 화면으로 이동",
                delayMs = 2000,
                action = { navController.navigate("dashboard") }
            ),
            DemoStep(
                id = 2,
                screen = "Chat",
                description = "채팅 화면으로 이동",
                delayMs = 2000,
                action = { navController.navigate("chat") }
            ),
            DemoStep(
                id = 3,
                screen = "Calendar",
                description = "캘린더 화면으로 이동",
                delayMs = 2000,
                action = { navController.navigate("calendar") }
            ),
            DemoStep(
                id = 4,
                screen = "Inbox",
                description = "인박스 화면으로 이동",
                delayMs = 2000,
                action = { navController.navigate("inbox") }
            ),
            DemoStep(
                id = 5,
                screen = "Settings",
                description = "설정 화면으로 이동",
                delayMs = 2000,
                action = { navController.navigate("settings") }
            ),
            DemoStep(
                id = 6,
                screen = "Dev",
                description = "개발자 화면으로 이동",
                delayMs = 2000,
                action = { navController.navigate("dev") }
            )
        )
    }

    private fun createActionForScreen(screen: String, navController: NavHostController): () -> Unit {
        return when (screen.lowercase()) {
            "dashboard" -> { { navController.navigate("dashboard") } }
            "chat" -> { { navController.navigate("chat") } }
            "calendar" -> { { navController.navigate("calendar") } }
            "inbox" -> { { navController.navigate("inbox") } }
            "settings" -> { { navController.navigate("settings") } }
            "dev" -> { { navController.navigate("dev") } }
            else -> { { navController.navigate("dashboard") } }
        }
    }
}