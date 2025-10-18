package com.example.unifiedagentapp.core.model.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

/**
 * 통합 이벤트/일정 엔티티
 * 알림에서 추출된 일정, 이메일에서 추출된 회의, 수동 입력 등 모든 이벤트 통합
 */
@Entity(tableName = "events")
@Serializable
data class Event(
    @PrimaryKey
    val id: String,
    
    // 기본 정보
    val title: String,
    val description: String? = null,
    
    // 시간 정보
    val startTime: Long,
    val endTime: Long? = null,
    val allDay: Boolean = false,
    val timezone: String? = null,
    
    // 위치 정보
    val location: String? = null,
    val locationDetails: String? = null, // 주소, 좌표 등 상세 정보
    
    // 참석자 정보
    val attendees: String? = null, // JSON 형태의 참석자 목록
    val organizer: String? = null,
    
    // 이벤트 분류
    val eventType: String, // "meeting", "deadline", "class", "exam", "action", "reminder"
    val category: String? = null, // "work", "personal", "study", "health"
    val priority: String? = null, // "high", "medium", "low"
    
    // 소스 정보
    val sourceIngestItemId: String? = null, // 추출된 원본 IngestItem ID
    val sourceType: String, // "notification", "gmail", "manual", "ai_generated"
    
    // AI 분석 결과
    val confidence: Float = 0.0f, // AI 분석 신뢰도
    val extractedEntities: String? = null, // JSON 형태의 추출된 엔티티들
    val aiAnalysis: String? = null, // AI 분석 결과 JSON
    
    // 상태 관리
    val status: String = "active", // "active", "completed", "cancelled", "postponed"
    val reminderSet: Boolean = false,
    val reminderTime: Long? = null,
    
    // 사용자 피드백
    val userFeedback: String? = null,
    val userRating: Int? = null,
    val userModified: Boolean = false,
    
    // 메타데이터
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
