package com.example.unifiedagentapp.core.model.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

/**
 * 통합 데이터 수집 아이템
 * 알림, 이메일, OCR, 수동 입력 등 모든 데이터 소스를 통합
 */
@Entity(tableName = "ingest_items")
@Serializable
data class IngestItem(
    @PrimaryKey
    val id: String,
    
    // 데이터 소스 정보
    val source: String, // "notification", "gmail", "ocr", "manual"
    val sourceId: String, // 원본 데이터의 ID
    val packageName: String? = null, // 앱 패키지명 (알림의 경우)
    
    // 내용
    val title: String,
    val content: String,
    val rawData: String? = null, // 원본 데이터 JSON
    
    // 메타데이터
    val timestamp: Long,
    val hash: String, // 중복 방지용 해시
    
    // 처리 상태
    val processed: Boolean = false,
    val classified: Boolean = false,
    val confidence: Float = 0.0f,
    
    // AI 분석 결과
    val extractedEvents: String? = null, // JSON 형태의 추출된 이벤트들
    val extractedEntities: String? = null, // JSON 형태의 추출된 엔티티들
    val sentiment: String? = null, // 감정 분석 결과
    val priority: String? = null, // 우선순위
    
    // 사용자 피드백
    val userFeedback: String? = null,
    val userRating: Int? = null
)
