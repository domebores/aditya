package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.AttendanceRecord
import com.example.data.model.GradeRecord
import com.example.data.model.SyllabusTopic
import com.example.data.model.TaskItem
import com.example.ui.viewmodel.AcademicViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackerScreen(
    viewModel: AcademicViewModel,
    modifier: Modifier = Modifier
) {
    val attendanceList by viewModel.attendanceRecords.collectAsState()
    val gradesList by viewModel.gradeRecords.collectAsState()
    val tasksList by viewModel.tasks.collectAsState()
    val syllabusList by viewModel.syllabusTopics.collectAsState()
    val profile by viewModel.userProfile.collectAsState()

    var activeSubTab by remember { mutableStateOf(0) } // 0 = Attendance, 1 = Exams & Deadlines, 2 = CGPA & Grades

    var showAddSubjectDialog by remember { mutableStateOf(false) }
    var showAddGradeDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF7F9FC))
    ) {
        // Tab row switcher
        TabRow(
            selectedTabIndex = activeSubTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            Tab(
                selected = activeSubTab == 0,
                onClick = { activeSubTab = 0 },
                text = { Text("Attendance", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.Fingerprint, contentDescription = null, modifier = Modifier.size(20.dp)) }
            )
            Tab(
                selected = activeSubTab == 1,
                onClick = { activeSubTab = 1 },
                text = { Text("Exams & Tasks", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.AssignmentTurnedIn, contentDescription = null, modifier = Modifier.size(20.dp)) }
            )
            Tab(
                selected = activeSubTab == 2,
                onClick = { activeSubTab = 2 },
                text = { Text("CGPA & Grades", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.Leaderboard, contentDescription = null, modifier = Modifier.size(20.dp)) }
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (activeSubTab) {
                0 -> AttendanceTabContent(
                    attendanceList = attendanceList,
                    threshold = profile?.attendanceThreshold ?: 75,
                    onThresholdChange = { viewModel.updateAttendanceThreshold(it) },
                    onAddClick = { showAddSubjectDialog = true },
                    onPresentClick = { rec -> viewModel.logAttendance(rec, true) },
                    onAbsentClick = { rec -> viewModel.logAttendance(rec, false) },
                    onDeleteClick = { rec -> viewModel.deleteAttendanceRecord(rec) }
                )
                1 -> ExamsAndSyllabusTabContent(
                    tasks = tasksList,
                    syllabus = syllabusList,
                    onTaskToggle = { viewModel.toggleTaskCompletion(it) },
                    onSyllabusStatusToggle = { id, status -> viewModel.updateSyllabusTopic(id, status) }
                )
                2 -> CgpaTabContent(
                    gradesList = gradesList,
                    onAddClick = { showAddGradeDialog = true },
                    onDeleteClick = { rec -> viewModel.deleteGradeRecord(rec) }
                )
            }
        }
    }

    if (showAddSubjectDialog) {
        AddSubjectDialog(
            onDismiss = { showAddSubjectDialog = false },
            onConfirm = { subName ->
                viewModel.addAttendanceSubject(subName)
                showAddSubjectDialog = false
            }
        )
    }

    if (showAddGradeDialog) {
        AddGradeDialog(
            onDismiss = { showAddGradeDialog = false },
            onConfirm = { sem, sub, grade, pts, creds ->
                viewModel.addGradeRecord(sem, sub, grade, pts, creds)
                showAddGradeDialog = false
            }
        )
    }
}

