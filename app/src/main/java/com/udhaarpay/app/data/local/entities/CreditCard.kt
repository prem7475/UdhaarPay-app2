package com.udhaarpay.app.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "credit_cards")
data class CreditCard(
    @PrimaryKey(autoGenerate = true)
    val cardId: Long = 0,
    val cardNumberLast4: String,
    val cardType: String, // RuPay/Visa/Mastercard
    val issuer: String,
    val balance: Double = 0.0,
    val limit: Double = 0.0,
    val expiry: String = "",
    val dueDayOfMonth: Int = 5, // 1-28 (prototype)
    val status: String = "ACTIVE",
    val upiLinked: Boolean = false,
) {
    fun maskedNumber(): String = "•••• •••• •••• ${cardNumberLast4.takeLast(4)}"
    fun title(): String = "$issuer $cardType"
}
