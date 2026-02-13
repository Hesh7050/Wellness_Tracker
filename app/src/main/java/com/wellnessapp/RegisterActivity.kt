package com.wellnessapp

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.wellnessapp.R
import com.wellnessapp.data.DataManager
import com.wellnessapp.model.User

class RegisterActivity : AppCompatActivity() {
    
    private lateinit var etName: EditText
    private lateinit var etEmail: EditText
    private lateinit var etUsername: EditText
    private lateinit var etPassword: EditText
    private lateinit var etConfirmPassword: EditText
    private lateinit var btnRegister: Button
    private lateinit var btnLogin: Button
    private lateinit var dataManager: DataManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)
        
        try {
            dataManager = DataManager(this)
            setupViews()
            setupClickListeners()
            
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
    
    private fun setupViews() {
        etName = findViewById(R.id.et_name)
        etEmail = findViewById(R.id.et_email)
        etUsername = findViewById(R.id.et_username)
        etPassword = findViewById(R.id.et_password)
        etConfirmPassword = findViewById(R.id.et_confirm_password)
        btnRegister = findViewById(R.id.btn_register)
        btnLogin = findViewById(R.id.btn_login)
    }
    
    private fun setupClickListeners() {
        btnRegister.setOnClickListener {
            attemptRegistration()
        }
        
        btnLogin.setOnClickListener {
            // Navigate back to login activity
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }
    }
    
    private fun attemptRegistration() {
        val name = etName.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val username = etUsername.text.toString().trim()
        val password = etPassword.text.toString().trim()
        val confirmPassword = etConfirmPassword.text.toString().trim()
        
        // Validation
        if (name.isEmpty()) {
            etName.error = "Name is required"
            etName.requestFocus()
            return
        }
        
        if (email.isEmpty()) {
            etEmail.error = "Email is required"
            etEmail.requestFocus()
            return
        }
        
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.error = "Please enter a valid email"
            etEmail.requestFocus()
            return
        }
        
        if (username.isEmpty()) {
            etUsername.error = "Username is required"
            etUsername.requestFocus()
            return
        }
        
        if (username.length < 3) {
            etUsername.error = "Username must be at least 3 characters"
            etUsername.requestFocus()
            return
        }
        
        if (password.isEmpty()) {
            etPassword.error = "Password is required"
            etPassword.requestFocus()
            return
        }
        
        if (password.length < 6) {
            etPassword.error = "Password must be at least 6 characters"
            etPassword.requestFocus()
            return
        }
        
        if (confirmPassword.isEmpty()) {
            etConfirmPassword.error = "Please confirm your password"
            etConfirmPassword.requestFocus()
            return
        }
        
        if (password != confirmPassword) {
            etConfirmPassword.error = "Passwords do not match"
            etConfirmPassword.requestFocus()
            return
        }
        
        // Check if username already exists
        if (dataManager.getUser(username) != null) {
            etUsername.error = "Username already exists"
            etUsername.requestFocus()
            return
        }
        
        // Create new user
        val user = User(
            id = System.currentTimeMillis().toString(),
            name = name,
            email = email,
            username = username,
            password = password,
            createdAt = System.currentTimeMillis()
        )
        
        // Save user
        dataManager.saveUser(user)
        dataManager.setCurrentUser(user)
        
        Toast.makeText(this, "Account created successfully! Welcome, $name!", Toast.LENGTH_SHORT).show()
        
        // Navigate to main activity
        val intent = Intent(this, SimpleMainActivity::class.java)
        startActivity(intent)
        finish()
    }
}
