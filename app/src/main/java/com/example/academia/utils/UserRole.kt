package com.example.academia.utils

enum class UserRole {
    STUDENT,
    TEACHER;

    companion object {
        fun fromString(role: String?): UserRole {
            return if (role == "teacher") TEACHER else STUDENT
        }
    }
}