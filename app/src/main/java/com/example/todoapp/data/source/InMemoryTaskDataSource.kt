package com.example.todoapp.data.source

import com.example.todoapp.data.model.Task
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

class InMemoryTaskDataSource : TaskDataSource {
    private val _tasks = MutableStateFlow<List<Task>>(emptyList())
    override fun getAllTasks(): Flow<List<Task>> = _tasks.asStateFlow()

    override fun getTaskById(id: String): Flow<Task?> =
        _tasks.asStateFlow().map { tasks -> tasks.find { it.id == id } }

    override suspend fun insertTask(task: Task) {
        _tasks.value = _tasks.value + task
    }

    override suspend fun updateTask(task: Task) {
        _tasks.value = _tasks.value.map {
            if (it.id == task.id) task else it
        }
    }

    override suspend fun deleteTask(task: Task) {
        _tasks.value = _tasks.value.filter { it.id != task.id }
    }
}