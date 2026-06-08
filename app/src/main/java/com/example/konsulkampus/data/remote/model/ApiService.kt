package com.example.konsulkampus.data.remote

import com.example.konsulkampus.data.remote.model.NotifikasiResponse
import com.example.konsulkampus.data.remote.model.ProfilResponse
import com.example.konsulkampus.data.remote.model.RiwayatResponse
import retrofit2.http.GET

interface ApiService {

    @GET("riwayat.json")
    suspend fun getRiwayat(): List<RiwayatResponse>

    @GET("notifikasi.json")
    suspend fun getNotifikasi(): List<NotifikasiResponse>

    @GET("profil.json")
    suspend fun getProfil(): ProfilResponse
}