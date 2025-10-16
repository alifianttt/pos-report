package com.example.baseapp.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.baseapp.data.local.entity.CashInEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CashInDao {
    @Query("SELECT * FROM cash_in")
    fun getAllCashFlow(): Flow<List<CashInEntity>>

    @Query("SELECT * FROM cash_in WHERE id = :id LIMIT 1")
    fun getCashInById(id: Int): Flow<CashInEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertData(cashIn: CashInEntity)

    @Query("DELETE FROM cash_in WHERE id = :id")
    fun deleteById(id: Int)

    @Update
    fun updateData(cashIn: CashInEntity)
}