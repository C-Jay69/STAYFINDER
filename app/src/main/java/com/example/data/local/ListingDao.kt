package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ListingDao {
    @Query("SELECT * FROM listings ORDER BY cachedAt DESC")
    fun getAllListingsFlow(): Flow<List<ListingEntity>>

    @Query("SELECT * FROM listings")
    suspend fun getAllListingsList(): List<ListingEntity>

    @Query("SELECT * FROM listings WHERE id = :id")
    suspend fun getListingById(id: String): ListingEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertListings(listings: List<ListingEntity>)

    @Query("DELETE FROM listings")
    suspend fun clearAllListings()

    @Query("DELETE FROM listings WHERE cachedAt < :expiryTime")
    suspend fun deleteExpiredListings(expiryTime: Long)
}
