package com.example.customvinalsshop.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.customvinalsshop.model.User

@Dao
interface UserDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insertUser(user: User)

    @Query("SELECT * FROM users WHERE email = :email AND password = :password LIMIT 1")
    fun findByEmailAndPassword(email: String, password: String): User?

    @Query("SELECT * FROM users WHERE uname = :uname AND password = :password LIMIT 1")
    fun findByUsernameAndPassword(uname: String, password: String): User?

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    fun findByEmail(email: String): User?
}
