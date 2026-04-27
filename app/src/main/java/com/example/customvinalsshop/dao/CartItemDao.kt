package com.example.customvinalsshop.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.customvinalsshop.model.CartItem

@Dao
interface CartItemDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertCartItem(cartItem: CartItem)

    @Query("SELECT * FROM cart_items WHERE userEmail = :email")
    fun getCartItemsByUser(email: String): List<CartItem>

    @Query("DELETE FROM cart_items WHERE userEmail = :email")
    fun clearCartForUser(email: String)
}
