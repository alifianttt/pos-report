package com.example.baseapp.data.repo

import com.example.baseapp.data.local.dao.CashInDao
import com.example.baseapp.data.local.entity.CashInEntity
import com.example.baseapp.data.mapper.toDomain
import com.example.baseapp.data.mapper.toEntity
import com.example.baseapp.domain.model.CashIn
import com.example.baseapp.domain.repo.CashInRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class CashInRepositoryImpl @Inject constructor(
    private val cashInDao: CashInDao
): CashInRepository {
    override fun getAllCashIn(): Flow<List<CashIn>> =
        cashInDao.getAllCashFlow().map { list ->
            list.map { it.toDomain() }
        }

    override suspend fun insert(cashIn: CashIn) {
        cashInDao.insertData(cashIn.toEntity())
    }

    override suspend fun delete(id: Int) {
        cashInDao.deleteById(id)
    }

    override fun getCashInById(id: Int): Flow<CashIn?> =
        cashInDao.getCashInById(id).map { cashInEntity ->
            cashInEntity?.toDomain()
        }

    override suspend fun update(cashIn: CashIn) {
        cashInDao.updateData(cashIn.toEntity())
    }

}