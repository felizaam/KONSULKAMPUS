package com.example.konsulkampus.data.remote.model

data class RiwayatResponse(
    val id: String,
    val judul: String,
    val tanggal: String,
    val waktu: String,
    val dosen: String,
    val deskripsiMasalah: String,
    val tanggapanDosen: String,
    val isSelesai: Boolean
)