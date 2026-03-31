package com.example.todoapp.data.source.remote

import android.util.Log
import com.example.todoapp.data.model.Task
import com.example.todoapp.data.source.TaskDataSource
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirestoreTaskDataSource(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) : TaskDataSource {

    private val tasksCollection = firestore.collection("tasks")

    override fun getAllTasks(): Flow<List<Task>> = callbackFlow {
        val subscription = tasksCollection.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            if (snapshot != null) {
                val tasks = snapshot.documents.mapNotNull { it.toObject(Task::class.java) }
                trySend(tasks)
            }
        }
        awaitClose { subscription.remove() }
    }

    override fun getTaskById(id: String): Flow<Task?> = callbackFlow {
        val subscription = tasksCollection.document(id).addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            val task = snapshot?.toObject(Task::class.java)
            trySend(task)
        }
        awaitClose { subscription.remove() }
    }

    override suspend fun insertTask(task: Task) {
        // Selon le README, les images ne sont pas envoyées sur Firebase (uniquement en local)
        // On vide donc la liste des photoUris avant l'envoi sur Firestore
        val taskWithoutImages = task.copy(photoUris = emptyList())
        tasksCollection.document(task.id).set(taskWithoutImages).await()
    }

    override suspend fun updateTask(task: Task) {
        // On vide également la liste ici pour ne pas écraser les données sur Firebase avec des chemins locaux
        val taskWithoutImages = task.copy(photoUris = emptyList())
        tasksCollection.document(task.id).set(taskWithoutImages).await()
    }

    override suspend fun deleteTask(task: Task) {
        tasksCollection.document(task.id).delete().await()
    }
}
