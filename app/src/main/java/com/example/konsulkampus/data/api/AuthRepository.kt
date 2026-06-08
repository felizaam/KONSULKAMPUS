package com.example.konsulkampus.data.api

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import com.example.konsulkampus.data.api.MahasiswaProfile

class AuthRepository {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()

    suspend fun registerMahasiswa(
        nama: String,
        email: String,
        npm: String,
        password: String
    ): Result<Unit> {
        return try {
            val authResult = auth.createUserWithEmailAndPassword(
                email,
                password
            ).await()

            val uid = authResult.user?.uid
                ?: return Result.failure(Exception("User ID tidak ditemukan"))

            val mahasiswa = hashMapOf(
                "uid" to uid,
                "nama" to nama,
                "email" to email,
                "npm" to npm,
                "role" to "mahasiswa"
            )

            firestore.collection("mahasiswa")
                .document(uid)
                .set(mahasiswa)
                .await()

            Result.success(Unit)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun loginMahasiswa(
        email: String,
        password: String
    ): Result<Unit> {
        return try {
            auth.signInWithEmailAndPassword(
                email,
                password
            ).await()

            Result.success(Unit)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun resetPassword(
        email: String
    ): Result<Unit> {
        return try {
            auth.sendPasswordResetEmail(email).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getCurrentMahasiswaProfile(): Result<MahasiswaProfile> {
        return try {
            val uid = auth.currentUser?.uid
                ?: return Result.failure(Exception("User belum login"))

            val document = firestore.collection("mahasiswa")
                .document(uid)
                .get()
                .await()

            if (!document.exists()) {
                return Result.failure(Exception("Data mahasiswa tidak ditemukan"))
            }

            val profile = MahasiswaProfile(
                uid = document.getString("uid") ?: uid,
                nama = document.getString("nama") ?: "",
                email = document.getString("email") ?: "",
                npm = document.getString("npm") ?: "",
                role = document.getString("role") ?: "mahasiswa"
            )

            Result.success(profile)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun logout() {
        auth.signOut()
    }

    fun isUserLoggedIn(): Boolean {
        return auth.currentUser != null
    }

    fun getCurrentUserId(): String? {
        return auth.currentUser?.uid
    }

    fun getCurrentUserEmail(): String? {
        return auth.currentUser?.email
    }
}