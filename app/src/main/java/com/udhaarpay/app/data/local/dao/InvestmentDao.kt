package com.udhaarpay.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.udhaarpay.app.data.local.entities.Investment
import kotlinx.coroutines.flow.Flow

@Dao
interface InvestmentDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(investment: Investment): Long

    @Update
    suspend fun update(investment: Investment)

    @Delete
    suspend fun delete(investment: Investment)

    @Query("SELECT * FROM investments ORDER BY date DESC")
    fun getAll(): Flow<List<Investment>>

    @Query("SELECT * FROM investments WHERE brokerName LIKE '%' || :broker || '%' ORDER BY date DESC")
    fun getByBroker(broker: String): Flow<List<Investment>>

    @Query("SELECT * FROM investments WHERE type = :type ORDER BY date DESC")
    fun getByType(type: String): Flow<List<Investment>>

    @Query("SELECT SUM(currentValue) FROM investments")
    fun getTotalCurrentValue(): Flow<Double?>
}

