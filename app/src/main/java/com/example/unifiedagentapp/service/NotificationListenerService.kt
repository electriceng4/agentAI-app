package com.example.unifiedagentapp.service

import android.app.Notification
import android.content.Context
import android.content.Intent
import android.os.Build
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import android.widget.Toast
import androidx.annotation.RequiresApi
import com.example.unifiedagentapp.core.db.UnifiedDatabase
import com.example.unifiedagentapp.core.model.entity.IngestItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.*

/**
 * 알림 수집 서비스
 * 시스템 알림을 실시간으로 수집하여 데이터베이스에 저장
 */
@RequiresApi(Build.VERSION_CODES.JELLY_BEAN_MR2)
class NotificationListenerService : NotificationListenerService() {
    
    companion object {
        private const val TAG = "NotificationListener"
        private const val MAX_INGEST_ITEMS = 1000 // 최대 저장할 알림 수
    }
    
    private lateinit var database: UnifiedDatabase
    private val serviceScope = CoroutineScope(Dispatchers.IO)
    
    override fun onCreate() {
        super.onCreate()
        database = UnifiedDatabase.getDatabase(this)
        Log.d(TAG, "🚀 NotificationListenerService created and started!")
        Log.d(TAG, "Service is running and ready to receive notifications")
        
        // Toast로 서비스 실행 확인 (메인 스레드에서 실행)
        android.os.Handler(android.os.Looper.getMainLooper()).post {
            Toast.makeText(this, "🔔 NotificationListenerService 시작됨!", Toast.LENGTH_LONG).show()
        }
    }
    
    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        
        Log.d(TAG, "onNotificationPosted called with: ${sbn?.packageName}")
        
