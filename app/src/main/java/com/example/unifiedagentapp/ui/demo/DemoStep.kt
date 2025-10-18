package com.example.unifiedagentapp.ui.demo

import kotlinx.serialization.Serializable

/**
 * 데모 실행 단계
 */
@Serializable
data class DemoStep(
    val id: Int,
    val screen: String,
    val description: String,
    val delayMs: Long = 2000L,
    val action: () -> Unit = {}
) {
    // Serialization을 위해 action은 제외하고 기본 생성자 사용
    constructor(
        id: Int,
        screen: String,
        description: String,
        delayMs: Long = 2000L
    ) : this(id, screen, description, delayMs, {})
}

/**
 * 데모 시나리오 타입
 */
enum class DemoScenarioType {
    BASIC_DEMO,
    FULL_FEATURE_DEMO,
    AI_ANALYSIS_DEMO,
    CUSTOM_DEMO
}

/**
 * 데모 시나리오
 */
@Serializable
data class DemoScenario(
    val type: DemoScenarioType,
    val name: String,
    val description: String,
    val steps: List<DemoStep>
)
