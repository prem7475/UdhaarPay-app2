package com.udhaarpay.app.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bank_accounts")
data class BankAccount(
    @PrimaryKey(autoGenerate = true)
    val accountId: Long = 0,
    val bankName: String,
    val accountNumber: String,
    val ifscCode: String,
    val accountType: String = "SAVINGS",
    val balance: Double = 0.0,
    val nickname: String = "",
    val accountHolderName: String = "",
    val addedDate: Long = System.currentTimeMillis(),
) {
    fun displayName(): String {
        val suffix = accountNumber.takeLast(4).padStart(4, '•')
        val name = nickname.ifBlank { bankName }
        return "$name ••$suffix"
    }

    fun maskedNumber(): String = "•••• ${accountNumber.takeLast(4)}"
}

