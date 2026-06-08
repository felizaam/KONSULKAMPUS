package com.example.konsulkampus.data.api

data class NotifikasiFirestore(
    val id: String = "",
    val uid: String = "",
    val title: String = "",
    val time: String = "",
    val desc: String = "",
    val type: String = "",
    val createdAt: Long = 0L
)