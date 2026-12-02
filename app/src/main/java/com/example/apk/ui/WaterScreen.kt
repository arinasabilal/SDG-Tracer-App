// LOKASI FILE: app/src/main/java/com/example/apk/ui/WaterScreen.kt
package com.example.apk.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.apk.data.HabitRepository
import com.example.apk.ui.theme.LuBackground
import com.example.apk.ui.theme.LuSurface
import com.example.apk.ui.theme.LuTextDark
import com.example.apk.ui.theme.LuTextGray
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

private val WaterBlue = Color(0xFF0284C7)
private val WaterLightBg = Color(0xFFE0F2FE)

@Composable
fun WaterScreen(
    todayKey: String,
    onBack: () -> Unit
) {
    var glasses by remember(todayKey) { mutableIntStateOf(0) }
    val targetGlasses = 8

    DisposableEffect(todayKey) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        val listener = uid?.let {
            FirebaseFirestore.getInstance()
                .collection("users").document(it)
                .collection("days").document(todayKey)
                .addSnapshotListener { snap, _ ->
                    if (snap != null) {
                        glasses = (snap.getLong("waterGlasses") ?: 0L).toInt()
                    }
                }
        }
        onDispose { listener?.remove() }
    }

    val progress by animateFloatAsState(
        targetValue = (glasses.toFloat() / targetGlasses).coerceIn(0f, 1f),
        animationSpec = tween(450),
        label = "waterRing"
    )

    fun updateGlasses(next: Int) {
        val clamped = next.coerceIn(0, 12)
        glasses = clamped
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid != null) {
            FirebaseFirestore.getInstance()
                .collection("users").document(uid)
                .collection("days").document(todayKey)
                .set(mapOf("waterGlasses" to clamped), SetOptions.merge())
        }
        HabitRepository.setDone(todayKey, "water", clamped >= targetGlasses)
    }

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
            Column {
                Text("Minum Air Putih", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = LuTextDark)
                Text("Target 8 gelas (2.000 ml) per hari", fontSize = 12.sp, color = LuTextGray)
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = LuSurface),
            elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(Modifier.size(170.dp), contentAlignment = Alignment.Center) {
                    Canvas(Modifier.fillMaxSize()) {
                        val stroke = 16.dp.toPx()
                        val inset = stroke / 2f
                        val arcSize = Size(size.width - stroke, size.height - stroke)
                        drawArc(
                            color = WaterLightBg,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                        if (progress > 0f) {
                            drawArc(
                                color = WaterBlue,
                                startAngle = -90f,
                                sweepAngle = 360f * progress,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = arcSize,
                                style = Stroke(width = stroke, cap = StrokeCap.Round)
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("💧", fontSize = 26.sp)
                        Text(
                            text = "$glasses / $targetGlasses",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = LuTextDark
                        )
                        Text(
                            text = "${glasses * 250} ml",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = WaterBlue
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                Text(
                    text = if (glasses >= targetGlasses) {
                        "Target hidrasi hari ini tercapai! Misi otomatis ditandai selesai."
                    } else {
                        "Kurang ${targetGlasses - glasses} gelas lagi untuk mencapai target harian."
                    },
                    fontSize = 13.sp,
                    color = LuTextGray,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { updateGlasses(glasses - 1) },
                        enabled = glasses > 0,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("-1 Gelas", fontWeight = FontWeight.Bold, color = LuTextDark)
                    }

                    Button(
                        onClick = { updateGlasses(glasses + 1) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = WaterBlue),
                        modifier = Modifier
                            .weight(1.4f)
                            .height(48.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
                        Spacer(Modifier.width(6.dp))
                        Text("Minum 1 Gelas", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { updateGlasses(glasses + 2) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("+2 Gelas (Tumbler)", fontSize = 12.sp, color = WaterBlue)
                    }
                    OutlinedButton(
                        onClick = { updateGlasses(0) },
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Reset", modifier = Modifier.size(16.dp), tint = LuTextGray)
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(WaterLightBg.copy(alpha = 0.7f))
                .padding(16.dp)
        ) {
            Text(
                text = "Tips: Gunakan botol tumbler isi ulang 500 ml (setara 2 gelas) selama di kampus untuk menjaga konsentrasi belajar sekaligus mengurangi sampah plastik.",
                fontSize = 12.sp,
                color = LuTextDark,
                lineHeight = 18.sp
            )
        }

        Spacer(Modifier.height(24.dp))
    }
}