package com.example.baseapp.domain.usecase

import com.example.baseapp.domain.repo.CashInRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class DeleteCashInUseCase @Inject constructor(
    private val repository: CashInRepository
) {
    suspend operator fun invoke(id: Int) = withContext(Dispatchers.IO){
        repository.delete(id)
    }
}