// LOKASI FILE: app/src/main/java/com/example/apk/ui/AdminShell.kt
package com.example.apk.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.apk.auth.AuthManager
import com.example.apk.data.Habit
import com.example.apk.data.HabitModule
import com.example.apk.data.HabitRepository
import com.example.apk.ui.theme.LuBackground
import com.example.apk.ui.theme.LuBorder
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
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

private val AdminLogoutRed = Color(0xFFD32F2F)

private data class AdminNavTab(val label: String, val icon: ImageVector)

private data class FirestoreUserItem(
    val uid: String,
    val name: String,
    val email: String,
    val role: String,
    val active: Boolean
)

@Composable
fun AdminShell(onLogout: () -> Unit = {}) {
    val tabs = listOf(
        AdminNavTab("Dashboard", Icons.Default.Home),
        AdminNavTab("Modul", Icons.Default.DateRange),
        AdminNavTab("Pengguna", Icons.Default.Person),
        AdminNavTab("Profil", Icons.Default.CheckCircle)
    )
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    var habits by remember { mutableStateOf<List<Habit>>(emptyList()) }
    var users by remember { mutableStateOf<List<FirestoreUserItem>>(emptyList()) }

    DisposableEffect(Unit) {
        HabitRepository.seedDefaultsIfEmpty()
        val habitListener = HabitRepository.observeHabits { habits = it }
        val userListener = FirebaseFirestore.getInstance()
            .collection("users")
            .addSnapshotListener { snap, _ ->
                if (snap == null) return@addSnapshotListener
                users = snap.documents.map { doc ->
                    val email = doc.getString("email").orEmpty()
                    val rawName = doc.getString("name").orEmpty()
                    val displayName = rawName.ifBlank {
                        email.substringBefore("@")
                            .replaceFirstChar { it.uppercaseChar() }
                            .ifBlank { "Pengguna" }
                    }
                    FirestoreUserItem(
                        uid = doc.id,
                        name = displayName,
                        email = email.ifBlank { "-" },
                        role = doc.getString("role") ?: "student",
                        active = doc.getBoolean("active") ?: true
                    )
                }
            }

        onDispose {
            habitListener?.remove()
            userListener.remove()
        }
    }

    Scaffold(
        containerColor = LuBackground,
        bottomBar = {
            AdminBottomBar(tabs = tabs, selected = selectedTab) { selectedTab = it }
        }
    ) { inner ->
        Box(
            modifier = Modifier
                .padding(bottom = inner.calculateBottomPadding())
                .fillMaxSize()
        ) {
            when (selectedTab) {
                0 -> AdminDashboardTab(users = users, habits = habits)
                1 -> AdminModulesTab(habits = habits)
                2 -> AdminUsersTab(users = users)
                3 -> AdminProfileTab(onLogout = onLogout)
            }
        }
    }
}

