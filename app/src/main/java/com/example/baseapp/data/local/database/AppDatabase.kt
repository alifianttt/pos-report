package com.example.baseapp.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.baseapp.data.local.dao.CashInDao
import com.example.baseapp.data.local.entity.CashInEntity

@Database(entities = [CashInEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase: RoomDatabase() {
    abstract fun cashInDao(): CashInDao
}