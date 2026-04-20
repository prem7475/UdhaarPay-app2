package com.udhaarpay.app.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tickets")
data class Ticket(
    @PrimaryKey(autoGenerate = true)
    val ticketId: Long = 0,
    val ticketType: String, // movie/flight/train/bus
    val title: String, // movie name or route/destination
    val provider: String = "", // cinema/provider
    val date: Long = System.currentTimeMillis(),
    val seats: String = "",
    val amount: Double = 0.0,
    val status: String = "CONFIRMED",
)

