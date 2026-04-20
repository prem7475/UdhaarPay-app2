package com.udhaarpay.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.udhaarpay.app.data.local.entities.Ticket
import kotlinx.coroutines.flow.Flow

@Dao
interface TicketDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(ticket: Ticket): Long

    @Delete
    suspend fun delete(ticket: Ticket)

    @Query("SELECT * FROM tickets ORDER BY date DESC")
    fun getAll(): Flow<List<Ticket>>

    @Query("SELECT * FROM tickets WHERE ticketType = :type ORDER BY date DESC")
    fun getByType(type: String): Flow<List<Ticket>>

    @Query("SELECT * FROM tickets WHERE status = :status ORDER BY date DESC")
    fun getByStatus(status: String): Flow<List<Ticket>>

    @Query("SELECT * FROM tickets WHERE date BETWEEN :from AND :to ORDER BY date DESC")
    fun getByDateRange(from: Long, to: Long): Flow<List<Ticket>>
}

