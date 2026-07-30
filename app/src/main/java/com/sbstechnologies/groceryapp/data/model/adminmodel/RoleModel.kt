package com.sbstechnologies.groceryapp.data.model.adminmodel


import com.google.gson.annotations.SerializedName

data class RoleResponse(
    val status: Boolean,
    val data: List<Role>
)

data class Role(
    @SerializedName("role_id") val roleId: String,
    @SerializedName("role_name") val roleName: String
)

data class GenericResponse(
    @SerializedName("status") val status: Boolean,
    @SerializedName("message") val message: String?
)