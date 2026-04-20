package com.udhaarpay.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.udhaarpay.app.data.local.entities.Insurance
import kotlinx.coroutines.flow.Flow

@Dao
interface InsuranceDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(policy: Insurance): Long

    @Update
    suspend fun update(policy: Insurance)

    @Delete
    suspend fun delete(policy: Insurance)

    @Query("SELECT * FROM insurance_policies ORDER BY expiryDate ASC")
    fun getAll(): Flow<List<Insurance>>

    @Query("SELECT * FROM insurance_policies WHERE policyType = :type ORDER BY expiryDate ASC")
    fun getByType(type: String): Flow<List<Insurance>>

    @Query("SELECT * FROM insurance_policies WHERE status = :status ORDER BY expiryDate ASC")
    fun getByStatus(status: String): Flow<List<Insurance>>

    @Query("SELECT * FROM insurance_policies WHERE provider LIKE '%' || :provider || '%' ORDER BY expiryDate ASC")
    fun getByProvider(provider: String): Flow<List<Insurance>>
}

