package com.example.academia.repository

import com.example.academia.model.RoutineModel
import com.google.firebase.database.*

class RoutineRepoImpl : RoutineRepo {

    private val database = FirebaseDatabase.getInstance()
    private val ref: DatabaseReference = database.getReference("routines")

    override fun getAllRoutine(callback: (Boolean, String, List<RoutineModel>?) -> Unit) {
        ref.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<RoutineModel>()
                for (child in snapshot.children) {
                    val routine = child.getValue(RoutineModel::class.java)
                    routine?.let { list.add(it) }
                }
                callback(true, "Fetched successfully", list)
            }

            override fun onCancelled(error: DatabaseError) {
                callback(false, error.message, null)
            }
        })
    }

    override fun addRoutine(routine: RoutineModel, callback: (Boolean, String) -> Unit) {
        val id = ref.push().key ?: ""
        routine.routineId = id
        ref.child(id).setValue(routine)
            .addOnSuccessListener { callback(true, "Added successfully") }
            .addOnFailureListener { callback(false, it.message ?: "Add failed") }
    }

    override fun updateRoutine(routineId: String, updatedRoutine: RoutineModel, callback: (Boolean, String) -> Unit) {
        ref.child(routineId).setValue(updatedRoutine)
            .addOnSuccessListener { callback(true, "Updated successfully") }
            .addOnFailureListener { callback(false, it.message ?: "Update failed") }
    }

    override fun deleteRoutine(routineId: String, callback: (Boolean, String) -> Unit) {
        ref.child(routineId).removeValue()
            .addOnSuccessListener { callback(true, "Deleted successfully") }
            .addOnFailureListener { callback(false, it.message ?: "Delete failed") }
    }
}
