package com.example.customvinalsshop.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.customvinalsshop.model.Vinyl

@Dao
interface VinylDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertVinyl(vinyl: Vinyl)

    @Query("SELECT * FROM vinyls ORDER BY id DESC")
    fun getAllVinyls(): List<Vinyl>
    
    @Query("SELECT * FROM vinyls WHERE id = :id LIMIT 1")
    fun getVinylById(id: Int): Vinyl?

    @Query("DELETE FROM vinyls WHERE id = :id")
    fun deleteVinylById(id: Int)
}
