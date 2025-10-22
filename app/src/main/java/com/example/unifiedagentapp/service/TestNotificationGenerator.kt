package com.example.unifiedagentapp.service

import android.content.Context
import android.util.Log
import com.example.unifiedagentapp.core.db.UnifiedDatabase
import com.example.unifiedagentapp.core.model.entity.IngestItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.*

/**
 * 테스트용 알림 생성기
 * 개발 및 테스트를 위한 가짜 알림 생성
 */
class TestNotificationGenerator(
    private val context: Context,
    private val database: UnifiedDatabase
) {
    
    private val scope = CoroutineScope(Dispatchers.IO)
    private val notificationManager = TestNotificationManager(context)
    
    companion object {
        private const val TAG = "TestNotificationGenerator"
    }
    
    /**
     * 테스트 알림 생성
     */
    fun generateTestNotifications() {
        scope.launch {
            try {
                val testNotifications = createTestNotifications()
                database.unifiedDao().insertIngestItems(testNotifications)
                Log.d(TAG, "Generated ${testNotifications.size} test notifications")
            } catch (e: Exception) {
                Log.e(TAG, "Error generating test notifications", e)
            }
        }
    }
    
    /**
     * 테스트 알림 생성 (동기 버전)
     */
    suspend fun generateTestNotificationsSync() {
        try {
            Log.d(TAG, "Starting test notification generation...")
            val testNotifications = createTestNotifications()
            Log.d(TAG, "Created ${testNotifications.size} test notifications")
            
            // 데이터베이스에 저장
            database.unifiedDao().insertIngestItems(testNotifications)
            Log.d(TAG, "Successfully inserted ${testNotifications.size} test notifications to database")
            
            // 실제 푸시 알림으로 표시
            Log.d(TAG, "Showing test notifications as push notifications...")
            notificationManager.showAllTestNotifications(testNotifications)
            Log.d(TAG, "All test notifications displayed as push notifications")
            
            // 확인을 위해 데이터베이스에서 읽어보기
            val allNotificationsFlow = database.unifiedDao().getAllIngestItems()
            var allNotifications: List<com.example.unifiedagentapp.core.model.entity.IngestItem> = emptyList()
            allNotificationsFlow.collect { allNotifications = it }
            Log.d(TAG, "Total notifications in database: ${allNotifications.size}")
            
        } catch (e: Exception) {
            Log.e(TAG, "Error generating test notifications", e)
            throw e // 에러를 다시 던져서 UI에서 처리할 수 있도록
        }
    }
    
    /**
     * 테스트 알림 데이터 생성
     */
    private fun createTestNotifications(): List<IngestItem> {
        val currentTime = System.currentTimeMillis()
        val notifications = mutableListOf<IngestItem>()
        
        // 카카오톡 테스트 알림
        notifications.addAll(createKakaoTalkNotifications(currentTime))
        
        // SMS 테스트 알림
        notifications.addAll(createSMSNotifications(currentTime))
        
        // 쇼핑앱 테스트 알림
        notifications.addAll(createShoppingNotifications(currentTime))
        
        // 금융앱 테스트 알림
        notifications.addAll(createBankingNotifications(currentTime))
        
        return notifications
    }
    
    private fun createKakaoTalkNotifications(baseTime: Long): List<IngestItem> {
        return listOf(
            IngestItem(
                id = UUID.randomUUID().toString(),
                title = "김철수",
                content = "내일 오후 2시에 회의실에서 프로젝트 미팅 있어요",
                source = "notification",
                sourceId = "kakao_${baseTime - 300000}",
                packageName = "com.kakao.talk",
                timestamp = baseTime - 300000, // 5분 전
                hash = "kakao_${baseTime - 300000}".hashCode().toString()
            ),
            IngestItem(
                id = UUID.randomUUID().toString(),
                title = "팀 프로젝트",
                content = "다음 주 월요일 오전 10시에 발표 준비해주세요",
                source = "notification",
                sourceId = "kakao_${baseTime - 600000}",
                packageName = "com.kakao.talk",
                timestamp = baseTime - 600000, // 10분 전
                hash = "kakao_${baseTime - 600000}".hashCode().toString()
            ),
            IngestItem(
                id = UUID.randomUUID().toString(),
                title = "이영희",
                content = "12월 25일 크리스마스 파티에 오실 수 있나요?",
                source = "notification",
                sourceId = "kakao_${baseTime - 900000}",
                packageName = "com.kakao.talk",
                timestamp = baseTime - 900000, // 15분 전
                hash = "kakao_${baseTime - 900000}".hashCode().toString()
            )
        )
    }
    
    private fun createSMSNotifications(baseTime: Long): List<IngestItem> {
        return listOf(
            IngestItem(
                id = UUID.randomUUID().toString(),
                title = "은행 알림",
                content = "12월 20일 오후 3시에 예금 만료 예정입니다",
                source = "notification",
                sourceId = "sms_${baseTime - 1200000}",
                packageName = "com.android.mms",
                timestamp = baseTime - 1200000, // 20분 전
                hash = "sms_${baseTime - 1200000}".hashCode().toString()
            ),
            IngestItem(
                id = UUID.randomUUID().toString(),
                title = "병원 예약",
                content = "내일 오전 11시에 정기 검진 예약이 있습니다",
                source = "notification",
                sourceId = "sms_${baseTime - 1500000}",
                packageName = "com.android.mms",
                timestamp = baseTime - 1500000, // 25분 전
                hash = "sms_${baseTime - 1500000}".hashCode().toString()
            )
        )
    }
    
    private fun createShoppingNotifications(baseTime: Long): List<IngestItem> {
        return listOf(
            IngestItem(
                id = UUID.randomUUID().toString(),
                title = "쿠팡",
                content = "주문하신 상품이 내일 오후 2-4시에 배송 예정입니다",
                source = "notification",
                sourceId = "coupang_${baseTime - 1800000}",
                packageName = "com.coupang.mobile",
                timestamp = baseTime - 1800000, // 30분 전
                hash = "coupang_${baseTime - 1800000}".hashCode().toString()
            ),
            IngestItem(
                id = UUID.randomUUID().toString(),
                title = "네이버쇼핑",
                content = "12월 24일까지 특가 세일이 진행됩니다",
                source = "notification",
                sourceId = "naver_${baseTime - 2100000}",
                packageName = "com.naver.shopping",
                timestamp = baseTime - 2100000, // 35분 전
                hash = "naver_${baseTime - 2100000}".hashCode().toString()
            )
        )
    }
    
    private fun createBankingNotifications(baseTime: Long): List<IngestItem> {
        return listOf(
            IngestItem(
                id = UUID.randomUUID().toString(),
                title = "신한은행",
                content = "12월 31일까지 연말정산 서류 제출 기간입니다",
                source = "notification",
                sourceId = "shinhan_${baseTime - 2400000}",
                packageName = "com.shinhancard.smartbank",
                timestamp = baseTime - 2400000, // 40분 전
                hash = "shinhan_${baseTime - 2400000}".hashCode().toString()
            ),
            IngestItem(
                id = UUID.randomUUID().toString(),
                title = "KB국민은행",
                content = "내일 오전 9시에 대출 상담 예약이 있습니다",
                source = "notification",
                sourceId = "kb_${baseTime - 2700000}",
                packageName = "com.kbcard.cxh.appcard",
                timestamp = baseTime - 2700000, // 45분 전
                hash = "kb_${baseTime - 2700000}".hashCode().toString()
            )
        )
    }
}
