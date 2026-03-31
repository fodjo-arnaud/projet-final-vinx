package com.example.todoapp

import android.app.Application
import androidx.room.Room
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.todoapp.data.source.local.AppDatabase
import com.example.todoapp.di.AppModule
import com.example.todoapp.worker.TaskReminderWorker
import java.util.concurrent.TimeUnit

class TodoApplication : Application() {
    val database: AppDatabase by lazy {
        Room.databaseBuilder(
            this,
            AppDatabase::class.java,
            "todo_database"
        ).build()
    }

    override fun onCreate() {
        super.onCreate()
        AppModule.init(this)
        setupWorkManager()
    }

    private fun setupWorkManager() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
            .build()

        val repeatingRequest = PeriodicWorkRequestBuilder<TaskReminderWorker>(
            1, TimeUnit.HOURS
        ).setConstraints(constraints).build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "TaskReminderWork",
            androidx.work.ExistingPeriodicWorkPolicy.KEEP,
            repeatingRequest
        )
    }
}
