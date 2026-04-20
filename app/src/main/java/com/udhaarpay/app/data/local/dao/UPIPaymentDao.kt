package com.udhaarpay.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.udhaarpay.app.data.local.entities.UPIPayment
import kotlinx.coroutines.flow.Flow

@Dao
interface UPIPaymentDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(payment: UPIPayment): Long

    @Delete
    suspend fun delete(payment: UPIPayment)

    @Query("SELECT * FROM upi_payments ORDER BY date DESC")
    fun getAll(): Flow<List<UPIPayment>>

    @Query("SELECT * FROM upi_payments WHERE recipientUPI LIKE '%' || :recipient || '%' ORDER BY date DESC")
    fun getByRecipient(recipient: String): Flow<List<UPIPayment>>

    @Query("SELECT * FROM upi_payments WHERE status = :status ORDER BY date DESC")
    fun getByStatus(status: String): Flow<List<UPIPayment>>

    @Query("SELECT * FROM upi_payments WHERE date BETWEEN :from AND :to ORDER BY date DESC")
    fun getByDateRange(from: Long, to: Long): Flow<List<UPIPayment>>
}

