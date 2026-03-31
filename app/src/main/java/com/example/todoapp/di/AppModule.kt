package com.example.todoapp.di

import android.content.Context
import android.content.SharedPreferences
import com.example.todoapp.TodoApplication
import com.example.todoapp.data.model.Task
import com.example.todoapp.data.repository.TaskRepository
import com.example.todoapp.data.repository.TaskRepositoryImpl
import com.example.todoapp.data.source.InMemoryTaskDataSource
import com.example.todoapp.data.source.TaskDataSource
import com.example.todoapp.data.source.local.RoomTaskDataSource
import com.example.todoapp.data.source.remote.FirestoreTaskDataSource
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*

enum class DataSourceType {
    IN_MEMORY, ROOM, FIRESTORE
}

object AppModule {
    private val inMemoryDataSource = InMemoryTaskDataSource()
    private lateinit var roomDataSource: RoomTaskDataSource
    private val firestoreDataSource by lazy { FirestoreTaskDataSource() }
    
    private lateinit var prefs: SharedPreferences
    private lateinit var appContext: Context // Store context for repository
    private val PREF_SOURCE_TYPE = "pref_source_type"

    private val _currentSourceType = MutableStateFlow(DataSourceType.FIRESTORE) // FIRESTORE par défaut
    val currentSourceType: StateFlow<DataSourceType> = _currentSourceType.asStateFlow()

    private val activeDataSource = MutableStateFlow<TaskDataSource>(firestoreDataSource) // FIRESTORE par défaut

    @OptIn(ExperimentalCoroutinesApi::class)
    val taskRepository: TaskRepository by lazy {
        TaskRepositoryImpl(
            dataSource = object : TaskDataSource {
                override fun getAllTasks(): Flow<List<Task>> = activeDataSource.flatMapLatest { it.getAllTasks() }
                override fun getTaskById(id: String): Flow<Task?> = activeDataSource.flatMapLatest { it.getTaskById(id) }
                override suspend fun insertTask(task: Task) = activeDataSource.value.insertTask(task)
                override suspend fun updateTask(task: Task) = activeDataSource.value.updateTask(task)
                override suspend fun deleteTask(task: Task) = activeDataSource.value.deleteTask(task)
            },
            context = appContext
        )
    }

    fun init(context: Context) {
        appContext = context.applicationContext
        prefs = context.getSharedPreferences("todo_prefs", Context.MODE_PRIVATE)
        
        val db = (context.applicationContext as TodoApplication).database
        roomDataSource = RoomTaskDataSource(db.taskDao())
        
        // Charger la source sauvegardée ou forcer FIRESTORE au premier lancement
        val savedType = prefs.getString(PREF_SOURCE_TYPE, DataSourceType.FIRESTORE.name)
        val type = DataSourceType.valueOf(savedType ?: DataSourceType.FIRESTORE.name)
        setDataSource(type)
    }

    fun setDataSource(type: DataSourceType) {
        _currentSourceType.value = type
        activeDataSource.value = when (type) {
            DataSourceType.IN_MEMORY -> inMemoryDataSource
            DataSourceType.ROOM -> roomDataSource
            DataSourceType.FIRESTORE -> firestoreDataSource
        }
        if (::prefs.isInitialized) {
            prefs.edit().putString(PREF_SOURCE_TYPE, type.name).apply()
        }
    }
}
