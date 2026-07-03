package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.TaskItem
import com.example.data.model.TimetableSlot
import com.example.ui.viewmodel.AcademicViewModel
import com.example.ui.viewmodel.AppScreen
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: AcademicViewModel,
    modifier: Modifier = Modifier
) {
    val profile by viewModel.userProfile.collectAsState()
    val slots by viewModel.timetableSlots.collectAsState()
    val tasks by viewModel.tasks.collectAsState()
    val attendanceList by viewModel.attendanceRecords.collectAsState()

    val secondsLeft by viewModel.pomodoroSecondsLeft.collectAsState()
    val isTimerRunning by viewModel.pomodoroIsRunning.collectAsState()
    val isBreakMode by viewModel.pomodoroIsBreak.collectAsState()

    var showAddTaskDialog by remember { mutableStateOf(false) }
    var showAddSlotDialog by remember { mutableStateOf(false) }

    val todayName = remember {
        SimpleDateFormat("EEEE", Locale.getDefault()).format(Date())
    }
    val todayDateFormatted = remember {
        SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date())
    }

    // Calculations for Bento elements
    val totalAttended = attendanceList.sumOf { it.attended }
    val totalClasses = attendanceList.sumOf { it.total }
    val overallPct = if (totalClasses > 0) (totalAttended.toFloat() / totalClasses * 100).toInt() else 82

    val todaySlots = slots.filter { it.dayOfWeek.equals(todayName, ignoreCase = true) }
    // Get the upcoming/first class slot for the Next Class Bento priority card
    val upcomingSlot = todaySlots.firstOrNull()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF7F9FC)) // BentoBg
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Status Bar / Header Item
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${profile?.branch ?: "CSE/IT"} • Year ${profile?.year ?: 3}".uppercase(),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            color = Color(0xFF44474E)
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Hello, ${profile?.name ?: "Student"}! 👋",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF001D35),
                            fontSize = 22.sp
                        )
                    )
                }

                // Profile Avatar Indicator (Design White border, shadow, person icon)
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFD1E4FF))
                        .border(2.dp, Color.White, CircleShape)
                        .clickable { viewModel.navigateTo(AppScreen.Profile) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Profile",
                        tint = Color(0xFF004977),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        // 2. Main Priority Bento Card: Next Class (col-span-2)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFD1E4FF)),
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.navigateTo(AppScreen.Planner) }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Badge / Pill
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color(0xFF004977))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = if (upcomingSlot != null) "In 12 Minutes" else "Planner Priority",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        }

                        // Add Slot Action Trigger (replaces more_vert icon from design)
                        IconButton(
                            onClick = { showAddSlotDialog = true },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddCircle,
                                contentDescription = "Add Timetable",
                                tint = Color(0xFF004977)
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = upcomingSlot?.subject ?: "Operating Systems",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF001D35),
                                fontSize = 24.sp
                            )
                        )
                        Text(
                            text = if (upcomingSlot != null) "${upcomingSlot.slotType} • Prof. Sharma" else "Lecture Hall 402 • Prof. Sharma",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF004977).copy(alpha = 0.8f)
                            )
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = "Time",
                            tint = Color(0xFF004977),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = upcomingSlot?.timeRange ?: "10:30 AM - 11:45 AM",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF004977)
                            )
                        )
                    }
                }
            }
        }

        // 3. Row of Streak & Attendance Trackers
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Streak Cell
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFDBCB)),
                    shape = RoundedCornerShape(28.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(140.dp)
                        .clickable { viewModel.performDailyCheckIn() }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(text = "🔥", fontSize = 32.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${profile?.studyStreak ?: 14} Days",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF341100),
                                fontSize = 18.sp
                            )
                        )
                        Text(
                            text = "Study Streak",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF341100).copy(alpha = 0.6f),
                                letterSpacing = 0.5.sp
                            )
                        )
                    }
                }

                // Attendance Cell
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE1E2EC)),
                    shape = RoundedCornerShape(28.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(140.dp)
                        .clickable { viewModel.navigateTo(AppScreen.Tracker) }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(52.dp)
                        ) {
                            CircularProgressIndicator(
                                progress = (overallPct.toFloat() / 100f).coerceIn(0f, 1f),
                                strokeWidth = 5.dp,
                                color = Color(0xFF44474E),
                                trackColor = Color(0xFFC5C6D0),
                                modifier = Modifier.fillMaxSize()
                            )
                            Text(
                                text = "$overallPct%",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF1B1B1F),
                                    fontSize = 11.sp
                                )
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Attendance",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF44474E),
                                letterSpacing = 0.5.sp
                            )
                        )
                    }
                }
            }
        }

        // 4. Row of CSE Academic Hub & Tasks/To-Do
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Academic Hub Cell
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFDEE1FF)),
                    shape = RoundedCornerShape(28.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(190.dp)
                        .clickable {
                            viewModel.setAcademicTab(0)
                            viewModel.navigateTo(AppScreen.Academics)
                        }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            // Icon inside white box
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Computer,
                                    contentDescription = "Hub",
                                    tint = Color(0xFF4259A7),
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "${profile?.branch ?: "CSE"} Hub",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFF141B3C)
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Lab Manuals, Notes & Sheets",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = Color(0xFF4259A7),
                                        fontSize = 10.sp,
                                        lineHeight = 12.sp
                                    ),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Button(
                            onClick = {
                                viewModel.setAcademicTab(0)
                                viewModel.navigateTo(AppScreen.Academics)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4259A7)),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(32.dp)
                        ) {
                            Text(
                                text = "Open Hub",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Tasks / To-Do Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(28.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(190.dp)
                        .border(1.dp, Color(0xFFC5C6D0), RoundedCornerShape(28.dp))
                        .clickable { showAddTaskDialog = true }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "To-Do",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF44474E),
                                    letterSpacing = 1.sp
                                )
                            )
                            Icon(
                                imageVector = Icons.Default.PlaylistAdd,
                                contentDescription = "Add Task",
                                tint = Color(0xFF44474E),
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        val pendingTasks = tasks.filter { !it.isCompleted }.take(3)
                        if (pendingTasks.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "All caught up! 🎉",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF44474E).copy(alpha = 0.7f)
                                )
                            }
                        } else {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                pendingTasks.forEach { task ->
                                    val isOverdue = task.dueDate < System.currentTimeMillis()
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(12.dp)
                                                .border(
                                                    width = if (isOverdue) 2.dp else 1.dp,
                                                    color = if (isOverdue) Color(0xFFBA1A1A) else Color(0xFF44474E),
                                                    shape = RoundedCornerShape(3.dp)
                                                )
                                                .background(
                                                    if (isOverdue) Color(0xFFBA1A1A).copy(alpha = 0.1f) else Color.Transparent
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (isOverdue) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(6.dp)
                                                        .background(Color(0xFFBA1A1A), RoundedCornerShape(1.dp))
                                                )
                                            }
                                        }

                                        Text(
                                            text = task.title + if (isOverdue) " ⚠️" else "",
                                            fontSize = 11.sp,
                                            fontWeight = if (isOverdue) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isOverdue) Color(0xFFBA1A1A) else Color(0xFF1B1B1F),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. AI Study Buddy (Value Prop Card) (col-span-2)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1C1E)),
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        viewModel.setAcademicTab(2) // Jump directly to Gemini chatbot
                        viewModel.navigateTo(AppScreen.Academics)
                    }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        // Psychology brain icon with a gradient background
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(Color(0xFFA8C7FF), Color(0xFFD1E4FF))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.SmartToy,
                                contentDescription = "AI",
                                tint = Color(0xFF003158),
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Column {
                            Text(
                                text = "Ask Gemini Buddy",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    fontSize = 14.sp
                                )
                            )
                            Text(
                                text = "Summarize your notes & generate tests instantly",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = Color(0xFFA8C7FF),
                                    fontSize = 10.sp
                                )
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.Default.KeyboardArrowRight,
                        contentDescription = "Navigate",
                        tint = Color.White.copy(alpha = 0.6f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // 6. Pomodoro Focus Timer Bento Cell
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isBreakMode) Color(0xFFE2F0D9) else Color(0xFFFFF2CC)
                ),
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        if (isBreakMode) Color(0xFFC5E0B4) else Color(0xFFF8CBAD),
                        RoundedCornerShape(28.dp)
                    )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (isBreakMode) Icons.Default.SelfImprovement else Icons.Default.Timer,
                                contentDescription = "Timer Mode",
                                tint = if (isBreakMode) Color(0xFF385723) else Color(0xFF7F6000),
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (isBreakMode) "Break Time!" else "Focus Session",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isBreakMode) Color(0xFF385723) else Color(0xFF7F6000)
                                )
                            )
                        }

                        Text(
                            text = "View Logs ↗",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (isBreakMode) Color(0xFF385723) else Color(0xFF7F6000),
                                fontWeight = FontWeight.Bold,
                                textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline
                            ),
                            modifier = Modifier
                                .clickable { viewModel.navigateTo(AppScreen.Planner) }
                                .padding(4.dp)
                        )
                    }

                    // Large Digital Timer Display
                    val minutes = secondsLeft / 60
                    val seconds = secondsLeft % 60
                    val timeString = String.format("%02d:%02d", minutes, seconds)

                    Text(
                        text = timeString,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 2.sp,
                            color = if (isBreakMode) Color(0xFF385723) else Color(0xFF7F6000),
                            fontSize = 48.sp
                        ),
                        modifier = Modifier.padding(vertical = 4.dp)
                    )

                    // Progress Slider/Bar Indicator
                    val maxProgress = if (isBreakMode) 5 * 60 else 25 * 60
                    val progressFraction = (maxProgress - secondsLeft).toFloat() / maxProgress
                    LinearProgressIndicator(
                        progress = progressFraction.coerceIn(0f, 1f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = if (isBreakMode) Color(0xFF385723) else Color(0xFF7F6000),
                        trackColor = (if (isBreakMode) Color(0xFF385723) else Color(0xFF7F6000)).copy(alpha = 0.2f)
                    )

                    // Action Controls
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { viewModel.togglePomodoro() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isBreakMode) Color(0xFF385723) else Color(0xFF7F6000)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("pomodoro_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (isTimerRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (isTimerRunning) "Pause" else "Start",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isTimerRunning) "Pause" else "Start Session",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        IconButton(
                            onClick = { viewModel.resetPomodoro() },
                            modifier = Modifier
                                .size(40.dp)
                                .background(Color.White, CircleShape)
                                .border(1.dp, Color(0xFFC5C6D0), CircleShape)
                                .testTag("pomodoro_reset_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Reset Timer",
                                tint = Color(0xFF1B1B1F),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // 7. Today's Detailed Schedule List Header
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Today's Schedule",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF001D35)
                        )
                    )
                    Text(
                        text = "$todayName • $todayDateFormatted",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF44474E)
                    )
                }

                IconButton(
                    onClick = { showAddSlotDialog = true },
                    modifier = Modifier.background(Color(0xFFD1E4FF), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Timetable Slot",
                        tint = Color(0xFF004977)
                    )
                }
            }
        }

        // Display Schedule Slots
        if (todaySlots.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC5C6D0))
                ) {
                    Column(
                        modifier = Modifier
                            .padding(20.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = null,
                            tint = Color(0xFF44474E).copy(alpha = 0.5f),
                            modifier = Modifier.size(32.dp)
                        )
                        Text(
                            text = "No classes scheduled for today!",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFF44474E)
                        )
                        Text(
                            text = "Add custom study or class blocks to build your timetable.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF44474E).copy(alpha = 0.7f)
                        )
                    }
                }
            }
        } else {
            items(todaySlots) { slot ->
                TimetableSlotItem(
                    slot = slot,
                    onDeleteClick = { viewModel.deleteTimetableSlot(slot) }
                )
            }
        }

        // 8. Tasks Section Header
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Pending Submissions & Tasks",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF001D35)
                        )
                    )
                    val pendingCount = tasks.count { !it.isCompleted }
                    Text(
                        text = "$pendingCount pending deliverables",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF44474E)
                    )
                }

                IconButton(
                    onClick = { showAddTaskDialog = true },
                    modifier = Modifier.background(Color(0xFFD1E4FF), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.PlaylistAdd,
                        contentDescription = "Add Task",
                        tint = Color(0xFF004977)
                    )
                }
            }
        }

        // Display Tasks List
        if (tasks.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC5C6D0))
                ) {
                    Column(
                        modifier = Modifier
                            .padding(20.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Task,
                            contentDescription = null,
                            tint = Color(0xFF44474E).copy(alpha = 0.5f),
                            modifier = Modifier.size(32.dp)
                        )
                        Text(
                            text = "All caught up!",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFF44474E)
                        )
                        Text(
                            text = "Create tasks for assignments, projects, exam preparation or labs.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF44474E).copy(alpha = 0.7f)
                        )
                    }
                }
            }
        } else {
            items(tasks) { task ->
                TaskItemCard(
                    task = task,
                    onToggleComplete = { viewModel.toggleTaskCompletion(task) },
                    onDeleteClick = { viewModel.deleteTask(task) }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // Dialogs
    if (showAddTaskDialog) {
        AddTaskDialog(
            onDismiss = { showAddTaskDialog = false },
            onConfirm = { title, priority, subject, daysOffset ->
                val dueDate = System.currentTimeMillis() + (daysOffset * 24 * 60 * 60 * 1000L)
                viewModel.addTask(title, priority, subject, dueDate)
                showAddTaskDialog = false
            }
        )
    }

    if (showAddSlotDialog) {
        AddSlotDialog(
            defaultDay = todayName,
            onDismiss = { showAddSlotDialog = false },
            onConfirm = { day, time, subject, type ->
                viewModel.addTimetableSlot(day, time, subject, type)
                showAddSlotDialog = false
            }
        )
    }
}

@Composable
fun TimetableSlotItem(
    slot: TimetableSlot,
    onDeleteClick: () -> Unit
) {
    val color = when (slot.slotType) {
        "Class" -> Color(0xFFD1E4FF)
        "Self-Study" -> Color(0xFFDEE1FF)
        "Break" -> Color(0xFFE1E2EC)
        else -> Color(0xFFE1E2EC)
    }

    val textColor = when (slot.slotType) {
        "Class" -> Color(0xFF001D35)
        "Self-Study" -> Color(0xFF141B3C)
        "Break" -> Color(0xFF44474E)
        else -> Color(0xFF44474E)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = color),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(textColor.copy(alpha = 0.15f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when (slot.slotType) {
                            "Class" -> Icons.Default.MenuBook
                            "Self-Study" -> Icons.Default.Computer
                            "Break" -> Icons.Default.Coffee
                            else -> Icons.Default.Schedule
                        },
                        contentDescription = slot.slotType,
                        tint = textColor
                    )
                }

                Column {
                    Text(
                        text = slot.subject,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = textColor
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccessTime,
                            contentDescription = null,
                            modifier = Modifier.size(12.dp),
                            tint = textColor.copy(alpha = 0.8f)
                        )
                        Text(
                            text = slot.timeRange,
                            style = MaterialTheme.typography.bodySmall,
                            color = textColor.copy(alpha = 0.8f)
                        )
                    }
                }
            }

            IconButton(onClick = onDeleteClick) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "Delete block",
                    tint = textColor.copy(alpha = 0.7f)
                )
            }
        }
    }
}

