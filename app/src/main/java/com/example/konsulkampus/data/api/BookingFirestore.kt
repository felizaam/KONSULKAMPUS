package com.example.konsulkampus.data.api

data class BookingFirestore(
    val id: String = "",
    val uid: String = "",
    val tanggal: String = "",
    val waktu: String = "",
    val status: String = "",
    val createdAt: Long = 0L
)