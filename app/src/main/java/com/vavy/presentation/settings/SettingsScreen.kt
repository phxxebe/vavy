package com.vavy.presentation.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vavy.presentation.navigation.Screen
import com.vavy.presentation.home.VavyApp
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    viewModel: SettingsViewModel = viewModel(factory = SettingsViewModel.Factory(
        VavyApp.settingsDataStore,
        VavyApp.periodRepository,
        VavyApp.dailyLogRepository
    ))
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showResetDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var showStartDatePicker by remember { mutableStateOf(false) }
    var showEndDatePicker by remember { mutableStateOf(false) }
    var showNameDialog by remember { mutableStateOf(false) }
    var tempName by remember { mutableStateOf(uiState.userName) }
    val exportFields = remember { mutableStateOf(setOf("flow", "bloodColor", "consistency", "mood", "pain", "cravings", "energy", "sleep", "symptoms")) }
    var startDate by remember { mutableStateOf<Long?>(null) }
    var endDate by remember { mutableStateOf<Long?>(null) }
    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            SettingsSection(title = "Profile") {
                SettingsItem(
                    title = "Your Name",
                    subtitle = uiState.userName.ifBlank { "Set your name" },
                    onClick = {
                        tempName = uiState.userName
                        showNameDialog = true
                    }
                )
            }

            SettingsSection(title = "Appearance") {
                SettingsToggle(
                    title = "Dark Mode",
                    subtitle = "Use dark theme",
                    checked = uiState.darkMode,
                    onCheckedChange = { viewModel.setDarkMode(it) }
                )
                ThemeSelector(
                    selected = uiState.themeColor,
                    onSelect = { viewModel.setThemeColor(it) }
                )
            }

            SettingsSection(title = "Cycle Settings") {
                SettingsToggle(
                    title = "Irregular Mode",
                    subtitle = "Wider prediction ranges",
                    checked = uiState.pcosMode,
                    onCheckedChange = { viewModel.setPcosMode(it) }
                )
                SettingsToggle(
                    title = "Count Spotting as Period",
                    subtitle = "Include spotting in history and calendar",
                    checked = uiState.spottingAsPeriod,
                    onCheckedChange = { viewModel.setSpottingAsPeriod(it) }
                )
            }

            SettingsSection(title = "Notifications") {
                SettingsToggle(
                    title = "Period Reminders",
                    subtitle = "Gentle reminder before predicted period",
                    checked = uiState.notificationsEnabled,
                    onCheckedChange = { viewModel.setNotificationsEnabled(it) }
                )
            }

            SettingsSection(title = "Data") {
                SettingsItem(
                    title = "Reset All Data",
                    subtitle = "Delete all periods and logs",
                    onClick = { showResetDialog = true }
                )
                SettingsItem(
                    title = "Export Data",
                    subtitle = "Download all data as CSV",
                    onClick = { showExportDialog = true }
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset All Data?") },
            text = { Text("This will permanently delete all your periods and logs.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.resetAllData()
                    showResetDialog = false
                }) {
                    Text("Reset", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
    
    if (showExportDialog) {
        val availableFields = listOf("flow", "bloodColor", "consistency", "mood", "pain", "cravings", "energy", "sleep", "symptoms")
        val fieldLabels = mapOf(
            "flow" to "Flow", "bloodColor" to "Blood Color", "consistency" to "Consistency",
            "mood" to "Mood", "pain" to "Pain", "cravings" to "Cravings",
            "energy" to "Energy", "sleep" to "Sleep", "symptoms" to "Symptoms"
        )
        var tempFields by remember { mutableStateOf(exportFields.value) }

        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text("Export Data") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    Text("Date Range (optional)", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showStartDatePicker = true },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(startDate?.let { dateFormat.format(Date(it)) } ?: "Start Date")
                        }
                        OutlinedButton(
                            onClick = { showEndDatePicker = true },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(endDate?.let { dateFormat.format(Date(it)) } ?: "End Date")
                        }
                    }
                    if (startDate != null || endDate != null) {
                        TextButton(
                            onClick = { startDate = null; endDate = null },
                            modifier = Modifier.padding(0.dp)
                        ) {
                            Text("Clear dates")
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Select fields:", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    availableFields.forEach { field ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    tempFields = if (field in tempFields) tempFields - field else tempFields + field
                                }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = field in tempFields,
                                onCheckedChange = { checked ->
                                    tempFields = if (checked) tempFields + field else tempFields - field
                                }
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = fieldLabels[field] ?: field,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    exportFields.value = tempFields
                    viewModel.exportData(tempFields, startDate, endDate)
                    startDate = null
                    endDate = null
                    showExportDialog = false
                }) {
                    Text("Export")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExportDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showStartDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = startDate)
        DatePickerDialog(
            onDismissRequest = { showStartDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { startDate = it }
                    showStartDatePicker = false
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showStartDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showEndDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = endDate)
        DatePickerDialog(
            onDismissRequest = { showEndDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { endDate = it }
                    showEndDatePicker = false
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEndDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showNameDialog) {
        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            title = { Text("Your Name") },
            text = {
                OutlinedTextField(
                    value = tempName,
                    onValueChange = { tempName = it },
                    label = { Text("Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.setUserName(tempName)
                    showNameDialog = false
                }) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showNameDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun SettingsSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
        content()
    }
}

@Composable
private fun SettingsToggle(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
        }
        Switch(
            checked = checked,
            onCheckedChange = { onCheckedChange(it) }
        )
    }
}

@Composable
private fun SettingsItem(title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
        }
    }
}

@Composable
private fun ThemeSelector(selected: String, onSelect: (String) -> Unit) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
        Text(text = "Theme Color", style = MaterialTheme.typography.bodyLarge)
        Row(modifier = Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ThemeOption("pink", "Pink", selected == "pink", { onSelect("pink") })
            ThemeOption("lavender", "Lavender", selected == "lavender", { onSelect("lavender") })
            ThemeOption("beige", "Beige", selected == "beige", { onSelect("beige") })
            ThemeOption("blue", "Blue", selected == "blue", { onSelect("blue") })
        }
        Row(modifier = Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ThemeOption("coral", "Coral", selected == "coral", { onSelect("coral") })
            ThemeOption("peach", "Peach", selected == "peach", { onSelect("peach") })
            ThemeOption("mint", "Mint", selected == "mint", { onSelect("mint") })
            ThemeOption("blood", "Blood", selected == "blood", { onSelect("blood") })
        }
    }
}

@Composable
private fun ThemeOption(name: String, label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(text = label, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
    }
}
