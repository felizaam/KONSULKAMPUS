package com.example.konsulkampus.ui.konsultasi

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.konsulkampus.R
import com.example.konsulkampus.data.api.KonsultasiFirestore
import com.example.konsulkampus.data.api.KonsultasiRepository

@Composable
fun RiwayatKonsultasiScreen(
    onBackClick: () -> Unit,
    onDetailClick: (String) -> Unit
) {
    val konsultasiRepository = remember { KonsultasiRepository() }

    val backgroundColor = Color(0xFFF7F8FF)
    val primaryColor = Color(0xFF4F6CFF)
    val darkText = Color(0xFF1F2937)
    val grayText = Color(0xFF6B7280)
    val borderColor = Color(0xFFE5E7EB)
    val successColor = Color(0xFF16A34A)
    val warningColor = Color(0xFFF59E0B)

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
            .background(backgroundColor)
            .padding(24.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.back),
            contentDescription = "Kembali",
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
            fontWeight = FontWeight.Bold,
            color = darkText
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Pantau konsultasi online yang sudah kamu ajukan.",
            fontSize = 13.sp,
            color = grayText,
            lineHeight = 18.sp
        )

        Spacer(modifier = Modifier.height(18.dp))

        RiwayatSummaryCard(
            total = riwayatList.size,
            selesai = riwayatList.count { it.isSelesai },
            menunggu = riwayatList.count { !it.isSelesai },
            primaryColor = primaryColor,
            successColor = successColor,
            warningColor = warningColor,
            darkText = darkText,
            grayText = grayText,
            borderColor = borderColor
        )

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = "Daftar Pengajuan",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = darkText
        )

        Spacer(modifier = Modifier.height(12.dp))

        when {
            isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = primaryColor
                    )
                }
            }

            errorMessage != null -> {
                ErrorRiwayatCard(
                    message = errorMessage ?: "Terjadi kesalahan",
                    borderColor = borderColor
                )
            }

            riwayatList.isEmpty() -> {
                EmptyRiwayatCard(
                    darkText = darkText,
                    grayText = grayText,
                    borderColor = borderColor
                )
            }

            else -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(riwayatList) { riwayat ->
                        ModernRiwayatCard(
                            riwayat = riwayat,
                            primaryColor = primaryColor,
                            successColor = successColor,
                            warningColor = warningColor,
                            darkText = darkText,
                            grayText = grayText,
                            borderColor = borderColor,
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

@Composable
fun RiwayatSummaryCard(
    total: Int,
    selesai: Int,
    menunggu: Int,
    primaryColor: Color,
    successColor: Color,
    warningColor: Color,
    darkText: Color,
    grayText: Color,
    borderColor: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Text(
                text = "Ringkasan Riwayat",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = darkText
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SummaryMiniBox(
                    label = "Total",
                    value = total.toString(),
                    color = primaryColor,
                    grayText = grayText,
                    modifier = Modifier.weight(1f)
                )

                SummaryMiniBox(
                    label = "Selesai",
                    value = selesai.toString(),
                    color = successColor,
                    grayText = grayText,
                    modifier = Modifier.weight(1f)
                )

                SummaryMiniBox(
                    label = "Menunggu",
                    value = menunggu.toString(),
                    color = warningColor,
                    grayText = grayText,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun SummaryMiniBox(
    label: String,
    value: String,
    color: Color,
    grayText: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFF7F8FF)
        ),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )

            Spacer(modifier = Modifier.height(3.dp))

            Text(
                text = label,
                fontSize = 11.sp,
                color = grayText
            )
        }
    }
}

@Composable
fun ModernRiwayatCard(
    riwayat: KonsultasiFirestore,
    primaryColor: Color,
    successColor: Color,
    warningColor: Color,
    darkText: Color,
    grayText: Color,
    borderColor: Color,
    onClick: () -> Unit
) {
    val statusText = if (riwayat.isSelesai) {
        "Ditanggapi"
    } else {
        "Menunggu"
    }

    val statusColor = if (riwayat.isSelesai) {
        successColor
    } else {
        warningColor
    }

    val statusBackground = if (riwayat.isSelesai) {
        Color(0xFFE8FFF3)
    } else {
        Color(0xFFFFF7E6)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                onClick()
            },
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFEAF0FF)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(
                            id = if (riwayat.isSelesai) {
                                R.drawable.riwayatselesai
                            } else {
                                R.drawable.pengingatkonsultasi
                            }
                        ),
                        contentDescription = null,
                        modifier = Modifier.size(30.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = riwayat.judul.ifBlank { "Konsultasi Akademik" },
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = darkText,
                        lineHeight = 21.sp
                    )

                    Spacer(modifier = Modifier.height(5.dp))

                    Text(
                        text = riwayat.kategori.ifBlank { "Kategori belum tersedia" },
                        fontSize = 12.sp,
                        color = primaryColor,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = riwayat.deskripsiMasalah.ifBlank { "Tidak ada deskripsi." },
                        fontSize = 12.sp,
                        color = grayText,
                        lineHeight = 17.sp,
                        maxLines = 2
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${riwayat.tanggalPengajuan} • ${riwayat.waktuPengajuan}",
                    fontSize = 12.sp,
                    color = grayText,
                    modifier = Modifier.weight(1f)
                )

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = statusBackground
                    ),
                    shape = RoundedCornerShape(50.dp)
                ) {
                    Text(
                        text = statusText,
                        color = statusColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(
                            horizontal = 10.dp,
                            vertical = 5.dp
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyRiwayatCard(
    darkText: Color,
    grayText: Color,
    borderColor: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(26.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.riwayatkonsultasi),
                contentDescription = null,
                modifier = Modifier.size(72.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Belum ada riwayat",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = darkText
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Konsultasi yang kamu ajukan akan muncul di halaman ini.",
                fontSize = 13.sp,
                color = grayText,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
fun ErrorRiwayatCard(
    message: String,
    borderColor: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Text(
            text = message,
            color = Color.Red,
            modifier = Modifier.padding(18.dp)
        )
    }
}