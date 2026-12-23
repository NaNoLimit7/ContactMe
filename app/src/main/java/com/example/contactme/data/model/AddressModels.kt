package com.example.contactme.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Address(
    val id: Int,
    val street: String? = null,
    val city: String? = null,
    val province: String? = null,
    val country: String,
    @SerialName("postal_code") val postalCode: String? = null
)

@Serializable
data class AddressRequest(
    val street: String? = null,
    val city: String? = null,
    val province: String? = null,
    val country: String,
    @SerialName("postal_code") val postalCode: String? = null
)