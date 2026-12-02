// LOKASI FILE: app/src/main/java/com/example/apk/ui/SaveScreen.kt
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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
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
import com.example.apk.ui.theme.LuBackground
import com.example.apk.ui.theme.LuBorder
import com.example.apk.ui.theme.LuPrimary
import com.example.apk.ui.theme.LuSaveBg
import com.example.apk.ui.theme.LuSaveIcon
import com.example.apk.ui.theme.LuSurface
import com.example.apk.ui.theme.LuTextDark
import com.example.apk.ui.theme.LuTextGray
import com.example.apk.ui.theme.LuTrack
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

private data class ElectricDeviceItem(
    val id: String,
    val name: String,
    val watt: Int,
    val turnedOff: Boolean
)

@Composable
fun SaveScreen(
    done: Set<String>,
    todayKey: String,
    onBack: () -> Unit
) {
    val defaultDevices = remember {
        listOf(
            ElectricDeviceItem("d1", "Charger Laptop & Stopkontak Meja", 65, false),
            ElectricDeviceItem("d2", "Lampu Utama Kamar Kos", 18, false),
            ElectricDeviceItem("d3", "Kipas Angin / AC", 55, false),
            ElectricDeviceItem("d4", "Dispenser / Rice Cooker Standby", 45, false)
        )
    }
    val devices = remember { mutableStateListOf<ElectricDeviceItem>() }
    var showAddDialog by remember { mutableStateOf(false) }

    fun saveDevicesToFirestore(list: List<ElectricDeviceItem>) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val serialized = list.map {
            mapOf(
                "id" to it.id,
                "name" to it.name,
                "watt" to it.watt,
                "turnedOff" to it.turnedOff
            )
        }
        FirebaseFirestore.getInstance()
            .collection("users").document(uid)
            .collection("settings").document("save")
            .set(mapOf("devices" to serialized), SetOptions.merge())
    }

    DisposableEffect(Unit) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        val listener = uid?.let {
            FirebaseFirestore.getInstance()
                .collection("users").document(it)
                .collection("settings").document("save")
                .addSnapshotListener { snap, _ ->
                    if (snap == null) return@addSnapshotListener
                    val raw = snap.get("devices") as? List<*>
                    if (raw == null) {
                        devices.clear()
                        devices.addAll(defaultDevices)
                        saveDevicesToFirestore(defaultDevices)
                    } else {
                        val parsed = raw.mapNotNull { entry ->
                            val map = entry as? Map<*, *> ?: return@mapNotNull null
                            val id = map["id"] as? String ?: return@mapNotNull null
                            val name = map["name"] as? String ?: return@mapNotNull null
                            val watt = (map["watt"] as? Number)?.toInt() ?: 25
                            val off = map["turnedOff"] as? Boolean ?: false
                            ElectricDeviceItem(id, name, watt, off)
                        }
                        devices.clear()
                        devices.addAll(parsed)
                    }
                }
        }
        onDispose { listener?.remove() }
    }

    val preLeaveDone = "pre_leave" in done
    val preSleepDone = "pre_sleep" in done
    val offCount = devices.count { it.turnedOff }
    val savedWatt = devices.filter { it.turnedOff }.sumOf { it.watt }
    val progress = if (devices.isEmpty()) 0f else offCount.toFloat() / devices.size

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
                    .background(LuSaveBg),
                contentAlignment = Alignment.Center
            ) {
                Text("⚡", fontSize = 20.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text("Up Save", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = LuTextDark)
                Text("Hemat Listrik & Air · SDG 6 & 7", fontSize = 12.sp, color = LuTextGray)
            }
        }

        // Kartu Dampak Hemat Energi
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = LuSurface),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Perangkat Dimatikan", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = LuSaveIcon)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "$offCount dari ${devices.size} perangkat aman",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = LuTextDark
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(LuSaveBg)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "⚡ $savedWatt W Hemat",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = LuSaveIcon
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = LuSaveIcon,
                    trackColor = LuTrack
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // Mode Pengecekan Up Save (Menulis penanda pre_leave dan pre_sleep sesuai HabitRepository)
        Text("Mode Pengecekan Harian", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = LuTextDark)
        Spacer(Modifier.height(8.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = LuSurface),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(Modifier.padding(12.dp)) {
                SaveHabitRow(
                    title = "Sebelum Berangkat Kuliah / Keluar",
                    subtitle = "Lampu, kipas/AC, dan stopkontak sudah mati",
                    checked = preLeaveDone,
                    onToggle = { HabitRepository.setDone(todayKey, "pre_leave", !preLeaveDone) }
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = Color(0xFFF1F5F9))
                SaveHabitRow(
                    title = "Sebelum Tidur Malam",
                    subtitle = "Cabut charger & matikan perangkat standby",
                    checked = preSleepDone,
                    onToggle = { HabitRepository.setDone(todayKey, "pre_sleep", !preSleepDone) }
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // Daftar Perangkat Elektronik Kamar/Kos
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Daftar Perangkat Elektronik", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = LuTextDark)
            OutlinedButton(
                onClick = { showAddDialog = true },
                shape = RoundedCornerShape(50)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = LuSaveIcon)
                Spacer(Modifier.width(4.dp))
                Text("Tambah", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = LuSaveIcon)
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
                devices.forEachIndexed { index, device ->
                    val fill by animateColorAsState(
                        if (device.turnedOff) LuSaveIcon else Color.Transparent,
                        label = "saveCheck"
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                devices[index] = device.copy(turnedOff = !device.turnedOff)
                                saveDevicesToFirestore(devices)
                            }
                            .padding(horizontal = 6.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(fill)
                                .border(2.dp, if (device.turnedOff) LuSaveIcon else LuBorder, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (device.turnedOff) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = device.name,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (device.turnedOff) LuTextGray else LuTextDark,
                                textDecoration = if (device.turnedOff) TextDecoration.LineThrough else TextDecoration.None
                            )
                            Text(
                                text = "${device.watt} Watt • ${if (device.turnedOff) "Sudah dicabut/mati" else "Masih menyala"}",
                                fontSize = 12.sp,
                                color = LuTextGray
                            )
                        }
                        IconButton(onClick = {
                            devices.removeAt(index)
                            saveDevicesToFirestore(devices)
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = LuTextGray, modifier = Modifier.size(18.dp))
                        }
                    }
                    if (index < devices.lastIndex) {
                        HorizontalDivider(color = Color(0xFFF1F5F9))
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))
    }

    if (showAddDialog) {
        var devName by remember { mutableStateOf("") }
        var devWatt by remember { mutableStateOf("40") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = LuSurface,
            title = { Text("Tambah Perangkat Elektronik", fontWeight = FontWeight.Bold, color = LuTextDark) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = devName,
                        onValueChange = { devName = it },
                        label = { Text("Nama Perangkat (mis. Monitor)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = devWatt,
                        onValueChange = { devWatt = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Estimasi Daya (Watt)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (devName.isNotBlank()) {
                            devices.add(
                                ElectricDeviceItem(
                                    id = "dev_${System.currentTimeMillis()}",
                                    name = devName.trim(),
                                    watt = devWatt.toIntOrNull() ?: 25,
                                    turnedOff = false
                                )
                            )
                            saveDevicesToFirestore(devices)
                            showAddDialog = false
                        }
                    }
                ) {
                    Text("Simpan", fontWeight = FontWeight.Bold, color = LuPrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Batal", color = LuTextGray)
                }
            }
        )
    }
}

@Composable
private fun SaveHabitRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onToggle: () -> Unit
) {
    val fill by animateColorAsState(if (checked) LuSaveIcon else Color.Transparent, label = "saveHabit")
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
                .border(2.dp, if (checked) LuSaveIcon else LuBorder, CircleShape),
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