package com.example.academia.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.academia.model.RoutineModel
import com.example.academia.repository.RoutineRepo

class RoutineViewModel(val repo: RoutineRepo) : ViewModel() {

    private val _routineList = MutableLiveData<List<RoutineModel>?>()
    val routineList: MutableLiveData<List<RoutineModel>?> get() = _routineList

    private val _loading = MutableLiveData<Boolean>()
    val loading: MutableLiveData<Boolean> get() = _loading

    fun getAllRoutines() {
        _loading.postValue(true)
        repo.getAllRoutine { success, _, data ->
            _loading.postValue(false)
            _routineList.postValue(if (success) data else emptyList())
        }
    }

    fun addRoutine(routine: RoutineModel, callback: (Boolean, String) -> Unit) {
        repo.addRoutine(routine, callback)
    }

    fun updateRoutine(routineId: String, routine: RoutineModel, callback: (Boolean, String) -> Unit) {
        repo.updateRoutine(routineId, routine, callback)
    }

    fun deleteRoutine(routineId: String, callback: (Boolean, String) -> Unit) {
        repo.deleteRoutine(routineId, callback)
    }
}
