package com.example.academia.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.academia.model.TaskModel
import com.example.academia.repository.TaskRepo

class TaskViewModel(val repo: TaskRepo) : ViewModel() {

    private val _taskList = MutableLiveData<List<TaskModel>?>()
    val taskList: MutableLiveData<List<TaskModel>?> get() = _taskList

    private val _loading = MutableLiveData<Boolean>()
    val loading: MutableLiveData<Boolean> get() = _loading

    fun getAllTasks() {
        _loading.postValue(true)
        repo.getAllTasks { success, _, data ->
            _loading.postValue(false)
            _taskList.postValue(if (success) data else emptyList())
        }
    }

    fun addTask(task: TaskModel, callback: (Boolean, String) -> Unit) {
        repo.addTask(task, callback)
    }

    fun updateTask(taskId: String, task: TaskModel, callback: (Boolean, String) -> Unit) {
        repo.updateTask(taskId, task, callback)
    }

    fun deleteTask(taskId: String, callback: (Boolean, String) -> Unit) {
        repo.deleteTask(taskId, callback)
    }
}
