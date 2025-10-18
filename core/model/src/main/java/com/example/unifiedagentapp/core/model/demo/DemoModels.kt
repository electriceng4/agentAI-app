package com.example.unifiedagentapp.core.model.demo

/**
 * Common demo scenario definitions shared across modules.
 */
data class DemoStep(
    val id: Int,
    val screen: String,
    val description: String,
    val action: suspend () -> Unit,
    val delayMs: Long = 2000
)

enum class DemoScenarioType {
    FULL_APP_TOUR,
    CORE_FEATURES,
    QUICK_DEMO,
    CUSTOM
}

data class DemoScenario(
    val type: DemoScenarioType,
    val name: String,
    val description: String,
    val steps: List<DemoStep>
)
