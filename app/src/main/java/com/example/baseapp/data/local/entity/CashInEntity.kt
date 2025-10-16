package com.example.baseapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cash_in")
data class CashInEntity (
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val date: String,
    val source: String,
    val description: String,
    val time: String,
    val amount: String,
    val type: String,
    val destination: String,
    val photoUri: String? = null
)