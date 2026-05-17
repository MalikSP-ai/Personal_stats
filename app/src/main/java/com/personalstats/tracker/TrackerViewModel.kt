package com.personalstats.tracker

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.personalstats.tracker.data.AppDatabase
import com.personalstats.tracker.data.Category
import com.personalstats.tracker.data.LogEntry
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

class TrackerViewModel(app: Application) : AndroidViewModel(app) {

    private val dao = AppDatabase.get(app).logDao()

    val allEntries: StateFlow<List<LogEntry>> = dao.getAllEntries()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun todayRange(): Pair<Long, Long> {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val start = cal.timeInMillis
        cal.add(Calendar.DAY_OF_MONTH, 1)
        return start to cal.timeInMillis
    }

    fun log(category: Category, value: Float = 1f) {
        viewModelScope.launch {
            dao.insert(LogEntry(category = category.key, value = value))
        }
    }

    fun delete(id: Long) {
        viewModelScope.launch { dao.delete(id) }
    }

    fun todayEntries(entries: List<LogEntry>): List<LogEntry> {
        val (start, end) = todayRange()
        return entries.filter { it.timestamp in start until end }
    }

    fun todayCount(entries: List<LogEntry>, category: Category): Int =
        todayEntries(entries).count { it.category == category.key }

    fun todayTotal(entries: List<LogEntry>, category: Category): Float =
        todayEntries(entries).filter { it.category == category.key }.sumOf { it.value.toDouble() }.toFloat()

    fun lastTime(entries: List<LogEntry>, category: Category): Long? =
        entries.filter { it.category == category.key }.maxOfOrNull { it.timestamp }
}
