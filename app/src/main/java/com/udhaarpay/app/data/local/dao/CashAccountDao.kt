package com.udhaarpay.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.udhaarpay.app.data.local.entities.CashAccount
import kotlinx.coroutines.flow.Flow

@Dao
interface CashAccountDao {
    @Query("SELECT * FROM cash_account WHERE id = 1 LIMIT 1")
    fun get(): Flow<CashAccount?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(account: CashAccount): Long

    @Update
    suspend fun update(account: CashAccount): Int
}

