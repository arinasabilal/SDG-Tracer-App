// LOKASI FILE: app/src/main/java/com/example/apk/ui/theme/Theme.kt
package com.example.apk.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Palet Warna Utama Level Up
val LuBackground = Color(0xFFF4F7FB)
val LuSurface = Color(0xFFFFFFFF)
val LuPrimary = Color(0xFF1D4ED8)
val LuTeal = Color(0xFF0F766E)
val LuTextDark = Color(0xFF0F172A)
val LuTextGray = Color(0xFF64748B)
val LuBorder = Color(0xFFCBD5E1)
val LuTrack = Color(0xFFE2E8F0)

// Warna Aksen Modul SDG
val LuLiveBg = Color(0xFFFEE2E2)
val LuLiveIcon = Color(0xFFDC2626)

val LuSaveBg = Color(0xFFFEF3C7)
val LuSaveIcon = Color(0xFFD97706)

val LuTaskBg = Color(0xFFDBEAFE)
val LuTaskIcon = Color(0xFF2563EB)

val LuBookBg = Color(0xFFCCFBF1)

private val LightColors = lightColorScheme(
    primary = LuPrimary,
    secondary = LuTeal,
    background = LuBackground,
    surface = LuSurface,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = LuTextDark,
    onSurface = LuTextDark
)

@Composable
fun LevelUpTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        content = content
    )
}