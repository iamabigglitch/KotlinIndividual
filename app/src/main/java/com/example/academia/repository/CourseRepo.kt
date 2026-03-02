package com.example.academia.repository

import android.content.Context
import android.net.Uri
import com.example.academia.model.CourseModel

interface CourseRepo {

    fun addCourse(
        course: CourseModel,
        callback: (Boolean, String) -> Unit
    )

    fun getAllCourses(
        callback: (Boolean, String, List<CourseModel>?) -> Unit
    )

    fun updateCourse(
        courseId: String,
        course: CourseModel,
        callback: (Boolean, String) -> Unit
    )

    fun deleteCourse(
        courseId: String,
        callback: (Boolean, String) -> Unit
    )

    fun uploadImage(context: Context, ImageUri: Uri, callback: (String?) -> Unit )
    fun getFileNameUri (context: Context, uri: Uri): String?
}
