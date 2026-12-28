package com.example.solidwaffleapp.data.api

import com.example.solidwaffleapp.data.model.AuthResponse
import com.example.solidwaffleapp.data.model.LoginRequest
import com.example.solidwaffleapp.data.model.Profile
import com.example.solidwaffleapp.data.model.ProfileUpdateRequest
import com.example.solidwaffleapp.data.model.RegisterRequest
import com.example.solidwaffleapp.data.model.UserListResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT

interface UserApiService {
    @POST("user/auth/register")
    suspend fun register(@Body request: RegisterRequest): AuthResponse

    @POST("user/auth/login")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    @GET("user/auth/profile")
    suspend fun getProfile(@Header("Authorization") authorization: String): Profile

    @PUT("user/auth/profile")
    suspend fun updateProfile(
        @Header("Authorization") authorization: String,
        @Body request: ProfileUpdateRequest
    ): Profile

    @POST("user/auth/users")
    suspend fun getUsers(
        @Header("Authorization") authorization: String,
        @Body filter: Map<String, String> = emptyMap()
    ): UserListResponse
}
