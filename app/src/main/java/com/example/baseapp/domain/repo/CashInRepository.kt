package com.example.baseapp.domain.repo

import com.example.baseapp.data.local.entity.CashInEntity
import com.example.baseapp.domain.model.CashIn
import kotlinx.coroutines.flow.Flow


interface CashInRepository {
    fun getAllCashIn(): Flow<List<CashIn>>
    suspend fun insert(cashIn: CashIn)
    suspend fun delete(id: Int)
    fun getCashInById(id: Int): Flow<CashIn?>

    suspend fun update(cashIn: CashIn)
}