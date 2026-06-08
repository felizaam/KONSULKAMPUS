package com.example.konsulkampus.data.api

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class BookingRepository {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()

    suspend fun tambahBooking(
        tanggal: String,
        waktu: String
    ): Result<Unit> {
        return try {
            val uid = auth.currentUser?.uid
                ?: return Result.failure(Exception("User belum login"))

            val bookingRef = firestore.collection("booking").document()
            val notifikasiRef = firestore.collection("notifikasi").document()

            val createdAt = System.currentTimeMillis()

            val booking = BookingFirestore(
                id = bookingRef.id,
                uid = uid,
                tanggal = tanggal,
                waktu = waktu,
                status = "Menunggu Konfirmasi",
                createdAt = createdAt
            )

            val notifikasi = NotifikasiFirestore(
                id = notifikasiRef.id,
                uid = uid,
                title = "Pengingat Konsultasi",
                time = "Baru saja",
                desc = "Kamu berhasil menambahkan jadwal konsultasi pada $tanggal pukul $waktu",
                type = "reminder",
                createdAt = createdAt
            )

            val batch = firestore.batch()

            batch.set(bookingRef, booking)
            batch.set(notifikasiRef, notifikasi)

            batch.commit().await()

            Result.success(Unit)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getJumlahBookingUser(): Result<Int> {
        return try {
            val uid = auth.currentUser?.uid
                ?: return Result.failure(Exception("User belum login"))

            val snapshot = firestore.collection("booking")
                .whereEqualTo("uid", uid)
                .get()
                .await()

            Result.success(snapshot.size())

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getJumlahNotifikasiUser(): Result<Int> {
        return try {
            val uid = auth.currentUser?.uid
                ?: return Result.failure(Exception("User belum login"))

            val snapshot = firestore.collection("notifikasi")
                .whereEqualTo("uid", uid)
                .get()
                .await()

            Result.success(snapshot.size())

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getDetailKonsultasiById(
        id: String
    ): Result<KonsultasiFirestore> {
        return try {
            val document = firestore.collection("konsultasi")
                .document(id)
                .get()
                .await()

            if (!document.exists()) {
                return Result.failure(Exception("Data konsultasi tidak ditemukan"))
            }

            val data = document.toObject(KonsultasiFirestore::class.java)
                ?: return Result.failure(Exception("Data konsultasi kosong"))

            Result.success(data)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getNotifikasiUser(): Result<List<NotifikasiFirestore>> {
        return try {
            val uid = auth.currentUser?.uid
                ?: return Result.failure(Exception("User belum login"))

            val snapshot = firestore.collection("notifikasi")
                .whereEqualTo("uid", uid)
                .get()
                .await()

            val data = snapshot.documents
                .mapNotNull { document ->
                    document.toObject(NotifikasiFirestore::class.java)
                }
                .sortedByDescending { it.createdAt }

            Result.success(data)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}