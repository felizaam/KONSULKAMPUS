package com.example.konsulkampus.ui.profil

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.konsulkampus.ui.components.ProfilMenuItem
import androidx.compose.runtime.rememberCoroutineScope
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
            .background(Color(0xFFF8F9FA))
            .verticalScroll(scrollState)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF3F51B5))
                .padding(24.dp)
        ) {
            Column {
                Image(
                    painter = painterResource(id = R.drawable.back),
                    contentDescription = "Back",
                    modifier = Modifier
                        .size(32.dp)
                        .clickable {
                            onBackClick()
                        }
                )

                Spacer(modifier = Modifier.height(24.dp))

                when {
                    isLoading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = Color.White
                            )
                        }
                    }

                    errorMessage != null -> {
                        Text(
                            text = errorMessage ?: "Terjadi kesalahan",
                            color = Color.White,
                            fontSize = 14.sp
                        )
                    }

                    profile != null -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.profilmahasiswa),
                                contentDescription = "Profile",
                                modifier = Modifier
                                    .size(70.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                            )

                            Spacer(modifier = Modifier.width(16.dp))

                            Column {
                                Text(
                                    text = profile?.nama ?: "Mahasiswa",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )

                                Text(
                                    text = profile?.email ?: "-",
                                    fontSize = 14.sp,
                                    color = Color.White
                                )

                                Text(
                                    text = "NPM. ${profile?.npm ?: "-"}",
                                    fontSize = 14.sp,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Column(
            modifier = Modifier.padding(horizontal = 24.dp)
        ) {
            ProfilMenuItem(
                iconRes = R.drawable.datapribadi,
                title = "Data Pribadi"
            ) {
                dialogTitle = "Data Pribadi"
                dialogContent =
                    "Nama: ${profile?.nama ?: "-"}\n" +
                            "Email: ${profile?.email ?: "-"}\n" +
                            "NPM: ${profile?.npm ?: "-"}\n" +
                            "Role: ${profile?.role ?: "-"}"
            }

            ProfilMenuItem(
                iconRes = R.drawable.ubahpassword,
                title = menuProfil?.ubahPassword?.title ?: "Ubah Password"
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

            ProfilMenuItem(
                iconRes = R.drawable.bantuan,
                title = menuProfil?.bantuan?.title ?: "Bantuan"
            ) {
                dialogTitle = menuProfil?.bantuan?.title ?: "Bantuan"
                dialogContent = menuProfil?.bantuan?.content
                    ?: "Panduan penggunaan aplikasi belum tersedia."
            }

            ProfilMenuItem(
                iconRes = R.drawable.tentangaplikasi,
                title = menuProfil?.tentangAplikasi?.title ?: "Tentang Aplikasi"
            ) {
                dialogTitle = menuProfil?.tentangAplikasi?.title ?: "Tentang Aplikasi"
                dialogContent = menuProfil?.tentangAplikasi?.content
                    ?: "KonsulKampus adalah aplikasi konsultasi akademik mahasiswa."
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .clickable {
                        authRepository.logout()

                        Toast.makeText(
                            context,
                            "Berhasil logout",
                            Toast.LENGTH_SHORT
                        ).show()

                        onLogoutClick()
                    },
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                border = BorderStroke(
                    1.dp,
                    Color.LightGray
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.logout),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    Text(
                        text = "Logout",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Red
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }

    if (dialogTitle != null && dialogContent != null) {
        AlertDialog(
            onDismissRequest = {
                dialogTitle = null
                dialogContent = null
            },
            title = {
                Text(
                    text = dialogTitle ?: "-"
                )
            },
            text = {
                Text(
                    text = dialogContent ?: "-"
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