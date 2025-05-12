package com.example.solidwaffleapp.data.api

import com.example.solidwaffleapp.data.model.Project
import com.example.solidwaffleapp.data.model.models
import retrofit2.http.*

interface ApiService {
    // User endpoints
    @GET("users/{id}")
    suspend fun getUser(@Path("id") id: String): User

    @POST("users")
    suspend fun createUser(@Body user: User): User

    @PUT("users/{id}")
    suspend fun updateUser(@Path("id") id: String, @Body user: User): User

    // Project endpoints
    @GET("projects")
    suspend fun getProjects(): List<Project>

    @GET("projects/{id}")
    suspend fun getProject(@Path("id") id: String): Project

    @POST("projects")
    suspend fun createProject(@Body project: Project): Project

    @PUT("projects/{id}")
    suspend fun updateProject(@Path("id") id: String, @Body project: Project): Project

    @DELETE("projects/{id}")
    suspend fun deleteProject(@Path("id") id: String)
} 