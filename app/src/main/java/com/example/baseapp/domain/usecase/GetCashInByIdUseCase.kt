package com.example.baseapp.domain.usecase

import com.example.baseapp.data.local.entity.CashInEntity
import com.example.baseapp.domain.model.CashIn
import com.example.baseapp.domain.repo.CashInRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetCashInByIdUseCase @Inject constructor(
    private val repository: CashInRepository
) {
    operator fun invoke(id: Int): Flow<CashIn?> =
        repository.getCashInById(id)
}