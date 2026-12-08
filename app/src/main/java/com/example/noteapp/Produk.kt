
package com.example.noteapp

data class ProdukResponse(
    val products: List<Produk>,
    val total: Int,
    val skip: Int,
    val limit: Int
)

data class Produk(
    val id: Int,
    val title: String,
    val description: String,
    val category: String,
    val price: Double,
    val discountPercentage: Double,
    val rating: Double,
    val stock: Int,
    val brand: String?,
    val thumbnail: String
)
