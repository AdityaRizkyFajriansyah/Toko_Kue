package com.example.myapps.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bahan")

data class BahanEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nama: String,
    val harga: Int,
    val jumlah: Float,
    val satuan: String,
    val tanggal : Long = System.currentTimeMillis()
)