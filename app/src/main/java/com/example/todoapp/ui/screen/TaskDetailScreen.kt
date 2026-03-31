package com.example.todoapp.ui.screen

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.todoapp.data.model.Task
import com.example.todoapp.data.model.TaskStatus
import com.example.todoapp.data.model.TaskType
import com.example.todoapp.ui.theme.SuccessGreen
import com.example.todoapp.ui.viewmodel.TaskDetailViewModel
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDetailScreen(
    navController: NavController,
    taskId: String,
    viewModel: TaskDetailViewModel = viewModel()
) {
    val context = LocalContext.current
    val task by viewModel.task.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(taskId) {
        viewModel.loadTask(taskId)
    }

    if (task == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(strokeWidth = 3.dp)
        }
        return
    }

    val currentTask = task!!
    val dateFormat = remember { SimpleDateFormat("dd MMMM yyyy 'à' HH:mm", Locale.getDefault()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Détails de la tâche", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Retour")
                    }
                },
                actions = {
                    IconButton(onClick = { navController.navigate("task_form/$taskId") }) {
                        Icon(Icons.Outlined.Edit, contentDescription = "Modifier", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Outlined.Delete, contentDescription = "Supprimer", tint = MaterialTheme.colorScheme.error)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { shareTask(context, currentTask, dateFormat) },
                icon = { Icon(Icons.Outlined.Share, "Partager") },
                text = { Text("Partager") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(16.dp)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Header: Status & Category
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                DetailStatusChip(status = currentTask.status)
                
                Surface(
                    color = getTypeColorDetail(currentTask.type).copy(alpha = 0.1f),
                    shape = CircleShape
                ) {
                    Text(
                        text = currentTask.type.name,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = getTypeColorDetail(currentTask.type),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Title
            Text(
                text = currentTask.title,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.5).sp
                ),
                color = MaterialTheme.colorScheme.onSurface
            )

            // Description Section
            InfoCard(title = "Description", icon = Icons.Outlined.Description) {
                Text(
                    text = currentTask.description.ifEmpty { "Aucune description fournie." },
                    style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 24.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Photos Section (Si présentes)
            if (currentTask.photoUris.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(title = "Pièces jointes", icon = Icons.Outlined.Image)
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 8.dp)
                    ) {
                        items(currentTask.photoUris) { uri ->
                            AsyncImage(
                                model = uri,
                                contentDescription = null,
                                modifier = Modifier
                                    .size(120.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }
            }

            // Timeline Section
            InfoCard(title = "Chronologie", icon = Icons.Outlined.History) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    DateItemRow(label = "Création", date = currentTask.createdAt, format = dateFormat, icon = Icons.Outlined.AddCircleOutline)
                    DateItemRow(label = "Dernière modification", date = currentTask.updatedAt, format = dateFormat, icon = Icons.Outlined.Update)
                    
                    currentTask.dueDate?.let {
                        Divider(modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(MaterialTheme.colorScheme.error.copy(alpha = 0.1f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.Alarm, null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.error)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Échéance", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = dateFormat.format(it),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.error,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Location Section (Si présente)
            if (currentTask.latitude != null && currentTask.longitude != null) {
                InfoCard(title = "Localisation", icon = Icons.Outlined.Place) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Coordonnées : %.4f, %.4f".format(currentTask.latitude, currentTask.longitude),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(80.dp)) // Espace pour le FAB
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteTask()
                        showDeleteDialog = false
                        navController.navigateUp()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Oui, supprimer", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteDialog = false },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Annuler", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            icon = {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(MaterialTheme.colorScheme.error.copy(alpha = 0.1f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Outlined.DeleteForever,
                        contentDescription = null,
                        modifier = Modifier.size(32.dp),
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            },
            title = {
                Text(
                    text = "Confirmer la suppression",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Text(
                    text = "Êtes-vous sûr de vouloir supprimer cette tâche ? Cette action est irréversible et toutes les données associées seront perdues.",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            shape = RoundedCornerShape(28.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        )
    }
}

private fun shareTask(context: Context, task: Task, dateFormat: SimpleDateFormat) {
    val shareText = buildString {
        appendLine("📌 Tâche : ${task.title}")
        appendLine("📝 Description : ${task.description.ifEmpty { "Pas de description" }}")
        appendLine("🏷️ Catégorie : ${task.type.name}")
        appendLine("🔄 Statut : ${task.status.name}")
        task.dueDate?.let {
            appendLine("⏰ Échéance : ${dateFormat.format(it)}")
        }
        if (task.latitude != null && task.longitude != null) {
            appendLine("📍 Lieu : https://www.google.com/maps/search/?api=1&query=${task.latitude},${task.longitude}")
        }
        appendLine("\nPartagé depuis TodoApp")
    }

    // Gestion du partage multiple (Texte + Images)
    val intent = if (task.photoUris.isNotEmpty()) {
        Intent(Intent.ACTION_SEND_MULTIPLE).apply {
            type = "image/*"
            putExtra(Intent.EXTRA_SUBJECT, "Tâche : ${task.title}")
            putExtra(Intent.EXTRA_TEXT, shareText)
            
            val contentUris = ArrayList<Uri>()
            task.photoUris.forEach { uriString ->
                try {
                    // Convertir le chemin local ou file:// en URI de FileProvider
                    val file = if (uriString.startsWith("file://")) {
                        File(Uri.parse(uriString).path ?: "")
                    } else {
                        File(uriString)
                    }
                    
                    if (file.exists()) {
                        val contentUri = FileProvider.getUriForFile(
                            context,
                            "${context.packageName}.fileprovider",
                            file
                        )
                        contentUris.add(contentUri)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
            putParcelableArrayListExtra(Intent.EXTRA_STREAM, contentUris)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    } else {
        Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Tâche : ${task.title}")
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
    }

    context.startActivity(Intent.createChooser(intent, "Partager via"))
}

@Composable
fun SectionHeader(title: String, icon: ImageVector) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 4.dp)) {
        Icon(icon, null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(8.dp))
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 1.sp
            )
        )
    }
}

@Composable
fun InfoCard(
    title: String,
    icon: ImageVector,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeader(title = title, icon = icon)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
        ) {
            Box(modifier = Modifier.padding(16.dp)) {
                content()
            }
        }
    }
}

@Composable
fun DateItemRow(label: String, date: Date, format: SimpleDateFormat, icon: ImageVector) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
        Spacer(Modifier.width(12.dp))
        Column {
            Text(text = label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = format.format(date), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun DetailStatusChip(status: TaskStatus) {
    val (backgroundColor, contentColor) = when (status) {
        TaskStatus.TODO -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f) to MaterialTheme.colorScheme.secondary
        TaskStatus.IN_PROGRESS -> MaterialTheme.colorScheme.primary.copy(alpha = 0.1f) to MaterialTheme.colorScheme.primary
        TaskStatus.COMPLETED -> SuccessGreen.copy(alpha = 0.1f) to SuccessGreen
    }

    Surface(
        color = backgroundColor,
        contentColor = contentColor,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = status.name.replace("_", " "),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
        )
    }
}

@Composable
fun getTypeColorDetail(type: TaskType): Color {
    return when (type) {
        TaskType.WORK -> Color(0xFF2563EB)
        TaskType.PERSONAL -> Color(0xFFD946EF)
        TaskType.STUDY -> Color(0xFFF59E0B)
        TaskType.OTHER -> Color(0xFF64748B)
    }
}