        sbn?.let { notification ->
            try {
                Log.d(TAG, "Processing notification from: ${sbn.packageName}")
                
                // Toast로 알림 감지 확인 (메인 스레드에서 실행)
                android.os.Handler(android.os.Looper.getMainLooper()).post {
                    Toast.makeText(this, "🔔 알림 감지: ${sbn.packageName}", Toast.LENGTH_SHORT).show()
                }
                
                processNotification(notification)
            } catch (e: Exception) {
                Log.e(TAG, "Error processing notification", e)
            }
        }
    }
    
    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        super.onNotificationRemoved(sbn)
        // 알림이 제거되었을 때의 처리 (필요시 구현)
    }
    
    private fun processNotification(sbn: StatusBarNotification) {
        val notification = sbn.notification
        val packageName = sbn.packageName
        
        // 시스템 알림만 제외 (우리 앱 알림은 포함)
        if (isSystemNotification(packageName)) {
            return
        }
        
        Log.d(TAG, "Processing notification from: $packageName")
        
        val title = extractTitle(notification)
        val content = extractContent(notification)
        
        if (title.isNotBlank() || content.isNotBlank()) {
            val ingestItem = IngestItem(
                id = UUID.randomUUID().toString(),
                title = title,
                content = content,
                source = "notification",
                sourceId = "${packageName}_${sbn.id}",
                packageName = packageName,
                timestamp = System.currentTimeMillis(),
                hash = "${packageName}_${sbn.id}_${System.currentTimeMillis()}".hashCode().toString(),
                processed = false
            )
            
            serviceScope.launch {
                try {
                    database.unifiedDao().insertIngestItem(ingestItem)
                    Log.d(TAG, "Saved notification: $title from $packageName")
                    
                    // 자동 이벤트 생성 시도
                    tryAutoEventGeneration(ingestItem)
                    
                    // 최대 개수 초과시 오래된 항목 삭제
                    cleanupOldItems()
                    
                } catch (e: Exception) {
                    Log.e(TAG, "Error saving notification", e)
                }
            }
        }
    }
    
    private fun extractTitle(notification: Notification): String {
        return when {
            notification.extras.getCharSequence(Notification.EXTRA_TITLE) != null -> 
                notification.extras.getCharSequence(Notification.EXTRA_TITLE).toString()
            notification.extras.getCharSequence(Notification.EXTRA_TITLE_BIG) != null -> 
                notification.extras.getCharSequence(Notification.EXTRA_TITLE_BIG).toString()
            else -> ""
        }
    }
    
    private fun extractContent(notification: Notification): String {
        return when {
            notification.extras.getCharSequence(Notification.EXTRA_TEXT) != null -> 
                notification.extras.getCharSequence(Notification.EXTRA_TEXT).toString()
            notification.extras.getCharSequence(Notification.EXTRA_BIG_TEXT) != null -> 
                notification.extras.getCharSequence(Notification.EXTRA_BIG_TEXT).toString()
            notification.extras.getCharSequence(Notification.EXTRA_SUB_TEXT) != null -> 
                notification.extras.getCharSequence(Notification.EXTRA_SUB_TEXT).toString()
            else -> ""
        }
    }
    
    private fun isSystemNotification(packageName: String): Boolean {
        val systemPackages = listOf(
            "android",
            "com.android.systemui",
            "com.android.settings",
            "com.google.android.gms",
            "com.android.providers.downloads"
        )
        return systemPackages.contains(packageName)
    }
    
    private suspend fun cleanupOldItems() {
        try {
            val allItemsFlow = database.unifiedDao().getAllIngestItems()
            var allItems: List<com.example.unifiedagentapp.core.model.entity.IngestItem> = emptyList()
            allItemsFlow.collect { allItems = it }
            
            if (allItems.size > MAX_INGEST_ITEMS) {
                val itemsToDelete = allItems
                    .sortedBy { it.timestamp }
                    .take(allItems.size - MAX_INGEST_ITEMS)
                
                itemsToDelete.forEach { item ->
                    database.unifiedDao().deleteIngestItem(item)
                }
                
                Log.d(TAG, "Cleaned up ${itemsToDelete.size} old notification items")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error cleaning up old items", e)
        }
    }
    
    /**
     * 알림을 분석하여 자동으로 이벤트 생성
     */
    private suspend fun tryAutoEventGeneration(ingestItem: IngestItem) {
        try {
            val fullText = "${ingestItem.title}\n${ingestItem.content}"
            Log.d(TAG, "Attempting auto event generation for: ${ingestItem.title}")
            Log.d(TAG, "Full text: $fullText")
            
            // 시간 관련 키워드가 있는지 확인
            val timeKeywords = listOf("오늘", "내일", "모레", "시", "분", "오전", "오후", "회의", "미팅", "약속", "예약", "파티", "발표", "만료", "배송")
            val hasTimeInfo = timeKeywords.any { fullText.contains(it) }
            
            Log.d(TAG, "Has time info: $hasTimeInfo")
            Log.d(TAG, "Found keywords: ${timeKeywords.filter { fullText.contains(it) }}")
            
            if (hasTimeInfo) {
                Log.d(TAG, "Creating event from notification...")
                val event = createEventFromNotification(ingestItem)
                if (event != null) {
                    database.unifiedDao().insertEvent(event)
                    Log.d(TAG, "✅ Auto-generated event: ${event.title}")
                    
                    // Toast로 이벤트 생성 확인 (메인 스레드에서 실행)
                    android.os.Handler(android.os.Looper.getMainLooper()).post {
                        Toast.makeText(this@NotificationListenerService, "✅ 자동 이벤트 생성: ${event.title}", Toast.LENGTH_LONG).show()
                    }
                } else {
                    Log.d(TAG, "❌ Failed to create event from notification")
                }
            } else {
                Log.d(TAG, "No time-related keywords found, skipping event generation")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error in auto event generation", e)
        }
    }
    
    /**
     * 알림에서 이벤트 생성
     */
    private fun createEventFromNotification(ingestItem: IngestItem): com.example.unifiedagentapp.core.model.entity.Event? {
        return try {
            val fullText = "${ingestItem.title}\n${ingestItem.content}"
            val title = extractEventTitle(fullText)
            val startTime = extractEventTime(fullText)
            val endTime = startTime + 3600000 // 1시간 후
            
            if (title.isNotBlank()) {
                com.example.unifiedagentapp.core.model.entity.Event(
                    id = UUID.randomUUID().toString(),
                    title = title,
                    description = ingestItem.content,
                    startTime = startTime,
                    endTime = endTime,
                    location = "",
                    eventType = "auto_generated",
                    sourceType = "notification_auto",
                    sourceIngestItemId = ingestItem.id,
                    aiAnalysis = "Auto-generated from notification",
                    confidence = 0.7f
                )
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error creating event from notification", e)
            null
        }
    }
    
    private fun extractEventTitle(text: String): String {
        return when {
            text.contains("회의") -> "회의"
            text.contains("미팅") -> "미팅"
            text.contains("약속") -> "약속"
            text.contains("예약") -> "예약"
            text.contains("파티") -> "파티"
            text.contains("발표") -> "발표"
            text.contains("배송") -> "배송 예정"
            text.contains("만료") -> "만료 예정"
            else -> "일정"
        }
    }
    
    private fun extractEventTime(text: String): Long {
        val currentTime = System.currentTimeMillis()
        return when {
            text.contains("내일") -> currentTime + 86400000 // 24시간 후
            text.contains("모레") -> currentTime + 172800000 // 48시간 후
            text.contains("오늘") -> currentTime
            else -> currentTime + 86400000 // 기본적으로 내일
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "NotificationListenerService destroyed")
    }
}
