package com.example.konsulkampus.ui.dashboard

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.konsulkampus.R
import com.example.konsulkampus.data.api.AuthRepository
import com.example.konsulkampus.data.api.BookingRepository
import com.example.konsulkampus.data.api.KonsultasiRepository
import com.example.konsulkampus.ui.components.MenuBox

@Composable
fun DashboardScreen(
    onAjukanClick: () -> Unit,
    onBookingClick: () -> Unit,
    onRiwayatClick: () -> Unit,
    onNotifikasiClick: () -> Unit,
    onProfilClick: () -> Unit
) {
    val backgroundColor = Color(0xFFF7F8FF)
    val primaryBlue = Color(0xFF4F6CFF)
    val secondaryPurple = Color(0xFF7C5CFF)
    val darkText = Color(0xFF1F2937)
    val grayText = Color(0xFF6B7280)

    val authRepository = remember { AuthRepository() }
    val konsultasiRepository = remember { KonsultasiRepository() }
    val bookingRepository = remember { BookingRepository() }

    var namaUser by remember { mutableStateOf("Mahasiswa") }
    var jumlahRiwayat by remember { mutableStateOf("0") }
    var jumlahJadwal by remember { mutableStateOf("0") }
    var jumlahNotif by remember { mutableStateOf("0") }

    LaunchedEffect(Unit) {
        val profileResult = authRepository.getCurrentMahasiswaProfile()
        if (profileResult.isSuccess) {
            namaUser = profileResult.getOrNull()?.nama ?: "Mahasiswa"
        }

        val riwayatResult = konsultasiRepository.getJumlahRiwayatKonsultasi()
        if (riwayatResult.isSuccess) {
            jumlahRiwayat = riwayatResult.getOrNull()?.toString() ?: "0"
        }

        val bookingResult = bookingRepository.getJumlahBookingUser()
        if (bookingResult.isSuccess) {
            jumlahJadwal = bookingResult.getOrNull()?.toString() ?: "0"
        }

        val notifResult = bookingRepository.getJumlahNotifikasiUser()
        if (notifResult.isSuccess) {
            jumlahNotif = notifResult.getOrNull()?.toString() ?: "0"
        }
    }

    Scaffold(
        containerColor = backgroundColor,
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    icon = {
                        Image(
                            painter = painterResource(id = R.drawable.homebutton),
                            contentDescription = null,
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    label = { Text("Beranda") },
                    selected = true,
                    onClick = { }
                )

                NavigationBarItem(
                    icon = {
                        Image(
                            painter = painterResource(id = R.drawable.konsultasibutton),
                            contentDescription = null,
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    label = { Text("Konsultasi") },
                    selected = false,
                    onClick = { onAjukanClick() }
                )

                NavigationBarItem(
                    icon = {
                        Image(
                            painter = painterResource(id = R.drawable.profilbutton),
                            contentDescription = null,
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    label = { Text("Profil") },
                    selected = false,
                    onClick = { onProfilClick() }
                )
            }
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundColor)
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Hi, $namaUser 👋",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = darkText
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Kelola konsultasi akademikmu dengan mudah.",
                        color = grayText,
                        fontSize = 14.sp,
                        lineHeight = 19.sp
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .clickable {
                            onNotifikasiClick()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.notifikasi),
                        contentDescription = "Notifikasi",
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    primaryBlue,
                                    secondaryPurple
                                )
                            )
                        )
                        .padding(22.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "Butuh bantuan\nakademik?",
                                color = Color.White,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 28.sp
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "Ajukan konsultasi online atau booking jadwal pertemuan offline dengan dosen.",
                                color = Color(0xFFEAF0FF),
                                fontSize = 12.sp,
                                lineHeight = 17.sp
                            )

                            Spacer(modifier = Modifier.height(18.dp))

                            Button(
                                onClick = { onAjukanClick() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White
                                ),
                                shape = RoundedCornerShape(50.dp),
                                contentPadding = PaddingValues(
                                    horizontal = 18.dp,
                                    vertical = 10.dp
                                )
                            ) {
                                Text(
                                    text = "Ajukan Sekarang",
                                    color = primaryBlue,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Box(
                            modifier = Modifier
                                .size(96.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.butuhbantuanakademik),
                                contentDescription = null,
                                modifier = Modifier.size(78.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            ActivitySummaryPanel(
                jumlahRiwayat = jumlahRiwayat,
                jumlahJadwal = jumlahJadwal,
                jumlahNotif = jumlahNotif
            )

            Spacer(modifier = Modifier.height(26.dp))

            Text(
                text = "Menu Utama",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = darkText
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                MenuBox(
                    title = "Konsultasi",
                    subtitle = "Ajukan online",
                    iconResId = R.drawable.konsultasi,
                    backgroundColor = Color(0xFFEAF0FF),
                    iconBackgroundColor = Color.White,
                    modifier = Modifier.weight(1f)
                ) {
                    onAjukanClick()
                }

                MenuBox(
                    title = "Booking",
                    subtitle = "Pertemuan offline",
                    iconResId = R.drawable.bookingjadwal,
                    backgroundColor = Color(0xFFF1EDFF),
                    iconBackgroundColor = Color.White,
                    modifier = Modifier.weight(1f)
                ) {
                    onBookingClick()
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                MenuBox(
                    title = "Riwayat",
                    subtitle = "Lihat catatan",
                    iconResId = R.drawable.riwayatkonsultasi,
                    backgroundColor = Color(0xFFE8FFF3),
                    iconBackgroundColor = Color.White,
                    modifier = Modifier.weight(1f)
                ) {
                    onRiwayatClick()
                }

                MenuBox(
                    title = "Profil",
                    subtitle = "Data akun",
                    iconResId = R.drawable.profil,
                    backgroundColor = Color(0xFFFFF3E8),
                    iconBackgroundColor = Color.White,
                    modifier = Modifier.weight(1f)
                ) {
                    onProfilClick()
                }
            }

            Spacer(modifier = Modifier.height(26.dp))
        }
    }
}

@Composable
fun ActivitySummaryPanel(
    jumlahRiwayat: String,
    jumlahJadwal: String,
    jumlahNotif: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = Color.White,
                shape = RoundedCornerShape(22.dp)
            )
            .padding(18.dp)
    ) {
        Text(
            text = "Ringkasan Aktivitas",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1F2937)
        )

        Spacer(modifier = Modifier.height(14.dp))

        SummaryRow(
            label = "Riwayat konsultasi",
            value = "$jumlahRiwayat data",
            dotColor = Color(0xFF4F6CFF)
        )

        Spacer(modifier = Modifier.height(10.dp))

        SummaryRow(
            label = "Booking pertemuan",
            value = "$jumlahJadwal jadwal",
            dotColor = Color(0xFF7C5CFF)
        )

        Spacer(modifier = Modifier.height(10.dp))

        SummaryRow(
            label = "Notifikasi aktif",
            value = "$jumlahNotif pesan",
            dotColor = Color(0xFF22C55E)
        )
    }
}

@Composable
fun SummaryRow(
    label: String,
    value: String,
    dotColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(
                    color = dotColor,
                    shape = CircleShape
                )
        )

        Spacer(modifier = Modifier.width(10.dp))

        Text(
            text = label,
            fontSize = 13.sp,
            color = Color(0xFF6B7280),
            modifier = Modifier.weight(1f)
        )

        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1F2937)
        )
    }
}