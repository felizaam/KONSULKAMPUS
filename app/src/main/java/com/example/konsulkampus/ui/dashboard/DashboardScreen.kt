package com.example.konsulkampus.ui.dashboard

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.konsulkampus.R
import com.example.konsulkampus.data.api.AuthRepository
import com.example.konsulkampus.data.api.BookingRepository
import com.example.konsulkampus.data.api.KonsultasiRepository

@Composable
fun DashboardScreen(
    onAjukanClick: () -> Unit,
    onBookingClick: () -> Unit,
    onRiwayatClick: () -> Unit,
    onNotifikasiClick: () -> Unit,
    onProfilClick: () -> Unit
) {
    val backgroundColor = Color(0xFFF7F8FF)
    val primaryColor = Color(0xFF4F6CFF)
    val secondaryColor = Color(0xFF7C5CFF)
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
                    label = {
                        Text("Beranda")
                    },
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
                    label = {
                        Text("Konsultasi")
                    },
                    selected = false,
                    onClick = {
                        onAjukanClick()
                    }
                )

                NavigationBarItem(
                    icon = {
                        Image(
                            painter = painterResource(id = R.drawable.profilbutton),
                            contentDescription = null,
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    label = {
                        Text("Profil")
                    },
                    selected = false,
                    onClick = {
                        onProfilClick()
                    }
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
            HeaderDashboard(
                namaUser = namaUser,
                darkText = darkText,
                grayText = grayText,
                onNotifikasiClick = onNotifikasiClick
            )

            Spacer(modifier = Modifier.height(22.dp))

            HeroDashboardCard(
                primaryColor = primaryColor,
                secondaryColor = secondaryColor,
                onAjukanClick = onAjukanClick,
                onBookingClick = onBookingClick
            )

            Spacer(modifier = Modifier.height(20.dp))

            ActivitySummaryCard(
                jumlahRiwayat = jumlahRiwayat,
                jumlahJadwal = jumlahJadwal,
                jumlahNotif = jumlahNotif,
                darkText = darkText,
                grayText = grayText,
                primaryColor = primaryColor,
                secondaryColor = secondaryColor
            )

            Spacer(modifier = Modifier.height(26.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Menu Utama",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = darkText,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = "4 fitur",
                    fontSize = 12.sp,
                    color = grayText
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                DashboardMenuCard(
                    title = "Ajukan",
                    subtitle = "Konsultasi online",
                    iconRes = R.drawable.konsultasi,
                    backgroundColor = Color(0xFFEAF0FF),
                    iconBackgroundColor = Color.White,
                    titleColor = darkText,
                    subtitleColor = grayText,
                    modifier = Modifier.weight(1f)
                ) {
                    onAjukanClick()
                }

                DashboardMenuCard(
                    title = "Booking",
                    subtitle = "Pertemuan offline",
                    iconRes = R.drawable.bookingjadwal,
                    backgroundColor = Color(0xFFF1EDFF),
                    iconBackgroundColor = Color.White,
                    titleColor = darkText,
                    subtitleColor = grayText,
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
                DashboardMenuCard(
                    title = "Riwayat",
                    subtitle = "Lihat tanggapan",
                    iconRes = R.drawable.riwayatkonsultasi,
                    backgroundColor = Color(0xFFE8FFF3),
                    iconBackgroundColor = Color.White,
                    titleColor = darkText,
                    subtitleColor = grayText,
                    modifier = Modifier.weight(1f)
                ) {
                    onRiwayatClick()
                }

                DashboardMenuCard(
                    title = "Profil",
                    subtitle = "Data akun",
                    iconRes = R.drawable.profil,
                    backgroundColor = Color(0xFFFFF3E8),
                    iconBackgroundColor = Color.White,
                    titleColor = darkText,
                    subtitleColor = grayText,
                    modifier = Modifier.weight(1f)
                ) {
                    onProfilClick()
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}

@Composable
fun HeaderDashboard(
    namaUser: String,
    darkText: Color,
    grayText: Color,
    onNotifikasiClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = "Hi, $namaUser 👋",
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                color = darkText
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Mau konsultasi akademik hari ini?",
                fontSize = 14.sp,
                color = grayText,
                lineHeight = 20.sp
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Box(
            modifier = Modifier
                .size(48.dp)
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
}

@Composable
fun HeroDashboardCard(
    primaryColor: Color,
    secondaryColor: Color,
    onAjukanClick: () -> Unit,
    onBookingClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 6.dp
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            primaryColor,
                            secondaryColor
                        )
                    )
                )
                .padding(22.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Konsultasi Akademik",
                            color = Color.White,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Ajukan konsultasi online atau booking jadwal pertemuan offline dengan dosen.",
                            color = Color(0xFFEAF0FF),
                            fontSize = 13.sp,
                            lineHeight = 19.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Box(
                        modifier = Modifier
                            .size(94.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.butuhbantuanakademik),
                            contentDescription = null,
                            modifier = Modifier.size(76.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = {
                            onAjukanClick()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White
                        ),
                        shape = RoundedCornerShape(50.dp),
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(
                            vertical = 12.dp
                        )
                    ) {
                        Text(
                            text = "Ajukan",
                            color = primaryColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }

                    Button(
                        onClick = {
                            onBookingClick()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White.copy(alpha = 0.20f)
                        ),
                        shape = RoundedCornerShape(50.dp),
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(
                            vertical = 12.dp
                        )
                    ) {
                        Text(
                            text = "Booking",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ActivitySummaryCard(
    jumlahRiwayat: String,
    jumlahJadwal: String,
    jumlahNotif: String,
    darkText: Color,
    grayText: Color,
    primaryColor: Color,
    secondaryColor: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Text(
                text = "Ringkasan Aktivitas",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = darkText
            )

            Spacer(modifier = Modifier.height(16.dp))

            SummaryActivityRow(
                label = "Riwayat konsultasi",
                value = "$jumlahRiwayat data",
                dotColor = primaryColor,
                grayText = grayText,
                darkText = darkText
            )

            Spacer(modifier = Modifier.height(12.dp))

            SummaryActivityRow(
                label = "Booking pertemuan",
                value = "$jumlahJadwal jadwal",
                dotColor = secondaryColor,
                grayText = grayText,
                darkText = darkText
            )

            Spacer(modifier = Modifier.height(12.dp))

            SummaryActivityRow(
                label = "Notifikasi aktif",
                value = "$jumlahNotif pesan",
                dotColor = Color(0xFF22C55E),
                grayText = grayText,
                darkText = darkText
            )
        }
    }
}

@Composable
fun SummaryActivityRow(
    label: String,
    value: String,
    dotColor: Color,
    grayText: Color,
    darkText: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(11.dp)
                .clip(CircleShape)
                .background(dotColor)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = label,
            fontSize = 13.sp,
            color = grayText,
            modifier = Modifier.weight(1f)
        )

        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = darkText
        )
    }
}

@Composable
fun DashboardMenuCard(
    title: String,
    subtitle: String,
    iconRes: Int,
    backgroundColor: Color,
    iconBackgroundColor: Color,
    titleColor: Color,
    subtitleColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(138.dp)
            .clickable {
                onClick()
            },
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor
        ),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(iconBackgroundColor),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = iconRes),
                    contentDescription = title,
                    modifier = Modifier.size(28.dp)
                )
            }

            Column {
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = titleColor
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = subtitleColor,
                    lineHeight = 16.sp
                )
            }
        }
    }
}