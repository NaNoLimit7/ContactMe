package com.example.contactme.data.model

import kotlinx.serialization.Serializable

@Serializable
data class User( // model User digunakan untuk menyimpan response
    val id: Int, // dari backend yang diterima oleh retrofit
    val username: String,
    val name: String,
    val token: String? = null
)

@Serializable
data class RegisterRequest(
    val username: String,
    val password: String,
    val name: String
)

@Serializable
data class LoginRequest(
    val username: String,
    val password: String
)

@Serializable
data class UpdateUserRequest(
    val name: String? = null,
    val password: String? = null
)