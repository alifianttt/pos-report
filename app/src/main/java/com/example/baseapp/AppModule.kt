package com.example.baseapp

import android.app.Application
import android.content.Context
import androidx.room.Room
import com.example.baseapp.data.local.dao.CashInDao
import com.example.baseapp.data.local.database.AppDatabase
import com.example.baseapp.data.repo.CashInRepositoryImpl
import com.example.baseapp.domain.repo.CashInRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "cash_in_db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun providesCashInDao(db: AppDatabase): CashInDao = db.cashInDao()

    @Provides
    fun provideTransactionRepository(dao: CashInDao): CashInRepository = CashInRepositoryImpl(dao)
}