package com.example.baseapp.domain.usecase

import com.example.baseapp.domain.model.CashIn
import com.example.baseapp.domain.repo.CashInRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class GetCashInUseCase @Inject constructor(
    private val repo: CashInRepository
) {
    operator fun invoke(): Flow<Map<String, List<CashIn>>> {
        return repo.getAllCashIn().map { item ->
            item.groupBy { it.date }
        }
    }
}