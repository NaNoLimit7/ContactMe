package com.example.contactme.viewmodel

import androidx.compose.runtime.currentComposer
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.contactme.data.model.AddressRequest
import com.example.contactme.data.repository.AddressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AddressViewModel(
    private val addressRepository: AddressRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddressUiState())
    val uiState: StateFlow<AddressUiState> = _uiState.asStateFlow()

    fun loadAddresses(contactId: Int){
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            addressRepository.getAddresses(contactId)
                .onSuccess { list ->
                    _uiState.update {
                        it.copy(isLoading = false, addresses = list)
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Gagal memuat daftar alamat"
                        )
                    }
                }
        }
    }

    fun getAddressDetail(contactId: Int, addressId: Int){
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            addressRepository.getAddress(contactId, addressId)
                .onSuccess { address ->
                    _uiState.update {
                        it.copy(isLoading = false, selectedAddress = address)
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Gagal memuat detail alamat"
                        )
                    }
                }
        }
    }

    fun createAddress(contactId: Int, request: AddressRequest) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            addressRepository.createAddress(contactId, request)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isOperationSuccess = true,
                            successMessage = "Alamat berhasil ditambahkan"
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Gagal menambah alamat"
                        )
                    }
                }
        }
    }

    fun updateAddress(contactId: Int, addressId: Int, request: AddressRequest){
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            addressRepository.updateAddress(contactId,addressId, request)
                .onSuccess { updatedAddress ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            selectedAddress = updatedAddress,
                            isOperationSuccess = true,
                            successMessage = "Alamat berhasil diperbarui"
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Gagal memperbarui alamat"
                        )
                    }
                }
        }
    }

    fun deleteAddress(contactId: Int, addressId: Int){
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            addressRepository.deleteAddress(contactId, addressId)
                .onSuccess {
                    _uiState.update { current ->
                        current.copy(
                            isLoading = false,
                            addresses = current.addresses.filterNot { it.id == addressId },
                            isOperationSuccess = true,
                            successMessage = "Alamat berhasil dihapus"
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Gagal menghapus alamat"
                        )
                    }
                }
        }
    }

    // digunakan untuk mereset selectedAddress
    fun clearSelectedAddress(){
        _uiState.update { it.copy(selectedAddress = null) }
    }

    fun clearStatus(){
        _uiState.update {
            it.copy(
                isOperationSuccess = false,
                successMessage = null,
                errorMessage = null
            )
        }
    }
}