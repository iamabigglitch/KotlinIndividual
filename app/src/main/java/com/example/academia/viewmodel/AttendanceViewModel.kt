package com.example.academia.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.academia.model.AttendanceModel
import com.example.academia.repository.AttendanceRepo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class AttendanceViewModel(private val repo: AttendanceRepo) : ViewModel() {

    private val _attendanceList = MutableStateFlow<List<AttendanceModel>>(emptyList())
    val attendanceList: StateFlow<List<AttendanceModel>> get() = _attendanceList

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> get() = _loading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> get() = _errorMessage

    fun getAllAttendance() {
        _loading.value = true
        repo.getAllAttendance { success, msg, data ->
            _loading.value = false
            _attendanceList.value = if (success) data ?: emptyList() else emptyList()
            if (!success) _errorMessage.value = msg
        }
    }

    fun addAttendance(attendance: AttendanceModel, callback: (Boolean, String) -> Unit) {
        repo.addAttendance(attendance) { success, msg ->
            if (success) getAllAttendance()
            callback(success, msg)
        }
    }

    fun updateAttendance(
        attendanceId: String,
        attendance: AttendanceModel,
        callback: (Boolean, String) -> Unit
    ) {
        repo.updateAttendance(attendanceId, attendance) { success, msg ->
            if (success) {
                _attendanceList.value = _attendanceList.value.map {
                    if (it.attendanceId == attendanceId) attendance else it
                }
            }
            callback(success, msg)
        }
    }

    fun deleteAttendance(attendanceId: String, callback: (Boolean, String) -> Unit) {
        repo.deleteAttendance(attendanceId) { success, msg ->
            if (success) {
                _attendanceList.value = _attendanceList.value.filter {
                    it.attendanceId != attendanceId
                }
            }
            callback(success, msg)
        }
    }
}

class AttendanceViewModelFactory(private val repo: AttendanceRepo) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AttendanceViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AttendanceViewModel(repo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
    }
}