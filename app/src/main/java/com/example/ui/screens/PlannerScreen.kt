package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.PomodoroSession
import com.example.data.model.TimetableSlot
import com.example.ui.viewmodel.AcademicViewModel
import com.example.ui.viewmodel.AppScreen
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun BlueprintBackground(modifier: Modifier = Modifier) {
    // Elegant mechanical drafting / engineering paper style background
    Canvas(modifier = modifier.fillMaxSize().background(Color(0xFFEBF2FA))) {
        val strokeColor = Color(0xFF003F88).copy(alpha = 0.05f)
        val majorStrokeColor = Color(0xFF003F88).copy(alpha = 0.08f)
        val width = size.width
        val height = size.height
        val gridSpacing = 30.dp.toPx()

        // Horizontal and Vertical Grid Lines
        var x = 0f
        var index = 0
        while (x < width) {
            val color = if (index % 5 == 0) majorStrokeColor else strokeColor
            val stroke = if (index % 5 == 0) 1.5f else 0.7f
            drawLine(color = color, start = Offset(x, 0f), end = Offset(x, height), strokeWidth = stroke)
            x += gridSpacing
            index++
        }

        var y = 0f
        index = 0
        while (y < height) {
            val color = if (index % 5 == 0) majorStrokeColor else strokeColor
            val stroke = if (index % 5 == 0) 1.5f else 0.7f
            drawLine(color = color, start = Offset(0f, y), end = Offset(width, y), strokeWidth = stroke)
            y += gridSpacing
            index++
        }

        // Concentric Drafting Circles in corner
        drawCircle(
            color = Color(0xFF003F88).copy(alpha = 0.03f),
            radius = 180.dp.toPx(),
            center = Offset(width * 0.9f, height * 0.1f),
            style = Stroke(width = 1f)
        )
        drawCircle(
            color = Color(0xFF003F88).copy(alpha = 0.02f),
            radius = 240.dp.toPx(),
            center = Offset(width * 0.9f, height * 0.1f),
            style = Stroke(width = 1f)
        )

        // Mathematical coordinate labels (subtle)
        drawLine(
            color = Color(0xFF003F88).copy(alpha = 0.1f),
            start = Offset(20.dp.toPx(), height - 20.dp.toPx()),
            end = Offset(120.dp.toPx(), height - 20.dp.toPx()),
            strokeWidth = 2f
        )
        drawLine(
            color = Color(0xFF003F88).copy(alpha = 0.1f),
            start = Offset(20.dp.toPx(), height - 20.dp.toPx()),
            end = Offset(20.dp.toPx(), height - 120.dp.toPx()),
            strokeWidth = 2f
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlannerScreen(
    viewModel: AcademicViewModel,
    modifier: Modifier = Modifier
) {
    val slots by viewModel.timetableSlots.collectAsState()
    val sessions by viewModel.pomodoroSessions.collectAsState()
    val profile by viewModel.userProfile.collectAsState()

    var selectedDayTab by remember { mutableStateOf("Monday") }
    val daysOfWeek = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")

    var showAddDialog by remember { mutableStateOf(false) }
    var slotToEdit by remember { mutableStateOf<TimetableSlot?>(null) }
    var showImportSuccessBanner by remember { mutableStateOf(false) }

    // Statistics for Pomodoro
    val totalFocusMinutes = sessions.filter { !it.isBreak && it.isCompleted }.sumOf { it.durationMinutes }
    val totalBreakMinutes = sessions.filter { it.isBreak && it.isCompleted }.sumOf { it.durationMinutes }
    val totalCompletedSessions = sessions.count { it.isCompleted && !it.isBreak }
    val totalAbortedSessions = sessions.count { !it.isCompleted }

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        BlueprintBackground()

        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Screen Top Header with back button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { viewModel.navigateTo(AppScreen.Home) },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.8f))
                        .testTag("planner_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to Dashboard"
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "Weekly Time-Blocked Planner",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF001D35)
                        )
                    )
                    Text(
                        text = "Schedule custom academic blocks and inspect your focus duration",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF44474E)
                    )
                }
            }

            // Days of the week scrollable horizontal tabs
            ScrollableTabRow(
                selectedTabIndex = daysOfWeek.indexOf(selectedDayTab),
                containerColor = Color.Transparent,
                edgePadding = 16.dp,
                divider = {},
                indicator = { tabPositions ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(0.dp) // Invisible indicator, handled in Tab styling
                    )
                }
            ) {
                daysOfWeek.forEach { day ->
                    val isSelected = selectedDayTab == day
                    Tab(
                        selected = isSelected,
                        onClick = { selectedDayTab = day },
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                        text = {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)
                                    )
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = day,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Success feedback banner
                if (showImportSuccessBanner) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.CheckCircle, "Success", tint = Color(0xFF2E7D32))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "Timetable Reloaded",
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1B5E20)
                                    )
                                    Text(
                                        "Syllabus classes for your branch have been successfully pre-populated.",
                                        fontSize = 11.sp,
                                        color = Color(0xFF2E7D32)
                                    )
                                }
                                IconButton(onClick = { showImportSuccessBanner = false }) {
                                    Icon(Icons.Default.Close, "Dismiss", tint = Color(0xFF2E7D32))
                                }
                            }
                        }
                    }
                }

                // 1. Time-blocked slots for selected day
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "$selectedDayTab Schedule",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFF001D35)
                        )

                        Button(
                            onClick = { showAddDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier.testTag("add_slot_button")
                        ) {
                            Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add Slot", fontSize = 12.sp)
                        }
                    }
                }

                val daySlots = slots.filter { it.dayOfWeek.equals(selectedDayTab, ignoreCase = true) }

                if (daySlots.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .padding(32.dp)
                                    .fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.EventNote,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier.size(48.dp)
                                )
                                Text(
                                    "No blocks scheduled for this day",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color(0xFF44474E)
                                )
                                Text(
                                    "Click the button above to manually schedule classes or self-study slots, or load your branch's standard syllabus timetable below.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF44474E).copy(alpha = 0.8f),
                                    lineHeight = 16.sp,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )
                            }
                        }
                    }
                } else {
                    items(daySlots) { slot ->
                        TimeBlockCard(
                            slot = slot,
                            onEdit = { slotToEdit = slot },
                            onDelete = { viewModel.deleteTimetableSlot(slot) }
                        )
                    }
                }

                // 2. Timetable Import Bento Box
                item {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(Color(0xFF0D47A1).copy(alpha = 0.1f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.CloudDownload, null, tint = Color(0xFF0D47A1))
                                }
                                Column {
                                    Text(
                                        "Import Syllabus Timetable",
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF0D47A1)
                                    )
                                    Text(
                                        "Reset current slots and load template for ${profile?.branch ?: "CSE/IT"}",
                                        fontSize = 10.sp,
                                        color = Color(0xFF1565C0)
                                    )
                                }
                            }

                            Text(
                                "Instantly load the standard curriculum schedule containing pre-configured core classes, labs, and default self-study blocks optimized for your academic progress.",
                                fontSize = 11.sp,
                                lineHeight = 15.sp,
                                color = Color(0xFF1565C0).copy(alpha = 0.9f)
                            )

                            Button(
                                onClick = {
                                    viewModel.updateProfileFields(
                                        profile?.name ?: "Student",
                                        profile?.college ?: "University",
                                        profile?.branch ?: "CSE/IT",
                                        profile?.year ?: 3
                                    )
                                    showImportSuccessBanner = true
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D47A1)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("import_timetable_button")
                            ) {
                                Icon(Icons.Default.Refresh, null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Populate Branch Schedule", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // 3. Dedicated Pomodoro session history view
                item {
                    Text(
                        text = "Focus Timer Session Logs",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF001D35)
                    )
                }

                item {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Dashboard Metrics
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Focused Time", fontSize = 10.sp, color = Color(0xFF44474E))
                                    Text("${totalFocusMinutes} mins", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Break Spent", fontSize = 10.sp, color = Color(0xFF44474E))
                                    Text("${totalBreakMinutes} mins", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = Color(0xFF4CAF50))
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Completed", fontSize = 10.sp, color = Color(0xFF44474E))
                                    Text("$totalCompletedSessions logs", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = Color(0xFF004977))
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Aborted", fontSize = 10.sp, color = Color(0xFF44474E))
                                    Text("$totalAbortedSessions logs", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = MaterialTheme.colorScheme.error)
                                }
                            }

                            Divider(color = Color(0xFFE1E2EC))

                            // List of logged sessions
                            if (sessions.isEmpty()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Default.History, null, tint = Color(0xFF44474E).copy(alpha = 0.4f), modifier = Modifier.size(28.dp))
                                    Text("No sessions recorded yet", fontSize = 11.sp, color = Color(0xFF44474E))
                                }
                            } else {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    sessions.take(10).forEach { session ->
                                        SessionRowItem(session = session)
                                    }
                                    if (sessions.size > 10) {
                                        Text(
                                            "Showing latest 10 of ${sessions.size} focus logs",
                                            fontSize = 9.sp,
                                            color = Color(0xFF44474E),
                                            modifier = Modifier.align(Alignment.CenterHorizontally)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))

                                    TextButton(
                                        onClick = { viewModel.clearPomodoroSessions() },
                                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                        modifier = Modifier.align(Alignment.End)
                                    ) {
                                        Icon(Icons.Default.DeleteSweep, null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Reset focus history", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }

    // Add Timetable Slot dialog
    if (showAddDialog) {
        TimetableSlotDialog(
            day = selectedDayTab,
            slot = null,
            onDismiss = { showAddDialog = false },
            onConfirm = { time, sub, type ->
                viewModel.addTimetableSlot(selectedDayTab, time, sub, type)
                showAddDialog = false
            }
        )
    }

    // Edit Timetable Slot dialog
    if (slotToEdit != null) {
        TimetableSlotDialog(
            day = slotToEdit!!.dayOfWeek,
            slot = slotToEdit,
            onDismiss = { slotToEdit = null },
            onConfirm = { time, sub, type ->
                // Delete previous and write updated
                viewModel.deleteTimetableSlot(slotToEdit!!)
                viewModel.addTimetableSlot(slotToEdit!!.dayOfWeek, time, sub, type)
                slotToEdit = null
            }
        )
    }
}

@Composable
fun TimeBlockCard(
    slot: TimetableSlot,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val containerColor = when (slot.slotType) {
        "Class" -> Color(0xFFD1E4FF) // Soft pastel blue
        "Self-Study" -> Color(0xFFFFDBCB) // Soft pastel peach
        else -> Color(0xFFE8DEF8) // Soft lavender
    }
    val contentColor = when (slot.slotType) {
        "Class" -> Color(0xFF001D35)
        "Self-Study" -> Color(0xFF3B0B00)
        else -> Color(0xFF21005D)
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(contentColor.copy(alpha = 0.1f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when (slot.slotType) {
                            "Class" -> Icons.Default.School
                            "Self-Study" -> Icons.Default.MenuBook
                            else -> Icons.Default.Coffee
                        },
                        contentDescription = null,
                        tint = contentColor
                    )
                }

                Column {
                    Text(
                        text = slot.subject,
                        fontWeight = FontWeight.Bold,
                        color = contentColor,
                        fontSize = 15.sp
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Schedule, null, tint = contentColor.copy(alpha = 0.6f), modifier = Modifier.size(12.dp))
                        Text(
                            text = slot.timeRange,
                            fontSize = 11.sp,
                            color = contentColor.copy(alpha = 0.7f)
                        )
                        Text(
                            text = "•  ${slot.slotType}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = contentColor.copy(alpha = 0.6f)
                        )
                    }
                }
            }

            Row {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, "Edit", tint = contentColor.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, "Delete", tint = contentColor.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
fun SessionRowItem(session: PomodoroSession) {
    val sdf = remember { SimpleDateFormat("hh:mm a, dd MMM", Locale.getDefault()) }
    val formattedTime = sdf.format(Date(session.timestamp))

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (session.isBreak) Icons.Default.Coffee else Icons.Default.Timer,
                contentDescription = null,
                tint = if (session.isBreak) Color(0xFF4CAF50) else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Column {
                Text(
                    text = if (session.isBreak) "Break Block" else "Focus Block",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = formattedTime,
                    fontSize = 9.sp,
                    color = Color(0xFF44474E).copy(alpha = 0.7f)
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${session.durationMinutes} min",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(
                        if (session.isCompleted) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                    )
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = if (session.isCompleted) "Finished" else "Skipped",
                    fontSize = 8.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (session.isCompleted) Color(0xFF2E7D32) else Color(0xFFC62828)
                )
            }
        }
    }
}

@Composable
fun TimetableSlotDialog(
    day: String,
    slot: TimetableSlot?,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String) -> Unit
) {
    var subject by remember { mutableStateOf(slot?.subject ?: "") }
    var timeRange by remember { mutableStateOf(slot?.timeRange ?: "09:00 AM - 10:00 AM") }
    var slotType by remember { mutableStateOf(slot?.slotType ?: "Class") }

    val slotTypes = listOf("Class", "Self-Study", "Break")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = if (slot == null) "Schedule new slot for $day" else "Edit $day block",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )

                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text("Subject or Slot Title") },
                    placeholder = { Text("e.g. Strength of Materials") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("slot_subject_input")
                )

                OutlinedTextField(
                    value = timeRange,
                    onValueChange = { timeRange = it },
                    label = { Text("Time Slot") },
                    placeholder = { Text("e.g. 10:15 AM - 11:15 AM") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("slot_timerange_input")
                )

                Text(
                    text = "Slot Classification Type",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    slotTypes.forEach { type ->
                        val selected = slotType == type
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .clickable { slotType = type }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = type,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (subject.isNotBlank()) {
                                onConfirm(timeRange, subject, slotType)
                            }
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Save Slot")
                    }
                }
            }
        }
    }
}
