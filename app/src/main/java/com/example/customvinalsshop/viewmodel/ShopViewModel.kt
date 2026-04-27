package com.example.customvinalsshop.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.customvinalsshop.model.CartItem
import com.example.customvinalsshop.model.Vinyl
import com.example.customvinalsshop.repository.ShopRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ShopViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ShopRepository(application)

    val vinyls = MutableLiveData<List<Vinyl>>()
    val cartItems = MutableLiveData<List<CartItem>>()

    fun loadVinyls() {
        viewModelScope.launch {
            val list = withContext(Dispatchers.IO) { repository.getAllVinyls() }
            vinyls.postValue(list)
        }
    }

    fun addVinyl(title: String, artist: String, price: Double) {
        viewModelScope.launch {
            val vinyl = Vinyl(title = title, artist = artist, price = price)
            withContext(Dispatchers.IO) { repository.addVinyl(vinyl) }
            loadVinyls()
        }
    }

    fun loadCartItems(email: String) {
        viewModelScope.launch {
            val items = withContext(Dispatchers.IO) { repository.getCartItems(email) }
            cartItems.postValue(items)
        }
    }

    fun addToCart(email: String, vinylId: Int) {
        viewModelScope.launch {
            val item = CartItem(userEmail = email, vinylId = vinylId, quantity = 1)
            withContext(Dispatchers.IO) { repository.addToCart(item) }
            loadCartItems(email)
        }
    }

    fun checkout(email: String) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { repository.checkout(email) }
            loadCartItems(email)
            loadVinyls()
        }
    }
}
