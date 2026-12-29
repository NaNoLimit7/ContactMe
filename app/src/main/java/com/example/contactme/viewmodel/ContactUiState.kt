package com.example.contactme.viewmodel

import com.example.contactme.data.model.Contact

data class ContactUiState(
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false, // digunakan untuk memuat daftar kontak di halaman selanjutnya
    val contacts: List<Contact> = emptyList(),
    val selectedContact: Contact? = null,
    val searchQuery: String = "", // digunakan untuk menyimpan teks pada search bar
    val currentPage: Int = 1,
    val lastPage: Int = 1,
    val isOperationSuccess: Boolean = false,
    val successMessage: String? = null,
    val errorMessage: String? = null
) {
    val hasNextPage: Boolean
        get() = currentPage < lastPage
}