@Composable
fun AttendanceTabContent(
    attendanceList: List<AttendanceRecord>,
    threshold: Int,
    onThresholdChange: (Int) -> Unit,
    onAddClick: () -> Unit,
    onPresentClick: (AttendanceRecord) -> Unit,
    onAbsentClick: (AttendanceRecord) -> Unit,
    onDeleteClick: (AttendanceRecord) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Class Attendance Logger",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF001D35)
                    )
                    Text(
                        text = "Log classes attended per subject to monitor eligibility.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF44474E)
                    )
                }

                Button(
                    onClick = onAddClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.testTag("add_attendance_subject_btn")
                ) {
                    Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Class", fontSize = 12.sp)
                }
            }
        }

        // Configurable Attendance Threshold Bento Box
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.SettingsSuggest, null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(16.dp))
                            }
                            Column {
                                Text("Min Attendance Level", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("Dynamic alert trigger", fontSize = 10.sp, color = Color(0xFF44474E))
                            }
                        }
                        Text(
                            text = "$threshold%",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Slider(
                        value = threshold.toFloat(),
                        onValueChange = { onThresholdChange(it.toInt()) },
                        valueRange = 50f..95f,
                        steps = 8,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    Text(
                        "Subjects falling below $threshold% will trigger immediate warnings on your home screen and lists.",
                        fontSize = 10.sp,
                        color = Color(0xFF44474E).copy(alpha = 0.8f)
                    )
                }
            }
        }

        // Subjects list
        if (attendanceList.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f))
                ) {
                    Column(
                        modifier = Modifier
                            .padding(32.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Event,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = "No courses currently tracked",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFF44474E)
                        )
                        Text(
                            text = "Tap 'Add Class' to begin recording and planning your attendance quotas.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF44474E).copy(alpha = 0.7f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(attendanceList) { record ->
                val pct = if (record.total > 0) {
                    (record.attended.toFloat() / record.total * 100).toInt()
                } else {
                    100
                }

                val isDanger = pct < threshold
                val cardColor = if (isDanger) Color(0xFFFFEBEE) else MaterialTheme.colorScheme.surface
                val strokeColor = if (isDanger) Color(0xFFEF9A9A) else Color(0xFFE1E2EC)

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(cardColor),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = cardColor),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(18.dp)
                            .fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = record.subject,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (isDanger) Color(0xFF3B0000) else Color(0xFF001D35),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Classes Recorded: ${record.attended} / ${record.total}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF44474E)
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "$pct%",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = if (isDanger) Color(0xFFD32F2F) else Color(0xFF2E7D32)
                                )
                            }
                        }

                        // Progress Bar Indicator
                        LinearProgressIndicator(
                            progress = if (record.total > 0) record.attended.toFloat() / record.total else 1f,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp)
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = if (isDanger) Color(0xFFD32F2F) else Color(0xFF2E7D32),
                            trackColor = (if (isDanger) Color(0xFFD32F2F) else Color(0xFF2E7D32)).copy(alpha = 0.15f)
                        )

                        if (isDanger) {
                            Text(
                                text = "⚠️ Below $threshold% threshold! Next classes are vital to restore eligibility.",
                                color = Color(0xFFC62828),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onPresentClick(record) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Default.Check, null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Attended", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = { onAbsentClick(record) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Default.Close, null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Missed", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            IconButton(onClick = { onDeleteClick(record) }) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = "Delete course tracking",
                                    tint = Color(0xFFC62828)
                                )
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

@Composable
fun ExamsAndSyllabusTabContent(
    tasks: List<TaskItem>,
    syllabus: List<SyllabusTopic>,
    onTaskToggle: (TaskItem) -> Unit,
    onSyllabusStatusToggle: (Int, String) -> Unit
) {
    // Keep track of expanded subjects in syllabus progress
    val expandedSubjects = remember { mutableStateMapOf<String, Boolean>() }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Column {
                Text(
                    text = "Upcoming Exams & Deliverables",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFF001D35)
                )
                Text(
                    text = "Countdown tracker and deadlines for exam papers, homeworks, and labs.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF44474E)
                )
            }
        }

        // Countdowns
        val pendingExams = tasks.filter { !it.isCompleted }
        if (pendingExams.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f))
                ) {
                    Column(
                        modifier = Modifier
                            .padding(24.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.Assignment, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                        Text("No upcoming deliverable deadlines!", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        } else {
            items(pendingExams) { task ->
                val timeDiff = task.dueDate - System.currentTimeMillis()
                val daysRemaining = (timeDiff / 86400000).toInt()

                val countdownText = when {
                    daysRemaining == 0 -> "Due Today! 🔥"
                    daysRemaining == 1 -> "Tomorrow! ⚠️"
                    daysRemaining > 1 -> "$daysRemaining days left"
                    else -> "Overdue by ${-daysRemaining} days!"
                }

                val colorCode = when {
                    daysRemaining <= 1 -> Color(0xFFC62828) // High alert
                    daysRemaining <= 4 -> Color(0xFFE65100) // Medium alert
                    else -> MaterialTheme.colorScheme.primary // Relaxed
                }

                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Checkbox(
                                checked = task.isCompleted,
                                onCheckedChange = { onTaskToggle(task) },
                                modifier = Modifier.testTag("deadline_checkbox_${task.id}")
                            )

                            Column {
                                Text(
                                    text = task.title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = Color(0xFF001D35)
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(colorCode.copy(alpha = 0.12f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(task.priority, fontWeight = FontWeight.Bold, fontSize = 9.sp, color = colorCode)
                                    }
                                    Text(task.subject, fontSize = 11.sp, color = Color(0xFF44474E))
                                }
                            }
                        }

                        Text(
                            text = countdownText,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                            color = colorCode
                        )
                    }
                }
            }
        }

        // Syllabus section header
        item {
            Column {
                Text(
                    text = "Syllabus Completion Tracker",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFF001D35)
                )
                Text(
                    text = "Checklist and status toggle per-subject topics.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF44474E)
                )
            }
        }

        // Syllabus grouped by Subject
        if (syllabus.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No curriculum loaded. Complete your profile onboarding to load branch syllabus.")
                    }
                }
            }
        } else {
            val grouped = syllabus.groupBy { it.subject }
            grouped.forEach { (subject, topics) ->
                val total = topics.size
                val completed = topics.count { it.status == "Completed" }
                val progressFraction = if (total > 0) completed.toFloat() / total else 0f
                val isExpanded = expandedSubjects[subject] ?: true

                item {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            // Subject Header details
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { expandedSubjects[subject] = !isExpanded },
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = subject,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 16.sp,
                                        color = Color(0xFF001D35)
                                    )
                                    Text(
                                        text = "$completed of $total topics finished (${(progressFraction * 100).toInt()}%)",
                                        fontSize = 11.sp,
                                        color = Color(0xFF44474E)
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    CircularProgressIndicator(
                                        progress = progressFraction,
                                        modifier = Modifier.size(24.dp),
                                        strokeWidth = 3.dp,
                                        color = MaterialTheme.colorScheme.primary,
                                        trackColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)
                                    )
                                    Icon(
                                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                        contentDescription = null
                                    )
                                }
                            }

                            AnimatedVisibility(
                                visible = isExpanded,
                                enter = expandVertically(),
                                exit = shrinkVertically()
                            ) {
                                Column(
                                    modifier = Modifier.padding(top = 16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    topics.forEach { topic ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(Color(0xFFF7F9FC))
                                                .padding(horizontal = 12.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = topic.topicName,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color(0xFF1B1B1F),
                                                modifier = Modifier.weight(1f)
                                            )

                                            // 3-state toggle pills
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                val states = listOf("Pending", "In-Progress", "Completed")
                                                states.forEach { status ->
                                                    val active = topic.status == status
                                                    val color = when (status) {
                                                        "Completed" -> Color(0xFF2E7D32)
                                                        "In-Progress" -> Color(0xFFE65100)
                                                        else -> Color(0xFF44474E)
                                                    }

                                                    Box(
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(8.dp))
                                                            .background(
                                                                if (active) color else Color.Transparent
                                                            )
                                                            .clickable { onSyllabusStatusToggle(topic.id, status) }
                                                            .padding(horizontal = 8.dp, vertical = 4.dp),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = status,
                                                            fontSize = 9.sp,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            color = if (active) Color.White else color.copy(alpha = 0.7f)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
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

@Composable
fun CgpaTabContent(
    gradesList: List<GradeRecord>,
    onAddClick: () -> Unit,
    onDeleteClick: (GradeRecord) -> Unit
) {
    val totalPointsEarned = gradesList.sumOf { it.gradePoints * it.credits }
    val totalCredits = gradesList.sumOf { it.credits }
    val cgpaValue = if (totalCredits > 0) totalPointsEarned / totalCredits else 0.0

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "CGPA & Grades Calculator",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF001D35)
                    )
                    Text(
                        text = "Manage semester grades to track Cumulative Grade Point Average.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF44474E)
                    )
                }

                Button(
                    onClick = onAddClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.testTag("add_grade_subject_btn")
                ) {
                    Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Grade", fontSize = 12.sp)
                }
            }
        }

        // Large GPA visual circle bento grid block
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "CUMULATIVE GPA",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                    Text(
                        text = String.format("%.2f / 10.00", cgpaValue),
                        style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Black),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )

                    val statusMsg = when {
                        cgpaValue >= 9.0 -> "Stellar performance! Gold Medalist Track! 🏅"
                        cgpaValue >= 8.0 -> "Brilliant standing! Consistent High Merit! 🌟"
                        cgpaValue >= 7.0 -> "Good standing. Keep working upwards!"
                        cgpaValue > 0.0 -> "Need syllabus revisions to raise GPA!"
                        else -> "Enter course grades below to start tracking SGPA/CGPA stats."
                    }
                    Text(
                        text = statusMsg,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f)
                    )
                }
            }
        }

        // Semesters breakdown history
        item {
            Text(
                "Grades Transcript",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color(0xFF001D35)
            )
        }

        if (gradesList.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f))
                ) {
                    Column(
                        modifier = Modifier
                            .padding(32.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Leaderboard, null, tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f), modifier = Modifier.size(36.dp))
                        Text("No records currently logged", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Click 'Add Grade' to populate your past semester transcripts.", fontSize = 11.sp, color = Color(0xFF44474E), textAlign = TextAlign.Center)
                    }
                }
            }
        } else {
            // Group grades by semester
            val groupedGrades = gradesList.groupBy { it.semester }.toSortedMap()
            groupedGrades.forEach { (semester, semesterGrades) ->
                item {
                    val semPoints = semesterGrades.sumOf { it.gradePoints * it.credits }
                    val semCredits = semesterGrades.sumOf { it.credits }
                    val semGPA = if (semCredits > 0) semPoints / semCredits else 0.0

                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Semester $semester",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer)
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        "SGPA: ${String.format("%.2f", semGPA)}",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                semesterGrades.forEach { item ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color(0xFFF7F9FC))
                                            .padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .background(MaterialTheme.colorScheme.secondaryContainer, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = item.grade,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                                )
                                            }

                                            Column {
                                                Text(item.subject, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                Text("Credits: ${item.credits}  •  GPA Points: ${item.gradePoints}", fontSize = 10.sp, color = Color(0xFF44474E))
                                            }
                                        }

                                        IconButton(onClick = { onDeleteClick(item) }) {
                                            Icon(Icons.Default.DeleteOutline, null, tint = Color(0xFFC62828), modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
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

@Composable
fun AddSubjectDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var subjectName by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("Track New Subject Attendance", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))

                OutlinedTextField(
                    value = subjectName,
                    onValueChange = { subjectName = it },
                    label = { Text("Subject Name") },
                    placeholder = { Text("e.g. Operating Systems") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("add_subject_input_name")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (subjectName.isNotBlank()) {
                                onConfirm(subjectName)
                            }
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Add")
                    }
                }
            }
        }
    }
}

