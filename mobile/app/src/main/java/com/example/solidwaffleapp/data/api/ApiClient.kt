package com.example.solidwaffleapp.data.api

import okhttp3.OkHttpClient
import com.example.solidwaffleapp.data.trace.AppTrace
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiConfig {
    const val BASE_URL = "http://192.168.1.12:5000/"
    val CHAT_WS_URL: String = BASE_URL.replaceFirst("http://", "ws://")
        .replaceFirst("https://", "wss://") + "chat/"
}

object ApiClient {
    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(AppTrace.apiInterceptor())
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(ApiConfig.BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val userService: UserApiService = retrofit.create(UserApiService::class.java)
    val projectService: ProjectApiService = retrofit.create(ProjectApiService::class.java)
    val taskService: TaskApiService = retrofit.create(TaskApiService::class.java)
    val notificationService: NotificationApiService = retrofit.create(NotificationApiService::class.java)
}
