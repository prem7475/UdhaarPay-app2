package com.udhaarpay.app.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true)
    val expenseId: Long = 0,
    val amount: Double,
    val direction: String = "DEBIT", // DEBIT/CREDIT
    val category: String,
    val subCategory: String? = null,
    val account: String, // bank/card/wallet
    val accountName: String = "",
    val description: String = "",
    val date: Long = System.currentTimeMillis(),
    val month: String = "",
    val receiptUrl: String? = null,
)
