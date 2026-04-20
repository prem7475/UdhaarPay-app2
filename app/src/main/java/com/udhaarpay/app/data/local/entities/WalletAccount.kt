package com.udhaarpay.app.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "wallet_accounts")
data class WalletAccount(
    @PrimaryKey(autoGenerate = true)
    val walletId: Long = 0,
    val name: String,
    val balance: Double = 0.0,
    val isDefault: Boolean = false,
    val createdDate: Long = System.currentTimeMillis(),
)