@Composable
fun AddGradeDialog(
    onDismiss: () -> Unit,
    onConfirm: (Int, String, String, Double, Int) -> Unit
) {
    var semester by remember { mutableStateOf("1") }
    var subject by remember { mutableStateOf("") }
    var grade by remember { mutableStateOf("A+") }
    var credits by remember { mutableStateOf("3") }

    val grades = listOf("A+", "A", "B+", "B", "C+", "C", "D", "F")
    val gradeToPoints = mapOf(
        "A+" to 10.0,
        "A" to 9.0,
        "B+" to 8.0,
        "B" to 7.0,
        "C+" to 6.0,
        "C" to 5.0,
        "D" to 4.0,
        "F" to 0.0
    )

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("Log Transcript Grade", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))

                OutlinedTextField(
                    value = semester,
                    onValueChange = { semester = it },
                    label = { Text("Semester (1-8)") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text("Subject Name") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = credits,
                    onValueChange = { credits = it },
                    label = { Text("Subject Credits") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Grade Awarded", fontWeight = FontWeight.Bold, fontSize = 12.sp)

                ScrollableTabRow(
                    selectedTabIndex = grades.indexOf(grade),
                    containerColor = Color.Transparent,
                    edgePadding = 0.dp,
                    divider = {},
                    indicator = {}
                ) {
                    grades.forEach { g ->
                        val active = grade == g
                        Tab(
                            selected = active,
                            onClick = { grade = g },
                            text = {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(g, fontWeight = FontWeight.Bold, color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val semInt = semester.toIntOrNull() ?: 1
                            val credInt = credits.toIntOrNull() ?: 3
                            val pts = gradeToPoints[grade] ?: 9.0
                            if (subject.isNotBlank()) {
                                onConfirm(semInt, subject, grade, pts, credInt)
                            }
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Log Course")
                    }
                }
            }
        }
    }
}
