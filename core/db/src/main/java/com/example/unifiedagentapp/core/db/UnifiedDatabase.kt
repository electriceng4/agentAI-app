package com.example.unifiedagentapp.core.db

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import android.content.Context
import com.example.unifiedagentapp.core.model.entity.AuthToken
import com.example.unifiedagentapp.core.model.entity.Event
import com.example.unifiedagentapp.core.model.entity.IngestItem
import com.example.unifiedagentapp.core.db.dao.UnifiedDao
import com.example.unifiedagentapp.core.db.converter.Converters

/**
 * 통합 데이터베이스
 * 모든 데이터 소스를 통합하여 관리
 */
@Database(
    entities = [
        IngestItem::class,
        Event::class,
        AuthToken::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class UnifiedDatabase : RoomDatabase() {
    
    abstract fun unifiedDao(): UnifiedDao
    
    companion object {
        @Volatile
        private var INSTANCE: UnifiedDatabase? = null
        
        fun getDatabase(context: Context): UnifiedDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    UnifiedDatabase::class.java,
                    "unified_agent.db"
                )
                .addCallback(object : RoomDatabase.Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        android.util.Log.d("UnifiedDatabase", "Database created successfully")
                        
                        // FTS5 테이블 생성 (에뮬레이터 호환성을 위해 조건부 생성)
                        try {
                            createFtsTables(db)
                            android.util.Log.d("UnifiedDatabase", "FTS5 tables created successfully")
                        } catch (e: Exception) {
                            android.util.Log.w("UnifiedDatabase", "FTS5 tables creation failed, continuing without FTS5", e)
                        }
                    }
                })
                .fallbackToDestructiveMigration() // 개발 초기만
                .build()
                INSTANCE = instance
                instance
            }
        }
        
        fun build(context: Context): UnifiedDatabase {
            return getDatabase(context)
        }
        
        private fun createFtsTables(db: SupportSQLiteDatabase) {
            // IngestItem FTS5 테이블
            db.execSQL("""
                CREATE VIRTUAL TABLE IF NOT EXISTS ingest_items_fts
                USING fts5(
                    id UNINDEXED,
                    title,
                    content,
                    source UNINDEXED,
                    content='ingest_items',
                    content_rowid='rowid',
                    tokenize='unicode61 remove_diacritics 2'
                )
            """)
            
            // Event FTS5 테이블
            db.execSQL("""
                CREATE VIRTUAL TABLE IF NOT EXISTS events_fts
                USING fts5(
                    id UNINDEXED,
                    title,
                    description,
                    eventType UNINDEXED,
                    content='events',
                    content_rowid='rowid',
                    tokenize='unicode61 remove_diacritics 2'
                )
            """)
            
            // FTS5 트리거 생성
            createFtsTriggers(db)
        }
        
        private fun createFtsTriggers(db: SupportSQLiteDatabase) {
            // IngestItem FTS5 트리거
            db.execSQL("""
                CREATE TRIGGER IF NOT EXISTS ingest_items_ai AFTER INSERT ON ingest_items BEGIN
                    INSERT INTO ingest_items_fts(rowid, id, title, content, source)
                    VALUES (new.rowid, new.id, new.title, new.content, new.source);
                END
            """)
            
            db.execSQL("""
                CREATE TRIGGER IF NOT EXISTS ingest_items_ad AFTER DELETE ON ingest_items BEGIN
                    INSERT INTO ingest_items_fts(ingest_items_fts, rowid, id, title, content, source)
                    VALUES('delete', old.rowid, old.id, old.title, old.content, old.source);
                END
            """)
            
            db.execSQL("""
                CREATE TRIGGER IF NOT EXISTS ingest_items_au AFTER UPDATE ON ingest_items BEGIN
                    INSERT INTO ingest_items_fts(ingest_items_fts, rowid, id, title, content, source)
                    VALUES('delete', old.rowid, old.id, old.title, old.content, old.source);
                    INSERT INTO ingest_items_fts(rowid, id, title, content, source)
                    VALUES (new.rowid, new.id, new.title, new.content, new.source);
                END
            """)
            
            // Event FTS5 트리거
            db.execSQL("""
                CREATE TRIGGER IF NOT EXISTS events_ai AFTER INSERT ON events BEGIN
                    INSERT INTO events_fts(rowid, id, title, description, eventType)
                    VALUES (new.rowid, new.id, new.title, new.description, new.eventType);
                END
            """)
            
            db.execSQL("""
                CREATE TRIGGER IF NOT EXISTS events_ad AFTER DELETE ON events BEGIN
                    INSERT INTO events_fts(events_fts, rowid, id, title, description, eventType)
                    VALUES('delete', old.rowid, old.id, old.title, old.description, old.eventType);
                END
            """)
            
            db.execSQL("""
                CREATE TRIGGER IF NOT EXISTS events_au AFTER UPDATE ON events BEGIN
                    INSERT INTO events_fts(events_fts, rowid, id, title, description, eventType)
                    VALUES('delete', old.rowid, old.id, old.title, old.description, old.eventType);
                    INSERT INTO events_fts(rowid, id, title, description, eventType)
                    VALUES (new.rowid, new.id, new.title, new.description, new.eventType);
                END
            """)
        }
    }
}
