package com.example.solidwaffleapp.data.api

import com.example.solidwaffleapp.data.model.Notification
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH

interface NotificationApiService {
    @GET("notification/notifications")
    suspend fun getNotifications(@Header("Authorization") authorization: String): List<Notification>

    @PATCH("notification/notifications/read")
    suspend fun markAllRead(@Header("Authorization") authorization: String)
}
