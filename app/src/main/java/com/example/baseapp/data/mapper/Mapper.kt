package com.example.baseapp.data.mapper

import com.example.baseapp.data.local.entity.CashInEntity
import com.example.baseapp.domain.model.CashIn

fun CashInEntity.toDomain() = CashIn(
    id, date, source, description, time, amount, type, destination, photoUri
)

fun CashIn.toEntity() = CashInEntity(
    id, date, source, description, time, amount, type, destination,photoUri
)