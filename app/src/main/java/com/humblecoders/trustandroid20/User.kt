package com.humblecoders.trustandroid20

data class User(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val mobile: String = "",
    val userType: String = "",
    val id: String = "not found",
    val androidId: String = "not found",
    val deviceName: String = "Not Found",
    val isVerified : Boolean = false,
    val attendance: String = "",
    var wasVerifiedBefore: Boolean = false
)