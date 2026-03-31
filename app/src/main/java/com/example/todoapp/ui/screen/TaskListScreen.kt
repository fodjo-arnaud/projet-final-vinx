package com.example.todoapp.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.todoapp.R
import com.example.todoapp.di.AppModule
import com.example.todoapp.di.DataSourceType
import com.example.todoapp.ui.components.TaskCard
import com.example.todoapp.ui.components.SearchBar
import com.example.todoapp.ui.viewmodel.TaskListViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskListScreen(
    navController: NavController,
    viewModel: TaskListViewModel = viewModel(),
    isDarkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit
) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val filteredTasks by viewModel.filteredTasks.collectAsState()
    val currentSource by AppModule.currentSourceType.collectAsState()
    
    var showSourceMenu by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.screen_list_title), fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { navController.navigate("map") }) {
                        Icon(Icons.Default.Map, contentDescription = "Voir sur la carte")
                    }

                    IconButton(onClick = { showSourceMenu = true }) {
                        Icon(
                            imageVector = Icons.Default.Storage,
                            contentDescription = stringResource(R.string.change_source_content_desc)
                        )
                    }
                    
                    DropdownMenu(
                        expanded = showSourceMenu,
                        onDismissRequest = { showSourceMenu = false }
                    ) {
                        DataSourceType.values().forEach { type ->
                            DropdownMenuItem(
                                text = { 
                                    Text(
                                        when(type) {
                                            DataSourceType.IN_MEMORY -> stringResource(R.string.source_in_memory)
                                            DataSourceType.ROOM -> stringResource(R.string.source_room)
                                            DataSourceType.FIRESTORE -> stringResource(R.string.source_firestore)
                                        }
                                    )
                                },
                                onClick = {
                                    AppModule.setDataSource(type)
                                    showSourceMenu = false
                                },
                                leadingIcon = {
                                    RadioButton(selected = currentSource == type, onClick = null)
                                }
                            )
                        }
                    }

                    IconButton(onClick = { onThemeChange(!isDarkTheme) }) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = stringResource(R.string.change_theme_content_desc)
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate("task_form") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.add_task_content_desc))
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            SearchBar(
                query = searchQuery,
                onQueryChange = viewModel::updateSearchQuery,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            if (filteredTasks.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (searchQuery.isEmpty()) {
                                stringResource(R.string.screen_list_empty)
                            } else {
                                stringResource(R.string.screen_list_no_results, searchQuery)
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredTasks, key = { it.id }) { task ->
                        TaskCard(
                            task = task,
                            onClick = {
                                navController.navigate("task_detail/${task.id}")
                            },
                            onStatusChange = { newStatus ->
                                viewModel.updateTaskStatus(task, newStatus)
                            }
                        )
                    }
                }
            }
        }
    }
}
