package com.example.apk.data

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

data class StudentProgressSummary(
    val uid: String,
    val name: String,
    val email: String,
    val habitsDoneCount: Int,
    val totalHabits: Int,
    val waterGlasses: Int,
    val focusMinutes: Int,
    val devicesSavedCount: Int
)

data class SdgContentItem(
    val id: String,
    val title: String,
    val category: String, // "SDG 3 · Sehat", "SDG 4 · Belajar", "SDG 6/7 · Hemat"
    val description: String
)

object AdminRepository {

    private val db = FirebaseFirestore.getInstance()

    // Memuat daftar seluruh mahasiswa beserta progres hari ini dari Firestore
    fun loadStudentsProgress(todayKey: String, onLoaded: (List<StudentProgressSummary>) -> Unit) {
        db.collection("users").get().addOnSuccessListener { userSnap ->
            val studentDocs = userSnap.documents.filter {
                (it.getString("role") ?: "mahasiswa") != "admin"
            }
            if (studentDocs.isEmpty()) {
                onLoaded(emptyList())
                return@addOnSuccessListener
            }

            val results = mutableListOf<StudentProgressSummary>()
            var completedQueries = 0

            studentDocs.forEach { userDoc ->
                val uid = userDoc.id
                val name = userDoc.getString("name") ?: "Mahasiswa"
                val email = userDoc.getString("email") ?: "-"

                // Ambil data progres pada hari ini (users/{uid}/days/{todayKey})
                db.collection("users").document(uid)
                    .collection("days").document(todayKey)
                    .get()
                    .addOnCompleteListener { dayTask ->
                        val daySnap = dayTask.result
                        val rawDone = (daySnap?.get("done") as? List<*>)
                            ?.filterIsInstance<String>()?.toSet() ?: emptySet()
                        val finalDone = if ("pre_leave" in rawDone || "pre_sleep" in rawDone) {
                            rawDone + "save"
                        } else {
                            rawDone - "save"
                        }

                        val water = (daySnap?.getLong("water") ?: 0L).toInt()
                        val focus = (daySnap?.getLong("focusMinutes") ?: 0L).toInt()
                        val leaveList = (daySnap?.get("leave") as? List<*>)?.size ?: 0
                        val sleepList = (daySnap?.get("sleep") as? List<*>)?.size ?: 0

                        results.add(
                            StudentProgressSummary(
                                uid = uid,
                                name = name,
                                email = email,
                                habitsDoneCount = finalDone.size,
                                totalHabits = 6,
                                waterGlasses = water,
                                focusMinutes = focus,
                                devicesSavedCount = leaveList + sleepList
                            )
                        )
                        completedQueries++
                        if (completedQueries == studentDocs.size) {
                            onLoaded(results.sortedByDescending { it.habitsDoneCount })
                        }
                    }
            }
        }.addOnFailureListener {
            onLoaded(emptyList())
        }
    }

    // Mengamati katalog ide / wawasan SDGs yang dikelola Admin
    fun observeSdgContents(onChange: (List<SdgContentItem>) -> Unit): ListenerRegistration {
        return db.collection("sdg_contents").addSnapshotListener { snap, _ ->
            if (snap == null) return@addSnapshotListener
            val list = snap.documents.mapNotNull { d ->
                val title = d.getString("title") ?: return@mapNotNull null
                SdgContentItem(
                    id = d.id,
                    title = title,
                    category = d.getString("category") ?: "SDG 3 · Sehat",
                    description = d.getString("description") ?: ""
                )
            }
            onChange(list)
        }
    }

    fun addSdgContent(title: String, category: String, description: String) {
        db.collection("sdg_contents").add(
            mapOf(
                "title" to title.trim(),
                "category" to category,
                "description" to description.trim(),
                "createdAt" to System.currentTimeMillis()
            )
        )
    }

    fun deleteSdgContent(id: String) {
        db.collection("sdg_contents").document(id).delete()
    }
}