package com.example.contactme.data.repository

import com.example.contactme.data.api.ApiService
import com.example.contactme.data.model.BaseResponse
import com.example.contactme.data.model.Contact
import com.example.contactme.data.model.ContactRequest

class ContactRepository(private val api: ApiService){

    suspend fun searchContact(
        query: String? = null,
        page: Int = 1,
        size: Int = 10
    ): Result<BaseResponse<List<Contact>>> = runCatching {
        // ifBlank {null} digunakan agar tidak mengirim ?q= kosong saat search bar tidak diisi
        api.searchContact(
            query = query?.ifBlank { null },
            page = page,
            size = size
        )
    }

    suspend fun getContact(id: Int): Result<Contact> = runCatching {
        // menggunakan ".data" agar hanya mengambil isi properti dari key data di dalam BaseResponse
        api.getContact(id).data ?: throw Exception("Kontak tidak ditemukan")
    }

    suspend fun createContact(request: ContactRequest): Result<Contact> = runCatching {
        api.createContact(request).data ?: throw Exception("Gagal menambah kontak")
    }

    suspend fun updateContact(id: Int, request: ContactRequest): Result<Contact> = runCatching {
        api.updateContact(id, request).data ?: throw Exception("Gagal mengubah kontak")
    }

    suspend fun deleteContact(id: Int): Result<Boolean> = runCatching {
        api.deleteContact(id).data ?: false
    }
}