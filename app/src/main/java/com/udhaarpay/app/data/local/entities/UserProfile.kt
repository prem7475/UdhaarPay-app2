package com.udhaarpay.app.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profiles")
data class UserProfile(
    @PrimaryKey(autoGenerate = true)
    val userId: Long = 0,
    val fullName: String,
    val email: String = "",
    val phone: String = "",
    val dateOfBirth: Long = 0L,
    val gender: String = "",
    val address: String = "",
    val city: String = "",
    val state: String = "",
    val pincode: String = "",
    val profilePhotoUrl: String = "",
    val panNumber: String = "",
    val aadhaarNumber: String = "",
    val kycStatus: String = "PENDING",
    val kycDate: Long = 0L,
)

