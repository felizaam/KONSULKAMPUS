package com.example.konsulkampus.ui.konsultasi

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import com.example.konsulkampus.ui.components.DetailRow

@Composable
fun DetailKonsultasiScreen(
    riwayatId: String,
    onBackClick: () -> Unit
) {
    val scrollState = rememberScrollState()
    val konsultasiRepository = remember { KonsultasiRepository() }

    var detail by remember { mutableStateOf<KonsultasiFirestore?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(riwayatId) {
        val result = konsultasiRepository.getDetailKonsultasiById(riwayatId)

        isLoading = false

        if (result.isSuccess) {
            detail = result.getOrNull()
        } else {
            errorMessage = result.exceptionOrNull()?.message ?: "Gagal memuat detail konsultasi"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF7F8FF))
            .padding(24.dp)
            .verticalScroll(scrollState)
    ) {
        Image(
            painter = painterResource(id = R.drawable.back),
            contentDescription = "Back",
            modifier = Modifier
                .size(32.dp)
                .clickable { onBackClick() }
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Detail Konsultasi",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1F2937)
        )

        Spacer(modifier = Modifier.height(24.dp))

        when {
            isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color(0xFF4F6CFF))
                }
            }

            errorMessage != null -> {
                Text(
                    text = errorMessage ?: "Terjadi kesalahan",
                    color = Color.Red
                )
            }

            detail != null -> {
                val currentDetail = detail!!
                val isDitanggapi = currentDetail.isSelesai

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                    shape = RoundedCornerShape(22.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp)
                    ) {
                        Text(
                            text = currentDetail.judul,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color(0xFF1F2937)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        StatusBadge(
                            text = currentDetail.status,
                            isDone = isDitanggapi
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        DetailRow("Kategori", currentDetail.kategori)
                        DetailRow("Tanggal diajukan", currentDetail.tanggalPengajuan)
                        DetailRow("Waktu diajukan", currentDetail.waktuPengajuan)
                        DetailRow("Dosen", currentDetail.dosen)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                TimelineCard(isDitanggapi = isDitanggapi)

                Spacer(modifier = Modifier.height(16.dp))

                InfoContentCard(
                    title = "Deskripsi Masalah",
                    content = currentDetail.deskripsiMasalah
                )

                Spacer(modifier = Modifier.height(16.dp))

                InfoContentCard(
                    title = "Tanggapan Dosen",
                    content = currentDetail.tanggapanDosen
                )
            }
        }
    }
}

@Composable
fun StatusBadge(
    text: String,
    isDone: Boolean
) {
    val bg = if (isDone) Color(0xFFE8FFF3) else Color(0xFFFFF7E6)
    val fg = if (isDone) Color(0xFF16A34A) else Color(0xFFF59E0B)

    Card(
        colors = CardDefaults.cardColors(containerColor = bg),
        shape = RoundedCornerShape(50.dp)
    ) {
        Text(
            text = text,
            color = fg,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

@Composable
fun TimelineCard(
    isDitanggapi: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Text(
                text = "Alur Konsultasi",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = Color(0xFF1F2937)
            )

            Spacer(modifier = Modifier.height(14.dp))

            TimelineRow("Diajukan", "Konsultasi berhasil dikirim oleh mahasiswa.", true)
            TimelineRow("Menunggu", "Menunggu dosen membaca konsultasi.", true)
            TimelineRow("Ditanggapi", "Dosen memberikan tanggapan konsultasi.", isDitanggapi)
        }
    }
}

@Composable
fun TimelineRow(
    title: String,
    desc: String,
    isActive: Boolean
) {
    Row(
        modifier = Modifier.padding(bottom = 12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(14.dp)
                .background(
                    color = if (isActive) Color(0xFF4F6CFF) else Color(0xFFD1D5DB),
                    shape = RoundedCornerShape(50.dp)
                )
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = Color(0xFF1F2937)
            )

            Text(
                text = desc,
                fontSize = 12.sp,
                color = Color(0xFF6B7280)
            )
        }
    }
}

@Composable
fun InfoContentCard(
    title: String,
    content: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = Color(0xFF1F2937)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = content,
                fontSize = 14.sp,
                color = Color(0xFF4B5563),
                lineHeight = 20.sp
            )
        }
    }
}