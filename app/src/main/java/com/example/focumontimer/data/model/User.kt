package com.example.focumontimer.data.model



data class User(
    val id: String = "",
    val username: String = "",
    val email: String = "",
    val profilePicture: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)