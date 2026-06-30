package com.example.moneyguru.presentation.scheduling

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moneyguru.data.repository.SchedulingRepository
import com.example.moneyguru.domain.model.SchedulingTask
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SchedulingViewModel(
    private val repository: SchedulingRepository = SchedulingRepository(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) : ViewModel() {

    private val _scheduledTasks = MutableStateFlow<List<SchedulingTask>>(emptyList())
    val scheduledTasks = _scheduledTasks.asStateFlow()

    fun loadScheduledTasks() {
        val uid = auth.currentUser?.uid ?: return
        repository.getScheduledTasks(uid) { tasks ->
            _scheduledTasks.value = tasks
        }
    }

    fun addSchedulingTask(task: SchedulingTask) {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            repository.addSchedulingTask(uid, task)
        }
    }

    fun deleteScheduledTask(taskId: String) {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            repository.deleteScheduledTask(uid, taskId)
        }
    }
}
