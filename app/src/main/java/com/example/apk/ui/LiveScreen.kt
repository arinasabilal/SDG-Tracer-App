// LOKASI FILE: app/src/main/java/com/example/apk/ui/LiveScreen.kt
package com.example.apk.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.apk.data.HabitRepository
import com.example.apk.data.LiveStore
import com.example.apk.data.SleepPlan
import com.example.apk.ui.theme.LuBackground
import com.example.apk.ui.theme.LuBorder
import com.example.apk.ui.theme.LuLiveBg
import com.example.apk.ui.theme.LuLiveIcon
import com.example.apk.ui.theme.LuPrimary
import com.example.apk.ui.theme.LuSurface
import com.example.apk.ui.theme.LuTextDark
import com.example.apk.ui.theme.LuTextGray
import com.example.apk.ui.theme.LuTrack
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Locale

@Composable
fun LiveScreen(
    done: Set<String>,
    todayKey: String,
    onOpenWater: () -> Unit,
    onBack: () -> Unit
) {
    var sleepPlan by remember { mutableStateOf(SleepPlan.DEFAULT) }
    var glasses by remember(todayKey) { mutableIntStateOf(0) }
    var meals by remember(todayKey) { mutableStateOf<Set<String>>(emptySet()) }
    var sleepBed by remember(todayKey) { mutableStateOf(false) }
    var sleepWake by remember(todayKey) { mutableStateOf(false) }

    DisposableEffect(todayKey) {
        val l1 = LiveStore.observeSleep { sleepPlan = it }
        val l2 = LiveStore.observeDay(todayKey) { m, bed, wake ->
            meals = m
            sleepBed = bed
            sleepWake = wake
        }
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        val l3 = uid?.let {
            FirebaseFirestore.getInstance()
                .collection("users").document(it)
                .collection("days").document(todayKey)
                .addSnapshotListener { snap, _ ->
                    if (snap != null) {
                        glasses = (snap.getLong("waterGlasses") ?: 0L).toInt()
                    }
                }
        }
        onDispose {
            l1?.remove()
            l2?.remove()
            l3?.remove()
        }
    }

    val waterDone = "water" in done || glasses >= 8
    val sleepDone = "sleep" in done
    val mealDone = "meal" in done
    val completedCount = listOf(waterDone, sleepDone, mealDone).count { it }

    val durationMinutes = ((sleepPlan.wakeMinutes - sleepPlan.bedMinutes) + 1440) % 1440
    val durHours = durationMinutes / 60
    val durMins = durationMinutes % 60

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LuBackground)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Row(
            modifier = Modifier.padding(top = 8.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = LuTextDark)
            }
            Spacer(Modifier.width(4.dp))
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(LuLiveBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Favorite, contentDescription = null, tint = LuLiveIcon)
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text("Up Live", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = LuTextDark)
                Text("Kesehatan & Kebugaran · SDG 3", fontSize = 12.sp, color = LuTextGray)
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = LuSurface),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(Modifier.padding(18.dp)) {
                Text("Progres Up Live hari ini", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = LuLiveIcon)
                Spacer(Modifier.height(4.dp))
                Text(
                    "$completedCount dari 3 target sehat tercapai",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = LuTextDark
                )
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { completedCount / 3f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = LuLiveIcon,
                    trackColor = LuTrack
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpenWater),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = LuSurface),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFFE0F2FE)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("💧", fontSize = 22.sp)
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text("Minum Air Putih", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = LuTextDark)
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "$glasses / 8 gelas (${glasses * 250} ml)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF0284C7)
                    )
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { (glasses / 8f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = Color(0xFF0284C7),
                        trackColor = LuTrack
                    )
                }
                Spacer(Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = LuTextGray)
            }
        }

        Spacer(Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = LuSurface),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Target Jam Tidur", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = LuTextDark)
                        Text(
                            text = "Durasi: $durHours jam ${if (durMins > 0) "$durMins menit" else ""}",
                            fontSize = 12.sp,
                            color = LuTextGray
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(LuLiveBg)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (durHours >= 7) "Ideal" else "Kurang",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = LuLiveIcon
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TimeAdjustBox(
                        label = "Tidur Malam",
                        timeText = formatMinutesToClock(sleepPlan.bedMinutes),
                        onMinus = {
                            val next = (sleepPlan.bedMinutes - 30 + 1440) % 1440
                            LiveStore.saveSleep(sleepPlan.copy(bedMinutes = next))
                        },
                        onPlus = {
                            val next = (sleepPlan.bedMinutes + 30) % 1440
                            LiveStore.saveSleep(sleepPlan.copy(bedMinutes = next))
                        },
                        modifier = Modifier.weight(1f)
                    )
                    TimeAdjustBox(
                        label = "Bangun Pagi",
                        timeText = formatMinutesToClock(sleepPlan.wakeMinutes),
                        onMinus = {
                            val next = (sleepPlan.wakeMinutes - 30 + 1440) % 1440
                            LiveStore.saveSleep(sleepPlan.copy(wakeMinutes = next))
                        },
                        onPlus = {
                            val next = (sleepPlan.wakeMinutes + 30) % 1440
                            LiveStore.saveSleep(sleepPlan.copy(wakeMinutes = next))
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = Color(0xFFF1F5F9))
                Spacer(Modifier.height(6.dp))

                LiveHabitRow(
                    title = "Tidur Sebelum ${formatMinutesToClock(sleepPlan.bedMinutes)}",
                    subtitle = "Persiapan istirahat malam",
                    checked = sleepBed,
                    onToggle = {
                        val nextBed = !sleepBed
                        LiveStore.setSleepFlag(todayKey, "sleepBed", nextBed)
                        HabitRepository.setDone(todayKey, "sleep", nextBed && sleepWake)
                    }
                )
                LiveHabitRow(
                    title = "Bangun Tepat Waktu (${formatMinutesToClock(sleepPlan.wakeMinutes)})",
                    subtitle = "Disiplin bangun pagi",
                    checked = sleepWake,
                    onToggle = {
                        val nextWake = !sleepWake
                        LiveStore.setSleepFlag(todayKey, "sleepWake", nextWake)
                        HabitRepository.setDone(todayKey, "sleep", sleepBed && nextWake)
                    }
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Text("Pola Makan Teratur", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = LuTextDark)
        Spacer(Modifier.height(8.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = LuSurface),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(Modifier.padding(12.dp)) {
                val mealList = listOf(
                    "sarapan" to "Sarapan Pagi (06.00 – 09.00)",
                    "siang" to "Makan Siang (12.00 – 14.00)",
                    "malam" to "Makan Malam (18.00 – 20.30)"
                )
                mealList.forEachIndexed { idx, (key, label) ->
                    val checked = key in meals
                    LiveHabitRow(
                        title = label,
                        subtitle = if (checked) "Tercatat selesai" else "Ketuk untuk menandai",
                        checked = checked,
                        onToggle = {
                            val nextOn = !checked
                            LiveStore.setMeal(todayKey, key, nextOn)
                            val updatedMeals = if (nextOn) meals + key else meals - key
                            HabitRepository.setDone(todayKey, "meal", updatedMeals.size >= 3)
                        }
                    )
                    if (idx < mealList.lastIndex) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp), color = Color(0xFFF1F5F9))
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun TimeAdjustBox(
    label: String,
    timeText: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFF8FAFC))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, fontSize = 11.sp, color = LuTextGray)
        Spacer(Modifier.height(4.dp))
        Text(timeText, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = LuTextDark)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = onMinus,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.height(32.dp)
            ) {
                Text("-30m", fontSize = 11.sp, color = LuPrimary)
            }
            OutlinedButton(
                onClick = onPlus,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.height(32.dp)
            ) {
                Text("+30m", fontSize = 11.sp, color = LuPrimary)
            }
        }
    }
}

@Composable
private fun LiveHabitRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onToggle: () -> Unit
) {
    val fill by animateColorAsState(if (checked) LuLiveIcon else Color.Transparent, label = "liveCheck")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onToggle)
            .padding(horizontal = 6.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(fill)
                .border(2.dp, if (checked) LuLiveIcon else LuBorder, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (checked) {
                Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (checked) LuTextGray else LuTextDark,
                textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None
            )
            Text(text = subtitle, fontSize = 12.sp, color = LuTextGray)
        }
    }
}

private fun formatMinutesToClock(totalMinutes: Int): String {
    val h = (totalMinutes / 60) % 24
    val m = totalMinutes % 60
    return String.format(Locale.US, "%02d:%02d", h, m)
}