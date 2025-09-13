package com.example.myapps.models

data class Bahan(
    val nama: String,
    val harga: Int,
    val jumlah: Float,
    val satuan: String
)

data class Produk (
    val nama: String,
    val jumlahJadi: Int,
    val hargaJualPerPcs: Int,
    val totalModal: Int,
    val totalLaba: Int
)

data class BahanDipakai(
    val namaBahan: String,
    val takaranDigunakan: Float,
    val satuan: String,
    val hargaPakai: Int
)