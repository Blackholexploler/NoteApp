package com.example.noteapp

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// Harus di luar class, tingkat berkas
private val Context.dataStoreSesi: DataStore<Preferences> by preferencesDataStore(name = "sesi")

class SesiStore(private val context: Context) {
    private val kunciToken = stringPreferencesKey("access_token")

    val token: Flow<String?> = context.dataStoreSesi.data.map { it[kunciToken] }

    suspend fun ambilToken(): String? = token.first()

    suspend fun simpanToken(nilai: String) {
        context.dataStoreSesi.edit { it[kunciToken] = nilai }
    }

    suspend fun hapus() {
        context.dataStoreSesi.edit { it.remove(kunciToken) }
    }
}