package com.example.customvinalsshop.repository

import android.content.Context
import com.example.customvinalsshop.database.VinylShopDatabase
import com.example.customvinalsshop.model.User

class UserRepository(context: Context) {

    private val db = VinylShopDatabase.getDatabase(context)
    private val userDao = db.userDao()

    fun loginUser(user: User): Boolean {
        // Allow login by email OR username
        val byEmail = userDao.findByEmailAndPassword(user.email, user.password)
        val byUsername = if (user.uname.isNotEmpty())
            userDao.findByUsernameAndPassword(user.uname, user.password) else null
        return byEmail != null || byUsername != null
    }

    fun registerUser(user: User): Boolean {
        // Prevent duplicate emails
        if (userDao.findByEmail(user.email) != null) return false
        userDao.insertUser(user)
        return true
    }
}
