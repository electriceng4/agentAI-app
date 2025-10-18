package com.example.unifiedagentapp.core.util

import android.content.Context
import com.example.unifiedagentapp.core.model.demo.DemoStep
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

/**
 * 데모 실행 중 발생한 로그를 수집하고 JSON 파일로 저장하는 매니저
 */
object DemoLogManager {
    
    private val logList = mutableListOf<DemoLogEntry>()
    private val json = Json { 
        prettyPrint = true
        ignoreUnknownKeys = true
    }
    
    /**
     * 데모 시작을 기록합니다.
     */
    fun recordDemoStart(scenarioType: String, totalSteps: Int) {
        logList.clear()
        logList.add(
            DemoLogEntry(
                type = "DEMO_START",
                timestamp = System.currentTimeMillis(),
                stepId = -1,
                screen = "",
                description = "데모 시작: $scenarioType (총 $totalSteps 단계)",
                duration = 0
            )
        )
    }
    
    /**
     * 데모 단계 실행을 기록합니다.
     */
    fun recordStep(step: DemoStep, startTime: Long, endTime: Long) {
        logList.add(
            DemoLogEntry(
                type = "STEP_EXECUTION",
                timestamp = startTime,
                stepId = step.id,
                screen = step.screen,
                description = step.description,
                duration = endTime - startTime
            )
        )
    }
    
    /**
     * 데모 완료를 기록합니다.
     */
    fun recordDemoComplete(totalDuration: Long) {
        logList.add(
            DemoLogEntry(
                type = "DEMO_COMPLETE",
                timestamp = System.currentTimeMillis(),
                stepId = -1,
                screen = "",
                description = "데모 완료 (총 소요시간: ${totalDuration}ms)",
                duration = totalDuration
            )
        )
    }
    
    /**
     * 데모 중단을 기록합니다.
     */
    fun recordDemoStop(reason: String = "사용자 중단") {
        logList.add(
            DemoLogEntry(
                type = "DEMO_STOP",
                timestamp = System.currentTimeMillis(),
                stepId = -1,
                screen = "",
                description = "데모 중단: $reason",
                duration = 0
            )
        )
    }
    
    /**
     * 로그를 JSON 파일로 저장합니다.
     */
    fun saveToFile(context: Context, scenarioType: String = "DEFAULT"): String? {
        if (logList.isEmpty()) return null
        
        try {
            val date = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val fileName = "demo_log_${scenarioType}_$date.json"
            val demoLogsDir = File(context.filesDir, "demo_logs")
            
            // 디렉토리 생성
            if (!demoLogsDir.exists()) {
                demoLogsDir.mkdirs()
            }
            
            val file = File(demoLogsDir, fileName)
            
            // 메타데이터와 함께 로그 저장
            val demoLogData = DemoLogData(
                scenarioType = scenarioType,
                startTime = logList.firstOrNull()?.timestamp ?: System.currentTimeMillis(),
                endTime = logList.lastOrNull()?.timestamp ?: System.currentTimeMillis(),
                totalSteps = logList.count { it.type == "STEP_EXECUTION" },
                entries = logList.toList()
            )
            
            file.writeText(json.encodeToString(demoLogData))
            
            // 로그 리스트 초기화
            logList.clear()
            
            return fileName
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }
    
    /**
     * 저장된 데모 로그 파일 목록을 가져옵니다.
     */
    fun getSavedLogFiles(context: Context): List<File> {
        val demoLogsDir = File(context.filesDir, "demo_logs")
        return if (demoLogsDir.exists()) {
            demoLogsDir.listFiles()
                ?.filter { it.name.startsWith("demo_log_") && it.name.endsWith(".json") }
                ?.sortedByDescending { it.lastModified() }
                ?: emptyList()
        } else {
            emptyList()
        }
    }
    
    /**
     * 특정 로그 파일을 읽어옵니다.
     */
    fun loadLogFile(file: File): DemoLogData? {
        return try {
            val jsonString = file.readText()
            json.decodeFromString<DemoLogData>(jsonString)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    /**
     * 로그 파일을 삭제합니다.
     */
    fun deleteLogFile(file: File): Boolean {
        return try {
            file.delete()
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
    
    /**
     * 모든 로그 파일을 삭제합니다.
     */
    fun clearAllLogs(context: Context): Boolean {
        return try {
            val demoLogsDir = File(context.filesDir, "demo_logs")
            if (demoLogsDir.exists()) {
                demoLogsDir.listFiles()?.forEach { it.delete() }
                demoLogsDir.delete()
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}

@Serializable
data class DemoLogEntry(
    val type: String,           // DEMO_START, STEP_EXECUTION, DEMO_COMPLETE, DEMO_STOP
    val timestamp: Long,        // 실행 시간
    val stepId: Int,           // 단계 ID (-1은 메타데이터)
    val screen: String,        // 화면 이름
    val description: String,   // 설명
    val duration: Long         // 소요 시간 (ms)
)

@Serializable
data class DemoLogData(
    val scenarioType: String,      // 시나리오 타입
    val startTime: Long,          // 시작 시간
    val endTime: Long,            // 종료 시간
    val totalSteps: Int,          // 총 단계 수
    val entries: List<DemoLogEntry> // 로그 엔트리 목록
)
