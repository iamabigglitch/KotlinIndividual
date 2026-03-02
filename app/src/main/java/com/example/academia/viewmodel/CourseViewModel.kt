package com.example.academia.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.academia.model.CourseModel
import com.example.academia.repository.CourseRepo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class CourseViewModel(private val repo: CourseRepo) : ViewModel() {

    private val _courseList = MutableStateFlow<List<CourseModel>>(emptyList())
    val courseList: StateFlow<List<CourseModel>> get() = _courseList

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> get() = _loading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> get() = _errorMessage

    fun getAllCourses() {
        _loading.value = true
        repo.getAllCourses { success, msg, data ->
            _loading.value = false
            _courseList.value = if (success) data ?: emptyList() else emptyList()
            if (!success) _errorMessage.value = msg
        }
    }

    fun addCourse(course: CourseModel, callback: (Boolean, String) -> Unit) {
        repo.addCourse(course) { success, msg ->
            if (success) getAllCourses()
            callback(success, msg)
        }
    }

    fun updateCourse(courseId: String, course: CourseModel, callback: (Boolean, String) -> Unit) {
        repo.updateCourse(courseId, course) { success, msg ->
            if (success) {
                _courseList.value = _courseList.value.map {
                    if (it.courseId == courseId) course else it
                }
            }
            callback(success, msg)
        }
    }

    fun deleteCourse(courseId: String, callback: (Boolean, String) -> Unit) {
        repo.deleteCourse(courseId) { success, msg ->
            if (success) {
                _courseList.value = _courseList.value.filter { it.courseId != courseId }
            }
            callback(success, msg)
        }
    }
    fun uploadImage(
        context: Context,
        imageUri: Uri,
        callback: (String?) -> Unit

    ){
        repo.uploadImage(context,imageUri,callback)
    }
}

class CourseViewModelFactory(private val repo: CourseRepo) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CourseViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CourseViewModel(repo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
    }
}