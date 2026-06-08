package com.example.konsulkampus

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import kotlinx.coroutines.delay
import com.example.konsulkampus.ui.auth.LoginScreen
import com.example.konsulkampus.ui.auth.RegisterScreen
import com.example.konsulkampus.ui.dashboard.DashboardScreen
import com.example.konsulkampus.ui.konsultasi.FormKonsultasiScreen
import com.example.konsulkampus.ui.konsultasi.BookingJadwalScreen
import com.example.konsulkampus.ui.konsultasi.RiwayatKonsultasiScreen
import com.example.konsulkampus.ui.konsultasi.DetailKonsultasiScreen
import com.example.konsulkampus.ui.notifikasi.NotifikasiScreen
import com.example.konsulkampus.ui.profil.ProfilScreen
import com.example.konsulkampus.model.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "splash") {
        composable("splash") {
            SplashScreen(onTimeout = { navController.navigate("login") { popUpTo("splash") { inclusive = true } } })
        }
        composable("login") {
            LoginScreen(
                onLoginClick = { navController.navigate("dashboard") },
                onRegisterClick = { navController.navigate("register") }
            )
        }
        composable("register") {
            RegisterScreen(onBackClick = { navController.popBackStack() }, onLoginClick = { navController.popBackStack() })
        }
        composable("dashboard") {
            DashboardScreen(
                onAjukanClick = { navController.navigate("form_konsultasi") },
                onBookingClick = { navController.navigate("booking_jadwal") },
                onRiwayatClick = { navController.navigate("riwayat_konsultasi") },
                onNotifikasiClick = { navController.navigate("notifikasi") },
                onProfilClick = { navController.navigate("profil") }
            )
        }
        composable("form_konsultasi") {
            FormKonsultasiScreen(onBackClick = { navController.popBackStack() })
        }
        composable("booking_jadwal") {
            BookingJadwalScreen(onBackClick = { navController.popBackStack() })
        }
        composable("riwayat_konsultasi") {
            RiwayatKonsultasiScreen(
                onBackClick = { navController.popBackStack() },
                onDetailClick = { idRiwayat -> navController.navigate("detail_konsultasi/$idRiwayat") }
            )
        }
        composable(
            "detail_konsultasi/{riwayatId}",
            arguments = listOf(navArgument("riwayatId") { type = NavType.StringType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("riwayatId") ?: ""

            DetailKonsultasiScreen(
                riwayatId = id,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
        composable("notifikasi") {
            NotifikasiScreen(onBackClick = { navController.popBackStack() })
        }
        composable("profil") {
            ProfilScreen(
                onBackClick = { navController.popBackStack() },
                onLogoutClick = {
                    navController.navigate("login") { popUpTo(0) } // Bersihkan history navigasi, kembali ke login
                }
            )
        }
    }
}
@Composable
fun SplashScreen(onTimeout: () -> Unit) {
    LaunchedEffect(Unit) { delay(3000); onTimeout() }
    Column(modifier = Modifier.fillMaxSize().background(Color.White), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Image(painter = painterResource(id = R.drawable.toga), contentDescription = null, modifier = Modifier.size(150.dp))
        Spacer(modifier = Modifier.height(16.dp))
        Row {
            Text("Konsul", fontWeight = FontWeight.Bold, fontSize = 28.sp)
            Text("Kampus", fontWeight = FontWeight.Bold, fontSize = 28.sp, color = Color(0xFF4A61E1))
        }
        Text("Solusi Konsultasi Akademik\nMahasiswa", textAlign = TextAlign.Center, color = Color.Gray)
        Spacer(modifier = Modifier.height(100.dp))
        Image(painter = painterResource(id = R.drawable.loading), contentDescription = null, modifier = Modifier.size(40.dp))
        Text("Memuat", fontSize = 12.sp, color = Color.Gray)
    }
}

