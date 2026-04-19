package com.vavy.presentation.settings

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vavy.data.local.entity.Reminder
import com.vavy.presentation.home.VavyApp
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemindersScreen(
    onNavigateBack: () -> Unit,
    viewModel: RemindersViewModel = viewModel(factory = RemindersViewModel.Factory(
        VavyApp.reminderRepository,
        LocalContext.current
    ))
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val reminders = uiState.reminders
    var showAddDialog by remember { mutableStateOf(false) }
    var editingReminder by remember { mutableStateOf<Reminder?>(null) }
    var hasNotificationPermission by remember { mutableStateOf(true) }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            hasNotificationPermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasNotificationPermission = isGranted
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Reminders") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPermission) {
                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    showAddDialog = true
                }
            }) {
                Icon(Icons.Default.Add, contentDescription = "Add Reminder")
            }
        }
    ) { padding ->
        if (reminders.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Reminders sent as notifications", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Tap + to add one.", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                }
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(reminders) { reminder ->
                    ReminderCard(
                        reminder = reminder,
                        onToggle = { viewModel.toggleReminder(reminder) },
                        onEdit = { editingReminder = reminder },
                        onDelete = { viewModel.deleteReminder(reminder) }
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        AddReminderDialog(onDismiss = { showAddDialog = false }, onSave = { title, desc, hour, minute, repeat, weekDaysStr, start, end ->
            viewModel.addReminder(title, desc, hour, minute, repeat, weekDaysStr, start, end)
            showAddDialog = false
        })
    }

    if (editingReminder != null) {
        EditReminderDialog(reminder = editingReminder!!, onDismiss = { editingReminder = null }, onSave = { title, desc, hour, minute ->
            viewModel.updateReminder(editingReminder!!.copy(title = title, description = desc, timeHour = hour, timeMinute = minute))
            editingReminder = null
        })
    }
}

@Composable
private fun ReminderCard(reminder: Reminder, onToggle: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit) {
    val dateFormat = remember { SimpleDateFormat("MMM d", Locale.getDefault()) }
    val dayLabels = mapOf(1 to "M", 2 to "T", 3 to "W", 4 to "T", 5 to "F", 6 to "S", 7 to "S")
    val repeatText = when (reminder.repeatType) {
        "daily" -> "Every day"
        "weekly" -> "Every week on ${reminder.weekDays?.split(",")?.mapNotNull { it.toIntOrNull() }?.mapNotNull { dayLabels[it] }?.joinToString(", ") ?: "week"}"
        "period" -> "During period"
        "custom" -> {
            val start = reminder.startDate?.let { dateFormat.format(Date(it)) }
            val end = reminder.endDate?.let { dateFormat.format(Date(it)) }
            if (start != null && end != null) "$start - $end" else "Custom"
        }
        else -> ""
    }

    Card(modifier = Modifier.fillMaxWidth().clickable { onEdit() }) {
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(reminder.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                if (reminder.description.isNotEmpty()) Text(reminder.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                Row {
                    Text(String.format("%02d:%02d", reminder.timeHour, reminder.timeMinute), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text(repeatText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(checked = reminder.isEnabled, onCheckedChange = { onToggle() })
                IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddReminderDialog(onDismiss: () -> Unit, onSave: (String, String, Int, Int, String, String?, Long?, Long?) -> Unit) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var hour by remember { mutableStateOf(9) }
    var minute by remember { mutableStateOf(0) }
    var repeatType by remember { mutableStateOf("daily") }
    var weekDays by remember { mutableStateOf(setOf(1)) }
    var startDate by remember { mutableStateOf<Long?>(null) }
    var endDate by remember { mutableStateOf<Long?>(null) }
    var showTimePickerDialog by remember { mutableStateOf(false) }
    var showStartDatePicker by remember { mutableStateOf(false) }
    var showEndDatePicker by remember { mutableStateOf(false) }
    val dateFormat = remember { SimpleDateFormat("MMM d", Locale.getDefault()) }
    val weekDaysList = listOf(1 to "M", 2 to "T", 3 to "W", 4 to "T", 5 to "F", 6 to "S", 7 to "S")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Reminder") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, placeholder = { Text("e.g., Take medicine") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
                Text("Time", style = MaterialTheme.typography.labelMedium)
                OutlinedButton(onClick = { showTimePickerDialog = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(String.format("%02d:%02d", hour, minute))
                }
                Text("Repeat", style = MaterialTheme.typography.labelMedium)
                Column {
                    listOf("daily" to "Every day", "weekly" to "Every week on", "period" to "During period", "custom" to "Custom dates").forEach { (key, label) ->
                        Row(modifier = Modifier.fillMaxWidth().clickable { repeatType = key }, verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = repeatType == key, onClick = { repeatType = key })
                            Text(label)
                        }
                    }
                }
                if (repeatType == "weekly") {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        weekDaysList.forEach { (dayNum, dayLabel) ->
                            FilterChip(
                                selected = dayNum in weekDays,
                                onClick = { 
                                    weekDays = if (dayNum in weekDays) {
                                        weekDays - dayNum
                                    } else {
                                        weekDays + dayNum
                                    }
                                },
                                label = { Text(dayLabel, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.weight(1f).height(32.dp)
                            )
                        }
                    }
                }
                if (repeatType == "custom") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { showStartDatePicker = true }, modifier = Modifier.weight(1f)) {
                            Text(startDate?.let { dateFormat.format(Date(it)) } ?: "Start date")
                        }
                        OutlinedButton(onClick = { showEndDatePicker = true }, modifier = Modifier.weight(1f)) {
                            Text(endDate?.let { dateFormat.format(Date(it)) } ?: "End date")
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { 
            val weekDaysStr = if (repeatType == "weekly" && weekDays.isNotEmpty()) weekDays.sorted().joinToString(",") else null
            onSave(title, description, hour, minute, repeatType, weekDaysStr, startDate, endDate) 
        }, enabled = title.isNotBlank()) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )

    if (showTimePickerDialog) {
        val timePickerState = rememberTimePickerState(hour, minute)
        AlertDialog(
            onDismissRequest = { showTimePickerDialog = false },
            title = { Text("Select Time") },
            text = { TimePicker(state = timePickerState) },
            confirmButton = { TextButton(onClick = { hour = timePickerState.hour; minute = timePickerState.minute; showTimePickerDialog = false }) { Text("OK") } },
            dismissButton = { TextButton(onClick = { showTimePickerDialog = false }) { Text("Cancel") } }
        )
    }

    if (showStartDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showStartDatePicker = false },
            confirmButton = { TextButton(onClick = { startDate = datePickerState.selectedDateMillis; showStartDatePicker = false }) { Text("OK") } },
            dismissButton = { TextButton(onClick = { showStartDatePicker = false }) { Text("Cancel") } }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showEndDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showEndDatePicker = false },
            confirmButton = { TextButton(onClick = { endDate = datePickerState.selectedDateMillis; showEndDatePicker = false }) { Text("OK") } },
            dismissButton = { TextButton(onClick = { showEndDatePicker = false }) { Text("Cancel") } }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditReminderDialog(reminder: Reminder, onDismiss: () -> Unit, onSave: (String, String, Int, Int) -> Unit) {
    var title by remember { mutableStateOf(reminder.title) }
    var description by remember { mutableStateOf(reminder.description) }
    var hour by remember { mutableStateOf(reminder.timeHour) }
    var minute by remember { mutableStateOf(reminder.timeMinute) }
    var showTimePickerDialog by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Reminder") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
                Text("Time", style = MaterialTheme.typography.labelMedium)
                OutlinedButton(onClick = { showTimePickerDialog = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(String.format("%02d:%02d", hour, minute))
                }
            }
        },
        confirmButton = { TextButton(onClick = { onSave(title, description, hour, minute) }, enabled = title.isNotBlank()) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )

    if (showTimePickerDialog) {
        val timePickerState = rememberTimePickerState(hour, minute)
        AlertDialog(
            onDismissRequest = { showTimePickerDialog = false },
            title = { Text("Select Time") },
            text = { TimePicker(state = timePickerState) },
            confirmButton = { TextButton(onClick = { hour = timePickerState.hour; minute = timePickerState.minute; showTimePickerDialog = false }) { Text("OK") } },
            dismissButton = { TextButton(onClick = { showTimePickerDialog = false }) { Text("Cancel") } }
        )
    }
}