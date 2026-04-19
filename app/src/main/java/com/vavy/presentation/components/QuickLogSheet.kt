package com.vavy.presentation.components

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
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vavy.data.local.entity.DailyLog
import com.vavy.util.DateUtils
import java.text.SimpleDateFormat
import java.util.*

enum class FlowType(val displayName: String, val drops: Int) {
    SPOTTING("Spotting", 1),
    LIGHT("Light", 1),
    MEDIUM("Medium", 2),
    HEAVY("Heavy", 3),
    VERY_HEAVY("Very Heavy", 3)
}

enum class BloodColor(val displayName: String, val colorValue: Long) {
    RED("Fresh Red", 0xFFEF5350L),
    PINK("Pink", 0xFFF48FB1L),
    BROWN("Brown", 0xFF8D6E63L),
    BLACK("Dark/Black", 0xFF424242L)
}

enum class FlowConsistency(val displayName: String) {
    WATERY("Watery"),
    THIN("Thin"),
    NORMAL("Normal"),
    THICK("Thick"),
    CLOTTY("Clotty")
}

enum class MoodType(val emoji: String, val displayName: String) {
    GREAT("😀", "Great"),
    GOOD("🙂", "Good"),
    NEUTRAL("😐", "Neutral"),
    LOW("😔", "Low"),
    IRRITABLE("😡", "Irritable"),
    EMOTIONAL("😭", "Emotional")
}

enum class PainLevel(val displayName: String) {
    NONE("None"),
    MILD("Mild"),
    MEDIUM("Medium"),
    STRONG("Strong"),
    SEVERE("Severe")
}

enum class CravingsType(val emoji: String, val displayName: String) {
    CHOCOLATE("🍫", "Chocolate"),
    SALTY("🍟", "Salty"),
    SWEET("🍰", "Sweet"),
    JUNK("🍕", "Junk"),
    FRESH("🍉", "Fresh"),
    NONE("🚫", "None")
}

enum class EnergyLevel(val displayName: String) {
    HIGH("High"),
    MEDIUM("Medium"),
    LOW("Low"),
    EXHAUSTED("Exhausted")
}

enum class SleepQuality(val displayName: String) {
    GREAT("Great"),
    OKAY("Okay"),
    POOR("Poor"),
    INSOMNIA("Insomnia")
}

