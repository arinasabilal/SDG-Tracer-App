package com.example.apk

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Model Data Sederhana untuk Admin
data class AppUser(
    val id: String,
    val name: String,
    val email: String,
    val level: Int,
    val isActive: Boolean
)

data class LevelMission(
    val id: String,
    val title: String,
    val xpReward: Int,
    val category: String
)

@Composable
fun AdminScreen(
    onLogout: () -> Unit = {}
) {
    var selectedTab by remember { mutableStateOf(0) } // 0 = Pengguna, 1 = Kelola Misi
    var searchQuery by remember { mutableStateOf("") }

    // Data Dummy Pengguna (Nanti bisa disambungkan ke Firebase/Database)
    var users by remember {
        mutableStateOf(
            listOf(
                AppUser("1", "Arina Sabilal", "arina@levelupp.id", 12, true),
                AppUser("2", "Budi Santoso", "budi@email.com", 5, true),
                AppUser("3", "Citra Lestari", "citra@email.com", 8, false),
                AppUser("4", "Dimas Pratama", "dimas@email.com", 15, true)
            )
        )
    }

    // Data Dummy Misi / Target LevelUpp
    var missions by remember {
        mutableStateOf(
            listOf(
                LevelMission("M1", "Selesaikan 3 Target Harian", 150, "Produktivitas"),
                LevelMission("M2", "Login 7 Hari Berturut-turut", 300, "Konsistensi"),
                LevelMission("M3", "Baca Materi Pengembangan Diri", 100, "Edukasi")
            )
        )
    }

    // State Form Tambah Misi Baru
    var newMissionTitle by remember { mutableStateOf("") }
    var newMissionXp by remember { mutableStateOf("") }
    var newMissionCategory by remember { mutableStateOf("Umum") }

    val filteredUsers = users.filter {
        it.name.contains(searchQuery, ignoreCase = true) ||
                it.email.contains(searchQuery, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandAccent)
    ) {
        // ================= HEADER ADMIN =================
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(TextPrimaryDark),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("👑", fontSize = 20.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "LevelUpp Admin",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimaryDark
                        )
                        Text(
                            text = "Panel Kontrol & Manajemen",
                            fontSize = 12.sp,
                            color = TextPrimaryDark.copy(alpha = 0.75f)
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = TextPrimaryDark,
                    modifier = Modifier.clickable { onLogout() }
                ) {
                    Text(
                        text = "Keluar 🚪",
                        color = BrandAccent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Kartu Ringkasan Statistik
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AdminStatCard(
                    emoji = "👥",
                    value = "${users.size}",
                    label = "Total User",
                    modifier = Modifier.weight(1f)
                )
                AdminStatCard(
                    emoji = "✅",
                    value = "${users.count { it.isActive }}",
                    label = "User Aktif",
                    modifier = Modifier.weight(1f)
                )
                AdminStatCard(
                    emoji = "🎯",
                    value = "${missions.size}",
                    label = "Misi Aktif",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // ================= KONTEN UTAMA GELAP =================
        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = DarkSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 24.dp)
            ) {
                // Tab Switcher Admin
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(InputBg)
                        .padding(4.dp)
                ) {
                    AdminTabButton(
                        text = "👥 Pengguna",
                        isSelected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        modifier = Modifier.weight(1f)
                    )
                    AdminTabButton(
                        text = "🎯 Kelola Misi",
                        isSelected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                if (selectedTab == 0) {
                    // ================= TAB 1: MANAJEMEN PENGGUNA =================
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text("Cari nama atau email user...", color = TextMuted, fontSize = 14.sp)
                        },
                        leadingIcon = { Text("🔍", fontSize = 16.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = InputBg,
                            unfocusedContainerColor = InputBg,
                            focusedBorderColor = BrandAccent,
                            unfocusedBorderColor = InputBorder,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            cursorColor = BrandAccent
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Daftar Pengguna (${filteredUsers.size})",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    filteredUsers.forEach { user ->
                        UserManagementCard(
                            user = user,
                            onToggleStatus = {
                                users = users.map {
                                    if (it.id == user.id) it.copy(isActive = !it.isActive) else it
                                }
                            },
                            onDeleteUser = {
                                users = users.filterNot { it.id == user.id }
                            }
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                } else {
                    // ================= TAB 2: KELOLA MISI / TARGET =================
                    Text(
                        text = "Tambah Misi Baru",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = InputBg,
                        border = BorderStroke(1.dp, InputBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            OutlinedTextField(
                                value = newMissionTitle,
                                onValueChange = { newMissionTitle = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = {
                                    Text("Judul misi (contoh: Olahraga 30 Menit)", color = TextMuted, fontSize = 13.sp)
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = DarkSurface,
                                    unfocusedContainerColor = DarkSurface,
                                    focusedBorderColor = BrandAccent,
                                    unfocusedBorderColor = InputBorder,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                )
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = newMissionXp,
                                    onValueChange = { newMissionXp = it.filter { c -> c.isDigit() } },
                                    modifier = Modifier.weight(1f),
                                    placeholder = {
                                        Text("Hadiah XP (misal: 100)", color = TextMuted, fontSize = 13.sp)
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = DarkSurface,
                                        unfocusedContainerColor = DarkSurface,
                                        focusedBorderColor = BrandAccent,
                                        unfocusedBorderColor = InputBorder,
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White
                                    )
                                )

                                OutlinedTextField(
                                    value = newMissionCategory,
                                    onValueChange = { newMissionCategory = it },
                                    modifier = Modifier.weight(1f),
                                    placeholder = {
                                        Text("Kategori", color = TextMuted, fontSize = 13.sp)
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = DarkSurface,
                                        unfocusedContainerColor = DarkSurface,
                                        focusedBorderColor = BrandAccent,
                                        unfocusedBorderColor = InputBorder,
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White
                                    )
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Button(
                                onClick = {
                                    if (newMissionTitle.isNotBlank() && newMissionXp.isNotBlank()) {
                                        val newItem = LevelMission(
                                            id = "M${missions.size + 1}",
                                            title = newMissionTitle,
                                            xpReward = newMissionXp.toIntOrNull() ?: 50,
                                            category = newMissionCategory.ifBlank { "Umum" }
                                        )
                                        missions = listOf(newItem) + missions
                                        newMissionTitle = ""
                                        newMissionXp = ""
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BrandAccent,
                                    contentColor = TextPrimaryDark
                                )
                            ) {
                                Text(
                                    text = "+ Simpan Misi ke Aplikasi",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = "Daftar Misi Aktif (${missions.size})",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    missions.forEach { mission ->
                        MissionItemCard(
                            mission = mission,
                            onDelete = {
                                missions = missions.filterNot { it.id == mission.id }
                            }
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            }
        }
    }
}

// ================= KOMPONEN PEMBANTU ADMIN =================

@Composable
private fun AdminStatCard(
    emoji: String,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = TextPrimaryDark
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = emoji, fontSize = 18.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                color = BrandAccent,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun AdminTabButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (isSelected) Color(0xFF332E25) else Color.Transparent)
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (isSelected) Color.White else TextMuted,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            fontSize = 14.sp
        )
    }
}

@Composable
private fun UserManagementCard(
    user: AppUser,
    onToggleStatus: () -> Unit,
    onDeleteUser: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = InputBg,
        border = BorderStroke(1.dp, InputBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = user.name,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = CircleShape,
                        color = BrandAccent.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = "Lv.${user.level}",
                            color = BrandAccent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = user.email,
                    color = TextMuted,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (user.isActive) "● Aktif" else "● Nonaktif / Diblokir",
                    color = if (user.isActive) ValidGreen else ErrorCoral,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onToggleStatus) {
                    Text(
                        text = if (user.isActive) "Blokir" else "Aktifkan",
                        color = if (user.isActive) ErrorCoral else ValidGreen,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "🗑️",
                    fontSize = 16.sp,
                    modifier = Modifier
                        .clickable { onDeleteUser() }
                        .padding(6.dp)
                )
            }
        }
    }
}

@Composable
private fun MissionItemCard(
    mission: LevelMission,
    onDelete: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = InputBg,
        border = BorderStroke(1.dp, InputBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = mission.title,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "+${mission.xpReward} XP",
                        color = BrandAccent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "  •  ${mission.category}",
                        color = TextMuted,
                        fontSize = 12.sp
                    )
                }
            }

            Text(
                text = "🗑️",
                fontSize = 18.sp,
                modifier = Modifier
                    .clickable { onDelete() }
                    .padding(8.dp)
            )
        }
    }
}