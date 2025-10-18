package com.example.unifiedagentapp.core.db.dao

import androidx.room.*
import com.example.unifiedagentapp.core.model.entity.AuthToken
import com.example.unifiedagentapp.core.model.entity.Event
import com.example.unifiedagentapp.core.model.entity.IngestItem
import kotlinx.coroutines.flow.Flow

/**
 * 통합 DAO
 * 모든 엔티티에 대한 데이터 접근을 통합
 */
@Dao
interface UnifiedDao {
    
    // ========== IngestItem ==========
    
    @Query("SELECT * FROM ingest_items ORDER BY timestamp DESC")
    fun getAllIngestItems(): Flow<List<IngestItem>>
    
    @Query("SELECT * FROM ingest_items WHERE source = :source ORDER BY timestamp DESC")
    fun getIngestItemsBySource(source: String): Flow<List<IngestItem>>
    
    @Query("SELECT * FROM ingest_items WHERE id = :id")
    suspend fun getIngestItemById(id: String): IngestItem?
    
    @Query("SELECT * FROM ingest_items WHERE hash = :hash")
    suspend fun getIngestItemByHash(hash: String): IngestItem?
    
    @Query("SELECT * FROM ingest_items WHERE processed = 0 ORDER BY timestamp ASC")
    fun getUnprocessedIngestItems(): Flow<List<IngestItem>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIngestItem(item: IngestItem)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIngestItems(items: List<IngestItem>)
    
    @Update
    suspend fun updateIngestItem(item: IngestItem)
    
    @Delete
    suspend fun deleteIngestItem(item: IngestItem)
    
    @Query("UPDATE ingest_items SET processed = :processed WHERE id = :id")
    suspend fun updateIngestItemProcessedStatus(id: String, processed: Boolean)
    
    // ========== Event ==========
    
    @Query("SELECT * FROM events ORDER BY startTime DESC")
    fun getAllEvents(): Flow<List<Event>>
    
    @Query("SELECT * FROM events WHERE id = :id")
    suspend fun getEventById(id: String): Event?
    
    @Query("SELECT * FROM events WHERE startTime >= :startTime AND startTime <= :endTime ORDER BY startTime ASC")
    fun getEventsByTimeRange(startTime: Long, endTime: Long): Flow<List<Event>>
    
    @Query("SELECT * FROM events WHERE eventType = :eventType ORDER BY startTime DESC")
    fun getEventsByType(eventType: String): Flow<List<Event>>
    
    @Query("SELECT * FROM events WHERE status = :status ORDER BY startTime ASC")
    fun getEventsByStatus(status: String): Flow<List<Event>>
    
    @Query("SELECT * FROM events WHERE startTime >= :currentTime ORDER BY startTime ASC")
    fun getUpcomingEvents(currentTime: Long = System.currentTimeMillis()): Flow<List<Event>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: Event)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvents(events: List<Event>)
    
    @Update
    suspend fun updateEvent(event: Event)
    
    @Delete
    suspend fun deleteEvent(event: Event)
    
    @Query("UPDATE events SET status = :status WHERE id = :id")
    suspend fun updateEventStatus(id: String, status: String)
    
    // ========== AuthToken ==========
    
    @Query("SELECT * FROM auth_tokens WHERE service = :service AND isActive = 1")
    suspend fun getActiveAuthToken(service: String): AuthToken?
    
    @Query("SELECT * FROM auth_tokens WHERE service = :service AND accountId = :accountId")
    suspend fun getAuthToken(service: String, accountId: String): AuthToken?
    
    @Query("SELECT * FROM auth_tokens WHERE isActive = 1")
    fun getActiveAuthTokens(): Flow<List<AuthToken>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuthToken(token: AuthToken)
    
    @Update
    suspend fun updateAuthToken(token: AuthToken)
    
    @Delete
    suspend fun deleteAuthToken(token: AuthToken)
    
    @Query("UPDATE auth_tokens SET isActive = 0 WHERE service = :service AND accountId = :accountId")
    suspend fun deactivateAuthToken(service: String, accountId: String)
    
    // ========== Search ==========
    
    @Query("""
        SELECT * FROM ingest_items 
        WHERE title LIKE '%' || :query || '%' 
           OR content LIKE '%' || :query || '%'
        ORDER BY timestamp DESC
    """)
    suspend fun searchIngestItems(query: String): List<IngestItem>
    
    @Query("""
        SELECT * FROM events 
        WHERE title LIKE '%' || :query || '%' 
           OR description LIKE '%' || :query || '%'
        ORDER BY startTime DESC
    """)
    suspend fun searchEvents(query: String): List<Event>
    
    // ========== Statistics ==========
    
    @Query("SELECT COUNT(*) FROM ingest_items")
    suspend fun getIngestItemCount(): Int
    
    @Query("SELECT COUNT(*) FROM ingest_items WHERE source = :source")
    suspend fun getIngestItemCountBySource(source: String): Int
    
    @Query("SELECT COUNT(*) FROM events")
    suspend fun getEventCount(): Int
    
    @Query("SELECT COUNT(*) FROM events WHERE startTime >= :currentTime")
    suspend fun getUpcomingEventCount(currentTime: Long = System.currentTimeMillis()): Int
    
    @Query("SELECT source, COUNT(*) as count FROM ingest_items GROUP BY source")
    suspend fun getIngestItemCountBySource(): List<SourceCount>
    
    @Query("SELECT eventType, COUNT(*) as count FROM events GROUP BY eventType")
    suspend fun getEventCountByType(): List<TypeCount>
    
    // ========== Data Classes for Statistics ==========
    
    data class SourceCount(
        val source: String,
        val count: Int
    )
    
    data class TypeCount(
        val eventType: String,
        val count: Int
    )
}
