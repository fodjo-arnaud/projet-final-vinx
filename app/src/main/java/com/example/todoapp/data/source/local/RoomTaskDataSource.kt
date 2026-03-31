package com.example.todoapp.data.source.local

import com.example.todoapp.data.model.Task
import com.example.todoapp.data.source.TaskDataSource
import kotlinx.coroutines.flow.Flow

class RoomTaskDataSource(
    private val taskDao: TaskDao
) : TaskDataSource {
    override fun getAllTasks(): Flow<List<Task>> = taskDao.getAllTasks()

    override fun getTaskById(id: String): Flow<Task?> = taskDao.getTaskById(id)

    override suspend fun insertTask(task: Task) = taskDao.insertTask(task)

    override suspend fun updateTask(task: Task) = taskDao.updateTask(task)

    override suspend fun deleteTask(task: Task) = taskDao.deleteTask(task)
}