@Composable
private fun AdminBottomBar(
    tabs: List<AdminNavTab>,
    selected: Int,
    onSelect: (Int) -> Unit
) {
    Surface(color = LuSurface, shadowElevation = 8.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(60.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEachIndexed { index, tab ->
                val active = selected == index
                val tint = if (active) LuPrimary else LuTextGray
                val pill by animateColorAsState(
                    if (active) LuPrimary.copy(alpha = 0.14f) else Color.Transparent,
                    label = "adminPill"
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onSelect(index) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(54.dp)
                            .height(30.dp)
                            .clip(RoundedCornerShape(15.dp))
                            .background(pill),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            tab.icon,
                            contentDescription = tab.label,
                            tint = tint,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Text(
                        tab.label,
                        fontSize = 11.sp,
                        color = tint,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------- TAB 0: DASHBOARD ADMIN

@Composable
private fun AdminDashboardTab(
    users: List<FirestoreUserItem>,
    habits: List<Habit>
) {
    val studentUsers = users.filter { it.role != "admin" }
    val activeStudents = studentUsers.count { it.active }
    val totalHabits = habits.size.coerceAtLeast(1)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFFBFD7FF), Color(0xFFD9F3E6), LuBackground)
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(top = 14.dp, bottom = 20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Panel Kontrol", fontSize = 14.sp, color = LuTextGray)
                        Text("Admin Level Up", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = LuTextDark)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(LuPrimary)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "ADMIN",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            letterSpacing = 0.8.sp
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFF1E56C5), Color(0xFF0F766E))
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Column {
                            Text(
                                text = "TERHUBUNG KE CLOUD FIRESTORE",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFBAE6FD),
                                letterSpacing = 0.8.sp
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "${studentUsers.size} Mahasiswa Terdaftar",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                AdminPillBadge("👥 $activeStudents Akun Aktif")
                                AdminPillBadge("🎯 ${habits.size} Misi Terdaftar")
                            }
                        }
                    }
                }
            }
        }

        Column(Modifier.padding(horizontal = 20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AdminStatCard(
                    value = "${studentUsers.size}",
                    label = "Mahasiswa",
                    accent = LuPrimary,
                    modifier = Modifier.weight(1f)
                )
                AdminStatCard(
                    value = "$activeStudents",
                    label = "Akun Aktif",
                    accent = Color(0xFF0F766E),
                    modifier = Modifier.weight(1f)
                )
                AdminStatCard(
                    value = "${habits.size}",
                    label = "Misi Harian",
                    accent = Color(0xFFD97706),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(22.dp))
            Text(
                text = "Distribusi Misi per Modul SDG",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = LuTextDark
            )
            Spacer(Modifier.height(10.dp))

            HabitModule.entries.forEach { module ->
                val count = habits.count { it.module == module }
                val ratio = (count.toFloat() / totalHabits).coerceIn(0f, 1f)
                val (bg, fg) = adminModuleColors(module)
                val title = when (module) {
                    HabitModule.HEALTH -> "Up Live · Kesehatan (SDG 3)"
                    HabitModule.SANITATION -> "Up Save · Sanitasi & Energi (SDG 6/7)"
                    HabitModule.EDUCATION -> "Up Task · Pendidikan (SDG 4)"
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = LuSurface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(bg),
                            contentAlignment = Alignment.Center
                        ) {
                            AdminModuleGlyph(module, fg)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = LuTextDark)
                                Text("$count misi", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = fg)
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
                }
                Spacer(Modifier.height(10.dp))
            }

            Spacer(Modifier.height(18.dp))
        }
    }
}

@Composable
private fun AdminPillBadge(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = 0.16f))
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(text = text, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
    }
}

@Composable
private fun AdminStatCard(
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
            Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = accent)
            Spacer(Modifier.height(2.dp))
            Text(label, fontSize = 11.sp, color = LuTextGray, maxLines = 1)
        }
    }
}

// ---------------------------------------------------------------- TAB 1: KELOLA MODUL & MISI (FIRESTORE)

