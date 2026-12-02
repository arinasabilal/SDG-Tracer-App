// LOKASI FILE: app/src/main/java/com/example/apk/MainActivity.kt
package com.example.apk

import android.app.NotificationChannel
import android.app.NotificationManager
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.apk.notif.ReminderScheduler
import com.example.apk.ui.LevelUpApp
import com.example.apk.ui.theme.LevelUpTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Membuat status bar & navigation bar transparan dengan ikon gelap
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT
            )
        )

        // Menyiapkan saluran notifikasi untuk pengingat listrik & tidur
        createReminderNotificationChannel()

        // Memastikan jadwal pengingat aktif sesuai pengaturan pengguna
        ReminderScheduler.rescheduleAll(applicationContext)

        setContent {
            LevelUpTheme {
                LevelUpApp()
            }
        }
    }

    private fun createReminderNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_REMINDER_ID,
                "Pengingat Harian Level Up",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notifikasi pengingat cek perangkat listrik, waktu tidur, dan tenggat tugas"
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }

    companion object {
        const val CHANNEL_REMINDER_ID = "levelup_reminder_channel"
    }
}