package com.example.konsulkampus.ui.konsultasi

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.konsulkampus.R
import com.example.konsulkampus.data.api.BookingRepository
import com.example.konsulkampus.model.databaseWaktuBooking
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class TanggalKalender(
    val angkaTanggal: String,
    val tanggalLengkap: String,
    val isCurrentMonth: Boolean
)

@Composable
fun BookingJadwalScreen(
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    val bookingRepository = remember { BookingRepository() }

    val backgroundColor = Color(0xFFF7F8FF)
    val primaryColor = Color(0xFF4F6CFF)
    val softBlue = Color(0xFFEAF0FF)
    val darkText = Color(0xFF1F2937)
    val grayText = Color(0xFF6B7280)
    val borderColor = Color(0xFFE5E7EB)

    var selectedDate by remember { mutableStateOf<TanggalKalender?>(null) }
    var selectedTime by remember { mutableStateOf<String?>(null) }
    var currentMonthOffset by remember { mutableStateOf(0) }
    var isLoading by remember { mutableStateOf(false) }

    val bulanTahun = remember(currentMonthOffset) {
        getBulanTahun(currentMonthOffset)
    }

    val tanggalKalender = remember(currentMonthOffset) {
        generateTanggalKalender(currentMonthOffset)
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
            text = "Booking Jadwal",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = darkText
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Pilih jadwal secara online untuk pertemuan konsultasi offline dengan dosen.",
            fontSize = 13.sp,
            color = grayText,
            lineHeight = 18.sp
        )

        Spacer(modifier = Modifier.height(18.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = softBlue
            ),
            shape = RoundedCornerShape(18.dp),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 1.dp
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Konsep Booking",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = darkText
                )

                Spacer(modifier = Modifier.height(10.dp))

                BookingSummaryRow(
                    label = "Booking",
                    value = "Online melalui aplikasi"
                )

                Spacer(modifier = Modifier.height(6.dp))

                BookingSummaryRow(
                    label = "Pertemuan",
                    value = "Offline dengan dosen"
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = "Pilih Tanggal",
            fontWeight = FontWeight.Bold,
            color = darkText
        )

        Spacer(modifier = Modifier.height(8.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            border = BorderStroke(
                1.dp,
                borderColor
            ),
            shape = RoundedCornerShape(22.dp),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 3.dp
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.backtanggal),
                        contentDescription = "Bulan sebelumnya",
                        modifier = Modifier
                            .size(26.dp)
                            .clickable {
                                currentMonthOffset = currentMonthOffset - 1
                                selectedDate = null
                            }
                    )

                    Text(
                        text = bulanTahun,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = darkText
                    )

                    Image(
                        painter = painterResource(id = R.drawable.backtanggal),
                        contentDescription = "Bulan selanjutnya",
                        modifier = Modifier
                            .size(26.dp)
                            .rotate(180f)
                            .clickable {
                                currentMonthOffset = currentMonthOffset + 1
                                selectedDate = null
                            }
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    DayHeader("Min", Modifier.weight(1f))
                    DayHeader("Sen", Modifier.weight(1f))
                    DayHeader("Sel", Modifier.weight(1f))
                    DayHeader("Rab", Modifier.weight(1f))
                    DayHeader("Kam", Modifier.weight(1f))
                    DayHeader("Jum", Modifier.weight(1f))
                    DayHeader("Sab", Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(8.dp))

                var mingguIndex = 0
                while (mingguIndex < 6) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        var hariIndex = 0
                        while (hariIndex < 7) {
                            val index = mingguIndex * 7 + hariIndex
                            val tanggal = tanggalKalender[index]
                            val isSelected =
                                selectedDate?.tanggalLengkap == tanggal.tanggalLengkap

                            DateCell(
                                tanggal = tanggal,
                                isSelected = isSelected,
                                primaryColor = primaryColor,
                                modifier = Modifier.weight(1f)
                            ) {
                                if (tanggal.isCurrentMonth) {
                                    selectedDate = tanggal
                                }
                            }

                            hariIndex = hariIndex + 1
                        }
                    }

                    mingguIndex = mingguIndex + 1
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = softBlue
            ),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(
                modifier = Modifier.padding(14.dp)
            ) {
                Text(
                    text = "Ringkasan Tanggal",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = darkText
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = selectedDate?.tanggalLengkap ?: "Belum memilih tanggal",
                    fontSize = 13.sp,
                    color = grayText
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Pilih Waktu",
            fontWeight = FontWeight.Bold,
            color = darkText
        )

        Spacer(modifier = Modifier.height(8.dp))

        val waktuList = databaseWaktuBooking
        var waktuIndex = 0

        while (waktuIndex < waktuList.size) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                val waktuPertama = waktuList[waktuIndex]

                TimeCard(
                    waktu = waktuPertama.waktu,
                    isSelected = selectedTime == waktuPertama.waktu,
                    primaryColor = primaryColor,
                    borderColor = borderColor,
                    modifier = Modifier.weight(1f)
                ) {
                    selectedTime = waktuPertama.waktu
                }

                if (waktuIndex + 1 < waktuList.size) {
                    val waktuKedua = waktuList[waktuIndex + 1]

                    TimeCard(
                        waktu = waktuKedua.waktu,
                        isSelected = selectedTime == waktuKedua.waktu,
                        primaryColor = primaryColor,
                        borderColor = borderColor,
                        modifier = Modifier.weight(1f)
                    ) {
                        selectedTime = waktuKedua.waktu
                    }
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            waktuIndex = waktuIndex + 2
        }

        Spacer(modifier = Modifier.height(14.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            border = BorderStroke(
                1.dp,
                borderColor
            ),
            shape = RoundedCornerShape(22.dp),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 2.dp
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Ringkasan Booking",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = darkText
                )

                Spacer(modifier = Modifier.height(10.dp))

                BookingSummaryRow(
                    label = "Tanggal",
                    value = selectedDate?.tanggalLengkap ?: "Belum dipilih"
                )

                Spacer(modifier = Modifier.height(7.dp))

                BookingSummaryRow(
                    label = "Waktu",
                    value = selectedTime ?: "Belum dipilih"
                )

                Spacer(modifier = Modifier.height(7.dp))

                BookingSummaryRow(
                    label = "Booking",
                    value = "Online melalui aplikasi"
                )

                Spacer(modifier = Modifier.height(7.dp))

                BookingSummaryRow(
                    label = "Pertemuan",
                    value = "Offline dengan dosen"
                )
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        Button(
            onClick = {
                if (selectedDate == null || selectedTime == null) {
                    Toast.makeText(
                        context,
                        "Silakan pilih tanggal dan waktu",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@Button
                }

                isLoading = true

                val tanggalLengkap = selectedDate?.tanggalLengkap ?: "-"
                val waktuLengkap = selectedTime ?: "-"

                scope.launch {
                    bookingRepository.tambahBooking(
                        tanggal = tanggalLengkap,
                        waktu = waktuLengkap
                    )

                    isLoading = false

                    Toast.makeText(
                        context,
                        "Booking online berhasil. Jadwal pertemuan offline masuk ke notifikasi.",
                        Toast.LENGTH_LONG
                    ).show()

                    onBackClick()
                }
            },
            enabled = !isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = primaryColor
            ),
            shape = RoundedCornerShape(18.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            } else {
                Text(
                    text = "Simpan Booking",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun DayHeader(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        color = Color(0xFF6B7280),
        modifier = modifier,
        textAlign = TextAlign.Center
    )
}

@Composable
fun DateCell(
    tanggal: TanggalKalender,
    isSelected: Boolean,
    primaryColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(3.dp)
            .clip(CircleShape)
            .background(
                if (isSelected) {
                    primaryColor
                } else {
                    Color.Transparent
                }
            )
            .clickable {
                onClick()
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = tanggal.angkaTanggal,
            color =
                if (isSelected) {
                    Color.White
                } else if (!tanggal.isCurrentMonth) {
                    Color(0xFFCBD5E1)
                } else {
                    Color(0xFF1F2937)
                },
            fontWeight =
                if (isSelected) {
                    FontWeight.Bold
                } else {
                    FontWeight.Normal
                },
            fontSize = 14.sp
        )
    }
}

@Composable
fun TimeCard(
    waktu: String,
    isSelected: Boolean,
    primaryColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(45.dp)
            .clickable {
                onClick()
            },
        colors = CardDefaults.cardColors(
            containerColor =
                if (isSelected) {
                    primaryColor
                } else {
                    Color.White
                }
        ),
        border = BorderStroke(
            1.dp,
            if (isSelected) {
                Color.Transparent
            } else {
                borderColor
            }
        ),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isSelected) 2.dp else 1.dp
        )
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = waktu,
                fontSize = 14.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color =
                    if (isSelected) {
                        Color.White
                    } else {
                        Color(0xFF1F2937)
                    }
            )
        }
    }
}