@Composable
private fun AdminModulesTab(habits: List<Habit>) {
    var selectedFilter by rememberSaveable { mutableStateOf("Semua") }
    var showAddDialog by remember { mutableStateOf(false) }

    val filters = listOf("Semua", "Up Live", "Up Save", "Up Task")
    val filteredItems = habits.filter { item ->
        when (selectedFilter) {
            "Up Live" -> item.module == HabitModule.HEALTH
            "Up Save" -> item.module == HabitModule.SANITATION
            "Up Task" -> item.module == HabitModule.EDUCATION
            else -> true
        }
    }

    Scaffold(
        containerColor = LuBackground,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = LuPrimary,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Misi")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(bottom = innerPadding.calculateBottomPadding())
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Text("Kelola Modul & Misi", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = LuTextDark)
            Spacer(Modifier.height(4.dp))
            Text("Tersinkronisasi langsung dengan koleksi habits di Firestore", fontSize = 13.sp, color = LuTextGray)
            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filters.forEach { label ->
                    val active = selectedFilter == label
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (active) LuPrimary else LuSurface)
                            .border(
                                width = 1.dp,
                                color = if (active) LuPrimary else LuBorder,
                                shape = RoundedCornerShape(50)
                            )
                            .clickable { selectedFilter = label }
                            .padding(horizontal = 14.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (active) Color.White else LuTextDark
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            filteredItems.forEach { item ->
                val (bg, fg) = adminModuleColors(item.module)
                val modTitle = when (item.module) {
                    HabitModule.HEALTH -> "Up Live"
                    HabitModule.SANITATION -> "Up Save"
                    HabitModule.EDUCATION -> "Up Task"
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = LuSurface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(bg),
                            contentAlignment = Alignment.Center
                        ) {
                            AdminModuleGlyph(item.module, fg)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = item.title,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = LuTextDark
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = "$modTitle • ID: ${item.id}",
                                fontSize = 12.sp,
                                color = fg,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        IconButton(onClick = {
                            val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return@IconButton
                            FirebaseFirestore.getInstance()
                                .collection("users")
                                .document(uid)
                                .collection("habits")
                                .document(item.id)
                                .delete()
                        }) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Hapus Misi",
                                tint = AdminLogoutRed
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
            Spacer(Modifier.height(64.dp))
        }
    }

    if (showAddDialog) {
        var newTitle by remember { mutableStateOf("") }
        var chosenModule by remember { mutableStateOf(HabitModule.HEALTH) }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = LuSurface,
            title = { Text("Tambah Misi ke Firestore", fontWeight = FontWeight.Bold, color = LuTextDark) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { newTitle = it },
                        label = { Text("Judul Misi") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Pilih Modul:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = LuTextDark)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            HabitModule.HEALTH to "Up Live",
                            HabitModule.SANITATION to "Up Save",
                            HabitModule.EDUCATION to "Up Task"
                        ).forEach { (mod, label) ->
                            val selected = chosenModule == mod
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(if (selected) LuPrimary else LuBackground)
                                    .clickable { chosenModule = mod }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (selected) Color.White else LuTextDark
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val uid = FirebaseAuth.getInstance().currentUser?.uid
                        if (newTitle.isNotBlank() && uid != null) {
                            val newId = "habit_${System.currentTimeMillis()}"
                            val payload = mapOf(
                                "title" to newTitle.trim(),
                                "module" to chosenModule.name,
                                "order" to habits.size.toLong()
                            )
                            FirebaseFirestore.getInstance()
                                .collection("users")
                                .document(uid)
                                .collection("habits")
                                .document(newId)
                                .set(payload)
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

// ---------------------------------------------------------------- TAB 2: KELOLA PENGGUNA (FIRESTORE)

@Composable
private fun AdminUsersTab(users: List<FirestoreUserItem>) {
    var query by rememberSaveable { mutableStateOf("") }

    val filtered = users.filter {
        it.name.contains(query, ignoreCase = true) ||
                it.email.contains(query, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Text("Data Pengguna", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = LuTextDark)
        Spacer(Modifier.height(4.dp))
        Text("Daftar akun terdaftar di koleksi users Firestore", fontSize = 13.sp, color = LuTextGray)
        Spacer(Modifier.height(14.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Cari nama atau email...", color = LuTextGray) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = LuTeal) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(14.dp))

        if (filtered.isEmpty()) {
            Text(
                text = "Belum ada data pengguna yang cocok.",
                fontSize = 13.sp,
                color = LuTextGray,
                modifier = Modifier.padding(vertical = 12.dp)
            )
        }

        filtered.forEach { user ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = LuSurface),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(
                                if (user.active) LuPrimary.copy(alpha = 0.14f)
                                else Color(0xFFE2E8F0)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = user.name.first().uppercaseChar().toString(),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (user.active) LuPrimary else LuTextGray
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(user.name, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = LuTextDark)
                        Text(user.email, fontSize = 12.sp, color = LuTextGray)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Peran: ${if (user.role == "admin") "Admin" else "Mahasiswa"} • ${if (user.active) "Aktif" else "Nonaktif"}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (user.active) Color(0xFF0F766E) else LuTextGray
                        )
                    }
                    Switch(
                        checked = user.active,
                        onCheckedChange = { checked ->
                            FirebaseFirestore.getInstance()
                                .collection("users")
                                .document(user.uid)
                                .update("active", checked)
                        }
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
        }
        Spacer(Modifier.height(20.dp))
    }
}

// ---------------------------------------------------------------- TAB 3: PROFIL ADMIN

@Composable
private fun AdminProfileTab(onLogout: () -> Unit) {
    val adminName = AuthManager.displayName.takeIf { it.isNotBlank() } ?: "Administrator"
    val adminEmail = AuthManager.email.takeIf { it.isNotBlank() } ?: ADMIN_EMAIL
    var maintenanceMode by rememberSaveable { mutableStateOf(false) }
    var broadcastReminder by rememberSaveable { mutableStateOf(true) }
    var showLogoutConfirm by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Text(
            text = "Profil Admin",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = LuTextDark,
            modifier = Modifier.padding(top = 12.dp, bottom = 14.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFFE8F1FE), Color(0xFFE3F5EE))
                        )
                    )
                    .padding(18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(LuPrimary, LuTeal))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = adminName.first().uppercaseChar().toString(),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(adminName, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = LuTextDark)
                        Text(adminEmail, fontSize = 13.sp, color = LuTextGray)
                        Spacer(Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(LuPrimary.copy(alpha = 0.14f))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Super Admin • Firebase Connected",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = LuPrimary
                            )
                        }
                    }
                }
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
                Text("Pengaturan Sistem", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = LuTextDark)
                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Broadcast Pengingat Harian", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = LuTextDark)
                        Text("Kirim dorongan misi SDG pukul 07.00 WIB", fontSize = 12.sp, color = LuTextGray)
                    }
                    Switch(checked = broadcastReminder, onCheckedChange = { broadcastReminder = it })
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Color(0xFFF1F5F9))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Mode Pemeliharaan", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = LuTextDark)
                        Text("Batasi akses sementara saat pembaruan modul", fontSize = 12.sp, color = LuTextGray)
                    }
                    Switch(checked = maintenanceMode, onCheckedChange = { maintenanceMode = it })
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        OutlinedButton(
            onClick = { showLogoutConfirm = true },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.2.dp, AdminLogoutRed),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = AdminLogoutRed)
        ) {
            Icon(
                Icons.AutoMirrored.Filled.ExitToApp,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text("Keluar dari akun", fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(24.dp))
    }

    if (showLogoutConfirm) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirm = false },
            containerColor = LuSurface,
            titleContentColor = LuTextDark,
            textContentColor = LuTextGray,
            title = { Text("Keluar dari akun admin?") },
            text = { Text("Kamu perlu masuk lagi untuk mengakses panel admin Level Up.") },
            confirmButton = {
                TextButton(onClick = {
                    showLogoutConfirm = false
                    onLogout()
                }) {
                    Text("Keluar", color = AdminLogoutRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirm = false }) {
                    Text("Batal", color = LuTextGray, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }
}

private fun adminModuleColors(m: HabitModule): Pair<Color, Color> = when (m) {
    HabitModule.HEALTH -> LuLiveBg to LuLiveIcon
    HabitModule.SANITATION -> LuSaveBg to LuSaveIcon
    HabitModule.EDUCATION -> LuTaskBg to LuTaskIcon
}

@Composable
private fun AdminModuleGlyph(module: HabitModule, tint: Color) {
    when (module) {
        HabitModule.HEALTH -> Icon(Icons.Default.Favorite, contentDescription = null, tint = tint)
        HabitModule.SANITATION -> Text("⚡", fontSize = 20.sp)
        HabitModule.EDUCATION -> Icon(Icons.Default.Create, contentDescription = null, tint = tint)
    }
}