package com.udhaarpay.app.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "investments")
data class Investment(
    @PrimaryKey(autoGenerate = true)
    val investmentId: Long = 0,
    val brokerName: String = "",
    val fundName: String = "",
    val type: String, // sip/mutual/demat/bonds
    val amount: Double,
    val frequency: String = "", // monthly/quarterly
    val date: Long = System.currentTimeMillis(),
    val currentValue: Double = 0.0,
    val returns: Double = 0.0,
)

