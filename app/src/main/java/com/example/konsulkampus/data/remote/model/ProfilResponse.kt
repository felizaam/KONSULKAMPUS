package com.example.konsulkampus.data.remote.model

data class ProfilResponse(
    val uid: String,
    val nama: String,
    val email: String,
    val npm: String,
    val role: String,
    val dataPribadi: ProfilMenuContent,
    val ubahPassword: ProfilMenuContent,
    val bantuan: ProfilMenuContent,
    val tentangAplikasi: ProfilMenuContent
)

data class ProfilMenuContent(
    val title: String,
    val content: String
)