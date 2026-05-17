package com.personalstats.tracker.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.personalstats.tracker.TrackerViewModel
import com.personalstats.tracker.data.Category
import com.personalstats.tracker.data.LogEntry
import com.personalstats.tracker.ui.theme.GumColor
import com.personalstats.tracker.ui.theme.ToiletColor
import com.personalstats.tracker.ui.theme.WaterColor
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HistoryScreen(vm: TrackerViewModel) {
    val entries by vm.allEntries.collectAsState()
    val tabs = Category.entries
    val pagerState = rememberPagerState(pageCount = { tabs.size })
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = pagerState.currentPage) {
            tabs.forEachIndexed { index, category ->
                Tab(
                    selected = pagerState.currentPage == index,
                    onClick = { scope.launch { pagerState.animateScrollToPage(index) } },
                    text = { Text(category.displayName, maxLines = 1) },
                )
            }
        }

        HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
            CategoryHistory(
                category = tabs[page],
                entries = entries.filter { it.category == tabs[page].key },
                onDelete = { vm.delete(it) },
            )
        }
    }
}

@Composable
fun CategoryHistory(category: Category, entries: List<LogEntry>, onDelete: (Long) -> Unit) {
    val color = when (category) {
        Category.TOILET -> ToiletColor
        Category.WATER -> WaterColor
        Category.NICOTINE_GUM -> GumColor
    }

    val grouped = entries.groupBy { dayLabel(it.timestamp) }

    if (entries.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Ingen registreringer endnu", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        grouped.forEach { (day, dayEntries) ->
            stickyHeader(key = day) {
                Surface(
                    color = MaterialTheme.colorScheme.background,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column {
                        Text(
                            text = day,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = color,
                            modifier = Modifier.padding(vertical = 8.dp),
                        )
                        HorizontalDivider()
                    }
                }
            }
            items(dayEntries, key = { it.id }) { entry ->
                EntryRow(entry = entry, color = color, onDelete = { onDelete(entry.id) })
            }
        }
    }
}

@Composable
fun EntryRow(entry: LogEntry, color: Color, onDelete: () -> Unit) {
    var showConfirm by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = formatEntry(entry),
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onSurface,
        )
        IconButton(onClick = { showConfirm = true }) {
            Icon(Icons.Default.Delete, contentDescription = "Slet", tint = color.copy(alpha = 0.5f))
        }
    }

    if (showConfirm) {
        AlertDialog(
            onDismissRequest = { showConfirm = false },
            title = { Text("Slet registrering?") },
            text = { Text(formatEntry(entry)) },
            confirmButton = {
                TextButton(onClick = { onDelete(); showConfirm = false }) { Text("Slet") }
            },
            dismissButton = {
                TextButton(onClick = { showConfirm = false }) { Text("Annuller") }
            },
        )
    }
}

fun dayLabel(millis: Long): String {
    val cal = Calendar.getInstance()
    val today = Calendar.getInstance()
    cal.timeInMillis = millis
    return when {
        isSameDay(cal, today) -> "I dag"
        isYesterday(cal, today) -> "I går"
        else -> SimpleDateFormat("EEEE d. MMMM yyyy", Locale("da")).format(Date(millis))
            .replaceFirstChar { it.uppercase() }
    }
}

fun isSameDay(a: Calendar, b: Calendar) =
    a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
        a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)

fun isYesterday(a: Calendar, today: Calendar): Boolean {
    val yesterday = today.clone() as Calendar
    yesterday.add(Calendar.DAY_OF_YEAR, -1)
    return isSameDay(a, yesterday)
}
