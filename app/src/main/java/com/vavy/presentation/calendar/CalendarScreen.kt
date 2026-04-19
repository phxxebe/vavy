package com.vavy.presentation.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vavy.data.local.entity.DailyLog
import com.vavy.data.local.entity.PeriodEntry
import com.vavy.presentation.home.VavyApp
import kotlinx.coroutines.flow.first
import com.vavy.util.DateUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    onNavigateToLogEntry: (Long, DailyLog?) -> Unit,
    onNavigateToPeriodEdit: (Long) -> Unit
) {
    val viewModel: CalendarViewModel = viewModel(factory = CalendarViewModel.Factory(
        VavyApp.periodRepository,
        VavyApp.dailyLogRepository,
        VavyApp.predictPeriodUseCase,
        VavyApp.settingsDataStore
    ))
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Calendar") },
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
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.previousMonth() }) {
                    Icon(Icons.Default.ChevronLeft, contentDescription = "Previous")
                }
                Text(
                    text = DateUtils.formatMonthYear(uiState.currentMonth),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                IconButton(onClick = { viewModel.nextMonth() }) {
                    Icon(Icons.Default.ChevronRight, contentDescription = "Next")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat").forEach { day ->
                    Text(
                        text = day,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(7),
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(uiState.calendarDays) { day ->
                    CalendarDayCell(
                        day = day,
                        isToday = day?.let { DateUtils.isToday(it) } ?: false,
                        isPeriodDay = day?.let { isPeriodDay(it, uiState.periods, uiState.logs, uiState.spottingAsPeriod) } ?: false,
                        isPredictedDay = day?.let { isPredictedDay(it, uiState.predictionStart, uiState.predictionEnd) } ?: false,
                        existingLog = day?.let { findLog(it, uiState.logs, uiState.spottingAsPeriod) },
                        onClick = { day?.let {
                            onNavigateToLogEntry(it, findLog(it, uiState.logs, uiState.spottingAsPeriod))
                        } }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                val periodColor = MaterialTheme.colorScheme.primary
                val predictedColor = MaterialTheme.colorScheme.primaryContainer
                LegendItem(color = periodColor, label = "Period")
                LegendItem(color = predictedColor, label = "Predicted")
            }
        }
    }
}

@Composable
private fun CalendarDayCell(
    day: Long?,
    isToday: Boolean,
    isPeriodDay: Boolean,
    isPredictedDay: Boolean,
    existingLog: DailyLog?,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(8.dp))
            .then(
                when {
                    isPeriodDay -> Modifier.background(MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                    isPredictedDay -> Modifier.background(MaterialTheme.colorScheme.primaryContainer)
                    else -> Modifier
                }
            )
            .then(
                if (isToday) Modifier.border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(8.dp))
                else Modifier
            )
            .clickable(enabled = day != null, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (day != null) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = DateUtils.formatDay(day),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal
                )
                existingLog?.flow?.let { flow ->
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                }
            }
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = label, style = MaterialTheme.typography.labelSmall)
    }
}

private fun isPeriodDay(day: Long, periods: List<PeriodEntry>, logs: List<DailyLog>, spottingAsPeriod: Boolean): Boolean {
    val normalizedDay = DateUtils.getStartOfDay(day)
    val isInPeriod = periods.any { period ->
        val start = DateUtils.getStartOfDay(period.startDate)
        val end = period.endDate?.let { DateUtils.getStartOfDay(it) }
        normalizedDay >= start && (end == null || normalizedDay <= end)
    }
    val hasFlow = logs.any { log ->
        DateUtils.getStartOfDay(log.date) == normalizedDay &&
        log.flow != null && (log.flow != "SPOTTING" || spottingAsPeriod)
    }
    return isInPeriod || hasFlow
}

private fun isPredictedDay(day: Long, start: Long?, end: Long?): Boolean {
    return start != null && end != null && day in start..end
}

private fun findLog(day: Long, logs: List<DailyLog>, spottingAsPeriod: Boolean): DailyLog? {
    val normalizedDay = DateUtils.getStartOfDay(day)
    return logs.find { log ->
        DateUtils.getStartOfDay(log.date) == normalizedDay &&
        (log.flow != "SPOTTING" || spottingAsPeriod)
    }
}

private fun hasLog(day: Long, logs: List<DailyLog>): Boolean {
    return logs.any { DateUtils.isSameDay(it.date, day) }
}