package com.wellnessapp.model

data class User(
    val id: String,
    val name: String,
    val email: String,
    val username: String,
    val password: String,
    val createdAt: Long = System.currentTimeMillis()
)
