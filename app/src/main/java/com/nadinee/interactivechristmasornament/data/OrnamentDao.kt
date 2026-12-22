package com.nadinee.interactivechristmasornament.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface OrnamentDao {
    @Query("SELECT * FROM saved_ornaments ORDER BY createdAtMillis DESC, id DESC")
    fun getAllOrnaments(): Flow<List<OrnamentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrnament(entity: OrnamentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<OrnamentEntity>)

    @Query("DELETE FROM saved_ornaments WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT COUNT(*) FROM saved_ornaments")
    suspend fun count(): Int
}
