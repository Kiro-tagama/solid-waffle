package com.example.solidwaffleapp.data.api

import com.example.solidwaffleapp.data.model.Project
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.HTTP
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ProjectApiService {
    @GET("project/")
    suspend fun getProjects(@Header("Authorization") authorization: String): List<Project>

    @GET("project/{id}")
    suspend fun getProject(@Header("Authorization") authorization: String, @Path("id") id: String): Project

    @POST("project/")
    suspend fun createProject(@Header("Authorization") authorization: String, @Body project: Project): Project

    @PUT("project/{id}")
    suspend fun updateProject(@Header("Authorization") authorization: String, @Path("id") id: String, @Body project: Project): Project

    @DELETE("project/{id}")
    suspend fun deleteProject(@Header("Authorization") authorization: String, @Path("id") id: String): Response<Unit>

    @POST("project/{id}/members")
    suspend fun addMember(
        @Header("Authorization") authorization: String,
        @Path("id") projectId: String,
        @Body member: Map<String, String>
    ): Project

    @HTTP(method = "DELETE", path = "project/{id}/members", hasBody = true)
    suspend fun removeMember(
        @Header("Authorization") authorization: String,
        @Path("id") projectId: String,
        @Body member: Map<String, String>
    ): Project
}
