package com.udhaarpay.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.udhaarpay.app.data.local.entities.WalletAccount
import kotlinx.coroutines.flow.Flow

@Dao
interface WalletAccountDao {
    @Query("SELECT * FROM wallet_accounts ORDER BY createdDate DESC")
    fun getAll(): Flow<List<WalletAccount>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(wallet: WalletAccount): Long

    @Update
    suspend fun update(wallet: WalletAccount): Int

    @Delete
    suspend fun delete(wallet: WalletAccount): Int

    @Query("UPDATE wallet_accounts SET isDefault = CASE WHEN walletId = :walletId THEN 1 ELSE 0 END")
    suspend fun setDefault(walletId: Long)
}

