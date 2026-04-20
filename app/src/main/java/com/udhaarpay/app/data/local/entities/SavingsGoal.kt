package com.udhaarpay.app.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "savings_goals")
data class SavingsGoal(
    @PrimaryKey(autoGenerate = true)
    val goalId: Long = 0,
    val name: String,
    val targetAmount: Double,
    val savedAmount: Double = 0.0,
    val autoSaveEnabled: Boolean = false,
    val autoSaveAmount: Double = 0.0,
    val createdDate: Long = System.currentTimeMillis(),
)

