package com.example.konsulkampus.ui.profil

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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.konsulkampus.R
import com.example.konsulkampus.data.api.AuthRepository
import com.example.konsulkampus.data.api.MahasiswaProfile
import com.example.konsulkampus.data.remote.GistRepository
import com.example.konsulkampus.data.remote.model.ProfilResponse
import kotlinx.coroutines.launch

@Composable
fun ProfilScreen(
    onBackClick: () -> Unit,
    onLogoutClick: () -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()

    val authRepository = remember { AuthRepository() }
    val gistRepository = remember { GistRepository() }

    val backgroundColor = Color(0xFFF7F8FF)
    val primaryColor = Color(0xFF4F6CFF)
    val secondaryColor = Color(0xFF7C5CFF)
    val darkText = Color(0xFF1F2937)
    val grayText = Color(0xFF6B7280)
    val borderColor = Color(0xFFE5E7EB)
    val dangerColor = Color(0xFFDC2626)

    var profile by remember {
        mutableStateOf<MahasiswaProfile?>(null)
    }

    var menuProfil by remember {
        mutableStateOf<ProfilResponse?>(null)
    }

    var isLoading by remember {
        mutableStateOf(true)
    }

    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }

    var dialogTitle by remember {
        mutableStateOf<String?>(null)
    }

    var dialogContent by remember {
        mutableStateOf<String?>(null)
    }

    LaunchedEffect(Unit) {
        val profileResult = authRepository.getCurrentMahasiswaProfile()
        val menuResult = gistRepository.getProfil()

        isLoading = false

        if (profileResult.isSuccess) {
            profile = profileResult.getOrNull()
        } else {
            errorMessage = profileResult.exceptionOrNull()?.message ?: "Gagal memuat data profil"
        }

        if (menuResult.isSuccess) {
            menuProfil = menuResult.getOrNull()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .verticalScroll(scrollState)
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
                .padding(24.dp)
        ) {
            Column {
                Image(
                    painter = painterResource(id = R.drawable.back),
                    contentDescription = "Kembali",
                    modifier = Modifier
                        .size(32.dp)
                        .clickable {
                            onBackClick()
                        }
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Profil Mahasiswa",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Kelola data akun dan informasi aplikasi.",
                    fontSize = 13.sp,
                    color = Color(0xFFEAF0FF),
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(22.dp))

                when {
                    isLoading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = Color.White
                            )
                        }
                    }

                    errorMessage != null -> {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White.copy(alpha = 0.16f)
                            ),
                            shape = RoundedCornerShape(22.dp)
                        ) {
                            Text(
                                text = errorMessage ?: "Terjadi kesalahan",
                                color = Color.White,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }

                    else -> {
                        ProfileHeaderCard(
                            profile = profile,
                            primaryColor = primaryColor,
                            darkText = darkText,
                            grayText = grayText
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Column(
            modifier = Modifier.padding(horizontal = 24.dp)
        ) {
            AccountInfoCard(
                profile = profile,
                darkText = darkText,
                grayText = grayText,
                borderColor = borderColor
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Pengaturan Akun",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = darkText
            )

            Spacer(modifier = Modifier.height(12.dp))

            ModernProfileMenuItem(
                iconRes = R.drawable.datapribadi,
                title = "Data Pribadi",
                subtitle = "Lihat informasi akun mahasiswa",
                backgroundColor = Color(0xFFEAF0FF),
                darkText = darkText,
                grayText = grayText,
                borderColor = borderColor
            ) {
                dialogTitle = "Data Pribadi"
                dialogContent =
                    "Nama: ${profile?.nama ?: "-"}\n" +
                            "Email: ${profile?.email ?: "-"}\n" +
                            "NPM: ${profile?.npm ?: "-"}\n" +
                            "Role: ${profile?.role ?: "-"}"
            }

            ModernProfileMenuItem(
                iconRes = R.drawable.ubahpassword,
                title = menuProfil?.ubahPassword?.title ?: "Ubah Password",
                subtitle = "Kirim email reset password",
                backgroundColor = Color(0xFFF1EDFF),
                darkText = darkText,
                grayText = grayText,
                borderColor = borderColor
            ) {
                val email = profile?.email

                if (email.isNullOrBlank()) {
                    Toast.makeText(
                        context,
                        "Email pengguna tidak ditemukan",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    scope.launch {
                        val result = authRepository.resetPassword(email)

                        if (result.isSuccess) {
                            Toast.makeText(
                                context,
                                "Email reset password berhasil dikirim ke $email",
                                Toast.LENGTH_LONG
                            ).show()
                        } else {
                            Toast.makeText(
                                context,
                                result.exceptionOrNull()?.message ?: "Gagal mengirim email reset password",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                }
            }

            ModernProfileMenuItem(
                iconRes = R.drawable.bantuan,
                title = menuProfil?.bantuan?.title ?: "Bantuan",
                subtitle = "Panduan penggunaan aplikasi",
                backgroundColor = Color(0xFFE8FFF3),
                darkText = darkText,
                grayText = grayText,
                borderColor = borderColor
            ) {
                dialogTitle = menuProfil?.bantuan?.title ?: "Bantuan"
                dialogContent = menuProfil?.bantuan?.content
                    ?: "Panduan penggunaan aplikasi belum tersedia."
            }

            ModernProfileMenuItem(
                iconRes = R.drawable.tentangaplikasi,
                title = menuProfil?.tentangAplikasi?.title ?: "Tentang Aplikasi",
                subtitle = "Informasi tentang KonsulKampus",
                backgroundColor = Color(0xFFFFF3E8),
                darkText = darkText,
                grayText = grayText,
                borderColor = borderColor
            ) {
                dialogTitle = menuProfil?.tentangAplikasi?.title ?: "Tentang Aplikasi"
                dialogContent = menuProfil?.tentangAplikasi?.content
                    ?: "KonsulKampus adalah aplikasi konsultasi akademik mahasiswa."
            }

            Spacer(modifier = Modifier.height(16.dp))

            LogoutCard(
                dangerColor = dangerColor,
                borderColor = borderColor
            ) {
                authRepository.logout()

                Toast.makeText(
                    context,
                    "Berhasil logout",
                    Toast.LENGTH_SHORT
                ).show()

                onLogoutClick()
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }

    if (dialogTitle != null && dialogContent != null) {
        AlertDialog(
            onDismissRequest = {
                dialogTitle = null
                dialogContent = null
            },
            title = {
                Text(
                    text = dialogTitle ?: "-",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = dialogContent ?: "-",
                    lineHeight = 20.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        dialogTitle = null
                        dialogContent = null
                    }
                ) {
                    Text("Tutup")
                }
            }
        )
    }
}

@Composable
fun ProfileHeaderCard(
    profile: MahasiswaProfile?,
    primaryColor: Color,
    darkText: Color,
    grayText: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        shape = RoundedCornerShape(28.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 6.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(74.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFEAF0FF)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.profilmahasiswa),
                    contentDescription = "Profil",
                    modifier = Modifier.size(56.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = profile?.nama ?: "Mahasiswa",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = darkText,
                    lineHeight = 24.sp
                )

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = profile?.email ?: "-",
                    fontSize = 13.sp,
                    color = grayText,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFEAF0FF)
                    ),
                    shape = RoundedCornerShape(50.dp)
                ) {
                    Text(
                        text = "NPM ${profile?.npm ?: "-"}",
                        color = primaryColor,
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
fun AccountInfoCard(
    profile: MahasiswaProfile?,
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
                text = "Informasi Akun",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = darkText
            )

            Spacer(modifier = Modifier.height(14.dp))

            ProfileInfoRow(
                label = "Nama",
                value = profile?.nama ?: "-",
                grayText = grayText,
                darkText = darkText
            )

            Spacer(modifier = Modifier.height(9.dp))

            ProfileInfoRow(
                label = "Email",
                value = profile?.email ?: "-",
                grayText = grayText,
                darkText = darkText
            )

            Spacer(modifier = Modifier.height(9.dp))

            ProfileInfoRow(
                label = "NPM",
                value = profile?.npm ?: "-",
                grayText = grayText,
                darkText = darkText
            )

            Spacer(modifier = Modifier.height(9.dp))

            ProfileInfoRow(
                label = "Role",
                value = profile?.role ?: "mahasiswa",
                grayText = grayText,
                darkText = darkText
            )
        }
    }
}

@Composable
fun ProfileInfoRow(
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
            modifier = Modifier.weight(1.3f)
        )
    }
}

@Composable
fun ModernProfileMenuItem(
    iconRes: Int,
    title: String,
    subtitle: String,
    backgroundColor: Color,
    darkText: Color,
    grayText: Color,
    borderColor: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp)
            .clickable {
                onClick()
            },
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(backgroundColor),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = iconRes),
                    contentDescription = title,
                    modifier = Modifier.size(27.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = darkText
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = grayText,
                    lineHeight = 16.sp
                )
            }

            Text(
                text = ">",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = grayText
            )
        }
    }
}

@Composable
fun LogoutCard(
    dangerColor: Color,
    borderColor: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                onClick()
            },
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, Color(0xFFFECACA)),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFEE2E2)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logout),
                    contentDescription = "Logout",
                    modifier = Modifier.size(27.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Logout",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = dangerColor
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Keluar dari akun KonsulKampus",
                    fontSize = 12.sp,
                    color = Color(0xFF991B1B),
                    lineHeight = 16.sp
                )
            }
        }
    }
}