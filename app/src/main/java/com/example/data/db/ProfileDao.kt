package com.example.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.GameProfile
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {
    @Query("SELECT * FROM game_profiles ORDER BY isCurrentActive DESC, lastModifiedTimestamp DESC")
    fun getAllProfiles(): Flow<List<GameProfile>>

    @Query("SELECT * FROM game_profiles WHERE id = :id LIMIT 1")
    fun getProfileById(id: String): Flow<GameProfile?>

    @Query("SELECT * FROM game_profiles WHERE isCurrentActive = 1 LIMIT 1")
    fun getActiveProfile(): Flow<GameProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: GameProfile)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(profiles: List<GameProfile>)

    @Update
    suspend fun updateProfile(profile: GameProfile)

    @Query("UPDATE game_profiles SET isCurrentActive = 0")
    suspend fun clearActiveFlag()

    @Query("UPDATE game_profiles SET isCurrentActive = 1 WHERE id = :id")
    suspend fun setActiveProfileById(id: String)

    @Query("DELETE FROM game_profiles WHERE id = :id")
    suspend fun deleteProfileById(id: String)

    @Query("SELECT COUNT(*) FROM game_profiles")
    suspend fun getProfileCount(): Int
}
