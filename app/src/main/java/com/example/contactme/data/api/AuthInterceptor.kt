package com.example.contactme.data.api

import com.example.contactme.data.local.TokenManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(private val tokenManager: TokenManager) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        // mengambil token terbaru dari tokenFlow di class TokenManager
        val token = runBlocking {
            tokenManager.tokenFlow.first()
        }

        // digunakan untuk mengambil request dari retrofit dan diberikan header accept
        val requestBuilder = chain.request().newBuilder()
            .addHeader("Accept", "application/json")

        // kalau token ada (user sudah login) tambahkan token header Authorization
        if (!token.isNullOrBlank()) {
            requestBuilder.addHeader("Authorization", token)
        }

        // kirim request yang telah diberi header Authorization
        // dan Accept ke server backend
        return chain.proceed(requestBuilder.build())
    }
}