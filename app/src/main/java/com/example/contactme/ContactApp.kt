package com.example.contactme

import android.app.Application
import com.example.contactme.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class ContactApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            // memberi Context aplikasi ke koin (agar androidContext() di AppModule bisa jalan)
            androidContext(this@ContactApp)
            // mendaftarkan modul yang sudah didefinisikan di AppModule
            modules(appModule)
        }
    }
}