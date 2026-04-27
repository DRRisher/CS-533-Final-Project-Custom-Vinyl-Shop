package com.example.customvinalsshop.view

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.example.customvinalsshop.R
import com.example.customvinalsshop.viewmodel.RegistrationState
import com.example.customvinalsshop.viewmodel.RegistrationViewModel

class RegistrationActivity : AppCompatActivity() {

    private lateinit var viewModel: RegistrationViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registration)

        viewModel = ViewModelProvider(this, ViewModelProvider.AndroidViewModelFactory.getInstance(application)).get(RegistrationViewModel::class.java)

        val usernameInput = findViewById<EditText>(R.id.regUsernameEditText)
        val emailInput = findViewById<EditText>(R.id.regEmailEditText)
        val passwordInput = findViewById<EditText>(R.id.regPasswordEditText)
        val confirmPasswordInput = findViewById<EditText>(R.id.regConfirmPasswordEditText)
        val registerButton = findViewById<Button>(R.id.registerButton)

        viewModel.registrationResult.observe(this, Observer { state ->
            when (state) {
                is RegistrationState.Success -> {
                    Toast.makeText(this, state.message, Toast.LENGTH_LONG).show()
                    startActivity(Intent(this, LoginActivity::class.java))
                    finish()
                }
                is RegistrationState.Error -> {
                    Toast.makeText(this, state.error, Toast.LENGTH_LONG).show()
                }
            }
        })

        registerButton.setOnClickListener {
            viewModel.register(
                usernameInput.text.toString(),
                emailInput.text.toString(),
                passwordInput.text.toString(),
                confirmPasswordInput.text.toString()
            )
        }
    }
}
