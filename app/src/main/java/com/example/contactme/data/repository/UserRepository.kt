package com.example.contactme.data.repository

import com.example.contactme.data.api.ApiService
import com.example.contactme.data.local.TokenManager
import com.example.contactme.data.model.LoginRequest
import com.example.contactme.data.model.RegisterRequest
import com.example.contactme.data.model.UpdateUserRequest
import com.example.contactme.data.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.runBlocking

class UserRepository(
    private val api: ApiService,
    private val tokenManager: TokenManager
){
    // digunakan untuk mengekspos status token ke viewmodel
    val authToken: Flow<String?> = tokenManager.tokenFlow

    suspend fun register(username: String, password: String, name: String): Result<User> = runCatching {
        // menggunakan ".data" agar hanya mengambil isi properti dari key data di dalam BaseResponse
        api.register(RegisterRequest(username, password, name)).data
            ?: throw Exception("Gagal mendaftar")
    }

    suspend fun login(username: String, password: String): Result<User> = runCatching {
        val user = api.login(LoginRequest(username, password)).data
            ?: throw Exception("Login gagal")
        // jika login berhasil simpan token
        user.token?.let { tokenManager.saveToken(it) }
        user
    }

    suspend fun getCurrentUser(): Result<User> = runCatching {
        api.getCurrentUser().data ?: throw Exception("Data user tidak ditemukan")
    }

    suspend fun updateCurrentUser(name: String?, password: String?): Result<User> = runCatching {
        api.updateCurrentUser(UpdateUserRequest(name, password)).data
            ?: throw Exception("Gagal memperbarui profil")
    }

    suspend fun logout(): Result<Boolean> = runCatching {
        val success = api.logout().data ?: false
        // jika berhasil logout hapus tokennya
        tokenManager.clearToken()
        success
    }
}