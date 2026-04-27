package com.example.customvinalsshop.repository

import android.app.Application
import com.example.customvinalsshop.database.VinylShopDatabase
import com.example.customvinalsshop.model.CartItem
import com.example.customvinalsshop.model.Vinyl

class ShopRepository(application: Application) {
    private val db = VinylShopDatabase.getDatabase(application)
    private val vinylDao = db.vinylDao()
    private val cartItemDao = db.cartItemDao()

    fun getAllVinyls(): List<Vinyl> {
        return vinylDao.getAllVinyls()
    }

    fun addVinyl(vinyl: Vinyl) {
        vinylDao.insertVinyl(vinyl)
    }

    fun getCartItems(email: String): List<CartItem> {
        return cartItemDao.getCartItemsByUser(email)
    }

    fun addToCart(cartItem: CartItem) {
        cartItemDao.insertCartItem(cartItem)
    }

    fun checkout(email: String) {
        val cartItems = cartItemDao.getCartItemsByUser(email)
        for (item in cartItems) {
            vinylDao.deleteVinylById(item.vinylId)
        }
        cartItemDao.clearCartForUser(email)
    }
}