val defaultSymptomList = listOf("Headache", "Bloating", "Nausea", "Brain fog", "Fatigue", "Stress", "Anxiety")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickLogSheet(
    date: Long,
    existingLog: DailyLog?,
    onSave: (DailyLog) -> Unit,
    onDismiss: () -> Unit,
    onClear: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var selectedDate by remember { mutableStateOf(existingLog?.date ?: date) }
    var showDatePicker by remember { mutableStateOf(false) }
    var selectedFlow by remember { mutableStateOf(existingLog?.flow) }
    var selectedBloodColor by remember { mutableStateOf(existingLog?.bloodColor) }
    var selectedConsistency by remember { mutableStateOf(existingLog?.consistency) }
    var selectedMood by remember { mutableStateOf(existingLog?.mood) }
    var selectedPain by remember { mutableStateOf(existingLog?.pain) }
    var selectedCravings by remember { mutableStateOf(existingLog?.cravings) }
    var selectedEnergy by remember { mutableStateOf(existingLog?.energy) }
    var selectedSleep by remember { mutableStateOf(existingLog?.sleep) }
    var selectedSymptoms by remember {
        mutableStateOf(existingLog?.symptoms?.split(",")?.filter { it.isNotBlank() }?.toSet() ?: emptySet())
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = "Quick Log",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Date selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { showDatePicker = true }
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.DateRange,
                    contentDescription = "Select date",
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Date",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Text(
                        text = DateUtils.formatFullDate(selectedDate),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LogSection(title = "Flow") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(FlowType.entries) { flow ->
                        FlowChip(
                            flow = flow,
                            selected = selectedFlow == flow.name,
                            onClick = { selectedFlow = if (selectedFlow == flow.name) null else flow.name }
                        )
                    }
                }
            }

            LogSection(title = "Blood Color") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(BloodColor.entries) { color ->
                        BloodColorChip(
                            bloodColor = color,
                            selected = selectedBloodColor == color.name,
                            onClick = { selectedBloodColor = if (selectedBloodColor == color.name) null else color.name }
                        )
                    }
                }
            }

            LogSection(title = "Consistency") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(FlowConsistency.entries) { cons ->
                        SelectableChip(
                            text = cons.displayName,
                            selected = selectedConsistency == cons.name,
                            onClick = { selectedConsistency = if (selectedConsistency == cons.name) null else cons.name }
                        )
                    }
                }
            }

            LogSection(title = "Mood") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(MoodType.entries) { mood ->
                        MoodChip(
                            mood = mood,
                            selected = selectedMood == mood.name,
                            onClick = { selectedMood = if (selectedMood == mood.name) null else mood.name }
                        )
                    }
                }
            }

            LogSection(title = "Pain") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(PainLevel.entries) { pain ->
                        SelectableChip(
                            text = pain.displayName,
                            selected = selectedPain == pain.name,
                            onClick = { selectedPain = if (selectedPain == pain.name) null else pain.name }
                        )
                    }
                }
            }

            LogSection(title = "Cravings") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(CravingsType.entries) { craving ->
                        CravingsChip(
                            craving = craving,
                            selected = selectedCravings == craving.name,
                            onClick = { selectedCravings = if (selectedCravings == craving.name) null else craving.name }
                        )
                    }
                }
            }

            LogSection(title = "Energy") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(EnergyLevel.entries) { energy ->
                        SelectableChip(
                            text = energy.displayName,
                            selected = selectedEnergy == energy.name,
                            onClick = { selectedEnergy = if (selectedEnergy == energy.name) null else energy.name }
                        )
                    }
                }
            }

            LogSection(title = "Sleep") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(SleepQuality.entries) { sleep ->
                        SelectableChip(
                            text = sleep.displayName,
                            selected = selectedSleep == sleep.name,
                            onClick = { selectedSleep = if (selectedSleep == sleep.name) null else sleep.name }
                        )
                    }
                }
            }

            LogSection(title = "Symptoms") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(defaultSymptomList) { symptom ->
                        SelectableChip(
                            text = symptom,
                            selected = symptom in selectedSymptoms,
                            onClick = {
                                selectedSymptoms = if (symptom in selectedSymptoms) {
                                    selectedSymptoms - symptom
                                } else {
                                    selectedSymptoms + symptom
                                }
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            val isValid = selectedFlow != null && selectedBloodColor != null && selectedConsistency != null

            if (!isValid) {
                val missing = buildList {
                    if (selectedFlow == null) add("Flow")
                    if (selectedBloodColor == null) add("Blood Color")
                    if (selectedConsistency == null) add("Consistency")
                }.joinToString(", ")

                Text(
                    text = "Required: $missing",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            Button(
                onClick = {
                    if (selectedFlow != null && selectedBloodColor != null && selectedConsistency != null) {
                        val log = DailyLog(
                            id = existingLog?.id ?: 0,
                            date = DateUtils.getStartOfDay(selectedDate),
                            flow = selectedFlow,
                            bloodColor = selectedBloodColor,
                            consistency = selectedConsistency,
                            mood = selectedMood,
                            pain = selectedPain,
                            cravings = selectedCravings,
                            energy = selectedEnergy,
                            sleep = selectedSleep,
                            symptoms = if (selectedSymptoms.isNotEmpty()) selectedSymptoms.joinToString(",") else null
                        )
                        onSave(log)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Save", fontWeight = FontWeight.Medium)
            }

            if (onClear != null) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onClear,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Clear", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDate
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { selectedDate = it }
                    showDatePicker = false
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun LogSection(title: String, content: @Composable () -> Unit) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
        )
        Spacer(modifier = Modifier.height(8.dp))
        content()
    }
}

@Composable
private fun FlowChip(flow: FlowType, selected: Boolean, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .then(
                if (selected) Modifier.background(MaterialTheme.colorScheme.primaryContainer)
                else Modifier.border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            )
            .clickable(onClick = onClick)
            .padding(12.dp)
    ) {
        Row {
            repeat(flow.drops) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (selected) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.5f))
                )
                if (it < flow.drops - 1) Spacer(modifier = Modifier.width(4.dp))
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = flow.displayName,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun MoodChip(mood: MoodType, selected: Boolean, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .then(
                if (selected) Modifier.background(MaterialTheme.colorScheme.primaryContainer)
                else Modifier.border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            )
            .clickable(onClick = onClick)
            .padding(12.dp)
    ) {
        Text(text = mood.emoji, fontSize = 24.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = mood.displayName,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun CravingsChip(craving: CravingsType, selected: Boolean, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .then(
                if (selected) Modifier.background(MaterialTheme.colorScheme.primaryContainer)
                else Modifier.border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            )
            .clickable(onClick = onClick)
            .padding(12.dp)
    ) {
        Text(text = craving.emoji, fontSize = 24.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = craving.displayName,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun SelectableChip(text: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        border = if (!selected) ButtonDefaults.outlinedButtonBorder else null,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        )
    }
}

@Composable
private fun BloodColorChip(bloodColor: BloodColor, selected: Boolean, onClick: () -> Unit) {
    val chipColor = Color(bloodColor.colorValue)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .then(
                if (selected) Modifier.background(MaterialTheme.colorScheme.primaryContainer)
                else Modifier.border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            )
            .clickable(onClick = onClick)
            .padding(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(chipColor)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = bloodColor.displayName,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
        )
    }
}