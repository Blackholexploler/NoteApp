package com.example.noteapp

class AuthRepository(
    private val api: AuthApi,
    private val sesi: SesiStore
) {
    suspend fun tokenTersimpan(): String? = sesi.ambilToken()

    suspend fun login(username: String, password: String): String {
        val hasil = api.login(LoginRequest(username, password))
        sesi.simpanToken(hasil.accessToken)
        return hasil.accessToken
    }

    suspend fun ambilProfil(token: String): Pengguna = api.saya("Bearer $token")

    suspend fun logout() = sesi.hapus()
}