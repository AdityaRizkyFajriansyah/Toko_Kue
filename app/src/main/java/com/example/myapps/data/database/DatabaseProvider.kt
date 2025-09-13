package com.example.myapps.data.database

import android.content.Context
import androidx.room.Room

object DatabaseProvider{
    private var dbInstance: AppDatabase? = null

    fun initialize(context: Context){
        if(dbInstance == null){
            dbInstance = Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java, "produk_db"
            ).build()
        }
    }

    val db: AppDatabase
        get() = dbInstance
            ?: throw IllegalStateException("Database is not initialized. Call DatabaseProvider.initialize(context) first" )
}
