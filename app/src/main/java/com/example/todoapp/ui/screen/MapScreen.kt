package com.example.todoapp.ui.screen

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavController
import com.example.todoapp.ui.viewmodel.TaskListViewModel
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    navController: NavController,
    viewModel: TaskListViewModel
) {
    val tasks by viewModel.filteredTasks.collectAsState()
    val tasksWithLocation = tasks.filter { it.latitude != null && it.longitude != null }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Carte (OpenStreetMap)") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Retour")
                    }
                }
            )
        }
    ) { paddingValues ->
        AndroidView(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            factory = { context ->
                // Configuration obligatoire pour Osmdroid
                Configuration.getInstance().userAgentValue = context.packageName
                
                MapView(context).apply {
                    setTileSource(TileSourceFactory.MAPNIK)
                    setMultiTouchControls(true)
                    controller.setZoom(5.0)
                    
                    val startPoint = if (tasksWithLocation.isNotEmpty()) {
                        GeoPoint(tasksWithLocation.first().latitude!!, tasksWithLocation.first().longitude!!)
                    } else {
                        GeoPoint(48.8566, 2.3522) // Paris
                    }
                    controller.setCenter(startPoint)
                }
            },
            update = { mapView ->
                mapView.overlays.clear()
                tasksWithLocation.forEach { task ->
                    val marker = Marker(mapView)
                    marker.position = GeoPoint(task.latitude!!, task.longitude!!)
                    marker.title = task.title
                    marker.subDescription = task.description
                    mapView.overlays.add(marker)
                }
                mapView.invalidate()
            }
        )
    }
}
