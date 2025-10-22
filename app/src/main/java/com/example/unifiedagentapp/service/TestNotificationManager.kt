package com.example.unifiedagentapp.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.unifiedagentapp.MainActivity
import com.example.unifiedagentapp.R
import com.example.unifiedagentapp.core.model.entity.IngestItem

/**
 * 테스트 알림을 실제 푸시 알림으로 표시하는 매니저
 */
class TestNotificationManager(private val context: Context) {
    
    companion object {
        private const val TAG = "TestNotificationManager"
        private const val CHANNEL_ID = "test_notifications"
        private const val CHANNEL_NAME = "테스트 알림"
        private const val CHANNEL_DESCRIPTION = "앱에서 생성한 테스트 알림들"
        
        // 각 앱별 채널 ID
        private const val KAKAO_CHANNEL_ID = "kakao_test"
        private const val SMS_CHANNEL_ID = "sms_test"
        private const val SHOPPING_CHANNEL_ID = "shopping_test"
        private const val BANKING_CHANNEL_ID = "banking_test"
    }
    
    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    
    init {
        createNotificationChannels()
    }
    
    /**
     * 알림 채널 생성
     */
    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // 메인 테스트 채널
            val mainChannel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = CHANNEL_DESCRIPTION
                enableVibration(true)
                enableLights(true)
            }
            notificationManager.createNotificationChannel(mainChannel)
            
            // 카카오톡 테스트 채널
            val kakaoChannel = NotificationChannel(
                KAKAO_CHANNEL_ID,
                "카카오톡 테스트",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "카카오톡 알림 시뮬레이션"
                enableVibration(true)
                enableLights(true)
            }
            notificationManager.createNotificationChannel(kakaoChannel)
            
            // SMS 테스트 채널
            val smsChannel = NotificationChannel(
                SMS_CHANNEL_ID,
                "SMS 테스트",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "SMS 알림 시뮬레이션"
                enableVibration(true)
                enableLights(true)
            }
            notificationManager.createNotificationChannel(smsChannel)
            
            // 쇼핑앱 테스트 채널
            val shoppingChannel = NotificationChannel(
                SHOPPING_CHANNEL_ID,
                "쇼핑앱 테스트",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "쇼핑앱 알림 시뮬레이션"
                enableVibration(true)
                enableLights(true)
            }
            notificationManager.createNotificationChannel(shoppingChannel)
            
            // 금융앱 테스트 채널
            val bankingChannel = NotificationChannel(
                BANKING_CHANNEL_ID,
                "금융앱 테스트",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "금융앱 알림 시뮬레이션"
                enableVibration(true)
                enableLights(true)
            }
            notificationManager.createNotificationChannel(bankingChannel)
        }
    }
    
    /**
     * 모든 테스트 알림을 푸시 알림으로 표시
     */
    fun showAllTestNotifications(notifications: List<IngestItem>) {
        Log.d(TAG, "Showing ${notifications.size} test notifications")
        notifications.forEachIndexed { index, notification ->
            showTestNotification(notification, index + 1000)
        }
        Log.d(TAG, "All test notifications displayed")
    }
    
    /**
     * 개별 테스트 알림 표시
     */
    private fun showTestNotification(notification: IngestItem, notificationId: Int) {
        Log.d(TAG, "Showing notification: ${notification.title} from ${notification.packageName}")
        val channelId = when (notification.packageName) {
            "com.kakao.talk" -> KAKAO_CHANNEL_ID
            "com.android.mms" -> SMS_CHANNEL_ID
            "com.coupang.mobile", "com.naver.shopping" -> SHOPPING_CHANNEL_ID
            "com.shinhancard.smartbank", "com.kbcard.cxh.appcard" -> BANKING_CHANNEL_ID
            else -> CHANNEL_ID
        }
        
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(notification.title)
            .setContentText(notification.content)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setWhen(notification.timestamp)
        
        // 앱별 아이콘 설정
        when (notification.packageName) {
            "com.kakao.talk" -> {
                builder.setColor(0xFFFFE812.toInt()) // 카카오톡 노란색
            }
            "com.android.mms" -> {
                builder.setColor(0xFF4CAF50.toInt()) // SMS 초록색
            }
            "com.coupang.mobile", "com.naver.shopping" -> {
                builder.setColor(0xFF2196F3.toInt()) // 쇼핑앱 파란색
            }
            "com.shinhancard.smartbank", "com.kbcard.cxh.appcard" -> {
                builder.setColor(0xFF9C27B0.toInt()) // 금융앱 보라색
            }
        }
        
        notificationManager.notify(notificationId, builder.build())
        Log.d(TAG, "Notification displayed with ID: $notificationId")
    }
    
    /**
     * 모든 테스트 알림 제거
     */
    fun clearAllTestNotifications() {
        notificationManager.cancelAll()
    }
}
