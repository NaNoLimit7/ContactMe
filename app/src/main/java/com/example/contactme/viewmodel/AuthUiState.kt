package com.example.contactme.viewmodel

import com.example.contactme.data.model.User

data class AuthUiState(
    val isLoading: Boolean = false,
    val currentUser: User? = null,
    val isAuthSuccess: Boolean = false,
    val successMessage: String? = null,
    val errorMessage: String? = null
)