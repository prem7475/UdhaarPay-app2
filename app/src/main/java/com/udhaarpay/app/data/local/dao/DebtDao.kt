package com.udhaarpay.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.udhaarpay.app.data.local.entities.Debt
import kotlinx.coroutines.flow.Flow

@Dao
interface DebtDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(debt: Debt): Long

    @Update
    suspend fun update(debt: Debt)

    @Delete
    suspend fun delete(debt: Debt)

    @Query("SELECT * FROM debts ORDER BY date DESC")
    fun getAll(): Flow<List<Debt>>

    @Query("SELECT * FROM debts WHERE personName LIKE '%' || :personName || '%' ORDER BY date DESC")
    fun getByPersonName(personName: String): Flow<List<Debt>>

    @Query("SELECT * FROM debts WHERE type = :type ORDER BY date DESC")
    fun getByType(type: String): Flow<List<Debt>>

    @Query("SELECT * FROM debts WHERE status = :status ORDER BY date DESC")
    fun getByStatus(status: String): Flow<List<Debt>>
}

