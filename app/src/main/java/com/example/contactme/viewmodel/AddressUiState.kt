package com.example.contactme.viewmodel

import com.example.contactme.data.model.Address

data class AddressUiState(
    val isLoading: Boolean = false,
    val addresses: List<Address> = emptyList(),
    val selectedAddress: Address? = null,
    val isOperationSuccess: Boolean = false,
    val successMessage: String? = null,
    val errorMessage: String? = null
)
