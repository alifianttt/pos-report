package com.example.baseapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import com.example.baseapp.domain.model.CashIn
import com.example.baseapp.domain.usecase.GetCashInUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import androidx.lifecycle.coroutineScope
import androidx.lifecycle.viewModelScope
import com.example.baseapp.data.local.entity.CashInEntity
import com.example.baseapp.domain.model.CashInItem
import com.example.baseapp.domain.usecase.DeleteCashInUseCase
import com.example.baseapp.domain.usecase.GetCashInByIdUseCase
import com.example.baseapp.domain.usecase.InsertCashInUseCase
import com.example.baseapp.domain.usecase.UpdateCashInUseCase
import com.example.baseapp.presentation.utils.toRupiah
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CashInViewModel @Inject constructor(
    private val getCashInUseCase: GetCashInUseCase,
    private val insertCashInUseCase: InsertCashInUseCase,
    private val deleteCashInUseCase: DeleteCashInUseCase,
    private val getCashInByIdUseCase: GetCashInByIdUseCase,
    private val updateCashInUseCase: UpdateCashInUseCase
): ViewModel() {
    var photoPath: String? = null
    var spinnerType: String? = null
    var spinnerDestination: String? = null
    val groupedTransaction: StateFlow<Map<String, List<CashIn>>> =
        getCashInUseCase()
            .stateIn(viewModelScope, SharingStarted.Lazily, emptyMap())

    fun insertCash(cashIn: CashIn) {
        viewModelScope.launch {
            insertCashInUseCase(cashIn)
        }
    }

    fun deleteById(id: Int) {
        viewModelScope.launch {
            deleteCashInUseCase(id)
        }
    }

    fun updateCash(cashIn: CashIn) {
        viewModelScope.launch {
            updateCashInUseCase(cashIn)
        }
    }
    fun getCashById(id: Int) = getCashInByIdUseCase(id).asLiveData()

    fun groupCashInByDate(list: List<CashIn>): List<CashInItem> {
        val grouped = list.groupBy { it.date }
        val result = mutableListOf<CashInItem>()

        for ((date, transactions) in grouped) {
            result.add(CashInItem.Header(date))
            transactions.forEach {
                result.add(CashInItem.Data(it))
            }
            val total = transactions.sumOf { it.amount.toBigDecimal() }
            result.add(CashInItem.Footer(total.toPlainString().toRupiah()))
        }

        return result
    }

}