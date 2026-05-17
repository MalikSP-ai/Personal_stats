package com.personalstats.tracker.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "log_entries")
data class LogEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String,
    val timestamp: Long = System.currentTimeMillis(),
    val value: Float = 1f,
    val note: String? = null,
)
