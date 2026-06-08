package com.example.konsulkampus.ui.notifikasi

import android.widget.Toast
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.konsulkampus.R
import com.example.konsulkampus.data.api.BookingRepository
import com.example.konsulkampus.data.api.NotifikasiFirestore
import com.example.konsulkampus.ui.components.NotifikasiItem

@Composable
fun NotifikasiScreen(
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val bookingRepository = remember { BookingRepository() }

    var notifikasiList by remember {
        mutableStateOf<List<NotifikasiFirestore>>(emptyList())
    }

    var isLoading by remember {
        mutableStateOf(true)
    }

    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }

    LaunchedEffect(Unit) {
        val result = bookingRepository.getNotifikasiUser()

        isLoading = false

        if (result.isSuccess) {
            notifikasiList = result.getOrDefault(emptyList())
        } else {
            errorMessage = result.exceptionOrNull()?.message ?: "Gagal memuat notifikasi"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(24.dp)
            .verticalScroll(scrollState)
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
            text = "Notifikasi",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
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
                    CircularProgressIndicator(
                        color = Color(0xFF3F51B5)
                    )
                }
            }

            errorMessage != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = errorMessage ?: "Terjadi kesalahan",
                        color = Color.Red
                    )
                }
            }

            notifikasiList.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Belum ada notifikasi",
                        color = Color.Gray
                    )
                }
            }

            else -> {
                notifikasiList.forEachIndexed { index, notifikasi ->
                    if (index == 0) {
                        NotifikasiUtamaCard(
                            notifikasi = notifikasi,
                            onClick = {
                                Toast.makeText(
                                    context,
                                    notifikasi.title,
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        )
                    } else {
                        NotifikasiItem(
                            iconRes = getIconNotifikasi(notifikasi.type),
                            title = notifikasi.title,
                            time = notifikasi.time,
                            desc = notifikasi.desc
                        ) {
                            Toast.makeText(
                                context,
                                notifikasi.title,
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotifikasiUtamaCard(
    notifikasi: NotifikasiFirestore,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
            .clickable {
                onClick()
            },
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        border = BorderStroke(
            2.dp,
            Color(0xFF3F51B5)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Image(
                painter = painterResource(id = getIconNotifikasi(notifikasi.type)),
                contentDescription = null,
                modifier = Modifier.size(40.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = notifikasi.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )

                    Text(
                        text = notifikasi.time,
                        fontSize = 10.sp,
                        color = Color.Gray
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = notifikasi.desc,
                    fontSize = 12.sp,
                    color = Color.DarkGray
                )
            }
        }
    }
}

fun getIconNotifikasi(type: String): Int {
    return when (type) {
        "reminder" -> R.drawable.pengingatkonsultasi
        "approved" -> R.drawable.konsultasidisetujui
        "reschedule" -> R.drawable.jadwaldiubah
        "done" -> R.drawable.konsultasiselesai
        else -> R.drawable.notifikasi
    }
}