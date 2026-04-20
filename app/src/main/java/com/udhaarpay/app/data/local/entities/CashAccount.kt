package com.udhaarpay.app.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cash_account")
data class CashAccount(
    @PrimaryKey
    val id: Int = 1,
    val balance: Double = 0.0,
    val updatedDate: Long = System.currentTimeMillis(),
)

