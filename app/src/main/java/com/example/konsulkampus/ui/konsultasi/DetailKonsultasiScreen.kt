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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
fun DetailKonsultasiScreen(
    riwayatId: String,
    onBackClick: () -> Unit
) {
    val scrollState = rememberScrollState()
    val konsultasiRepository = remember { KonsultasiRepository() }

    val backgroundColor = Color(0xFFF7F8FF)
    val primaryColor = Color(0xFF4F6CFF)
    val darkText = Color(0xFF1F2937)
    val grayText = Color(0xFF6B7280)
    val borderColor = Color(0xFFE5E7EB)
    val successColor = Color(0xFF16A34A)
    val warningColor = Color(0xFFF59E0B)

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
            .background(backgroundColor)
            .padding(24.dp)
            .verticalScroll(scrollState)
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
            text = "Detail Konsultasi",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = darkText
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Lihat status, isi konsultasi, dan tanggapan dosen.",
            fontSize = 13.sp,
            color = grayText,
            lineHeight = 18.sp
        )

        Spacer(modifier = Modifier.height(22.dp))

        when {
            isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(320.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = primaryColor
                    )
                }
            }

            errorMessage != null -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, borderColor)
                ) {
                    Text(
                        text = errorMessage ?: "Terjadi kesalahan",
                        color = Color.Red,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }

            detail != null -> {
                val currentDetail = detail!!
                val sudahDitanggapi = currentDetail.isSelesai

                DetailHeaderCard(
                    detail = currentDetail,
                    sudahDitanggapi = sudahDitanggapi,
                    primaryColor = primaryColor,
                    successColor = successColor,
                    warningColor = warningColor,
                    darkText = darkText,
                    grayText = grayText,
                    borderColor = borderColor
                )

                Spacer(modifier = Modifier.height(16.dp))

                TimelineKonsultasiCard(
                    sudahDitanggapi = sudahDitanggapi,
                    primaryColor = primaryColor,
                    successColor = successColor,
                    grayText = grayText,
                    darkText = darkText,
                    borderColor = borderColor
                )

                Spacer(modifier = Modifier.height(16.dp))

                ContentCard(
                    title = "Deskripsi Masalah",
                    content = currentDetail.deskripsiMasalah,
                    darkText = darkText,
                    grayText = grayText,
                    borderColor = borderColor
                )

                Spacer(modifier = Modifier.height(16.dp))

                DosenResponseCard(
                    tanggapan = currentDetail.tanggapanDosen,
                    sudahDitanggapi = sudahDitanggapi,
                    darkText = darkText,
                    grayText = grayText,
                    borderColor = borderColor,
                    primaryColor = primaryColor
                )

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun DetailHeaderCard(
    detail: KonsultasiFirestore,
    sudahDitanggapi: Boolean,
    primaryColor: Color,
    successColor: Color,
    warningColor: Color,
    darkText: Color,
    grayText: Color,
    borderColor: Color
) {
    val statusText = if (sudahDitanggapi) {
        "Ditanggapi"
    } else {
        "Menunggu"
    }

    val statusBg = if (sudahDitanggapi) {
        Color(0xFFE8FFF3)
    } else {
        Color(0xFFFFF7E6)
    }

    val statusFg = if (sudahDitanggapi) {
        successColor
    } else {
        warningColor
    }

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
            Row(
                verticalAlignment = Alignment.CenterVertically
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
                            id = if (sudahDitanggapi) {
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
                        text = detail.judul,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = darkText,
                        lineHeight = 22.sp
                    )

                    Spacer(modifier = Modifier.height(5.dp))

                    Text(
                        text = "Konsultasi online",
                        fontSize = 12.sp,
                        color = grayText
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = statusBg
                ),
                shape = RoundedCornerShape(50.dp)
            ) {
                Text(
                    text = statusText,
                    color = statusFg,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(
                        horizontal = 12.dp,
                        vertical = 6.dp
                    )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            DetailInfoRow(
                label = "Kategori",
                value = detail.kategori,
                grayText = grayText,
                darkText = darkText
            )

            Spacer(modifier = Modifier.height(9.dp))

            DetailInfoRow(
                label = "Tanggal diajukan",
                value = detail.tanggalPengajuan,
                grayText = grayText,
                darkText = darkText
            )

            Spacer(modifier = Modifier.height(9.dp))

            DetailInfoRow(
                label = "Waktu diajukan",
                value = detail.waktuPengajuan,
                grayText = grayText,
                darkText = darkText
            )

            Spacer(modifier = Modifier.height(9.dp))

            DetailInfoRow(
                label = "Dosen penanggap",
                value = detail.dosen,
                grayText = grayText,
                darkText = darkText
            )
        }
    }
}

@Composable
fun DetailInfoRow(
    label: String,
    value: String,
    grayText: Color,
    darkText: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            color = grayText,
            modifier = Modifier.weight(1f)
        )

        Text(
            text = value.ifBlank { "-" },
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = darkText,
            modifier = Modifier.weight(1.2f)
        )
    }
}

@Composable
fun TimelineKonsultasiCard(
    sudahDitanggapi: Boolean,
    primaryColor: Color,
    successColor: Color,
    grayText: Color,
    darkText: Color,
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
                text = "Alur Konsultasi",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = darkText
            )

            Spacer(modifier = Modifier.height(16.dp))

            TimelineStep(
                title = "Diajukan",
                description = "Konsultasi berhasil dikirim oleh mahasiswa.",
                isActive = true,
                color = primaryColor,
                darkText = darkText,
                grayText = grayText
            )

            TimelineStep(
                title = "Diproses",
                description = "Konsultasi menunggu tanggapan dari dosen.",
                isActive = true,
                color = primaryColor,
                darkText = darkText,
                grayText = grayText
            )

            TimelineStep(
                title = "Ditanggapi",
                description = "Dosen memberikan arahan terhadap konsultasi.",
                isActive = sudahDitanggapi,
                color = successColor,
                darkText = darkText,
                grayText = grayText
            )
        }
    }
}

@Composable
fun TimelineStep(
    title: String,
    description: String,
    isActive: Boolean,
    color: Color,
    darkText: Color,
    grayText: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(16.dp)
                .clip(CircleShape)
                .background(
                    if (isActive) {
                        color
                    } else {
                        Color(0xFFD1D5DB)
                    }
                )
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (isActive) darkText else grayText
            )

            Spacer(modifier = Modifier.height(3.dp))

            Text(
                text = description,
                fontSize = 12.sp,
                color = grayText,
                lineHeight = 17.sp
            )
        }
    }
}

@Composable
fun ContentCard(
    title: String,
    content: String,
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
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = darkText
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = content.ifBlank { "-" },
                fontSize = 14.sp,
                color = grayText,
                lineHeight = 21.sp
            )
        }
    }
}

@Composable
fun DosenResponseCard(
    tanggapan: String,
    sudahDitanggapi: Boolean,
    darkText: Color,
    grayText: Color,
    borderColor: Color,
    primaryColor: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (sudahDitanggapi) {
                Color.White
            } else {
                Color(0xFFFFF7E6)
            }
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
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFEAF0FF)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "D",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = primaryColor
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Text(
                    text = "Tanggapan Dosen",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = darkText
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = if (tanggapan.isBlank()) {
                    "Belum ada tanggapan dari dosen."
                } else {
                    tanggapan
                },
                fontSize = 14.sp,
                color = if (sudahDitanggapi) grayText else Color(0xFF92400E),
                lineHeight = 21.sp
            )
        }
    }
}