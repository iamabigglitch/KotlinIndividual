package com.example.academia.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.academia.model.AttendanceModel
import com.example.academia.repository.AttendanceRepo

class AttendanceViewModel(val repo: AttendanceRepo) : ViewModel() {

    private val _attendanceList = MutableLiveData<List<AttendanceModel>?>()
    val attendanceList: MutableLiveData<List<AttendanceModel>?> get() = _attendanceList

    private val _loading = MutableLiveData<Boolean>()
    val loading: MutableLiveData<Boolean> get() = _loading

    fun getAllAttendance() {
        _loading.postValue(true)
        repo.getAllAttendance { success, _, data ->
            _loading.postValue(false)
            _attendanceList.postValue(if (success) data else emptyList())
        }
    }

    fun addAttendance(attendance: AttendanceModel, callback: (Boolean, String) -> Unit) {
        repo.addAttendance(attendance, callback)
    }

    fun updateAttendance(attendanceId: String, attendance: AttendanceModel, callback: (Boolean, String) -> Unit) {
        repo.updateAttendance(attendanceId, attendance, callback)
    }

    fun deleteAttendance(attendanceId: String, callback: (Boolean, String) -> Unit) {
        repo.deleteAttendance(attendanceId, callback)
    }
}
