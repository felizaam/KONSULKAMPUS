package com.example.konsulkampus.ui.konsultasi

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import com.example.konsulkampus.data.api.KonsultasiRepository
import com.example.konsulkampus.ui.common.AppCard
import com.example.konsulkampus.ui.common.AppColor
import com.example.konsulkampus.ui.common.PageTitle
import com.example.konsulkampus.ui.common.PrimaryButton
import com.example.konsulkampus.ui.common.SectionLabel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormKonsultasiScreen(
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    val konsultasiRepository = remember { KonsultasiRepository() }

    var kategori by remember { mutableStateOf("") }
    var judul by remember { mutableStateOf("") }
    var deskripsi by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColor.Background)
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

        PageTitle(
            title = "Ajukan Konsultasi",
            subtitle = "Tulis masalah akademikmu secara online agar dosen dapat memberikan arahan."
        )

        Spacer(modifier = Modifier.height(20.dp))

        AppCard {
            SectionLabel(text = "Kategori Masalah")

            Spacer(modifier = Modifier.height(8.dp))

            CleanTextField(
                value = kategori,
                onValueChange = {
                    kategori = it
                },
                placeholder = "Contoh: KRS, nilai, jadwal kuliah, akademik"
            )

            Spacer(modifier = Modifier.height(16.dp))

            SectionLabel(text = "Judul Konsultasi")

            Spacer(modifier = Modifier.height(8.dp))

            CleanTextField(
                value = judul,
                onValueChange = {
                    judul = it
                },
                placeholder = "Contoh: Bingung memilih mata kuliah KRS"
            )

            Spacer(modifier = Modifier.height(16.dp))

            SectionLabel(text = "Deskripsi Masalah")

            Spacer(modifier = Modifier.height(8.dp))

            CleanTextField(
                value = deskripsi,
                onValueChange = {
                    deskripsi = it
                },
                placeholder = "Jelaskan masalahmu dengan jelas agar dosen mudah memahami.",
                minHeight = 140
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        AppCard {
            Text(
                text = "Alur Konsultasi",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = AppColor.TextDark
            )

            Spacer(modifier = Modifier.height(14.dp))

            FlowStep(
                number = "1",
                title = "Konsultasi dikirim",
                desc = "Data konsultasi masuk ke riwayat dengan status Menunggu."
            )

            Spacer(modifier = Modifier.height(12.dp))

            FlowStep(
                number = "2",
                title = "Dosen menanggapi",
                desc = "Sistem menampilkan contoh tanggapan dosen secara otomatis untuk simulasi."
            )

            Spacer(modifier = Modifier.height(12.dp))

            FlowStep(
                number = "3",
                title = "Status berubah",
                desc = "Status konsultasi berubah menjadi Ditanggapi dan muncul di notifikasi."
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        PrimaryButton(
            text = if (isLoading) "Mengirim..." else "Kirim Konsultasi",
            enabled = !isLoading
        ) {
            if (kategori.isBlank() || judul.isBlank() || deskripsi.isBlank()) {
                Toast.makeText(
                    context,
                    "Harap isi semua kolom terlebih dahulu",
                    Toast.LENGTH_SHORT
                ).show()
                return@PrimaryButton
            }

            isLoading = true

            scope.launch {
                val result = konsultasiRepository.tambahKonsultasi(
                    kategori = kategori.trim(),
                    judul = judul.trim(),
                    deskripsiMasalah = deskripsi.trim()
                )

                isLoading = false

                if (result.isSuccess) {
                    Toast.makeText(
                        context,
                        "Konsultasi berhasil dikirim dan masuk ke riwayat",
                        Toast.LENGTH_LONG
                    ).show()

                    onBackClick()
                } else {
                    Toast.makeText(
                        context,
                        result.exceptionOrNull()?.message ?: "Gagal mengirim konsultasi",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }

        if (isLoading) {
            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator(
                    color = AppColor.Primary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CleanTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    minHeight: Int = 56
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = {
            Text(
                text = placeholder,
                fontSize = 13.sp,
                color = AppColor.TextGray
            )
        },
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = minHeight.dp),
        shape = RoundedCornerShape(16.dp),
        colors = TextFieldDefaults.colors(
            focusedIndicatorColor = AppColor.Primary,
            unfocusedIndicatorColor = AppColor.Border,
            cursorColor = AppColor.Primary,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            focusedTextColor = AppColor.TextDark,
            unfocusedTextColor = AppColor.TextDark
        )
    )
}

@Composable
fun FlowStep(
    number: String,
    title: String,
    desc: String
) {
    Row(
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .background(
                    color = AppColor.SoftBlue,
                    shape = RoundedCornerShape(50.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = number,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = AppColor.Primary
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = AppColor.TextDark
            )

            Spacer(modifier = Modifier.height(3.dp))

            Text(
                text = desc,
                fontSize = 12.sp,
                color = AppColor.TextGray,
                lineHeight = 17.sp
            )
        }
    }
}