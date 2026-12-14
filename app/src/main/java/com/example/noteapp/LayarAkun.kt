package com.example.noteapp

import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun LayarAkun(viewModel: AuthViewModel, modifier: Modifier = Modifier) {
    val state by viewModel.state.collectAsState()

    Box(modifier = modifier.fillMaxSize()) {
        when (val s = state) {
            is AuthUiState.Memeriksa ->
                CircularProgressIndicator(Modifier.align(Alignment.Center))

            is AuthUiState.BelumLogin ->
                FormLogin(
                    sedangMemproses = s.sedangMemproses,
                    pesanGalat = s.pesanGalat,
                    onMasuk = viewModel::login,
                    modifier = Modifier.align(Alignment.Center)
                )

            is AuthUiState.GagalMemuat ->
                Column(
                    modifier = Modifier.align(Alignment.Center).padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Gagal memuat profil", style = MaterialTheme.typography.titleMedium)
                    Text(s.pesan, textAlign = TextAlign.Center)
                    Button(onClick = viewModel::periksaSesi) { Text("Coba lagi") }
                }

            is AuthUiState.SudahLogin -> Unit // ditangani MainActivity
        }
    }
}

@Composable
private fun FormLogin(
    sedangMemproses: Boolean,
    pesanGalat: String?,
    onMasuk: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var username by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var tampilkanPassword by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.foto_kelompok),
                contentDescription = "Foto Kelompok",
                modifier = Modifier
                    .fillMaxWidth(0.72f)
                    .aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Fit
            )
        }

        Text("Masuk", style = MaterialTheme.typography.headlineSmall)

        Text(
            "Akun uji: emilys / emilyspass",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Username") },
            singleLine = true,
            enabled = !sedangMemproses,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            singleLine = true,
            enabled = !sedangMemproses,
            visualTransformation = if (tampilkanPassword) VisualTransformation.None
            else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = { if (!sedangMemproses) onMasuk(username, password) }
            ),
            trailingIcon = {
                TextButton(onClick = { tampilkanPassword = !tampilkanPassword }) {
                    Text(if (tampilkanPassword) "Sembunyikan" else "Lihat")
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        if (pesanGalat != null) {
            Text(pesanGalat, color = MaterialTheme.colorScheme.error)
        }

        Button(
            onClick = { onMasuk(username, password) },
            enabled = !sedangMemproses,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (sedangMemproses) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            } else {
                Text("Masuk")
            }
        }
    }
}
