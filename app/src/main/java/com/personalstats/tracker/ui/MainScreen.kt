package com.personalstats.tracker.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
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
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun MainScreen(vm: TrackerViewModel) {
    val entries by vm.allEntries.collectAsState()
    var showWaterDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = "I dag",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 4.dp),
        )
        Text(
            text = SimpleDateFormat("EEEE d. MMMM", Locale("da")).format(Date()),
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(8.dp))

        // Toilet
        CategoryCard(
            category = Category.TOILET,
            color = ToiletColor,
            label = "Toilet",
            emoji = "🚽",
            valueText = "${vm.todayCount(entries, Category.TOILET)} gange",
            lastTime = vm.lastTime(entries, Category.TOILET),
            onLog = { vm.log(Category.TOILET) },
        )

        // Water
        CategoryCard(
            category = Category.WATER,
            color = WaterColor,
            label = "Vand",
            emoji = "💧",
            valueText = formatWater(vm.todayTotal(entries, Category.WATER)),
            lastTime = vm.lastTime(entries, Category.WATER),
            onLog = { showWaterDialog = true },
        )

        // Nicotine gum
        CategoryCard(
            category = Category.NICOTINE_GUM,
            color = GumColor,
            label = "Nikotintyggegummi",
            emoji = "🟢",
            valueText = "${vm.todayCount(entries, Category.NICOTINE_GUM)} stk",
            lastTime = vm.lastTime(entries, Category.NICOTINE_GUM),
            onLog = { vm.log(Category.NICOTINE_GUM) },
        )
    }

    if (showWaterDialog) {
        WaterDialog(
            onDismiss = { showWaterDialog = false },
            onConfirm = { dl ->
                vm.log(Category.WATER, dl)
                showWaterDialog = false
            },
        )
    }
}

@Composable
fun CategoryCard(
    category: Category,
    color: Color,
    label: String,
    emoji: String,
    valueText: String,
    lastTime: Long?,
    onLog: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.12f)),
        elevation = CardDefaults.cardElevation(2.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(emoji, fontSize = 24.sp)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = label,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = color,
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = valueText,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = color,
                )
                if (lastTime != null) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Sidst: ${formatTime(lastTime)}",
                        fontSize = 13.sp,
                        color = color.copy(alpha = 0.7f),
                    )
                }
            }
            FloatingActionButton(
                onClick = onLog,
                containerColor = color,
                contentColor = Color.White,
                modifier = Modifier.size(56.dp),
            ) {
                Icon(Icons.Default.Add, contentDescription = "Log $label")
            }
        }
    }
}

@Composable
fun WaterDialog(onDismiss: () -> Unit, onConfirm: (Float) -> Unit) {
    val options = listOf(2f to "2 dl (glas)", 3f to "3 dl", 5f to "5 dl (flaske)", 10f to "1 liter")
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Hvor meget vand?") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                options.forEach { (value, label) ->
                    OutlinedButton(
                        onClick = { onConfirm(value) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(label)
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuller") }
        },
    )
}

fun formatTime(millis: Long): String =
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(millis))

fun formatWater(dl: Float): String = when {
    dl == 0f -> "0 dl"
    dl >= 10f -> "${"%.1f".format(dl / 10f)} L"
    else -> "${"%.0f".format(dl)} dl"
}

fun formatEntry(entry: LogEntry): String {
    val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(entry.timestamp))
    val cat = Category.fromKey(entry.category)
    return if (cat == Category.WATER) "$time — ${formatWater(entry.value)}"
    else time
}
