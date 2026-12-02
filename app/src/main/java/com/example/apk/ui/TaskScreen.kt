// LOKASI FILE: app/src/main/java/com/example/apk/ui/TaskScreen.kt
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.apk.data.FocusSettings
import com.example.apk.data.HabitRepository
import com.example.apk.data.TaskItem
import com.example.apk.data.TaskRepository
import com.example.apk.ui.theme.LuBackground
import com.example.apk.ui.theme.LuBorder
import com.example.apk.ui.theme.LuPrimary
import com.example.apk.ui.theme.LuSurface
import com.example.apk.ui.theme.LuTaskBg
import com.example.apk.ui.theme.LuTaskIcon
import com.example.apk.ui.theme.LuTextDark
import com.example.apk.ui.theme.LuTextGray
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun TaskScreen(
    done: Set<String>,
    todayKey: String,
    onBack: () -> Unit
) {
    var tasks by remember { mutableStateOf<List<TaskItem>>(emptyList()) }
    var focusMinutesToday by remember(todayKey) { mutableIntStateOf(0) }
    var focusSessionsToday by remember(todayKey) { mutableIntStateOf(0) }
    var showAddTask by remember { mutableStateOf(false) }

    DisposableEffect(todayKey) {
        val l1 = TaskRepository.observeTasks { list ->
            tasks = list.sortedWith(compareBy<TaskItem> { it.done }.thenBy { it.priority }.thenByDescending { it.createdAt })
        }
        val l2 = TaskRepository.observeFocusToday(todayKey) { mins, sessions ->
            focusMinutesToday = mins
            focusSessionsToday = sessions
        }
        onDispose {
            l1?.remove()
            l2?.remove()
        }
    }

    var selectedDurationMin by rememberSaveable { mutableIntStateOf(25) }
    var remainingSeconds by rememberSaveable { mutableIntStateOf(25 * 60) }
    var isRunning by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(isRunning) {
        while (isRunning && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds -= 1
            if (remainingSeconds == 0) {
                isRunning = false
                TaskRepository.addFocusSession(todayKey, selectedDurationMin)
                HabitRepository.setDone(todayKey, "focus", true)
            }
        }
    }

    val mins = remainingSeconds / 60
    val secs = remainingSeconds % 60
    val formattedTimer = String.format(Locale.US, "%02d:%02d", mins, secs)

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
                    .background(LuTaskBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Create, contentDescription = null, tint = LuTaskIcon)
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text("Up Task", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = LuTextDark)
                Text("Fokus Belajar & Tugas · SDG 4", fontSize = 12.sp, color = LuTextGray)
            }
        }

        // 1. KARTU TIMER FOKUS POMODORO
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = LuSurface),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(15, 25, 45).forEach { duration ->
                        val active = selectedDurationMin == duration
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (active) LuTaskIcon else LuTaskBg)
                                .clickable {
                                    isRunning = false
                                    selectedDurationMin = duration
                                    remainingSeconds = duration * 60
                                    TaskRepository.saveFocusSettings(FocusSettings(duration, 5))
                                }
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "$duration Menit",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (active) Color.White else LuTaskIcon
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                Text(
                    text = formattedTimer,
                    fontSize = 44.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = LuTextDark
                )
                Text(
                    text = if (isRunning) {
                        "Sedang fokus belajar..."
                    } else {
                        "Hari ini: $focusSessionsToday sesi ($focusMinutesToday menit)"
                    },
                    fontSize = 12.sp,
                    color = LuTextGray
                )

                Spacer(Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { isRunning = !isRunning },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = LuTaskIcon),
                        modifier = Modifier
                            .weight(1.4f)
                            .height(46.dp)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isRunning) "Jeda" else "Mulai Fokus",
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            isRunning = false
                            remainingSeconds = selectedDurationMin * 60
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(0.8f)
                            .height(46.dp)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Reset", modifier = Modifier.size(18.dp), tint = LuTextDark)
                        Spacer(Modifier.width(4.dp))
                        Text("Reset", fontSize = 13.sp, color = LuTextDark)
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // 2. DAFTAR TUGAS KULIAH (FIRESTORE TaskRepository)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Daftar Tugas & Tenggat", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = LuTextDark)
            OutlinedButton(
                onClick = { showAddTask = true },
                shape = RoundedCornerShape(50)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = LuTaskIcon)
                Spacer(Modifier.width(4.dp))
                Text("Tugas Baru", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = LuTaskIcon)
            }
        }

        Spacer(Modifier.height(8.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = LuSurface),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(Modifier.padding(12.dp)) {
                if (tasks.isEmpty()) {
                    Text(
                        text = "Belum ada tugas. Tambahkan tugas kuliahmu.",
                        fontSize = 13.sp,
                        color = LuTextGray,
                        modifier = Modifier.padding(8.dp)
                    )
                }
                tasks.forEachIndexed { index, task ->
                    val fill by animateColorAsState(
                        if (task.done) LuTaskIcon else Color.Transparent,
                        label = "taskCheck"
                    )
                    val priorityLabel = when (task.priority) {
                        0 -> "Tinggi"
                        2 -> "Rendah"
                        else -> "Sedang"
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { TaskRepository.setTaskDone(task.id, !task.done) }
                            .padding(horizontal = 6.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(fill)
                                .border(2.dp, if (task.done) LuTaskIcon else LuBorder, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (task.done) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = task.title,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (task.done) LuTextGray else LuTextDark,
                                textDecoration = if (task.done) TextDecoration.LineThrough else TextDecoration.None
                            )
                            val courseText = task.course.ifBlank { "Umum" }
                            val deadlineText = task.deadline.ifBlank { "Tanpa tenggat" }
                            Text(
                                text = "$courseText • $deadlineText • Prioritas $priorityLabel",
                                fontSize = 12.sp,
                                color = LuTextGray
                            )
                        }
                        IconButton(onClick = { TaskRepository.deleteTask(task.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = LuTextGray, modifier = Modifier.size(18.dp))
                        }
                    }
                    if (index < tasks.lastIndex) {
                        HorizontalDivider(color = Color(0xFFF1F5F9))
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // 3. MISI HARIAN UP TASK (ID: "focus" & "tasks" sesuai HabitRepository)
        Text("Misi Harian Up Task", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = LuTextDark)
        Spacer(Modifier.height(8.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = LuSurface),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(Modifier.padding(12.dp)) {
                val focusDone = "focus" in done
                val tasksDone = "tasks" in done

                TaskHabitRow(
                    title = "Belajar fokus 25 menit",
                    checked = focusDone,
                    onToggle = { HabitRepository.setDone(todayKey, "focus", !focusDone) }
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = Color(0xFFF1F5F9))
                TaskHabitRow(
                    title = "Cek tugas dan tenggat",
                    checked = tasksDone,
                    onToggle = { HabitRepository.setDone(todayKey, "tasks", !tasksDone) }
                )
            }
        }

        Spacer(Modifier.height(24.dp))
    }

    if (showAddTask) {
        var title by remember { mutableStateOf("") }
        var course by remember { mutableStateOf("") }
        var deadline by remember { mutableStateOf("") }
        var priority by remember { mutableIntStateOf(1) }

        AlertDialog(
            onDismissRequest = { showAddTask = false },
            containerColor = LuSurface,
            title = { Text("Tambah Tugas Baru", fontWeight = FontWeight.Bold, color = LuTextDark) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Judul Tugas") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = course,
                        onValueChange = { course = it },
                        label = { Text("Mata Kuliah") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = deadline,
                        onValueChange = { deadline = it },
                        label = { Text("Tenggat (YYYY-MM-DD)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(0 to "Tinggi", 1 to "Sedang", 2 to "Rendah").forEach { (pVal, pLabel) ->
                            val selected = priority == pVal
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(if (selected) LuTaskIcon else LuTaskBg)
                                    .clickable { priority = pVal }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = pLabel,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (selected) Color.White else LuTaskIcon
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (title.isNotBlank()) {
                            TaskRepository.addTask(
                                title = title,
                                deadline = deadline.trim(),
                                priority = priority,
                                course = course
                            )
                            showAddTask = false
                        }
                    }
                ) {
                    Text("Simpan", fontWeight = FontWeight.Bold, color = LuPrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddTask = false }) {
                    Text("Batal", color = LuTextGray)
                }
            }
        )
    }
}

@Composable
private fun TaskHabitRow(
    title: String,
    checked: Boolean,
    onToggle: () -> Unit
) {
    val fill by animateColorAsState(if (checked) LuTaskIcon else Color.Transparent, label = "taskHabit")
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
                .border(2.dp, if (checked) LuTaskIcon else LuBorder, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (checked) {
                Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
            }
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = title,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (checked) LuTextGray else LuTextDark,
            textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None
        )
    }
}