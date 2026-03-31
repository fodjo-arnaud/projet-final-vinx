package com.example.todoapp.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.todoapp.R
import com.example.todoapp.di.AppModule
import kotlinx.coroutines.flow.firstOrNull
import java.util.*

class TaskReminderWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val repository = AppModule.taskRepository
        val tasks = repository.getAllTasks().firstOrNull() ?: return Result.success()

        val now = Date()
        val calendar = Calendar.getInstance()
        calendar.time = now
        calendar.add(Calendar.HOUR, 24)
        val tomorrow = calendar.time

        tasks.filter { it.dueDate != null && it.dueDate!! > now && it.dueDate!! < tomorrow }
            .forEach { task ->
                showNotification(task.id, task.title, "Échéance proche !")
            }

        return Result.success()
    }

    private fun showNotification(taskId: String, title: String, message: String) {
        val notificationManager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "task_reminders"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Rappels de tâches", NotificationManager.IMPORTANCE_DEFAULT)
            notificationManager.createNotificationChannel(channel)
        }

        // Création du Deeplink Intent
        val deepLinkIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("todoapp://task/$taskId")
        )

        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            taskId.hashCode(),
            deepLinkIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setContentTitle(title)
            .setContentText(message)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentIntent(pendingIntent) // On lie la notification au Deeplink
            .setAutoCancel(true) // La notification disparait après le clic
            .build()

        notificationManager.notify(taskId.hashCode(), notification)
    }
}
