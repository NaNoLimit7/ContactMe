package com.example.contactme.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// digunakan untuk membuat instance DataStore dan diletakkan di luar class (top-level)
private val Context.dataStore by preferencesDataStore(name = "auth_prefs")

class TokenManager(private val context: Context) {

    // digunakan untuk mendefenisikan nama key penyimpanan
    companion object {
        private val TOKEN_KEY = stringPreferencesKey("auth_token")
    }

    // digunakan untuk membaca token secara reaktif (mirip ui state di viewmodel)
    val tokenFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[TOKEN_KEY]
    }

    // diguanakan untuk menyimpan token pada saat login berhasil
    suspend fun saveToken(token: String){
        context.dataStore.edit { preferences ->
            preferences[TOKEN_KEY] = token
        }
    }

    // digunakan untuk menghapus token pada saat logout
    suspend fun clearToken(){
        context.dataStore.edit { preferences ->
            preferences.remove(TOKEN_KEY)
        }
    }
}