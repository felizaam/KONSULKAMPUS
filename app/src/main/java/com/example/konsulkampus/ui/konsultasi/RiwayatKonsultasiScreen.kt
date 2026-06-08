package com.example.konsulkampus.ui.konsultasi

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.konsulkampus.R
import com.example.konsulkampus.data.api.KonsultasiFirestore
import com.example.konsulkampus.data.api.KonsultasiRepository
import com.example.konsulkampus.model.RiwayatKonsultasi
import com.example.konsulkampus.ui.components.RiwayatItem

@Composable
fun RiwayatKonsultasiScreen(
    onBackClick: () -> Unit,
    onDetailClick: (String) -> Unit
) {
    val konsultasiRepository = remember { KonsultasiRepository() }

    var riwayatList by remember {
        mutableStateOf<List<KonsultasiFirestore>>(emptyList())
    }

    var isLoading by remember {
        mutableStateOf(true)
    }

    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }

    LaunchedEffect(Unit) {
        val result = konsultasiRepository.getRiwayatKonsultasi()

        isLoading = false

        if (result.isSuccess) {
            riwayatList = result.getOrDefault(emptyList())
        } else {
            errorMessage = result.exceptionOrNull()?.message ?: "Gagal memuat data riwayat"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(24.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.back),
            contentDescription = "Back",
            modifier = Modifier
                .size(32.dp)
                .clickable {
                    onBackClick()
                }
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Riwayat Konsultasi",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Daftar konsultasi yang pernah dilakukan",
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(24.dp))

        when {
            isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = Color(0xFF3F51B5)
                    )
                }
            }

            errorMessage != null -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = errorMessage ?: "Terjadi kesalahan",
                        color = Color.Red
                    )
                }
            }

            riwayatList.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Belum ada riwayat konsultasi",
                        color = Color.Gray
                    )
                }
            }

            else -> {
                LazyColumn {
                    items(riwayatList) { riwayat ->
                        RiwayatItem(
                            riwayat = RiwayatKonsultasi(
                                id = riwayat.id,
                                judul = riwayat.judul,
                                tanggal = riwayat.tanggalPengajuan,
                                waktu = riwayat.waktuPengajuan,
                                dosen = riwayat.dosen,
                                deskripsiMasalah = riwayat.deskripsiMasalah,
                                tanggapanDosen = riwayat.tanggapanDosen,
                                isSelesai = riwayat.isSelesai
                            ),
                            onClick = {
                                onDetailClick(riwayat.id)
                            }
                        )
                    }
                }
            }
        }
    }
}