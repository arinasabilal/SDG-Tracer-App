// LOKASI FILE: app/src/main/java/com/example/apk/ui/ManualBookScreen.kt
package com.example.apk.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.example.apk.ui.theme.LuBackground
import com.example.apk.ui.theme.LuBookBg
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

@Composable
fun ManualBookScreen(onBack: () -> Unit) {
    val guides = listOf(
        ManualSection(
            badge = "MODUL 1 · SDG 3",
            title = "Up Live (Kesehatan & Hidrasi)",
            description = "Catat konsumsi air putih hingga 8 gelas (2.000 ml) per hari, atur jadwal tidur ideal 7–8 jam, dan jaga pola makan teratur 3 kali sehari agar stamina kuliah tetap optimal.",
            bg = LuLiveBg,
            accent = LuLiveIcon
        ),
        ManualSection(
            badge = "MODUL 2 · SDG 6 & 7",
            title = "Up Save (Hemat Listrik & Sanitasi)",
            description = "Daftarkan perangkat elektronik kamar/kos (charger, lampu, kipas). Centang sebelum keluar kamar atau tidur untuk menghitung penghematan daya standby.",
            bg = LuSaveBg,
            accent = LuSaveIcon
        ),
        ManualSection(
            badge = "MODUL 3 · SDG 4",
            title = "Up Task (Fokus Belajar & Tugas)",
            description = "Gunakan Timer Pomodoro (15, 25, atau 45 menit) untuk sesi belajar bebas gangguan serta kelola daftar tugas kuliah beserta tenggatnya.",
            bg = LuTaskBg,
            accent = LuTaskIcon
        ),
        ManualSection(
            badge = "SISTEM POIN",
            title = "Skor Kedisiplinan & Reset Tengah Malam",
            description = "Setiap misi bernilai +10 poin. Checklist harian otomatis di-reset setiap pukul 00.00 WIB dan tersimpan ke tab Progres sebagai riwayat streak.",
            bg = LuBookBg,
            accent = LuTeal
        )
    )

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
            Text("Manual Book", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = LuTextDark)
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(LuPrimary, LuTeal)))
                    .padding(18.dp)
            ) {
                Column {
                    Text(
                        text = "PANDUAN PENGGUNAAN LEVEL UP",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFBAE6FD),
                        letterSpacing = 0.7.sp
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Satu aplikasi untuk membangun kebiasaan sehat, hemat energi, dan produktif.",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        lineHeight = 20.sp
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        guides.forEach { item ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = LuSurface),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(item.bg)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = item.badge,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = item.accent
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = item.title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = LuTextDark
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = item.description,
                        fontSize = 13.sp,
                        color = LuTextGray,
                        lineHeight = 19.sp
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        Spacer(Modifier.height(20.dp))
    }
}

private data class ManualSection(
    val badge: String,
    val title: String,
    val description: String,
    val bg: Color,
    val accent: Color
)