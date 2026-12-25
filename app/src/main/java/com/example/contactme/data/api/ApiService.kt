package com.example.contactme.data.api

import com.example.contactme.data.model.Address
import com.example.contactme.data.model.AddressRequest
import com.example.contactme.data.model.BaseResponse
import com.example.contactme.data.model.Contact
import com.example.contactme.data.model.ContactRequest
import com.example.contactme.data.model.LoginRequest
import com.example.contactme.data.model.RegisterRequest
import com.example.contactme.data.model.UpdateUserRequest
import com.example.contactme.data.model.User
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    // ----- User Endpoint -----
    @POST("api/users")
    suspend fun register(@Body request: RegisterRequest): BaseResponse<User>

    @POST("api/users/login")
    suspend fun login(@Body request: LoginRequest): BaseResponse<User>

    @GET("api/users/current")
    suspend fun getCurrentUser(): BaseResponse<User>

    @PATCH("api/users/current")
    suspend fun updateCurrentUser(@Body request: UpdateUserRequest): BaseResponse<User>

    @DELETE("api/users/current")
    suspend fun logout(): BaseResponse<Boolean>


    // ----- Contact Endpoint -----
    @POST("api/contacts")
    suspend fun createContact(@Body request: ContactRequest): BaseResponse<Contact>

    @GET("api/contacts")
    suspend fun searchContact(
        @Query("q") query: String? = null,
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 10
    ): BaseResponse<List<Contact>>

    @GET("api/contacts/{id}")
    suspend fun getContact(@Path("id") id: Int): BaseResponse<Contact>

    @PUT("api/contacts/{id}")
    suspend fun updateContact(
        @Path("id") id: Int,
        @Body request: ContactRequest
        ): BaseResponse<Contact>

    @DELETE("api/contacts/{id}")
    suspend fun deleteContact(@Path("id") id: Int): BaseResponse<Boolean>


    // ----- Address Endpoint -----
    @POST("api/contacts/{idContact}/addresses")
    suspend fun createAddress(
        @Path("idContact") contactId: Int,
        @Body request: AddressRequest
    ): BaseResponse<Address>

    @GET("api/contacts/{idContact}/addresses")
    suspend fun getAddresses(
        @Path("idContact") contactId: Int
    ): BaseResponse<List<Address>>

    @GET("api/contacts/{idContact}/addresses/{idAddress}")
    suspend fun getAddress(
        @Path("idContact") contactId: Int,
        @Path("idAddress") addressId: Int
    ): BaseResponse<Address>

    @PUT("api/contacts/{idContact}/addresses/{idAddress}")
    suspend fun updateAddress(
        @Path("idContact") contactId: Int,
        @Path("idAddress") addressId: Int,
        @Body request: AddressRequest
    ): BaseResponse<Address>

    @DELETE("api/contacts/{idContact}/addresses/{idAddress}")
    suspend fun deleteAddress(
        @Path("idContact") contactId: Int,
        @Path("idAddress") addressId: Int
    ): BaseResponse<Boolean>
}