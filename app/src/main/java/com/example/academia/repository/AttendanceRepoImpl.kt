package com.example.academia.repository

import com.example.academia.model.AttendanceModel
import com.google.firebase.database.*

class AttendanceRepoImpl : AttendanceRepo {

    private val database = FirebaseDatabase.getInstance()
    private val ref: DatabaseReference = database.getReference("attendance")

    override fun getAllAttendance(callback: (Boolean, String, List<AttendanceModel>?) -> Unit) {
        ref.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<AttendanceModel>()
                for (child in snapshot.children) {
                    val attendance = child.getValue(AttendanceModel::class.java)
                    attendance?.let { list.add(it) }
                }
                callback(true, "Fetched successfully", list)
            }

            override fun onCancelled(error: DatabaseError) {
                callback(false, error.message, null)
            }
        })
    }

    override fun updateAttendance(
        attendanceId: String,
        updatedAttendance: AttendanceModel,
        callback: (Boolean, String) -> Unit
    ) {
        ref.child(attendanceId).setValue(updatedAttendance)
            .addOnSuccessListener { callback(true, "Updated successfully") }
            .addOnFailureListener { callback(false, it.message ?: "Update failed") }
    }

    override fun deleteAttendance(attendanceId: String, callback: (Boolean, String) -> Unit) {
        ref.child(attendanceId).removeValue()
            .addOnSuccessListener { callback(true, "Deleted successfully") }
            .addOnFailureListener { callback(false, it.message ?: "Delete failed") }
    }

    override fun addAttendance(attendance: AttendanceModel, callback: (Boolean, String) -> Unit) {
        val id = ref.push().key ?: ""
        attendance.attendanceId = id
        ref.child(id).setValue(attendance)
            .addOnSuccessListener { callback(true, "Added successfully") }
            .addOnFailureListener { callback(false, it.message ?: "Add failed") }
    }
}
