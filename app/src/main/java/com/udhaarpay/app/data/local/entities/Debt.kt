package com.udhaarpay.app.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "debts")
data class Debt(
    @PrimaryKey(autoGenerate = true)
    val debtId: Long = 0,
    val personName: String,
    val amount: Double,
    val type: String, // given/taken
    val date: Long = System.currentTimeMillis(),
    val dueDate: Long? = null,
    val reason: String = "",
    val status: String = "pending", // pending/settled
    val settledDate: Long? = null,
    val amountSettled: Double = 0.0,
)
