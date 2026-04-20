package com.udhaarpay.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.udhaarpay.app.data.local.entities.CreditCard
import kotlinx.coroutines.flow.Flow

@Dao
interface CreditCardDao {
    @Query("SELECT * FROM credit_cards ORDER BY cardId DESC")
    fun getAll(): Flow<List<CreditCard>>

    @Query("SELECT * FROM credit_cards WHERE cardType = :cardType ORDER BY cardId DESC")
    fun getByCardType(cardType: String): Flow<List<CreditCard>>

    @Query("SELECT * FROM credit_cards WHERE cardId = :cardId LIMIT 1")
    fun getById(cardId: Long): Flow<CreditCard?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(card: CreditCard): Long

    @Update
    suspend fun update(card: CreditCard)

    @Delete
    suspend fun delete(card: CreditCard)
}

