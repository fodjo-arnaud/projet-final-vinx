package com.example.todoapp.ui.screen

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.AddAPhoto
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.todoapp.R
import com.example.todoapp.data.model.Task
import com.example.todoapp.data.model.TaskPriority
import com.example.todoapp.data.model.TaskStatus
import com.example.todoapp.data.model.TaskType
import com.example.todoapp.ui.viewmodel.TaskFormViewModel
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskFormScreen(
    navController: NavController,
    taskId: String? = null,
    viewModel: TaskFormViewModel = viewModel()
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf<TaskType>(TaskType.OTHER) }
    var selectedStatus by remember { mutableStateOf<TaskStatus>(TaskStatus.TODO) }
    var selectedPriority by remember { mutableStateOf<TaskPriority>(TaskPriority.MEDIUM) }
    var dueDate by remember { mutableStateOf<Date?>(null) }
    
    var latitude by remember { mutableStateOf<Double?>(null) }
    var longitude by remember { mutableStateOf<Double?>(null) }
    var photoUris by remember { mutableStateOf<List<String>>(emptyList()) }
    
    var titleError by remember { mutableStateOf(false) }
    var descriptionError by remember { mutableStateOf(false) }
    var dueDateError by remember { mutableStateOf(false) }
    
    var showDatePicker by remember { mutableStateOf(false) }
    var expandedType by remember { mutableStateOf(false) }
    var expandedPriority by remember { mutableStateOf(false) }

    val isEditing = taskId != null
    val taskState by viewModel.task.collectAsState()
    val isSaving by viewModel.isSaving.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris: List<Uri> ->
        photoUris = photoUris + uris.map { it.toString() }
    }

    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }
    
    fun fetchCurrentLocation() {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            
            fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, CancellationTokenSource().token)
                .addOnSuccessListener { loc ->
                    loc?.let {
                        latitude = it.latitude
                        longitude = it.longitude
                    }
                }
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                      permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            fetchCurrentLocation()
        }
    }

    LaunchedEffect(taskId) {
        if (taskId != null) viewModel.loadTask(taskId)
    }

    LaunchedEffect(taskState) {
        taskState?.let { task: Task ->
            title = task.title
            description = task.description
            selectedType = task.type
            selectedStatus = task.status
            selectedPriority = task.priority
            dueDate = task.dueDate
            latitude = task.latitude
            longitude = task.longitude
            photoUris = task.photoUris
        }
    }

    LaunchedEffect(errorMessage) {
        errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    val isFormValid = title.isNotBlank() && description.isNotBlank() && dueDate != null

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = { 
                    Text(
                        if (isEditing) stringResource(R.string.screen_form_edit_title) else stringResource(R.string.screen_form_new_title), 
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Retour")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Section Informations Générales
                FormSectionTitle(stringResource(R.string.title_label))
                
                OutlinedTextField(
                    value = title,
                    onValueChange = { 
                        title = it
                        titleError = it.isBlank()
                    },
                    placeholder = { Text(stringResource(R.string.title_placeholder)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    isError = titleError,
                    colors = textFieldProfessionalColors(),
                    singleLine = true,
                    enabled = !isSaving
                )

                FormSectionTitle(stringResource(R.string.description_label))
                OutlinedTextField(
                    value = description,
                    onValueChange = { 
                        description = it
                        descriptionError = it.isBlank()
                    },
                    placeholder = { Text(stringResource(R.string.description_placeholder)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    isError = descriptionError,
                    minLines = 4,
                    colors = textFieldProfessionalColors(),
                    enabled = !isSaving
                )

                // Category & Priority
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        FormSectionTitle(stringResource(R.string.category_label))
                        ExposedDropdownMenuBox(
                            expanded = expandedType && !isSaving,
                            onExpandedChange = { if (!isSaving) expandedType = it }
                        ) {
                            OutlinedTextField(
                                value = selectedType.name,
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedType) },
                                modifier = Modifier.menuAnchor().fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = textFieldProfessionalColors(),
                                enabled = !isSaving
                            )
                            ExposedDropdownMenu(expanded = expandedType, onDismissRequest = { expandedType = false }) {
                                TaskType.values().forEach { type ->
                                    DropdownMenuItem(
                                        text = { Text(type.name) },
                                        onClick = {
                                            selectedType = type
                                            expandedType = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        FormSectionTitle(stringResource(R.string.priority_label))
                        ExposedDropdownMenuBox(
                            expanded = expandedPriority && !isSaving,
                            onExpandedChange = { if (!isSaving) expandedPriority = it }
                        ) {
                            OutlinedTextField(
                                value = selectedPriority.name,
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedPriority) },
                                modifier = Modifier.menuAnchor().fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = textFieldProfessionalColors(),
                                enabled = !isSaving
                            )
                            ExposedDropdownMenu(expanded = expandedPriority, onDismissRequest = { expandedPriority = false }) {
                                TaskPriority.values().forEach { priority ->
                                    DropdownMenuItem(
                                        text = { Text(priority.name) },
                                        onClick = {
                                            selectedPriority = priority
                                            expandedPriority = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // Date Picker
                FormSectionTitle(stringResource(R.string.due_date_field_label))
                val dateFormat = remember { SimpleDateFormat("dd MMMM yyyy", Locale.getDefault()) }
                OutlinedTextField(
                    value = dueDate?.let { dateFormat.format(it) } ?: "",
                    onValueChange = {},
                    readOnly = true,
                    placeholder = { Text(stringResource(R.string.due_date_placeholder)) },
                    trailingIcon = {
                        Icon(Icons.Outlined.CalendarToday, null, modifier = Modifier.clickable(enabled = !isSaving) { showDatePicker = true })
                    },
                    modifier = Modifier.fillMaxWidth().clickable(enabled = !isSaving) { showDatePicker = true },
                    shape = RoundedCornerShape(12.dp),
                    isError = dueDateError,
                    colors = textFieldProfessionalColors(),
                    enabled = !isSaving
                )

                // Location
                FormSectionTitle(stringResource(R.string.location_label))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.LocationOn, null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(12.dp))
                            Text(
                                if (latitude != null) "%.4f, %.4f".format(latitude, longitude)
                                else "Localisation non définie",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        TextButton(
                            enabled = !isSaving,
                            onClick = {
                                if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                                    fetchCurrentLocation()
                                } else {
                                    locationPermissionLauncher.launch(
                                        arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                                    )
                                }
                            }
                        ) {
                            Text(stringResource(R.string.get_location_btn))
                        }
                    }
                }

                // Photos (Réactivé pour enregistrement LOCAL uniquement)
                FormSectionTitle(stringResource(R.string.photos_label))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item {
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.05f))
                                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                                .clickable(enabled = !isSaving) { galleryLauncher.launch("image/*") },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.AddAPhoto, null, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                    items(photoUris) { uriString ->
                        Box(modifier = Modifier.size(80.dp)) {
                            AsyncImage(
                                model = uriString,
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp)),
                                contentScale = ContentScale.Crop
                            )
                            if (!isSaving) {
                                IconButton(
                                    onClick = { photoUris = photoUris.filter { it != uriString } },
                                    modifier = Modifier.align(Alignment.TopEnd).size(24.dp).background(Color.Black.copy(alpha = 0.5f), CircleShape)
                                ) {
                                    Icon(Icons.Default.Close, null, tint = Color.White, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        if (isFormValid) {
                            if (isEditing && taskId != null) {
                                viewModel.updateTask(
                                    taskId, title, description, selectedStatus, 
                                    selectedType, selectedPriority, dueDate, 
                                    latitude, longitude, photoUris,
                                    onSuccess = { navController.navigateUp() }
                                )
                            } else {
                                viewModel.createTask(
                                    title, description, selectedType, 
                                    selectedPriority, dueDate, 
                                    latitude, longitude, photoUris,
                                    onSuccess = { navController.navigateUp() }
                                )
                            }
                        } else {
                            titleError = title.isBlank()
                            descriptionError = description.isBlank()
                            dueDateError = dueDate == null
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    enabled = isFormValid && !isSaving,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            if (isEditing) stringResource(R.string.btn_save) else stringResource(R.string.btn_create), 
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }

            // Overlay de chargement
            if (isSaving) {
                Dialog(onDismissRequest = { }) {
                    Surface(
                        modifier = Modifier.width(200.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 8.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            Text(
                                "Enregistrement en cours...",
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { 
                        dueDate = Date(it) 
                        dueDateError = false
                    }
                    showDatePicker = false
                }) { Text(stringResource(R.string.btn_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text(stringResource(R.string.btn_cancel)) }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
fun FormSectionTitle(title: String) {
    Text(
        text = title.uppercase(),
        style = MaterialTheme.typography.labelLarge.copy(
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            letterSpacing = 1.sp
        ),
        modifier = Modifier.padding(bottom = 4.dp)
    )
}

@Composable
fun textFieldProfessionalColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = MaterialTheme.colorScheme.primary,
    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
    focusedContainerColor = MaterialTheme.colorScheme.surface,
    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
    errorBorderColor = MaterialTheme.colorScheme.error
)
