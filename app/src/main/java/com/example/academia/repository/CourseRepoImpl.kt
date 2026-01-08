package com.example.academia.repository

import com.example.academia.model.CourseModel
import com.google.firebase.database.*

class CourseRepoImpl : CourseRepo {

    private val database = FirebaseDatabase.getInstance()
    private val ref: DatabaseReference = database.getReference("courses")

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
}
