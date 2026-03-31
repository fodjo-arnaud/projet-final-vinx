package com.example.todoapp.data.repository

import android.content.Context
import android.net.Uri
import com.example.todoapp.data.model.Task
import com.example.todoapp.data.source.TaskDataSource
import kotlinx.coroutines.flow.Flow
import java.io.File
import java.io.FileOutputStream
import java.util.Date
import java.util.UUID

class TaskRepositoryImpl(
    private val dataSource: TaskDataSource,
    private val context: Context
) : TaskRepository {

    override fun getAllTasks(): Flow<List<Task>> = dataSource.getAllTasks()

    override fun getTaskById(id: String): Flow<Task?> = dataSource.getTaskById(id)

    override suspend fun insertTask(task: Task) {
        val localPhotoUris = savePhotosLocally(task.photoUris)
        
        val newTask = task.copy(
            photoUris = localPhotoUris,
            createdAt = Date(), 
            updatedAt = Date()
        )
        dataSource.insertTask(newTask)
    }

    override suspend fun updateTask(task: Task) {
        val localPhotoUris = savePhotosLocally(task.photoUris)
        
        val updatedTask = task.copy(
            photoUris = localPhotoUris,
            updatedAt = Date()
        )
        dataSource.updateTask(updatedTask)
    }

    override suspend fun deleteTask(task: Task) {
        dataSource.deleteTask(task)
    }

    private fun savePhotosLocally(uris: List<String>): List<String> {
        val storageDir = File(context.filesDir, "task_photos")
        if (!storageDir.exists()) storageDir.mkdirs()

        return uris.map { uriString ->
            // Si c'est déjà une URL web ou une URI locale de notre app, on ne touche à rien
            if (uriString.startsWith("http") || uriString.startsWith("file://${context.filesDir.path}")) {
                uriString
            } else {
                try {
                    val uri = Uri.parse(uriString)
                    val fileName = "img_${UUID.randomUUID()}.jpg"
                    val destFile = File(storageDir, fileName)

                    context.contentResolver.openInputStream(uri)?.use { input ->
                        FileOutputStream(destFile).use { output ->
                            input.copyTo(output)
                        }
                    }
                    // On retourne l'URI avec le schéma file:// pour être explicite
                    Uri.fromFile(destFile).toString()
                } catch (e: Exception) {
                    uriString
                }
            }
        }
    }
}
