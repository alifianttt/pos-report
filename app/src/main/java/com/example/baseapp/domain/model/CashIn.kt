package com.example.baseapp.domain.model

import java.math.BigDecimal

data class CashIn(
    var id: Int = 0,
    var date: String,
    var source: String,
    var description: String,
    var time: String,
    var amount: String,
    val type: String,
    val destination: String,
    var photoUri: String? = null
)