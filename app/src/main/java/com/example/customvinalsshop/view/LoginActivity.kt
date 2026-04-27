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
import com.example.customvinalsshop.viewmodel.LoginViewModel

class LoginActivity : AppCompatActivity() {

    private lateinit var viewModel: LoginViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        viewModel = ViewModelProvider(this, ViewModelProvider.AndroidViewModelFactory.getInstance(application)).get(LoginViewModel::class.java)

        val usernameInput = findViewById<EditText>(R.id.usernameEditText)
        val passwordInput = findViewById<EditText>(R.id.passwordEditText)
        val loginButton = findViewById<Button>(R.id.loginButton)

        // Observe the login result from the ViewModel
        viewModel.loginResult.observe(this, Observer { state ->
            when (state) {
                is com.example.customvinalsshop.viewmodel.LoginState.SuccessAdmin -> {
                    Toast.makeText(this, "Welcome Super Admin!", Toast.LENGTH_SHORT).show()
                    val intent = Intent(this, MainActivity::class.java)
                    intent.putExtra("user_email", "super_admin")
                    intent.putExtra("is_admin", true)
                    startActivity(intent)
                    finish()
                }
                is com.example.customvinalsshop.viewmodel.LoginState.SuccessCustomer -> {
                    Toast.makeText(this, "Login successful!", Toast.LENGTH_SHORT).show()
                    val intent = Intent(this, MainActivity::class.java)
                    intent.putExtra("user_email", state.email)
                    intent.putExtra("is_admin", false)
                    startActivity(intent)
                    finish()
                }
                is com.example.customvinalsshop.viewmodel.LoginState.Error -> {
                    Toast.makeText(this, "Invalid credentials", Toast.LENGTH_SHORT).show()
                }
            }
        })

        loginButton.setOnClickListener {
            val input = usernameInput.text.toString()
            val password = passwordInput.text.toString()
            viewModel.login(input, password)
        }

        val goToRegisterButton = findViewById<Button>(R.id.goToRegisterButton)
        goToRegisterButton.setOnClickListener {
            startActivity(Intent(this, RegistrationActivity::class.java))
        }
    }
}