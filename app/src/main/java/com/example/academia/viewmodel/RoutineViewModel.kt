package com.example.academia.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.academia.model.RoutineModel
import com.example.academia.repository.RoutineRepo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class RoutineViewModel(private val repo: RoutineRepo) : ViewModel() {

    private val _routineList = MutableStateFlow<List<RoutineModel>>(emptyList())
    val routineList: StateFlow<List<RoutineModel>> get() = _routineList

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> get() = _loading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> get() = _errorMessage

    fun getAllRoutines() {
        _loading.value = true
        repo.getAllRoutine { success, msg, data ->
            _loading.value = false
            _routineList.value = if (success) data ?: emptyList() else emptyList()
            if (!success) _errorMessage.value = msg
        }
    }

    fun addRoutine(routine: RoutineModel, callback: (Boolean, String) -> Unit) {
        repo.addRoutine(routine) { success, msg ->
            if (success) getAllRoutines()
            callback(success, msg)
        }
    }

    fun updateRoutine(routineId: String, routine: RoutineModel, callback: (Boolean, String) -> Unit) {
        repo.updateRoutine(routineId, routine) { success, msg ->
            if (success) {
                _routineList.value = _routineList.value.map {
                    if (it.routineId == routineId) routine else it
                }
            }
            callback(success, msg)
        }
    }

    fun deleteRoutine(routineId: String, callback: (Boolean, String) -> Unit) {
        repo.deleteRoutine(routineId) { success, msg ->
            if (success) {
                _routineList.value = _routineList.value.filter { it.routineId != routineId }
            }
            callback(success, msg)
        }
    }
}

class RoutineViewModelFactory(private val repo: RoutineRepo) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RoutineViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return RoutineViewModel(repo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
    }
}