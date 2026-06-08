package com.example.konsulkampus.data.remote

import com.example.konsulkampus.data.remote.model.NotifikasiResponse
import com.example.konsulkampus.data.remote.model.ProfilResponse
import com.example.konsulkampus.data.remote.model.RiwayatResponse

class GistRepository {

    private val api = RetrofitClient.apiService

    suspend fun getRiwayat(): Result<List<RiwayatResponse>> {
        return try {
            val response = api.getRiwayat()
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getNotifikasi(): Result<List<NotifikasiResponse>> {
        return try {
            val response = api.getNotifikasi()
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getProfil(): Result<ProfilResponse> {
        return try {
            val response = api.getProfil()
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}