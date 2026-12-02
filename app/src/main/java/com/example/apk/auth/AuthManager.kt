// LOKASI FILE: app/src/main/java/com/example/apk/auth/AuthManager.kt
package com.example.apk.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.apk.ui.ADMIN_EMAIL
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

object AuthManager {
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val db: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

    var isLoggedIn by mutableStateOf(auth.currentUser != null)
        private set

    var displayName by mutableStateOf(resolveInitialName())
        private set

    var email by mutableStateOf(auth.currentUser?.email.orEmpty())
        private set

    var isAdmin by mutableStateOf(
        auth.currentUser?.email?.trim()?.equals(ADMIN_EMAIL, ignoreCase = true) == true
    )
        private set

    init {
        auth.currentUser?.let { user ->
            fetchUserRoleAndProfile(user.uid, user.email.orEmpty())
        }
    }

    private fun resolveInitialName(): String {
        val user = auth.currentUser ?: return ""
        val profileName = user.displayName?.trim().orEmpty()
        if (profileName.isNotEmpty()) return profileName
        return user.email?.substringBefore("@")
            ?.replaceFirstChar { it.uppercaseChar() }
            .orEmpty()
    }

    private fun fetchUserRoleAndProfile(uid: String, userEmail: String) {
        db.collection("users").document(uid).get()
            .addOnSuccessListener { doc ->
                val firestoreName = doc.getString("name")?.trim().orEmpty()
                if (firestoreName.isNotEmpty()) {
                    displayName = firestoreName
                }
                val role = doc.getString("role")
                isAdmin = role == "admin" || userEmail.trim().equals(ADMIN_EMAIL, ignoreCase = true)
            }
    }

    private fun refreshStateFromFirebase() {
        val user = auth.currentUser
        isLoggedIn = user != null
        email = user?.email.orEmpty()
        displayName = resolveInitialName()
        isAdmin = email.trim().equals(ADMIN_EMAIL, ignoreCase = true)
        if (user != null) {
            fetchUserRoleAndProfile(user.uid, email)
        }
    }

    private fun syncUserDocument(
        uid: String,
        name: String,
        userEmail: String,
        onComplete: (() -> Unit)? = null
    ) {
        val docRef = db.collection("users").document(uid)
        docRef.get()
            .addOnSuccessListener { existing ->
                val currentRole = existing.getString("role")
                val resolvedRole = when {
                    userEmail.trim().equals(ADMIN_EMAIL, ignoreCase = true) -> "admin"
                    currentRole == "admin" -> "admin"
                    else -> "student"
                }
                isAdmin = resolvedRole == "admin"

                val data = hashMapOf<String, Any>(
                    "email" to userEmail,
                    "role" to resolvedRole,
                    "active" to (existing.getBoolean("active") ?: true)
                )
                if (name.isNotBlank()) {
                    data["name"] = name
                }
                docRef.set(data, SetOptions.merge())
                    .addOnCompleteListener { onComplete?.invoke() }
            }
            .addOnFailureListener {
                onComplete?.invoke()
            }
    }

    fun updateLocalDisplayName(newName: String) {
        if (newName.isNotBlank()) {
            displayName = newName.trim()
        }
    }

    fun signIn(
        inputEmail: String,
        inputPassword: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        val cleanEmail = inputEmail.trim()
        auth.signInWithEmailAndPassword(cleanEmail, inputPassword)
            .addOnSuccessListener { result ->
                refreshStateFromFirebase()
                val user = result.user
                if (user != null) {
                    syncUserDocument(user.uid, displayName, cleanEmail) {
                        onResult(true, null)
                    }
                } else {
                    onResult(true, null)
                }
            }
            .addOnFailureListener { e ->
                val msg = when (e) {
                    is FirebaseAuthInvalidUserException -> "Akun tidak ditemukan. Silakan daftar terlebih dahulu."
                    is FirebaseAuthInvalidCredentialsException -> "Email atau kata sandi salah."
                    else -> e.localizedMessage ?: "Gagal masuk. Periksa koneksi internetmu."
                }
                onResult(false, msg)
            }
    }

    fun register(
        fullName: String,
        inputEmail: String,
        inputPassword: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        val cleanName = fullName.trim()
        val cleanEmail = inputEmail.trim()

        auth.createUserWithEmailAndPassword(cleanEmail, inputPassword)
            .addOnSuccessListener { result ->
                val user = result.user
                if (user != null) {
                    val profileUpdates = UserProfileChangeRequest.Builder()
                        .setDisplayName(cleanName)
                        .build()
                    user.updateProfile(profileUpdates)
                        .addOnCompleteListener {
                            isLoggedIn = true
                            displayName = cleanName
                            email = cleanEmail
                            syncUserDocument(user.uid, cleanName, cleanEmail) {
                                onResult(true, null)
                            }
                        }
                } else {
                    refreshStateFromFirebase()
                    onResult(true, null)
                }
            }
            .addOnFailureListener { e ->
                val msg = when (e) {
                    is FirebaseAuthUserCollisionException -> "Email sudah terdaftar. Silakan masuk."
                    is FirebaseAuthInvalidCredentialsException -> "Format email tidak valid atau sandi terlalu lemah."
                    else -> e.localizedMessage ?: "Pendaftaran gagal. Coba lagi."
                }
                onResult(false, msg)
            }
    }

    fun resetPassword(
        inputEmail: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        val cleanEmail = inputEmail.trim()
        auth.sendPasswordResetEmail(cleanEmail)
            .addOnSuccessListener {
                onResult(true, null)
            }
            .addOnFailureListener { e ->
                val msg = when (e) {
                    is FirebaseAuthInvalidUserException -> "Email tidak terdaftar di sistem."
                    else -> e.localizedMessage ?: "Gagal mengirim email reset kata sandi."
                }
                onResult(false, msg)
            }
    }

    // Mengecek role di Firestore: "admin" atau selain itu
    fun fetchUserRole(onResult: (String) -> Unit) {
        val user = auth.currentUser
        if (user == null) {
            onResult("student")
            return
        }
        db.collection("users").document(user.uid).get()
            .addOnSuccessListener { doc ->
                val role = doc.getString("role")
                val isAdminUser = role == "admin" ||
                        user.email.orEmpty().trim().equals(ADMIN_EMAIL, ignoreCase = true)
                isAdmin = isAdminUser
                onResult(if (isAdminUser) "admin" else (role ?: "student"))
            }
            .addOnFailureListener {
                val byEmail = user.email.orEmpty().trim().equals(ADMIN_EMAIL, ignoreCase = true)
                onResult(if (byEmail) "admin" else "student")
            }
    }

    fun signOut() {
        auth.signOut()
        isLoggedIn = false
        isAdmin = false
        displayName = ""
        email = ""
    }
}