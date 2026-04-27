package com.example.customvinalsshop.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vinyls")
data class Vinyl(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val artist: String,
    val price: Double,
    val imageUrl: String = "default" // we will just use a default drawable in the adapter
)
