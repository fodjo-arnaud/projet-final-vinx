package com.example.todoapp.data.source

import com.example.todoapp.data.model.Task
import kotlinx.coroutines.flow.Flow

interface TaskDataSource {
    fun getAllTasks(): Flow<List<Task>>
    fun getTaskById(id: String): Flow<Task?>
    suspend fun insertTask(task: Task)
    suspend fun updateTask(task: Task)
    suspend fun deleteTask(task: Task)
}