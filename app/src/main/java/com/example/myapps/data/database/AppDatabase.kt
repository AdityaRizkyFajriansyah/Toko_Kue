package com.example.myapps.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.myapps.data.dao.BahanDao
import com.example.myapps.data.dao.ProdukDao
import com.example.myapps.data.entity.BahanEntity
import com.example.myapps.data.entity.ProdukEntity


@Database(entities = [BahanEntity::class, ProdukEntity::class], version = 1)
abstract class AppDatabase : RoomDatabase(){
    abstract fun bahanDao() : BahanDao
    abstract fun produkDao() : ProdukDao
}