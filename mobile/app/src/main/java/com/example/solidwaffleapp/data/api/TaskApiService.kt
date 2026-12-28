package com.example.solidwaffleapp.data.api

import com.example.solidwaffleapp.data.model.Task
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import retrofit2.http.PUT
import retrofit2.http.PATCH
import retrofit2.http.Path

interface TaskApiService {
    @GET("task/api/tasks")
    suspend fun getTasks(
        @Header("Authorization") authorization: String,
        @Query("projectId") projectId: String
    ): List<Task>

    @POST("task/api/tasks")
    suspend fun createTask(
        @Header("Authorization") authorization: String,
        @Body task: Task
    ): Task

    @PUT("task/api/tasks/{id}")
    suspend fun updateTask(
        @Header("Authorization") authorization: String,
        @Path("id") id: String,
        @Body task: Task
    ): Task

    @PATCH("task/api/tasks/{id}/status")
    suspend fun updateTaskStatus(
        @Header("Authorization") authorization: String,
        @Path("id") id: String,
        @Body status: Map<String, String>
    ): Task
}
