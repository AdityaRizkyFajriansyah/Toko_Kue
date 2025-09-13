package com.example.myapps.data.dao

import androidx.room.*
import androidx.room.OnConflictStrategy
import com.example.myapps.data.entity.BahanEntity


@Dao
interface BahanDao{
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(bahan: BahanEntity)

    @Query("SELECT * FROM bahan")
    suspend fun getAll(): List<BahanEntity>

    @Update
    suspend fun update(bahan: BahanEntity)

    @Delete
    suspend fun delete(bahan: BahanEntity)

    @Query("SELECT * FROM bahan WHERE nama = :nama LIMIT 1")
    suspend fun getByName(nama: String): BahanEntity?

    // Tambahan untuk Report Harian
    @Query("SELECT * FROM bahan WHERE date(tanggal/1000, 'unixepoch', 'localtime') = date('now', 'localtime')")
    suspend fun getBahanHarian(): List<BahanEntity>

    // Tambahan untuk Report Bulanan
    @Query("SELECT * FROM bahan WHERE strftime('%m-%Y', tanggal/1000, 'unixepoch', 'localtime') = strftime('%m-%Y', 'now', 'localtime')")
    suspend fun getBahanBulanan(): List<BahanEntity>
}