@Composable
fun TaskItemCard(
    task: TaskItem,
    onToggleComplete: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val tagColor = when (task.priority) {
        "Exam prep" -> Color(0xFFBA1A1A)
        "Assignment" -> Color(0xFF004977)
        "Lab" -> Color(0xFF4CAF50)
        "Project" -> Color(0xFF9C27B0)
        else -> Color(0xFF004977)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (task.isCompleted) Color.White.copy(alpha = 0.6f) else Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (task.isCompleted) 0.dp else 1.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC5C6D0))
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Checkbox(
                    checked = task.isCompleted,
                    onCheckedChange = { onToggleComplete() }
                )

                Column {
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                            textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                        ),
                        color = if (task.isCompleted) Color(0xFF44474E).copy(alpha = 0.5f) else Color(0xFF1B1B1F),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Priority Badge
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(tagColor.copy(alpha = 0.15f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = task.priority,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = tagColor
                            )
                        }

                        Text(
                            text = task.subject,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF44474E),
                            fontSize = 11.sp
                        )

                        // Countdown
                        val daysRemaining = ((task.dueDate - System.currentTimeMillis()) / (24 * 60 * 60 * 1000L)).toInt()
                        val text = when {
                            task.isCompleted -> "Done"
                            daysRemaining < 0 -> "Overdue"
                            daysRemaining == 0 -> "Due Today"
                            daysRemaining == 1 -> "1 day left"
                            else -> "$daysRemaining days left"
                        }
                        val col = when {
                            task.isCompleted -> Color(0xFF44474E).copy(alpha = 0.5f)
                            daysRemaining <= 1 -> Color(0xFFBA1A1A)
                            else -> Color(0xFF44474E)
                        }

                        Text(
                            text = text,
                            style = MaterialTheme.typography.bodySmall,
                            color = col,
                            fontSize = 11.sp,
                            fontWeight = if (daysRemaining <= 1 && !task.isCompleted) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }

            IconButton(onClick = onDeleteClick) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "Delete task",
                    tint = Color(0xFFBA1A1A).copy(alpha = 0.7f)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, Int) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf("Assignment") }
    var subject by remember { mutableStateOf("") }
    var daysOffset by remember { mutableStateOf(3) } // default 3 days to complete

    val priorities = listOf("Assignment", "Lab", "Exam prep", "Project")
    var priorityExpanded by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Create Task / Deadline",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold)
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Task Title") },
                    placeholder = { Text("e.g. Write BFS code") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text("Subject") },
                    placeholder = { Text("e.g. Data Structures") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // Priority Select
                ExposedDropdownMenuBox(
                    expanded = priorityExpanded,
                    onExpandedChange = { priorityExpanded = it }
                ) {
                    OutlinedTextField(
                        value = priority,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Priority Tag") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = priorityExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = priorityExpanded,
                        onDismissRequest = { priorityExpanded = false }
                    ) {
                        priorities.forEach { p ->
                            DropdownMenuItem(
                                text = { Text(p) },
                                onClick = {
                                    priority = p
                                    priorityExpanded = false
                                }
                            )
                        }
                    }
                }

                // Days Offset Slider
                Column {
                    Text(
                        text = "Due In: $daysOffset Days",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Slider(
                        value = daysOffset.toFloat(),
                        onValueChange = { daysOffset = it.toInt() },
                        valueRange = 1f..14f,
                        steps = 12
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (title.isNotBlank() && subject.isNotBlank()) {
                                onConfirm(title.trim(), priority, subject.trim(), daysOffset)
                            }
                        },
                        enabled = title.isNotBlank() && subject.isNotBlank(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Save")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddSlotDialog(
    defaultDay: String,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String) -> Unit
) {
    var day by remember { mutableStateOf(defaultDay) }
    var time by remember { mutableStateOf("09:00 AM - 10:00 AM") }
    var subject by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("Class") }

    val days = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday")
    val types = listOf("Class", "Self-Study", "Break")

    var dayExpanded by remember { mutableStateOf(false) }
    var typeExpanded by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Add Schedule Block",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold)
                )

                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text("Subject/Block Name") },
                    placeholder = { Text("e.g. Design Lab / Lunch") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = time,
                    onValueChange = { time = it },
                    label = { Text("Time Slot") },
                    placeholder = { Text("e.g. 10:00 AM - 11:30 AM") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Day dropdown
                    ExposedDropdownMenuBox(
                        expanded = dayExpanded,
                        onExpandedChange = { dayExpanded = it },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = day,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Day") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dayExpanded) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = dayExpanded,
                            onDismissRequest = { dayExpanded = false }
                        ) {
                            days.forEach { d ->
                                DropdownMenuItem(
                                    text = { Text(d) },
                                    onClick = {
                                        day = d
                                        dayExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Type dropdown
                    ExposedDropdownMenuBox(
                        expanded = typeExpanded,
                        onExpandedChange = { typeExpanded = it },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = type,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Slot Type") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeExpanded) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = typeExpanded,
                            onDismissRequest = { typeExpanded = false }
                        ) {
                            types.forEach { t ->
                                DropdownMenuItem(
                                    text = { Text(t) },
                                    onClick = {
                                        type = t
                                        typeExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (subject.isNotBlank() && time.isNotBlank()) {
                                onConfirm(day, time.trim(), subject.trim(), type)
                            }
                        },
                        enabled = subject.isNotBlank() && time.isNotBlank(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Add")
                    }
                }
            }
        }
    }
}
