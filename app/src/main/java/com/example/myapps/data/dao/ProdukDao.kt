package com.example.myapps.data.dao

import androidx.room.*
import com.example.myapps.data.entity.ProdukEntity


@Dao
interface ProdukDao{
    @Insert
    suspend fun insert(produk: ProdukEntity)

    @Query("SELECT * FROM produk")
    suspend fun getAll(): List<ProdukEntity>

    @Delete
    suspend fun delete(entity: ProdukEntity)
    // atau
    @Query("DELETE FROM produk WHERE id = :id")
    suspend fun deleteById(id: Int)

    // Tambahan untuk Report Harian
    @Query("SELECT * FROM produk WHERE date(tanggal/1000, 'unixepoch', 'localtime') = date('now', 'localtime')")
    suspend fun getProdukHarian(): List<ProdukEntity>

    // Tambahan untuk Report Bulanan
    @Query("SELECT * FROM produk WHERE strftime('%m-%Y', tanggal/1000, 'unixepoch', 'localtime') = strftime('%m-%Y', 'now', 'localtime')")
    suspend fun getProdukBulanan(): List<ProdukEntity>
}