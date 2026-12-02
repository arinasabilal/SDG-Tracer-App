// LOKASI FILE: app/src/main/java/com/example/apk/ui/ProgressScreen.kt
package com.example.apk.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.apk.data.Habit
import com.example.apk.data.HabitModule
import com.example.apk.ui.theme.LuBackground
import com.example.apk.ui.theme.LuLiveBg
import com.example.apk.ui.theme.LuLiveIcon
import com.example.apk.ui.theme.LuPrimary
import com.example.apk.ui.theme.LuSaveBg
import com.example.apk.ui.theme.LuSaveIcon
import com.example.apk.ui.theme.LuSurface
import com.example.apk.ui.theme.LuTaskBg
import com.example.apk.ui.theme.LuTaskIcon
import com.example.apk.ui.theme.LuTeal
import com.example.apk.ui.theme.LuTextDark
import com.example.apk.ui.theme.LuTextGray
import com.example.apk.ui.theme.LuTrack
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
const val PROGRESS_LOOKBACK_DAYS = 60

@Composable
fun ProgressScreen(
    habits: List<Habit>,
    history: Map<String, Set<String>>,
    done: Set<String>,
    todayKey: String
) {
    val mergedHistory = history.toMutableMap().apply {
        put(todayKey, done)
    }
    val orderedDays = mergedHistory.keys.sortedDescending()
    val totalHabits = habits.size.coerceAtLeast(1)

    var streak = 0
    for (day in orderedDays) {
        val count = mergedHistory[day]?.count { id -> habits.any { it.id == id } } ?: 0
        if (count > 0) streak++ else break
    }

    val recent7Days = orderedDays.take(7).reversed()
    val avgPercent = if (recent7Days.isEmpty()) {
        0
    } else {
        recent7Days.sumOf { day ->
            val c = mergedHistory[day]?.count { id -> habits.any { it.id == id } } ?: 0
            (c * 100) / totalHabits
        } / recent7Days.size
    }

    val totalPoints = mergedHistory.values.sumOf { set ->
        set.count { id -> habits.any { it.id == id } }
    } * 10

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LuBackground)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Text("Progres", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = LuTextDark)
        Spacer(Modifier.height(4.dp))
        Text("Pantau konsistensi kedisiplinanmu dari waktu ke waktu", fontSize = 14.sp, color = LuTextGray)
        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ProgressMetricCard(
                value = "$streak Hari",
                label = "Streak Aktif",
                accent = Color(0xFFD97706),
                modifier = Modifier.weight(1f)
            )
            ProgressMetricCard(
                value = "$avgPercent%",
                label = "Rata-rata 7H",
                accent = LuTeal,
                modifier = Modifier.weight(1f)
            )
            ProgressMetricCard(
                value = "$totalPoints",
                label = "Total Poin",
                accent = LuPrimary,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(18.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = LuSurface),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(Modifier.padding(18.dp)) {
                Text("Performa 7 Hari Terakhir", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = LuTextDark)
                Spacer(Modifier.height(4.dp))
                Text("Persentase penyelesaian misi harian", fontSize = 12.sp, color = LuTextGray)
                Spacer(Modifier.height(18.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    recent7Days.forEach { dayKey ->
                        val completed = mergedHistory[dayKey]?.count { id -> habits.any { it.id == id } } ?: 0
                        val ratio = (completed.toFloat() / totalHabits).coerceIn(0.06f, 1f)
                        val isToday = dayKey == todayKey

                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "${(completed * 100) / totalHabits}%",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isToday) LuPrimary else LuTextGray
                            )
                            Spacer(Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.65f)
                                    .fillMaxHeight(ratio * 0.78f)
                                    .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                    .background(
                                        if (isToday) {
                                            Brush.verticalGradient(listOf(LuPrimary, LuTeal))
                                        } else {
                                            Brush.verticalGradient(
                                                listOf(
                                                    LuTeal.copy(alpha = 0.45f),
                                                    LuTeal.copy(alpha = 0.25f)
                                                )
                                            )
                                        }
                                    )
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = shortDayAxisLabel(dayKey, todayKey),
                                fontSize = 11.sp,
                                fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                                color = if (isToday) LuPrimary else LuTextDark
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        Text("Konsistensi per Modul", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = LuTextDark)
        Spacer(Modifier.height(10.dp))

        HabitModule.entries.forEach { module ->
            val modHabits = habits.filter { it.module == module }
            val possible = (modHabits.size * recent7Days.size).coerceAtLeast(1)
            val achieved = recent7Days.sumOf { day ->
                val set = mergedHistory[day].orEmpty()
                modHabits.count { it.id in set }
            }
            val ratio = (achieved.toFloat() / possible).coerceIn(0f, 1f)
            val (title, fg) = when (module) {
                HabitModule.HEALTH -> "Up Live · Kesehatan" to LuLiveIcon
                HabitModule.SANITATION -> "Up Save · Hemat & Sanitasi" to LuSaveIcon
                HabitModule.EDUCATION -> "Up Task · Pendidikan" to LuTaskIcon
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = LuSurface),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = LuTextDark)
                        Text("${(ratio * 100).toInt()}%", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = fg)
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { ratio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = fg,
                        trackColor = LuTrack
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
        }

        Spacer(Modifier.height(10.dp))

        Text("Riwayat Aktivitas Harian", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = LuTextDark)
        Spacer(Modifier.height(10.dp))

        orderedDays.take(7).forEach { dayKey ->
            val doneSet = mergedHistory[dayKey].orEmpty()
            val validDoneCount = doneSet.count { id -> habits.any { it.id == id } }
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = LuSurface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = fullDayHeading(dayKey, todayKey),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = LuTextDark
                        )
                        Text(
                            text = "$validDoneCount/${habits.size} misi",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = LuTeal
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        HabitModule.entries.forEach { mod ->
                            val modItems = habits.filter { it.module == mod }
                            val count = modItems.count { it.id in doneSet }
                            val (bg, fg, label) = when (mod) {
                                HabitModule.HEALTH -> Triple(LuLiveBg, LuLiveIcon, "Live")
                                HabitModule.SANITATION -> Triple(LuSaveBg, LuSaveIcon, "Save")
                                HabitModule.EDUCATION -> Triple(LuTaskBg, LuTaskIcon, "Task")
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(bg)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "$label $count/${modItems.size}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = fg
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }

        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun ProgressMetricCard(
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = LuSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = accent)
            Spacer(Modifier.height(2.dp))
            Text(label, fontSize = 11.sp, color = LuTextGray, maxLines = 1)
        }
    }
}

private fun shortDayAxisLabel(key: String, todayKey: String): String {
    if (key == todayKey) return "Hari ini"
    val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val date = runCatching { fmt.parse(key) }.getOrNull() ?: return key.takeLast(2)
    return SimpleDateFormat("EEE", Locale.forLanguageTag("id-ID")).format(date)
}

private fun fullDayHeading(key: String, todayKey: String): String {
    if (key == todayKey) return "Hari ini"
    val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val cal = Calendar.getInstance()
    cal.add(Calendar.DAY_OF_YEAR, -1)
    if (key == fmt.format(cal.time)) return "Kemarin"
    val date = runCatching { fmt.parse(key) }.getOrNull() ?: return key
    return SimpleDateFormat("EEEE, d MMM yyyy", Locale.forLanguageTag("id-ID")).format(date)
}