package com.example.solidwaffleapp.data.api

import com.example.solidwaffleapp.data.model.Project
import com.example.solidwaffleapp.data.model.AuthResponse
import com.example.solidwaffleapp.data.model.LoginRequest
import com.example.solidwaffleapp.data.model.Profile
import com.example.solidwaffleapp.data.model.RegisterRequest
import retrofit2.http.*

interface ApiService {
    @POST(ApiConfig.USER_SERVICE_PATH + "auth/register")
    suspend fun register(@Body request: RegisterRequest): AuthResponse

    @POST(ApiConfig.USER_SERVICE_PATH + "auth/login")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    @GET(ApiConfig.USER_SERVICE_PATH + "auth/profile")
    suspend fun getProfile(@Header("Authorization") authorization: String): Profile

    // Project endpoints
    @GET("projects")
    suspend fun getProjects(@Header("Authorization") authorization: String): List<Project>

    @GET("projects/{id}")
    suspend fun getProject(@Path("id") id: String, @Header("Authorization") authorization: String): Project

    @POST("projects")
    suspend fun createProject(@Body project: Project, @Header("Authorization") authorization: String): Project

    @PUT("projects/{id}")
    suspend fun updateProject(@Path("id") id: String, @Body project: Project, @Header("Authorization") authorization: String): Project

    @DELETE("projects/{id}")
    suspend fun deleteProject(@Path("id") id: String, @Header("Authorization") authorization: String)
}
