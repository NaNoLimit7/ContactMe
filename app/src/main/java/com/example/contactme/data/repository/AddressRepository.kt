package com.example.contactme.data.repository

import com.example.contactme.data.api.ApiService
import com.example.contactme.data.model.Address
import com.example.contactme.data.model.AddressRequest
import com.example.contactme.data.model.Contact

class AddressRepository(private val api: ApiService){

    suspend fun getAddresses(contactId: Int): Result<List<Address>> = runCatching {
        // menggunakan ".data" agar hanya mengambil isi properti dari key data di dalam BaseResponse
        api.getAddresses(contactId).data ?: emptyList()
    }

    suspend fun getAddress(contactId: Int, addressId: Int): Result<Address> = runCatching {
        api.getAddress(contactId, addressId).data ?: throw Exception("Alamat tidak ditemukan")
    }

    suspend fun createAddress(contactId: Int, request: AddressRequest): Result<Address> = runCatching {
        api.createAddress(contactId, request).data ?: throw Exception("Gagal menambah alamat")
    }

    suspend fun updateAddress(
        contactId: Int,
        addressId: Int,
        request: AddressRequest
    ): Result<Address> = runCatching {
        api.updateAddress(contactId, addressId, request).data ?: throw Exception("Gagal mengubah alamat")
    }

    suspend fun deleteAddress(contactId: Int, addressId: Int): Result<Boolean> = runCatching {
        api.deleteAddress(contactId, addressId).data ?: false
    }
}