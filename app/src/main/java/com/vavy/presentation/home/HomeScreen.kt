package com.vavy.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vavy.presentation.components.CycleStatusCard
import com.vavy.presentation.components.QuickLogSheet
import com.vavy.presentation.components.StatsRow
import com.vavy.util.DateUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToSettings: () -> Unit,
    onNavigateToLogEntry: (Long) -> Unit,
    viewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory(
        VavyApp.periodRepository,
        VavyApp.dailyLogRepository,
        VavyApp.calculateCycleUseCase,
        VavyApp.predictPeriodUseCase,
        VavyApp.settingsDataStore
    ))
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()
    val userName by VavyApp.settingsDataStore.userName.collectAsState(initial = "")

    val greeting = if (userName.isNotBlank()) {
        "Hi, $userName!"
    } else {
        "Hi!"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = greeting,
                        style = MaterialTheme.typography.titleMedium
                    )
                },
                actions = {
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.showLogSheet() },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Quick Log")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Main Cycle Status Card
            CycleStatusCard(
                cycleData = uiState.cycleData,
                prediction = uiState.prediction
            )

            // Stats Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                StatsRow(
                    averageCycle = uiState.cycleData.averageCycleLength,
                    averageDuration = uiState.cycleData.averagePeriodDuration,
                    modifier = Modifier.padding(16.dp)
                )
            }

            // Recent Periods Summary
            if (uiState.recentPeriods.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Recent Cycles",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        uiState.recentPeriods.forEach { period ->
                            val cycleLength = period.duration
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${DateUtils.formatDate(period.startDate)} - ${period.endDate?.let { DateUtils.formatDate(it) } ?: "Ongoing"}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = if (cycleLength > 0) "$cycleLength days" else "—",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }
                        }
                    }
                }
            }

Spacer(modifier = Modifier.height(80.dp))
        }
    }

    // Quick Log Sheet
    if (uiState.showLogSheet) {
        QuickLogSheet(
            date = System.currentTimeMillis(),
            existingLog = null,
            onSave = { viewModel.saveLog(it) },
            onDismiss = { viewModel.hideLogSheet() },
            onClear = { viewModel.deleteLog(System.currentTimeMillis()) }
        )
    }
}

object VavyApp {
    lateinit var periodRepository: com.vavy.domain.repository.PeriodRepository
    lateinit var dailyLogRepository: com.vavy.domain.repository.DailyLogRepository
    lateinit var reminderRepository: com.vavy.domain.repository.ReminderRepository
    lateinit var calculateCycleUseCase: com.vavy.domain.usecase.CalculateCycleUseCase
    lateinit var predictPeriodUseCase: com.vavy.domain.usecase.PredictPeriodUseCase
    lateinit var generateInsightsUseCase: com.vavy.domain.usecase.GenerateInsightsUseCase
    lateinit var settingsDataStore: com.vavy.data.datastore.SettingsDataStore
    var exportCallback: ((List<com.vavy.data.local.entity.PeriodEntry>, List<com.vavy.data.local.entity.DailyLog>, Set<String>) -> Unit)? = null
}
