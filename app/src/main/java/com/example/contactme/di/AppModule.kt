package com.example.contactme.di

import com.example.contactme.data.api.AuthInterceptor
import com.example.contactme.data.local.TokenManager
import com.example.contactme.data.repository.AddressRepository
import com.example.contactme.data.repository.ContactRepository
import com.example.contactme.data.repository.UserRepository
import com.example.contactme.viewmodel.AddressViewModel
import com.example.contactme.viewmodel.AuthViewModel
import com.example.contactme.viewmodel.ContactViewModel
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

// alamat android emulator untuk mengakses localhost laptop
private const val BASE_URL = "http://10.0.2.2:8000/"

val appModule = module {

    // penyimpanan token lokal menggunakan DataStore
    single { TokenManager(androidContext()) }

    // konfigurasi Kotlin Serialization JSON
    single {
        Json {
            ignoreUnknownKeys = true // berguna agar program tidak crash ketika backend mengirim field yang tidak ditulis di model (diabaikan)
            explicitNulls = false // berguna untuk metode PATCH (ketika ada field kosong, maka field tersebut tidak dikirim)
        }
    }

    // AuthInterceptor dan OkHttpClient
    single { AuthInterceptor(get()) }

    single {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        OkHttpClient.Builder()
            .addInterceptor(get<AuthInterceptor>())
            .addInterceptor(logging)
    }

    // Retrofit dan ApiService (ini menggantikan RetrofitInstance)
    single {
        val contentType = "application/json".toMediaType()
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(get())
            .addConverterFactory(get<Json>().asConverterFactory(contentType))
            .build()
    }

    // Repository
    single { UserRepository(get(), get()) }
    single { ContactRepository(get()) }
    single { AddressRepository(get()) }

    // ViewModel
    viewModel { AuthViewModel(get()) }
    viewModel { ContactViewModel(get()) }
    viewModel { AddressViewModel(get()) }
}