package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.CloudPhoneInstance
import com.example.data.model.PhoneSnapshot
import kotlinx.coroutines.flow.Flow

@Dao
interface CloudPhoneDao {
    @Query("SELECT * FROM cloud_phones ORDER BY lastActiveEpochMs DESC")
    fun observeAllPhones(): Flow<List<CloudPhoneInstance>>

    @Query("SELECT COUNT(*) FROM cloud_phones")
    suspend fun getPhoneCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPhone(phone: CloudPhoneInstance)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPhones(phones: List<CloudPhoneInstance>)

    @Update
    suspend fun updatePhone(phone: CloudPhoneInstance)

    @Query("DELETE FROM cloud_phones WHERE id = :phoneId")
    suspend fun deletePhone(phoneId: String)

    @Query("DELETE FROM cloud_phones")
    suspend fun clearAllPhones()

    @Query("SELECT * FROM phone_snapshots ORDER BY createdAtEpochMs DESC")
    fun observeAllSnapshots(): Flow<List<PhoneSnapshot>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSnapshot(snapshot: PhoneSnapshot)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSnapshots(snapshots: List<PhoneSnapshot>)

    @Query("DELETE FROM phone_snapshots WHERE id = :snapshotId")
    suspend fun deleteSnapshot(snapshotId: String)

    @Query("DELETE FROM phone_snapshots")
    suspend fun clearAllSnapshots()
}