@Composable
fun BookingSummaryRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = Color(0xFF6B7280),
            modifier = Modifier.weight(1f)
        )

        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1F2937),
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1.5f)
        )
    }
}

fun getBulanTahun(monthOffset: Int): String {
    val localeIndonesia = Locale("id", "ID")
    val calendar = Calendar.getInstance()
    calendar.add(Calendar.MONTH, monthOffset)

    val formatter = SimpleDateFormat("MMMM yyyy", localeIndonesia)
    return formatter.format(calendar.time)
}

fun generateTanggalKalender(monthOffset: Int): ArrayList<TanggalKalender> {
    val localeIndonesia = Locale("id", "ID")
    val calendar = Calendar.getInstance()

    calendar.add(Calendar.MONTH, monthOffset)
    calendar.set(Calendar.DAY_OF_MONTH, 1)

    val selectedMonth = calendar.get(Calendar.MONTH)
    val selectedYear = calendar.get(Calendar.YEAR)
    val firstDayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
    val daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)

    val result = ArrayList<TanggalKalender>()
    val formatTanggalLengkap = SimpleDateFormat("EEEE, dd MMMM yyyy", localeIndonesia)

    val previousMonthCalendar = calendar.clone() as Calendar
    previousMonthCalendar.add(Calendar.MONTH, -1)
    val daysInPreviousMonth = previousMonthCalendar.getActualMaximum(Calendar.DAY_OF_MONTH)

    val emptyBefore = firstDayOfWeek - Calendar.SUNDAY

    var i = emptyBefore
    while (i >= 1) {
        val day = daysInPreviousMonth - i + 1
        val tempCalendar = calendar.clone() as Calendar
        tempCalendar.add(Calendar.MONTH, -1)
        tempCalendar.set(Calendar.DAY_OF_MONTH, day)

        result.add(
            TanggalKalender(
                angkaTanggal = day.toString(),
                tanggalLengkap = formatTanggalLengkap.format(tempCalendar.time),
                isCurrentMonth = false
            )
        )

        i = i - 1
    }

    var day = 1
    while (day <= daysInMonth) {
        val tempCalendar = Calendar.getInstance()
        tempCalendar.set(Calendar.YEAR, selectedYear)
        tempCalendar.set(Calendar.MONTH, selectedMonth)
        tempCalendar.set(Calendar.DAY_OF_MONTH, day)

        result.add(
            TanggalKalender(
                angkaTanggal = day.toString(),
                tanggalLengkap = formatTanggalLengkap.format(tempCalendar.time),
                isCurrentMonth = true
            )
        )

        day = day + 1
    }

    var nextDay = 1
    while (result.size < 42) {
        val tempCalendar = calendar.clone() as Calendar
        tempCalendar.add(Calendar.MONTH, 1)
        tempCalendar.set(Calendar.DAY_OF_MONTH, nextDay)

        result.add(
            TanggalKalender(
                angkaTanggal = nextDay.toString(),
                tanggalLengkap = formatTanggalLengkap.format(tempCalendar.time),
                isCurrentMonth = false
            )
        )

        nextDay = nextDay + 1
    }

    return result
}