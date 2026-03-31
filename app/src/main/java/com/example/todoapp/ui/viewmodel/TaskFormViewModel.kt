package com.example.todoapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todoapp.data.model.Task
import com.example.todoapp.data.model.TaskPriority
import com.example.todoapp.data.model.TaskStatus
import com.example.todoapp.data.model.TaskType
import com.example.todoapp.data.repository.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Date

class TaskFormViewModel(
    private val repository: TaskRepository
) : ViewModel() {

    private val _task = MutableStateFlow<Task?>(null)
    val task: StateFlow<Task?> = _task.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun clearError() {
        _errorMessage.value = null
    }

    fun loadTask(taskId: String) {
        viewModelScope.launch {
            repository.getTaskById(taskId).collect { task ->
                _task.value = task
            }
        }
    }

    fun createTask(
        title: String,
        description: String,
        type: TaskType,
        priority: TaskPriority,
        dueDate: Date?,
        latitude: Double? = null,
        longitude: Double? = null,
        photoUris: List<String> = emptyList(),
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isSaving.value = true
            _errorMessage.value = null
            try {
                val task = Task(
                    title = title,
                    description = description,
                    type = type,
                    priority = priority,
                    dueDate = dueDate,
                    latitude = latitude,
                    longitude = longitude,
                    photoUris = photoUris
                )
                repository.insertTask(task)
                onSuccess()
            } catch (e: Exception) {
                _errorMessage.value = "Erreur lors de la création : ${e.localizedMessage}"
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun updateTask(
        taskId: String,
        title: String,
        description: String,
        status: TaskStatus,
        type: TaskType,
        priority: TaskPriority,
        dueDate: Date?,
        latitude: Double? = null,
        longitude: Double? = null,
        photoUris: List<String> = emptyList(),
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val existingTask = _task.value
            if (existingTask != null) {
                _isSaving.value = true
                _errorMessage.value = null
                try {
                    val updatedTask = existingTask.copy(
                        title = title,
                        description = description,
                        status = status,
                        type = type,
                        priority = priority,
                        dueDate = dueDate,
                        latitude = latitude,
                        longitude = longitude,
                        photoUris = photoUris,
                        updatedAt = Date()
                    )
                    repository.updateTask(updatedTask)
                    onSuccess()
                } catch (e: Exception) {
                    _errorMessage.value = "Erreur lors de la modification : ${e.localizedMessage}"
                } finally {
                    _isSaving.value = false
                }
            }
        }
    }
}
