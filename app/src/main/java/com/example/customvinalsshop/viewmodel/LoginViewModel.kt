package com.example.customvinalsshop.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.customvinalsshop.model.User
import com.example.customvinalsshop.repository.UserRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed class LoginState {
    object SuccessAdmin : LoginState()
    data class SuccessCustomer(val email: String) : LoginState()
    object Error : LoginState()
}

class LoginViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = UserRepository(application)
    val loginResult = MutableLiveData<LoginState>()

    fun login(usernameOrEmail: String, password: String) {
        viewModelScope.launch {
            if (usernameOrEmail == "super_admin" && password == "123SHOP!") {
                loginResult.postValue(LoginState.SuccessAdmin)
                return@launch
            }

            val user = User(uname = usernameOrEmail, email = usernameOrEmail, password = password)
            val result = withContext(Dispatchers.IO) { repository.loginUser(user) }
            if (result) {
                loginResult.postValue(LoginState.SuccessCustomer(usernameOrEmail))
            } else {
                loginResult.postValue(LoginState.Error)
            }
        }
    }
}