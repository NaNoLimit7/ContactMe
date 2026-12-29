package com.example.contactme.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.contactme.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AuthViewModel(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    // digunakan untuk memantau status login user
    val isLoggedIn: StateFlow<Boolean> = userRepository.authToken
        .map { token -> !token.isNullOrBlank() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    fun login(username: String, password: String){
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            userRepository.login(username, password)
                .onSuccess { user ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            currentUser = user,
                            isAuthSuccess = true
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Login gagal"
                        )
                    }
                }
        }
    }

    fun register(username: String, password: String, name: String){
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            userRepository.register(username, password, name)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isAuthSuccess = true,
                            successMessage = "Registrasi berhasil, mari login"
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Registrasi gagal"
                        )
                    }
                }
        }
    }

    fun getCurrentUser(){
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            userRepository.getCurrentUser()
                .onSuccess { user ->
                    _uiState.update { it.copy(isLoading = false, currentUser = user) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Gagal memuat profil"
                        )
                    }
                }
        }
    }

    fun updateCurrentUser(name: String?, password: String?){
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }

            userRepository.updateCurrentUser(
                name = name?.ifBlank { null },
                password = password?.ifBlank { null }
            )
                .onSuccess { updatedUser ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            currentUser = updatedUser,
                            successMessage = "Profil berhasil diperbarui"
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Gagal memperbarui profil"
                        )
                    }
                }
        }
    }

    fun logout() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            userRepository.logout()
                .onSuccess {
                    _uiState.update { AuthUiState() } // reset seluruh state ke kondisi awal (belum login)
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Logout gagal"
                        )
                    }
                }
        }
    }

    // reset ui state setelah ui menampilkannya
    fun clearStatus(){
        _uiState.update {
            it.copy(
                isLoading = false,
                successMessage = null,
                errorMessage = null
            )
        }
    }
}