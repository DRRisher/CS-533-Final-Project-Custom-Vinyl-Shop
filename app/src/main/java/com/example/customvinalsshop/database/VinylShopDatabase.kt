package com.example.customvinalsshop.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.customvinalsshop.dao.CartItemDao
import com.example.customvinalsshop.dao.UserDao
import com.example.customvinalsshop.dao.VinylDao
import com.example.customvinalsshop.model.CartItem
import com.example.customvinalsshop.model.User
import com.example.customvinalsshop.model.Vinyl

@Database(
    entities = [User::class, Vinyl::class, CartItem::class],
    version = 2,
    exportSchema = false
)
abstract class VinylShopDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun vinylDao(): VinylDao
    abstract fun cartItemDao(): CartItemDao

    companion object {
        // @Volatile means every thread always sees the latest value
        @Volatile
        private var INSTANCE: VinylShopDatabase? = null

        fun getDatabase(context: Context): VinylShopDatabase {
            // Only create one instance â€” reuse it for all future calls
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    VinylShopDatabase::class.java,
                    "safebank_database"
                ).fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
