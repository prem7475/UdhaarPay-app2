package com.udhaarpay.app.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "insurance_policies")
data class Insurance(
    @PrimaryKey(autoGenerate = true)
    val policyId: Long = 0,
    val policyType: String,
    val provider: String = "",
    val premium: Double = 0.0,
    val startDate: Long = System.currentTimeMillis(),
    val expiryDate: Long = System.currentTimeMillis(),
    val status: String = "ACTIVE",
    val coverage: String = "",
)

