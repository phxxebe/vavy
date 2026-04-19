package com.vavy.presentation.history

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ViewCompact
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vavy.data.datastore.SettingsDataStore
import com.vavy.data.local.entity.DailyLog
import com.vavy.data.local.entity.PeriodEntry
import com.vavy.domain.repository.DailyLogRepository
import com.vavy.domain.repository.PeriodRepository
import com.vavy.presentation.home.VavyApp
import com.vavy.util.DateUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

val allHistoryFields = listOf("flow", "bloodColor", "consistency", "mood", "pain", "cravings", "energy", "sleep", "symptoms")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    onNavigateToPeriodEdit: (Long) -> Unit,
    viewModel: HistoryViewModel = viewModel(factory = HistoryViewModel.Factory(
        VavyApp.periodRepository,
        VavyApp.dailyLogRepository,
        VavyApp.settingsDataStore
    ))
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showFieldSettings by remember { mutableStateOf(false) }
    var compactMode by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("History") },
                actions = {
                    IconButton(onClick = { compactMode = !compactMode }) {
                        Icon(
                            if (compactMode) Icons.Default.ViewList else Icons.Default.ViewCompact,
                            contentDescription = if (compactMode) "List view" else "Compact view"
                        )
                    }
                    IconButton(onClick = { showFieldSettings = true }) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { paddingValues ->
        if (uiState.periods.isEmpty() && uiState.logs.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No periods logged yet",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item { Spacer(modifier = Modifier.height(8.dp)) }

                // Get all flow logs sorted by date (include spotting in ranges)
                val flowLogs = uiState.logs
                    .filter { it.flow != null }
                    .map { log -> log.copy(date = DateUtils.getStartOfDay(log.date)) }
                    .distinctBy { it.date }
                    .sortedBy { it.date }
                    .toList()

                // Group only consecutive days together (no gap = same period)
                val periodClusters = mutableListOf<List<DailyLog>>()
                val singleDayEntries = mutableListOf<List<DailyLog>>()
                if (flowLogs.isNotEmpty()) {
                    var currentCluster = mutableListOf(flowLogs.first())
                    for (i in 1 until flowLogs.size) {
                        val prev = flowLogs[i - 1]
                        val curr = flowLogs[i]
                        val prevCal = java.util.Calendar.getInstance().apply { timeInMillis = prev.date }
                        val currCal = java.util.Calendar.getInstance().apply { timeInMillis = curr.date }
                        val prevDayOfYear = prevCal.get(java.util.Calendar.DAY_OF_YEAR) + (prevCal.get(java.util.Calendar.YEAR) * 365)
                        val currDayOfYear = currCal.get(java.util.Calendar.DAY_OF_YEAR) + (currCal.get(java.util.Calendar.YEAR) * 365)
                        val daysDiff = currDayOfYear - prevDayOfYear
                        if (daysDiff == 1) {
                            currentCluster.add(curr)
                        } else {
                            if (currentCluster.size == 1) {
                                singleDayEntries.add(currentCluster.toList())
                            } else {
                                periodClusters.add(currentCluster.toList())
                            }
                            currentCluster = mutableListOf(curr)
                        }
                    }
                    if (currentCluster.isNotEmpty()) {
                        if (currentCluster.size == 1) {
                            singleDayEntries.add(currentCluster.toList())
                        } else {
                            periodClusters.add(currentCluster.toList())
                        }
                    }
                }

                val allEntries = (periodClusters + singleDayEntries).sortedByDescending { it.firstOrNull()?.date ?: 0L }

                // Collect all dates that have flow already shown in period clusters
                val clusteredDates = allEntries.flatMap { it.map { log -> log.date } }.toSet()

                // Show period clusters as combined entries (already sorted by date ascending in flowLogs)
                items(allEntries) { cluster ->
                    val startDate = cluster.firstOrNull()?.date ?: 0L
                    val endDate = cluster.lastOrNull()?.date ?: startDate
                    if (compactMode) {
                        CompactPeriodItem(
                            startDate = startDate,
                            endDate = endDate,
                            logs = cluster,
                            selectedFields = uiState.selectedFields
                        )
                    } else {
                        HistoryPeriodItem(
                            startDate = startDate,
                            endDate = endDate,
                            logs = cluster,
                            selectedFields = uiState.selectedFields
                        )
                    }
                }

                // Show logs without flow or standalone logs (only dates not already in period clusters)
                val standaloneLogs = uiState.logs.filter { it.flow == null || it.flow == "SPOTTING" }
                    .filter { it.date !in clusteredDates }
                items(standaloneLogs.sortedByDescending { it.date }) { log ->
                    if (compactMode) {
                        CompactLogItem(
                            log = log,
                            selectedFields = uiState.selectedFields
                        )
                    } else {
                        DailyLogItem(
                            log = log,
                            selectedFields = uiState.selectedFields
                        )
                    }
                }
                item { Spacer(modifier = Modifier.height(80.dp)) }
            }
        }
    }

    if (showFieldSettings) {
        HistoryFieldSettingsDialog(
            selectedFields = uiState.selectedFields,
            onDismiss = { showFieldSettings = false },
            onSave = { fields ->
                viewModel.updateFields(fields)
                showFieldSettings = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HistoryPeriodItem(
    startDate: Long,
    endDate: Long,
    logs: List<DailyLog>,
    selectedFields: Set<String>
) {
    val duration = ((endDate - startDate) / 86400000L).toInt() + 1
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "${DateUtils.formatDate(startDate)} - ${DateUtils.formatDate(endDate)}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "$duration days",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )

            if (logs.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Divider()
                Spacer(modifier = Modifier.height(8.dp))
                val fieldItems = buildList {
                    if ("flow" in selectedFields) add("flow" to logs.firstOrNull { it.flow != null }?.flow)
                    if ("bloodColor" in selectedFields) add("bloodColor" to logs.firstOrNull { it.bloodColor != null }?.bloodColor)
                    if ("consistency" in selectedFields) add("consistency" to logs.firstOrNull { it.consistency != null }?.consistency)
                    if ("mood" in selectedFields) add("mood" to logs.firstOrNull { it.mood != null }?.mood)
                    if ("energy" in selectedFields) add("energy" to logs.firstOrNull { it.energy != null }?.energy)
                    if ("pain" in selectedFields) add("pain" to logs.firstOrNull { it.pain != null }?.pain)
                    if ("sleep" in selectedFields) add("sleep" to logs.firstOrNull { it.sleep != null }?.sleep)
                    if ("cravings" in selectedFields) add("cravings" to logs.firstOrNull { it.cravings != null }?.cravings)
                    if ("symptoms" in selectedFields) add("symptoms" to logs.firstOrNull { it.symptoms != null }?.symptoms)
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    fieldItems.forEach { (field, value) ->
                        Column {
                            Text(
                                text = field.replaceFirstChar { it.uppercase() },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                            Text(
                                text = value ?: "-",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HistoryItem(
    period: PeriodEntry,
    logs: List<DailyLog>,
    selectedFields: Set<String>,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "${DateUtils.formatDate(period.startDate)} - ${period.endDate?.let { DateUtils.formatDate(it) } ?: "Ongoing"}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium
            )
            if (period.duration > 0) {
                Text(
                    text = "${period.duration} days",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }

            if (logs.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Divider()
                Spacer(modifier = Modifier.height(8.dp))
                val fieldItems = buildList {
                    if ("flow" in selectedFields) add("flow" to logs.firstOrNull { it.flow != null }?.flow)
                    if ("bloodColor" in selectedFields) add("bloodColor" to logs.firstOrNull { it.bloodColor != null }?.bloodColor)
                    if ("consistency" in selectedFields) add("consistency" to logs.firstOrNull { it.consistency != null }?.consistency)
                    if ("mood" in selectedFields) add("mood" to logs.firstOrNull { it.mood != null }?.mood)
                    if ("energy" in selectedFields) add("energy" to logs.firstOrNull { it.energy != null }?.energy)
                    if ("pain" in selectedFields) add("pain" to logs.firstOrNull { it.pain != null }?.pain)
                    if ("sleep" in selectedFields) add("sleep" to logs.firstOrNull { it.sleep != null }?.sleep)
                    if ("cravings" in selectedFields) add("cravings" to logs.firstOrNull { it.cravings != null }?.cravings)
                    if ("symptoms" in selectedFields) add("symptoms" to logs.firstOrNull { it.symptoms != null }?.symptoms)
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    fieldItems.forEach { (field, value) ->
                        Column {
                            Text(
                                text = field.replaceFirstChar { it.uppercase() },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                            Text(
                                text = value ?: "-",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyLogItem(
    log: DailyLog,
    selectedFields: Set<String>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = DateUtils.formatDate(log.date),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium
            )
            
            if ("flow" in selectedFields && log.flow != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Flow: ${log.flow}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
            
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(top = 8.dp)
            ) {
                if ("bloodColor" in selectedFields && log.bloodColor != null) {
                    item {
                        Column {
                            Text("Blood", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                            Text(log.bloodColor, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                if ("consistency" in selectedFields && log.consistency != null) {
                    item {
                        Column {
                            Text("Consistency", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                            Text(log.consistency, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                if ("mood" in selectedFields && log.mood != null) {
                    item {
                        Column {
                            Text("Mood", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                            Text(log.mood, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                if ("energy" in selectedFields && log.energy != null) {
                    item {
                        Column {
                            Text("Energy", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                            Text(log.energy, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                if ("pain" in selectedFields && log.pain != null) {
                    item {
                        Column {
                            Text("Pain", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                            Text(log.pain, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                if ("sleep" in selectedFields && log.sleep != null) {
                    item {
                        Column {
                            Text("Sleep", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                            Text(log.sleep, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                if ("cravings" in selectedFields && log.cravings != null) {
                    item {
                        Column {
                            Text("Cravings", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                            Text(log.cravings, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                if ("symptoms" in selectedFields && log.symptoms != null) {
                    item {
                        Column {
                            Text("Symptoms", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                            Text(log.symptoms, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryFieldSettingsDialog(
    selectedFields: Set<String>,
    onDismiss: () -> Unit,
    onSave: (Set<String>) -> Unit
) {
    var tempFields by remember { mutableStateOf(selectedFields) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("History Fields") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState())
            ) {
                Text("Select fields to show in history", style = MaterialTheme.typography.bodySmall)
                Spacer(modifier = Modifier.height(12.dp))
                allHistoryFields.forEach { field ->
                    val isChecked = field in tempFields
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                tempFields = if (isChecked) {
                                    tempFields - field
                                } else {
                                    tempFields + field
                                }
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = isChecked,
                            onCheckedChange = { checked ->
                                tempFields = if (checked) tempFields + field else tempFields - field
                            }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(field.replaceFirstChar { it.uppercase() })
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(tempFields) }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun CompactPeriodItem(
    startDate: Long,
    endDate: Long,
    logs: List<DailyLog>,
    selectedFields: Set<String>
) {
    val duration = ((endDate - startDate) / 86400000L).toInt() + 1
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${DateUtils.formatDate(startDate)} - ${DateUtils.formatDate(endDate)}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "$duration days",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                logs.firstOrNull { it.flow != null }?.flow?.let { flow ->
                    Text(
                        text = flow,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                logs.firstOrNull { it.mood != null }?.mood?.let { mood ->
                    Text(
                        text = mood,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactLogItem(
    log: DailyLog,
    selectedFields: Set<String>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = DateUtils.formatDate(log.date),
                style = MaterialTheme.typography.bodySmall
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                log.flow?.let {
                    Text(text = it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
                log.mood?.let {
                    Text(text = it, style = MaterialTheme.typography.labelSmall)
                }
                log.energy?.let {
                    Text(text = it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                }
            }
        }
    }
}
