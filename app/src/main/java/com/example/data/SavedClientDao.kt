package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedClientDao {
    @Query("SELECT * FROM saved_clients ORDER BY savedAtMillis DESC")
    fun observeAll(): Flow<List<SavedClientEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(client: SavedClientEntity): Long

    @Query("DELETE FROM saved_clients WHERE id = :id")
    suspend fun deleteById(id: Long)
}
