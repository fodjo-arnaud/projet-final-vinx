package com.example.todoapp.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date
import java.util.UUID

enum class TaskStatus {
    TODO,
    IN_PROGRESS,
    COMPLETED
}

enum class TaskType {
    PERSONAL,
    WORK,
    STUDY,
    OTHER
}

enum class TaskPriority {
    LOW,
    MEDIUM,
    HIGH
}

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey
    var id: String = UUID.randomUUID().toString(),
    var title: String = "",
    var description: String = "",
    var status: TaskStatus = TaskStatus.TODO,
    var type: TaskType = TaskType.OTHER,
    var priority: TaskPriority = TaskPriority.MEDIUM,
    var createdAt: Date = Date(),
    var updatedAt: Date = Date(),
    var dueDate: Date? = null,
    var latitude: Double? = null,
    var longitude: Double? = null,
    var photoUris: List<String> = emptyList()
)
