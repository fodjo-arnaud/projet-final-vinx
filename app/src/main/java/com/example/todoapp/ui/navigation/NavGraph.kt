package com.example.todoapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.example.todoapp.ui.screen.MapScreen
import com.example.todoapp.ui.screen.TaskDetailScreen
import com.example.todoapp.ui.screen.TaskFormScreen
import com.example.todoapp.ui.screen.TaskListScreen
import com.example.todoapp.ui.viewmodel.TaskDetailViewModel
import com.example.todoapp.ui.viewmodel.TaskFormViewModel
import com.example.todoapp.ui.viewmodel.TaskListViewModel

@Composable
fun NavGraph(
    navController: NavHostController,
    taskListViewModel: TaskListViewModel,
    taskFormViewModel: TaskFormViewModel,
    taskDetailViewModel: TaskDetailViewModel,
    isDarkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit
) {
    NavHost(
        navController = navController,
        startDestination = "task_list"
    ) {
        composable("task_list") {
            TaskListScreen(
                navController = navController,
                viewModel = taskListViewModel,
                isDarkTheme = isDarkTheme,
                onThemeChange = onThemeChange
            )
        }

        composable("task_form") {
            TaskFormScreen(
                navController = navController,
                taskId = null,
                viewModel = taskFormViewModel
            )
        }

        composable(
            "task_form/{taskId}",
            arguments = listOf(navArgument("taskId") { type = NavType.StringType })
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getString("taskId")
            TaskFormScreen(
                navController = navController,
                taskId = taskId,
                viewModel = taskFormViewModel
            )
        }

        composable(
            "task_detail/{taskId}",
            arguments = listOf(navArgument("taskId") { type = NavType.StringType }),
            deepLinks = listOf(navDeepLink { uriPattern = "todoapp://task/{taskId}" })
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getString("taskId") ?: return@composable
            TaskDetailScreen(
                navController = navController,
                taskId = taskId,
                viewModel = taskDetailViewModel
            )
        }

        composable("map") {
            MapScreen(
                navController = navController,
                viewModel = taskListViewModel
            )
        }
    }
}
