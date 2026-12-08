package com.example.noteapp

class ProdukRepository(
    private val api: ProdukApi = RetrofitClient.api
) {

    suspend fun ambilProduk(
        limit: Int = 30,
        skip: Int = 0
    ): List<Produk> {

        return api.ambilProduk(limit, skip).products
    }
}