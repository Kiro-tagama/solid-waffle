package com.example.solidwaffleapp.data.model

import java.util.Date
import com.google.gson.annotations.SerializedName

data class Notification(
    @SerializedName(value = "_id", alternate = ["id"]) val id: String? = null,
    val recipientId: String,
    val type: String,
    val message: String,
    val projectId: String,
    val projectName: String,
    val read: Boolean = false,
    val createdAt: Date? = null
)
