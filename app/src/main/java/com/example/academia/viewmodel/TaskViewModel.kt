package com.example.academia.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.academia.model.TaskModel
import com.example.academia.repository.TaskRepo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class TaskViewModel(private val repo: TaskRepo) : ViewModel() {

    private val _taskList = MutableStateFlow<List<TaskModel>>(emptyList())
    val taskList: StateFlow<List<TaskModel>> get() = _taskList

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> get() = _loading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> get() = _errorMessage

    fun getAllTasks() {
        _loading.value = true
        repo.getAllTasks { success, msg, data ->
            _loading.value = false
            _taskList.value = if (success) data ?: emptyList() else emptyList()
            if (!success) _errorMessage.value = msg
        }
    }

    fun addTask(task: TaskModel, callback: (Boolean, String) -> Unit) {
        repo.addTask(task) { success, msg ->
            if (success) getAllTasks()
            callback(success, msg)
        }
    }

    fun updateTask(taskId: String, task: TaskModel, callback: (Boolean, String) -> Unit) {
        repo.updateTask(taskId, task) { success, msg ->
            if (success) {
                _taskList.value = _taskList.value.map {
                    if (it.taskId == taskId) task else it
                }
            }
            callback(success, msg)
        }
    }

    fun deleteTask(taskId: String, callback: (Boolean, String) -> Unit) {
        repo.deleteTask(taskId) { success, msg ->
            if (success) {
                _taskList.value = _taskList.value.filter { it.taskId != taskId }
            }
            callback(success, msg)
        }
    }
}

class TaskViewModelFactory(private val repo: TaskRepo) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TaskViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TaskViewModel(repo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
    }
}