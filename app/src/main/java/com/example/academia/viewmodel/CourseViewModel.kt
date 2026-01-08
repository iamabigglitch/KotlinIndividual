package com.example.academia.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.academia.model.CourseModel
import com.example.academia.repository.CourseRepo

class CourseViewModel(val repo: CourseRepo) : ViewModel() {

    private val _courseList = MutableLiveData<List<CourseModel>?>()
    val courseList: MutableLiveData<List<CourseModel>?> get() = _courseList

    private val _loading = MutableLiveData<Boolean>()
    val loading: MutableLiveData<Boolean> get() = _loading

    fun getAllCourses() {
        _loading.postValue(true)
        repo.getAllCourses { success, _, data ->
            _loading.postValue(false)
            _courseList.postValue(if (success) data else emptyList())
        }
    }

    fun addCourse(course: CourseModel, callback: (Boolean, String) -> Unit) {
        repo.addCourse(course, callback)
    }

    fun updateCourse(courseId: String, course: CourseModel, callback: (Boolean, String) -> Unit) {
        repo.updateCourse(courseId, course, callback)
    }

    fun deleteCourse(courseId: String, callback: (Boolean, String) -> Unit) {
        repo.deleteCourse(courseId, callback)
    }
}
