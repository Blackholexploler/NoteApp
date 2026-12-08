package com.example.noteapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.noteapp.ui.theme.NoteAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NoteAppTheme {
                AppRoot()
            }
        }
    }
}

// Pintu masuk aplikasi: login dulu, baru aplikasi utama
@Composable
fun AppRoot() {
    val authVm: AuthViewModel = viewModel()
    val state by authVm.state.collectAsState()

    when (val s = state) {
        is AuthUiState.SudahLogin -> MainApp(
            pengguna = s.pengguna,
            onKeluar = authVm::logout
        )

        is AuthUiState.Memeriksa -> Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }

        else -> Scaffold { padding ->
            LayarAkun(
                viewModel = authVm,
                modifier = Modifier.padding(padding)
            )
        }
    }
}

@Composable
fun BarNavigasi(navController: NavHostController) {
    val entri by navController.currentBackStackEntryAsState()
    val ruteSekarang = entri?.destination?.route

    NavigationBar {
        MenuList.forEach { menu ->
            NavigationBarItem(
                selected = ruteSekarang == menu.route,
                onClick = { navController.pindahKe(menu.route) },
                icon = { Icon(painterResource(menu.ikon), menu.label) },
                label = { Text(menu.label) }
            )
        }
    }
}

@Composable
fun MainApp(pengguna: Pengguna, onKeluar: () -> Unit) {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = { BarNavigasi(navController = navController) }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = "beranda",
            modifier = Modifier.padding(paddingValues)
        ) {
            composable("beranda") { WindowHome() }
            composable("tambah") { WindowAdd() }
            composable("produk") { LayarProduk() }
            composable("profil") {
                KartuPengguna(pengguna = pengguna, onKeluar = onKeluar)
            }
        }
    }
}

@Composable
private fun KartuPengguna(
    pengguna: Pengguna,
    onKeluar: () -> Unit,
    modifier: Modifier = Modifier
) {
    var tampilkanDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "${pengguna.firstName} ${pengguna.lastName}",
            style = MaterialTheme.typography.titleLarge
        )
        Text(
            text = "@${pengguna.username}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(text = pengguna.email, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(16.dp))
        OutlinedButton(onClick = { tampilkanDialog = true }) { Text("Keluar") }
    }

    if (tampilkanDialog) {
        AlertDialog(
            onDismissRequest = { tampilkanDialog = false },
            title = { Text("Keluar dari akun?") },
            confirmButton = {
                TextButton(onClick = {
                    tampilkanDialog = false
                    onKeluar()
                }) { Text("Keluar") }
            },
            dismissButton = {
                TextButton(onClick = { tampilkanDialog = false }) { Text("Batal") }
            }
        )
    }
}

fun NavHostController.pindahKe(rute: String) {
    navigate(rute) {
        popUpTo(graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }

}
