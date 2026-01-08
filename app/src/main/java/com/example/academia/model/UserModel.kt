package com.example.academia.model

data class UserModel(
    val userId:String="",
    val username:String="",
    val email:String="",
    val dob:String="",
    val role:String = "student"
) {
    fun toMap(): Map<String, Any?> {
        return mapOf(
            "userId" to userId,
            "username" to username,
            "email" to email,
            "dob" to dob,
            "role" to role
            )
    }
}