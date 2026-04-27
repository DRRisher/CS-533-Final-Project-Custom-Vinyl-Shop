package com.example.customvinalsshop.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.customvinalsshop.model.User
import com.example.customvinalsshop.repository.UserRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RegistrationViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = UserRepository(application)

    private val _registrationResult = MutableLiveData<RegistrationState>()
    val registrationResult: LiveData<RegistrationState> = _registrationResult

    fun register(username: String, email: String, pass: String, confirmPass: String) {
        // Validation runs immediately on the main thread (no DB needed)
        if (username.length < 3) {
            _registrationResult.value = RegistrationState.Error("Username must be at least 3 characters")
            return
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _registrationResult.value = RegistrationState.Error("Invalid email format")
            return
        }
        if (pass.length < 6) {
            _registrationResult.value = RegistrationState.Error("Password must be at least 6 characters")
            return
        }
        if (pass != confirmPass) {
            _registrationResult.value = RegistrationState.Error("Passwords do not match")
            return
        }

        // DB work must run on a background thread
        viewModelScope.launch {
            val user = User(uname = username, email = email, password = pass)
            val isSuccess = withContext(Dispatchers.IO) { repository.registerUser(user) }
            // postValue() is used here because we're posting back from a coroutine
            if (isSuccess) {
                _registrationResult.postValue(RegistrationState.Success("Registration successful!"))
            } else {
                _registrationResult.postValue(RegistrationState.Error("Email already registered."))
            }
        }
    }
}

sealed class RegistrationState {
    data class Success(val message: String) : RegistrationState()
    data class Error(val error: String) : RegistrationState()
}
