package com.udhaarpay.app.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "upi_payments")
data class UPIPayment(
    @PrimaryKey(autoGenerate = true)
    val transactionId: Long = 0,
    val senderUPI: String = "",
    val recipientUPI: String = "",
    val amount: Double,
    val date: Long = System.currentTimeMillis(),
    val message: String = "",
    val status: String = "SUCCESS", // SUCCESS/PENDING/FAILED
    val type: String = "sent", // sent/request/received
)

