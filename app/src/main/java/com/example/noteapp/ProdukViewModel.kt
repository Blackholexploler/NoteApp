
package com.example.noteapp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

sealed interface ProdukUiState {

    data object Loading : ProdukUiState

    data class Success(
        val daftar: List<Produk>
    ) : ProdukUiState

    data class Error(
        val pesan: String
    ) : ProdukUiState
}

class ProdukViewModel(
    private val repo: ProdukRepository = ProdukRepository()
) : ViewModel() {

    private val _state =
        MutableStateFlow<ProdukUiState>(ProdukUiState.Loading)

    val state: StateFlow<ProdukUiState> =
        _state.asStateFlow()

    private val _sedangMemuatUlang =
        MutableStateFlow(false)

    val sedangMemuatUlang: StateFlow<Boolean> =
        _sedangMemuatUlang.asStateFlow()

    init {
        muat()
    }

    fun muat() {
        _state.update {
            ProdukUiState.Loading
        }
        ambilData()
    }

    fun muatUlang() {
        _sedangMemuatUlang.value = true
        ambilData()
    }

    private fun ambilData() {
        viewModelScope.launch {
            try {
                val hasil = repo.ambilProduk()

                _state.update {
                    ProdukUiState.Success(hasil)
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: HttpException) {
                _state.update {
                    ProdukUiState.Error(
                        "Server menolak permintaan (kode ${e.code()})."
                    )
                }

            } catch (e: IOException) {
                _state.update {
                    ProdukUiState.Error(
                        "Tidak dapat terhubung. Periksa koneksi internet Anda."
                    )
                }

            } catch (e: Exception) {
                _state.update {
                    ProdukUiState.Error(
                        "Terjadi kesalahan: ${e.message}"
                    )
                }

            } finally {
                _sedangMemuatUlang.value = false
            }
        }
    }
}
