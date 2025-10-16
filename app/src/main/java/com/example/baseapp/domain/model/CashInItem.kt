package com.example.baseapp.domain.model

sealed class CashInItem {
    data class Header(val date: String) : CashInItem()
    data class Data(val cashIn: CashIn) : CashInItem()
    data class Footer(val total: String) : CashInItem()
}
