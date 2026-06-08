package com.example.konsulkampus.data.api

data class KonsultasiFirestore(
    val id: String = "",
    val uid: String = "",
    val kategori: String = "",
    val judul: String = "",
    val tanggalPengajuan: String = "",
    val waktuPengajuan: String = "",
    val dosen: String = "Menunggu dosen",
    val deskripsiMasalah: String = "",
    val tanggapanDosen: String = "Belum ada tanggapan dari dosen.",
    val status: String = "Menunggu",
    val isSelesai: Boolean = false,
    val createdAt: Long = 0L,
    val responseNotificationSent: Boolean = false
)