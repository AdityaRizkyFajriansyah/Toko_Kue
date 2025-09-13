package com.example.myapps.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "produk")
data class ProdukEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nama: String,
    val jumlahJadi: Int,
    val hargaJualPerPcs: Int,
    val totalModal: Int,
    val totalLaba: Int,
    val tanggal : Long = System.currentTimeMillis()
)