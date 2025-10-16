package com.example.baseapp.domain.usecase

import com.example.baseapp.domain.model.CashIn
import com.example.baseapp.domain.repo.CashInRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class InsertCashInUseCase @Inject constructor(
    private val repository: CashInRepository
) {
    suspend operator fun invoke(cashIn: CashIn) = withContext(Dispatchers.IO) {
        repository.insert(cashIn)
    }
}