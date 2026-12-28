package com.example.solidwaffleapp.data.api

import com.example.solidwaffleapp.data.model.Task
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query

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
}
