package com.example.academia.repository

import com.example.academia.model.TaskModel
import com.google.firebase.database.*

class TaskRepoImpl : TaskRepo {

    private val database = FirebaseDatabase.getInstance()
    private val ref: DatabaseReference = database.getReference("tasks")

    override fun getAllTasks(callback: (Boolean, String, List<TaskModel>?) -> Unit) {
        ref.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<TaskModel>()
                for (child in snapshot.children) {
                    val task = child.getValue(TaskModel::class.java)
                    task?.let { list.add(it) }
                }
                callback(true, "Fetched successfully", list)
            }

            override fun onCancelled(error: DatabaseError) {
                callback(false, error.message, null)
            }
        })
    }

    override fun updateTask(taskId: String, updatedTask: TaskModel, callback: (Boolean, String) -> Unit) {
        ref.child(taskId).setValue(updatedTask)
            .addOnSuccessListener { callback(true, "Updated successfully") }
            .addOnFailureListener { callback(false, it.message ?: "Update failed") }
    }

    override fun addTask(task: TaskModel, callback: (Boolean, String) -> Unit) {
        val id = ref.push().key ?: ""
        task.taskId = id
        ref.child(id).setValue(task)
            .addOnSuccessListener { callback(true, "Added successfully") }
            .addOnFailureListener { callback(false, it.message ?: "Add failed") }
    }

    override fun deleteTask(taskId: String, callback: (Boolean, String) -> Unit) {
        ref.child(taskId).removeValue()
            .addOnSuccessListener { callback(true, "Deleted successfully") }
            .addOnFailureListener { callback(false, it.message ?: "Delete failed") }
    }
}
