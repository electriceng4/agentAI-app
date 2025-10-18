package com.example.unifiedagentapp.service

import android.app.Notification
import android.content.Context
import android.content.Intent
import android.os.Build
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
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
        Log.d(TAG, "NotificationListenerService created")
    }
    
    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        
        sbn?.let { notification ->
            try {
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
        
        // 시스템 알림이나 우리 앱 알림은 제외
        if (packageName == packageName || isSystemNotification(packageName)) {
            return
        }
        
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
    
    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "NotificationListenerService destroyed")
    }
}
