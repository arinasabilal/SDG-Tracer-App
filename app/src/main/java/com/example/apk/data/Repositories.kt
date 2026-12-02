// LOKASI FILE: app/src/main/java/com/example/apk/data/Repositories.kt
package com.example.apk.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

enum class HabitModule(val label: String) {
    HEALTH("Kesehatan"),
    SANITATION("Hemat & Sanitasi"),
    EDUCATION("Pendidikan")
}

data class Habit(
    val id: String,
    val title: String,
    val module: HabitModule
)

fun interface RepositoryListener {
    fun remove()
}

// ---------------------------------------------------------------- HABIT REPOSITORY

object HabitRepository {
    private val habitList = mutableListOf<Habit>()
    private val doneByDay = mutableMapOf<String, MutableSet<String>>()

    private val habitObservers = mutableListOf<(List<Habit>) -> Unit>()
    private val doneObservers = mutableListOf<Pair<String, (Set<String>) -> Unit>>()
    private val historyObservers = mutableListOf<(Map<String, Set<String>>) -> Unit>()

    fun todayKey(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Calendar.getInstance().time)
    }

    fun seedDefaultsIfEmpty() {
        if (habitList.isNotEmpty()) return
        habitList.addAll(
            listOf(
                Habit("water", "Minum 8 Gelas Air Putih", HabitModule.HEALTH),
                Habit("sleep", "Tidur Cukup 7–8 Jam", HabitModule.HEALTH),
                Habit("stretch", "Peregangan Ringan 10 Menit", HabitModule.HEALTH),
                Habit("unplug", "Cabut Charger Sebelum Tidur", HabitModule.SANITATION),
                Habit("lights", "Matikan Lampu Saat Keluar Kamar", HabitModule.SANITATION),
                Habit("pomodoro", "Sesi Fokus Belajar 25 Menit", HabitModule.EDUCATION),
                Habit("review", "Review Catatan Kuliah Harian", HabitModule.EDUCATION)
            )
        )
        seedSampleHistory()
        notifyAllObservers()
    }

    private fun seedSampleHistory() {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = Calendar.getInstance()
        for (i in 1..6) {
            cal.add(Calendar.DAY_OF_YEAR, -1)
            val key = fmt.format(cal.time)
            if (key !in doneByDay) {
                doneByDay[key] = when (i % 3) {
                    0 -> mutableSetOf("water", "sleep", "unplug", "lights", "pomodoro", "review")
                    1 -> mutableSetOf("water", "unplug", "pomodoro")
                    else -> mutableSetOf("water", "sleep", "lights", "review")
                }
            }
        }
    }

    fun observeHabits(onChange: (List<Habit>) -> Unit): RepositoryListener {
        habitObservers.add(onChange)
        onChange(habitList.toList())
        return RepositoryListener { habitObservers.remove(onChange) }
    }

    fun observeDone(dayKey: String, onChange: (Set<String>) -> Unit): RepositoryListener {
        val entry = dayKey to onChange
        doneObservers.add(entry)
        onChange(doneByDay[dayKey]?.toSet() ?: emptySet())
        return RepositoryListener { doneObservers.remove(entry) }
    }

    fun observeHistory(days: Long, onChange: (Map<String, Set<String>>) -> Unit): RepositoryListener {
        historyObservers.add(onChange)
        onChange(buildHistorySnapshot(days))
        return RepositoryListener { historyObservers.remove(onChange) }
    }

    fun setDone(dayKey: String, habitId: String, done: Boolean) {
        val set = doneByDay.getOrPut(dayKey) { mutableSetOf() }
        if (done) set.add(habitId) else set.remove(habitId)
        notifyAllObservers()
    }

    private fun buildHistorySnapshot(days: Long): Map<String, Set<String>> {
        val result = linkedMapOf<String, Set<String>>()
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = Calendar.getInstance()
        repeat(days.toInt().coerceAtLeast(1)) {
            val key = fmt.format(cal.time)
            result[key] = doneByDay[key]?.toSet() ?: emptySet()
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
        return result
    }

    private fun notifyAllObservers() {
        val snapshotHabits = habitList.toList()
        habitObservers.forEach { it(snapshotHabits) }
        doneObservers.forEach { (key, callback) ->
            callback(doneByDay[key]?.toSet() ?: emptySet())
        }
        val historySnapshot = buildHistorySnapshot(14)
        historyObservers.forEach { it(historySnapshot) }
    }
}

// ---------------------------------------------------------------- LIVE STORE (UP LIVE)





// ---------------------------------------------------------------- TASK REPOSITORY (UP TASK)



// ---------------------------------------------------------------- SAVE STORE (UP SAVE)

object SaveStore {
    data class ElectricDevice(
        val id: String,
        val name: String,
        val watt: Int,
        val turnedOff: Boolean
    )

    val devices = mutableListOf(
        ElectricDevice("d1", "Charger Laptop & Stopkontak Meja", 65, true),
        ElectricDevice("d2", "Lampu Utama Kamar Kos", 18, false),
        ElectricDevice("d3", "Kipas Angin / AC", 55, false),
        ElectricDevice("d4", "Dispenser / Rice Cooker Standby", 45, true)
    )
}