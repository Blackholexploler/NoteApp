package com.example.noteapp

import retrofit2.http.GET
import retrofit2.http.Query

interface ProdukApi {

    @GET("products")
    suspend fun ambilProduk(
        @Query("limit") limit: Int,
        @Query("skip") skip: Int
    ): ProdukResponse
}