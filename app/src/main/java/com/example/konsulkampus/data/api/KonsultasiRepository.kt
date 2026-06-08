package com.example.konsulkampus.data.api

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class KonsultasiRepository {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()

    private val batasTanggapanDosen = 10 * 1000L

    suspend fun tambahKonsultasi(
        kategori: String,
        judul: String,
        deskripsiMasalah: String
    ): Result<Unit> {
        return try {
            val uid = auth.currentUser?.uid
                ?: return Result.failure(Exception("User belum login"))

            val docRef = firestore.collection("konsultasi").document()

            val tanggalSekarang = SimpleDateFormat(
                "dd MMMM yyyy",
                Locale("id", "ID")
            ).format(Date())

            val waktuSekarang = SimpleDateFormat(
                "HH:mm",
                Locale("id", "ID")
            ).format(Date())

            val konsultasi = KonsultasiFirestore(
                id = docRef.id,
                uid = uid,
                kategori = kategori,
                judul = judul,
                tanggalPengajuan = tanggalSekarang,
                waktuPengajuan = waktuSekarang,
                dosen = "Menunggu dosen",
                deskripsiMasalah = deskripsiMasalah,
                tanggapanDosen = "Belum ada tanggapan dari dosen.",
                status = "Menunggu",
                isSelesai = false,
                createdAt = System.currentTimeMillis(),
                responseNotificationSent = false
            )

            docRef.set(konsultasi).await()

            Result.success(Unit)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getRiwayatKonsultasi(): Result<List<KonsultasiFirestore>> {
        return try {
            val uid = auth.currentUser?.uid
                ?: return Result.failure(Exception("User belum login"))

            updateKonsultasiYangSudahDitanggapi(uid)

            val snapshot = firestore.collection("konsultasi")
                .whereEqualTo("uid", uid)
                .get()
                .await()

            val data = snapshot.documents
                .mapNotNull { document ->
                    document.toObject(KonsultasiFirestore::class.java)
                }
                .sortedByDescending { it.createdAt }

            Result.success(data)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getJumlahRiwayatKonsultasi(): Result<Int> {
        return try {
            val uid = auth.currentUser?.uid
                ?: return Result.failure(Exception("User belum login"))

            updateKonsultasiYangSudahDitanggapi(uid)

            val snapshot = firestore.collection("konsultasi")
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
            val uid = auth.currentUser?.uid
                ?: return Result.failure(Exception("User belum login"))

            updateKonsultasiYangSudahDitanggapi(uid)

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

    private suspend fun updateKonsultasiYangSudahDitanggapi(uid: String) {
        val sekarang = System.currentTimeMillis()

        val snapshot = firestore.collection("konsultasi")
            .whereEqualTo("uid", uid)
            .whereEqualTo("isSelesai", false)
            .get()
            .await()

        snapshot.documents.forEach { document ->
            val konsultasi = document.toObject(KonsultasiFirestore::class.java)

            if (konsultasi != null) {
                val sudahWaktunyaDitanggapi =
                    sekarang - konsultasi.createdAt >= batasTanggapanDosen

                if (sudahWaktunyaDitanggapi) {
                    val tanggapanDummy =
                        "Terima kasih sudah mengajukan konsultasi. Berdasarkan permasalahan yang disampaikan, mahasiswa disarankan untuk menyiapkan data pendukung, mencatat poin-poin penting, dan mengikuti arahan akademik pada jadwal bimbingan berikutnya."

                    firestore.collection("konsultasi")
                        .document(konsultasi.id)
                        .update(
                            mapOf(
                                "status" to "Ditanggapi",
                                "isSelesai" to true,
                                "dosen" to "Dr. Ahmad Pratama, M.Kom.",
                                "tanggapanDosen" to tanggapanDummy,
                                "responseNotificationSent" to true
                            )
                        )
                        .await()

                    if (!konsultasi.responseNotificationSent) {
                        val notifRef = firestore.collection("notifikasi").document()

                        val notifikasi = NotifikasiFirestore(
                            id = notifRef.id,
                            uid = uid,
                            title = "Konsultasi Ditanggapi",
                            time = "Baru saja",
                            desc = "Dosen telah memberikan tanggapan untuk konsultasi: ${konsultasi.judul}",
                            type = "approved",
                            createdAt = sekarang
                        )

                        notifRef.set(notifikasi).await()
                    }
                }
            }
        }
    }
}