package com.example.solidwaffleapp.data.model

import java.util.Date
import com.google.gson.annotations.SerializedName

data class User(
    val id: String? = null,
    val name: String,
    val email: String,
    val password: String,
    val provider: String = "local",
    val providerId: String? = null,
    val createdAt: Date? = null
)

data class Profile(
    @SerializedName(value = "_id", alternate = ["id"])
    val id: String,
    val name: String,
    val email: String,
    val provider: String
)

data class UserListResponse(val count: Int, val users: List<Profile>)

data class ProfileUpdateRequest(val name: String, val email: String)

data class RegisterRequest(val name: String, val email: String, val password: String)

data class LoginRequest(val email: String, val password: String)


data class AuthResponse(val token: String, val user: Profile)
