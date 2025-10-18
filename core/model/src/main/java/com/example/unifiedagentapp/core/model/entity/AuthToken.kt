package com.example.unifiedagentapp.core.model.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

/**
 * 인증 토큰 엔티티
 * Google, OpenAI 등 외부 서비스 인증 토큰 관리
 */
@Entity(tableName = "auth_tokens")
@Serializable
data class AuthToken(
    @PrimaryKey
    val id: String,
    
    // 서비스 정보
    val service: String, // "google", "openai", "microsoft", "slack"
    val accountId: String, // 사용자 계정 ID
    val accountEmail: String? = null,
    
    // 토큰 정보
    val accessToken: String,
    val refreshToken: String? = null,
    val tokenType: String = "Bearer",
    val expiresAt: Long? = null,
    
    // 권한/스코프
    val scopes: String? = null, // JSON 형태의 권한 목록
    
    // 상태
    val isActive: Boolean = true,
    val lastUsed: Long? = null,
    
    // 메타데이터
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
