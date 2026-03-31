package com.example.todoapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.todoapp.di.AppModule
import com.example.todoapp.ui.navigation.NavGraph
import com.example.todoapp.ui.theme.TodoAppTheme
import com.example.todoapp.ui.viewmodel.TaskDetailViewModel
import com.example.todoapp.ui.viewmodel.TaskFormViewModel
import com.example.todoapp.ui.viewmodel.TaskListViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val systemInDarkTheme = isSystemInDarkTheme()
            var isDarkTheme by remember { mutableStateOf(systemInDarkTheme) }

            TodoAppTheme(darkTheme = isDarkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    val taskListViewModel = TaskListViewModel(AppModule.taskRepository)
                    val taskFormViewModel = TaskFormViewModel(AppModule.taskRepository)
                    val taskDetailViewModel = TaskDetailViewModel(AppModule.taskRepository)

                    NavGraph(
                        navController = navController,
                        taskListViewModel = taskListViewModel,
                        taskFormViewModel = taskFormViewModel,
                        taskDetailViewModel = taskDetailViewModel,
                        isDarkTheme = isDarkTheme,
                        onThemeChange = { isDarkTheme = it }
                    )
                }
            }
        }
    }
}