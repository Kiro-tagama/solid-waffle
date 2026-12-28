package com.example.solidwaffleapp.data.model

import java.util.Date
import com.google.gson.annotations.SerializedName
import com.google.gson.JsonElement

data class Project(
    @SerializedName(value = "_id", alternate = ["id"]) val id: String = "",
    val name: String,
    val description: String? = null,
    val ownerId: String = "",
    val tasks: List<Task> = emptyList(),
    val createdAt: Date? = null,
    val updatedAt: Date? = null,
    val owner: JsonElement? = null,
    val members: List<JsonElement> = emptyList()
) {
    val ownerUserId: String
        get() {
            val value = owner ?: return ownerId
            return when {
                value.isJsonPrimitive -> value.asString
                value.isJsonObject -> value.asJsonObject.get("_id")?.takeUnless { it.isJsonNull }?.asString
                    ?: value.asJsonObject.get("id")?.takeUnless { it.isJsonNull }?.asString
                    ?: ownerId
                else -> ownerId
            }
        }

    val ownerName: String?
        get() = owner?.takeIf { it.isJsonObject }
            ?.asJsonObject?.get("name")?.takeUnless { it.isJsonNull }?.asString
}
