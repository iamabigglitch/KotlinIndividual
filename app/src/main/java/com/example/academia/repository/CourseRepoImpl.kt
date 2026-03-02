package com.example.academia.repository

import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.OpenableColumns
import com.cloudinary.Cloudinary
import com.cloudinary.utils.ObjectUtils
import com.example.academia.model.CourseModel
import com.google.firebase.database.*
import java.io.InputStream
import java.util.concurrent.Executors

class CourseRepoImpl : CourseRepo {

    private val database = FirebaseDatabase.getInstance()
    private val ref: DatabaseReference = database.getReference("courses")
    private val cloudinary = Cloudinary(
        mapOf(
            "cloud_name" to "drdemnncr",
            "api_key" to "139196268283334",
            "api_secret" to "DOG_Bmq-XTALx4sqkmRJG7b_7TI"
        )
    )

    override fun getAllCourses(callback: (Boolean, String, List<CourseModel>?) -> Unit) {
        ref.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<CourseModel>()
                for (child in snapshot.children) {
                    val course = child.getValue(CourseModel::class.java)
                    course?.let { list.add(it) }
                }
                callback(true, "Fetched successfully", list)
            }

            override fun onCancelled(error: DatabaseError) {
                callback(false, error.message, null)
            }
        })
    }

    override fun updateCourse(
        courseId: String,
        updatedCourse: CourseModel,
        callback: (Boolean, String) -> Unit
    ) {
        ref.child(courseId).setValue(updatedCourse)
            .addOnSuccessListener { callback(true, "Updated successfully") }
            .addOnFailureListener { callback(false, it.message ?: "Update failed") }
    }

    override fun addCourse(course: CourseModel, callback: (Boolean, String) -> Unit) {
        val id = ref.push().key ?: ""
        course.courseId = id
        ref.child(id).setValue(course)
            .addOnSuccessListener { callback(true, "Added successfully") }
            .addOnFailureListener { callback(false, it.message ?: "Add failed") }
    }

    override fun deleteCourse(courseId: String, callback: (Boolean, String) -> Unit) {
        ref.child(courseId).removeValue()
            .addOnSuccessListener { callback(true, "Deleted successfully") }
            .addOnFailureListener { callback(false, it.message ?: "Delete failed") }
    }

    override fun uploadImage(context: Context, imageUri: Uri, callback: (String?) -> Unit) {
        val executor = Executors.newSingleThreadExecutor()
        executor.execute {
            try {
                val inputStream: InputStream? = context.contentResolver.openInputStream(imageUri)
                var fileName = getFileNameUri(context, imageUri)

                fileName = fileName?.substringBeforeLast(".") ?: "uploaded_image"

                val response = cloudinary.uploader().upload(
                    inputStream, ObjectUtils.asMap(
                        "public_id", fileName,
                        "resource_type", "image"
                    )
                )

                var imageUrl = response["url"] as String?

                imageUrl = imageUrl?.replace("http://", "https://")

                Handler(Looper.getMainLooper()).post {
                    callback(imageUrl)
                }

            } catch (e: Exception) {
                e.printStackTrace()
                Handler(Looper.getMainLooper()).post {
                    callback(null)
                }
            }
        }
    }

    override fun getFileNameUri (
        context: Context,
        imageUri: Uri
    ): String? {
        var fileName: String? = null
        val cursor: Cursor? = context.contentResolver.query(imageUri, null, null, null, null)
        cursor?.use {
            if (it.moveToFirst()) {
                val nameIndex = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (nameIndex != -1) {
                    fileName = it.getString(nameIndex)
                }
            }
        }
        return fileName
    }
}
