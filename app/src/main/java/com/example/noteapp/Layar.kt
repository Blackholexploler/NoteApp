


package com.example.noteapp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.lazy.items
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LayarProduk(
    viewModel: ProdukViewModel = viewModel()
) {

    val state by viewModel.state.collectAsState()

    val sedangMemuatUlang by
    viewModel.sedangMemuatUlang.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Katalog Produk")
                }
            )
        }
    ) { padding ->

        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {

            when (val s = state) {

                is ProdukUiState.Loading -> {

                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                is ProdukUiState.Error -> {

                    TampilanGalat(
                        pesan = s.pesan,
                        onCobaLagi = viewModel::muat,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                is ProdukUiState.Success -> {

                    PullToRefreshBox(
                        isRefreshing = sedangMemuatUlang,
                        onRefresh = viewModel::muatUlang,
                        modifier = Modifier.fillMaxSize()
                    ) {

                        DaftarProduk(s.daftar)
                    }
                }
            }
        }
    }
}

@Composable
private fun DaftarProduk(
    daftar: List<Produk>
) {

    if (daftar.isEmpty()) {

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("Tidak ada produk.")
        }

    } else {

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            items(
                daftar,
                key = { it.id }
            ) { produk ->

                KartuProduk(produk)
            }
        }
    }
}

@Composable
private fun TampilanGalat(
    pesan: String,
    onCobaLagi: () -> Unit,
    modifier: Modifier = Modifier
) {

    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            text = "Gagal memuat data",
            style = MaterialTheme.typography.titleMedium
        )

        Text(
            text = pesan,
            textAlign = TextAlign.Center
        )

        Button(
            onClick = onCobaLagi
        ) {
            Text("Coba lagi")
        }
    }
}
