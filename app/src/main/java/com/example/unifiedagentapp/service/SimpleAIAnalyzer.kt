package com.example.unifiedagentapp.service

import android.util.Log
import com.example.unifiedagentapp.core.db.UnifiedDatabase
import com.example.unifiedagentapp.core.model.entity.Event
import com.example.unifiedagentapp.core.model.entity.IngestItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.*

class SimpleAIAnalyzer(
    private val openAIClient: SimpleOpenAIClient,
    private val database: UnifiedDatabase
) {
    companion object {
        private const val TAG = "SimpleAIAnalyzer"
    }

    suspend fun analyzeAllNotifications(): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "Starting AI analysis of notifications...")
                
                val ingestItemsFlow = database.unifiedDao().getAllIngestItems()
                var ingestItems: List<IngestItem> = emptyList()
                ingestItemsFlow.collect { ingestItems = it }
                
                Log.d(TAG, "Found ${ingestItems.size} ingest items to analyze")
                
                val events = mutableListOf<Event>()
                
                for (item in ingestItems) {
                    val event = analyzeIngestItem(item)
                    if (event != null) {
                        events.add(event)
                    }
                }
                
                if (events.isNotEmpty()) {
                    database.unifiedDao().insertEvents(events)
                    Log.d(TAG, "Created ${events.size} events from AI analysis")
                }

                Log.d(TAG, "AI analysis completed successfully")
                true
            } catch (e: Exception) {
                Log.e(TAG, "Error during AI analysis", e)
                false
            }
        }
    }

    private suspend fun analyzeIngestItem(item: IngestItem): Event? {
        return try {
            val fullText = "${item.title}\n${item.content}"
            val analysis = openAIClient.analyzeText(fullText)
            
            if (analysis != null) {
                parseAnalysisToEvent(analysis, item)
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error analyzing ingest item: ${item.id}", e)
            null
        }
    }
    
    private fun parseAnalysisToEvent(analysis: String, sourceItem: IngestItem): Event? {
        return try {
            // 간단한 파싱 로직 (실제로는 더 정교한 파싱이 필요)
            val lines = analysis.split("\n")
            var title = ""
            var description = ""
            var startTime = System.currentTimeMillis()
            var endTime = startTime + 3600000 // 1시간 후
            
            for (line in lines) {
                when {
                    line.contains("제목:", ignoreCase = true) -> {
                        title = line.substringAfter("제목:").trim()
                    }
                    line.contains("설명:", ignoreCase = true) -> {
                        description = line.substringAfter("설명:").trim()
                    }
                    line.contains("시간:", ignoreCase = true) -> {
                        // 시간 파싱 로직 (간단한 예시)
                        val timeStr = line.substringAfter("시간:").trim()
                        startTime = parseTimeString(timeStr)
                        endTime = startTime + 3600000
                    }
                }
            }
            
            if (title.isNotBlank()) {
                Event(
                    id = UUID.randomUUID().toString(),
                    title = title,
                    description = description.ifBlank { sourceItem.content },
                    startTime = startTime,
                    endTime = endTime,
                    location = "",
                    eventType = "ai_generated",
                    sourceType = "ai_generated",
                    sourceIngestItemId = sourceItem.id,
                    aiAnalysis = analysis,
                    confidence = 0.8f
                )
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing analysis to event", e)
            null
        }
    }
    
    private fun parseTimeString(timeStr: String): Long {
        // 간단한 시간 파싱 (실제로는 더 정교한 파싱이 필요)
        return try {
            when {
                timeStr.contains("내일") -> System.currentTimeMillis() + 86400000
                timeStr.contains("모레") -> System.currentTimeMillis() + 172800000
                timeStr.contains("오늘") -> System.currentTimeMillis()
                else -> System.currentTimeMillis()
            }
        } catch (e: Exception) {
            System.currentTimeMillis()
        }
    }

    suspend fun analyzeSingleNotification(text: String): String? {
        return withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "Analyzing single notification: ${text.take(50)}...")
                val result = openAIClient.analyzeText(text)
                Log.d(TAG, "Analysis result: $result")
                result
            } catch (e: Exception) {
                Log.e(TAG, "Error analyzing notification", e)
                null
            }
        }
    }
}