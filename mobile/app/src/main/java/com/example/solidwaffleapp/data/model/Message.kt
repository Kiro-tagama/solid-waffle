package com.example.solidwaffleapp.data.model

import java.util.Date
import com.google.gson.annotations.SerializedName

data class Message(
    @SerializedName(value = "_id", alternate = ["id"]) val id: String? = null,
    val senderId: String,
    val content: String,
    val projectId: String,
    val createdAt: String
)
