package com.example.contactme.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.contactme.data.model.ContactRequest
import com.example.contactme.data.repository.ContactRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ContactViewModel(
    private val contactRepository: ContactRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ContactUiState())
    val uiState: StateFlow<ContactUiState> = _uiState.asStateFlow()

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    // digunakan untuk memuat daftar kontak termasuk hasil search
    fun loadContacts(query: String = _uiState.value.searchQuery) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    searchQuery = query
                )
            }

            contactRepository.searchContact(query = query, page = 1)
                .onSuccess { response ->
                    val list = response.data ?: emptyList()
                    val meta = response.meta
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            contacts = list,
                            currentPage = meta?.currentPage ?: 1,
                            lastPage = meta?.lastPage ?: 1
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Gagal memuat kontak"
                        )
                    }
                }
        }
    }

    fun loadNextPage() {
        val state = _uiState.value

        // digunakan untuk mencegah request ganda pada saat loading atau sudah di halaman terakhir
        if (state.isLoading || state.isLoadingMore || !state.hasNextPage) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val nextPage = state.currentPage + 1
            contactRepository.searchContact(query = state.searchQuery, page = nextPage)
                .onSuccess { response ->
                    val newContacts = response.data ?: emptyList()
                    val meta = response.meta
                    _uiState.update { current ->
                        current.copy(
                            isLoadingMore = false,
                            // menggabungkan list contact lama dan list contact baru
                            contacts = current.contacts + newContacts,
                            currentPage = meta?.currentPage ?: nextPage,
                            lastPage = meta?.lastPage ?: current.lastPage
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoadingMore = false,
                            errorMessage = error.message ?: "Gagal memuat halaman berikutnya"
                        )
                    }
                }
        }

    }

    fun getContactDetail(id: Int){
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            contactRepository.getContact(id)
                .onSuccess { contact ->
                    _uiState.update {
                        it.copy(isLoading = false, selectedContact = contact)
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Gagal memuat detail kontak"
                        )
                    }
                }
        }
    }

    fun createContact(request: ContactRequest) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            contactRepository.createContact(request)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isOperationSuccess = true,
                            successMessage = "Kontak berhasil ditambahkan"
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Gagal menambahkan kontak"
                        )
                    }
                }
        }
    }

    fun updateContact(id:Int, request: ContactRequest){
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            contactRepository.updateContact(id, request)
                .onSuccess { updatedContact ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            selectedContact = updatedContact,
                            isOperationSuccess = true,
                            successMessage = "Kontak berhasil diperbarui"
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Gagal mengubah kontak"
                        )
                    }
                }
        }
    }

    fun deleteContact(id: Int){
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            contactRepository.deleteContact(id)
                .onSuccess {
                    _uiState.update { current ->
                        current.copy(
                            isLoading = false,
                            // menghapus kontak dari list lokal
                            contacts = current.contacts.filterNot { it.id == id },
                            isOperationSuccess = true,
                            successMessage = "Kontak berhasil dihapus"
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Gagal menghapus kontak"
                        )
                    }
                }
        }
    }

    fun clearStatus() {
        _uiState.update {
            it.copy(
                isOperationSuccess = false,
                successMessage = null,
                errorMessage = null
            )
        }
    }
}