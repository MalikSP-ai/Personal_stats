package com.personalstats.tracker.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LogDao {

    @Insert
    suspend fun insert(entry: LogEntry)

    @Query("SELECT * FROM log_entries ORDER BY timestamp DESC")
    fun getAllEntries(): Flow<List<LogEntry>>

    @Query("""
        SELECT * FROM log_entries
        WHERE category = :category
        ORDER BY timestamp DESC
    """)
    fun getEntriesForCategory(category: String): Flow<List<LogEntry>>

    @Query("""
        SELECT * FROM log_entries
        WHERE category = :category
          AND timestamp >= :startOfDay
          AND timestamp < :endOfDay
        ORDER BY timestamp DESC
    """)
    fun getTodayEntries(
        category: String,
        startOfDay: Long,
        endOfDay: Long,
    ): Flow<List<LogEntry>>

    @Query("DELETE FROM log_entries WHERE id = :id")
    suspend fun delete(id: Long)
}
