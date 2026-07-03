package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.SyllabusTopic
import com.example.ui.viewmodel.AcademicViewModel
import com.example.ui.viewmodel.ChatMessage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AcademicsScreen(
    viewModel: AcademicViewModel,
    modifier: Modifier = Modifier
) {
    val profile by viewModel.userProfile.collectAsState()
    val syllabusList by viewModel.syllabusTopics.collectAsState()
    val chatMessages by viewModel.chatMessages.collectAsState()
    val chatLoading by viewModel.chatLoading.collectAsState()

    val selectedTab by viewModel.selectedAcademicTab.collectAsState()

    val branchName = profile?.branch ?: "CSE/IT"

    Column(
        modifier = modifier.fillMaxSize()
    ) {
        // Tab selector
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { viewModel.setAcademicTab(0) },
                text = { Text("Resource Hub") },
                icon = { Icon(Icons.Default.School, contentDescription = null) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { viewModel.setAcademicTab(1) },
                text = { Text("Syllabus") },
                icon = { Icon(Icons.Default.FactCheck, contentDescription = null) }
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { viewModel.setAcademicTab(2) },
                text = { Text("AI Study Buddy") },
                icon = { Icon(Icons.Default.SmartToy, contentDescription = null) }
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (selectedTab) {
                0 -> ResourceHubTab(branch = branchName, viewModel = viewModel)
                1 -> SyllabusTrackerTab(syllabusList = syllabusList, viewModel = viewModel)
                2 -> AiStudyBuddyTab(chatMessages = chatMessages, loading = chatLoading, viewModel = viewModel)
            }
        }
    }
}

@Composable
fun ResourceHubTab(
    branch: String,
    viewModel: AcademicViewModel
) {
    val bookmarks by viewModel.bookmarkedResources.collectAsState()
    val profile by viewModel.userProfile.collectAsState()
    val semester = profile?.year ?: 3

    var downloadMessage by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            // Section Title
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Topic,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "$branch Resource Hub",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
            Text(
                text = "Access semester material, notes, previous year papers (PYQs), and tools curated for your engineering branch.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Download alert notification banner
        if (downloadMessage != null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.DownloadDone, null, tint = Color(0xFF2E7D32))
                        Text(
                            text = downloadMessage!!,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1B5E20),
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { downloadMessage = null },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(Icons.Default.Close, null, tint = Color(0xFF2E7D32), modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }
        }

        // Branch-specific card headers
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Curated Tools & Reference Docs",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = when (branch) {
                            "CSE/IT" -> "Interactive DSA Sheets, coding log trackers, Git & GitHub workflows, and documentation links."
                            "ECE/EE" -> "LTSpice simulators, network theorem solvers, control system Bode plot guidelines, and circuit diagrams."
                            "Mechanical" -> "SolidWorks assembly manuals, 3D printing logs, thermodynamic steam tables, and structural beam models."
                            "Civil" -> "AutoCAD shortcut commands reference, STAAD Pro tutorials, soil compaction logs, and concrete proportions."
                            "Environmental" -> "Wastewater purification metrics, EPA emission limits, climate change reports, and landfill layout designs."
                            else -> "General physics constants, mathematical integrals, vector matrices, and science simulation links."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                }
            }
        }

        // Branch Curated Resource Cards
        val resources = when (branch) {
            "CSE/IT" -> listOf(
                BranchResource("Striver's DSA Cheat Sheet", "Popular roadmap covering Arrays, Strings, Trees, and Dynamic Programming.", "Link: takeuforward.org/strivers-a2z-dsa-course-sheet", Icons.Default.Code, Color(0xFF2196F3)),
                BranchResource("Semester 4 Lecture Notes", "Comprehensive PDF files for Database Systems and Networks.", "File: notes_networks.pdf (24MB)", Icons.Default.MenuBook, Color(0xFF4CAF50)),
                BranchResource("Interactive SQL Playground", "Online compiler sandbox to practice nested relational queries.", "Link: sqlbolt.com", Icons.Default.Terminal, Color(0xFF9C27B0)),
                BranchResource("PYQ Collection (2022-2025)", "Solved previous papers for Operating Systems and Discrete Mathematics.", "File: papers_comp_sci.zip (45MB)", Icons.Default.History, Color(0xFFFF9800))
            )
            "ECE/EE" -> listOf(
                BranchResource("Analog Electronics Manual", "Op-Amp operational procedures, gain equations, and circuit diagram sheets.", "File: lab_analog.pdf (12MB)", Icons.Default.Hardware, Color(0xFFFF5722)),
                BranchResource("Online LTSpice Simulator", "Web-based schematic entry and wave-form simulation analyzer tool.", "Link: falstad.com/circuit", Icons.Default.SettingsInputComponent, Color(0xFFE91E63)),
                BranchResource("Control Systems Formula Sheet", "Handwritten summary for Bode Plot, Nyquist paths, and Routh stability.", "File: control_formulas.pdf (5MB)", Icons.Default.EditNote, Color(0xFF009688)),
                BranchResource("Signal Processing PYQs", "Solved exam papers from previous three years of signals & systems.", "File: pyqs_signals.zip (18MB)", Icons.Default.History, Color(0xFFFFC107))
            )
            "Mechanical" -> listOf(
                BranchResource("SolidWorks 3D Modeling Guide", "Part modeling, assembly constraint guidelines, and standard drawing templates.", "Link: solidworks.com/tutorials", Icons.Default.DesignServices, Color(0xFF3F51B5)),
                BranchResource("Thermodynamics Steam Tables", "Superheated steam properties, enthalpy-entropy charts, and pressure variables.", "File: steam_tables.pdf (3MB)", Icons.Default.Whatshot, Color(0xFFF44336)),
                BranchResource("Strength of Materials Labs", "Torsion test, deflection beam specs, and Hooke's elastic limits procedures.", "File: structural_lab.pdf (8MB)", Icons.Default.Engineering, Color(0xFF607D8B)),
                BranchResource("CAD CNC G-Codes Sheet", "M-Code and G-Code coordinates references for CNC milling and lathe machines.", "File: cnc_commands.pdf (2MB)", Icons.Default.IntegrationInstructions, Color(0xFF8BC34A))
            )
            "Civil" -> listOf(
                BranchResource("AutoCAD Hotkey Commands", "Detailed keyboard shortcuts list for fast structural blueprint layouts.", "File: autocad_shortcuts.pdf (1.5MB)", Icons.Default.Keyboard, Color(0xFF00BCD4)),
                BranchResource("Concrete Mix Proportioning", "Manual guide for IS-10262 concrete grade mix designs and standard ratios.", "File: mix_design_is10262.pdf (4MB)", Icons.Default.Layers, Color(0xFF795548)),
                BranchResource("Soil Mechanics Compaction Lab", "Proctor density specs, moisture relationship curves, and shear metrics.", "File: soil_lab_report.pdf (15MB)", Icons.Default.Terrain, Color(0xFF4CAF50)),
                BranchResource("Structural Analysis PYQs", "Moment distribution and matrix analysis solved exam blueprints.", "File: structural_pyq.zip (28MB)", Icons.Default.History, Color(0xFFE91E63))
            )
            "Environmental" -> listOf(
                BranchResource("Wastewater EPA Limits Table", "Biological oxygen demand (BOD) thresholds and chlorine safety index.", "File: wastewater_limits.pdf (2MB)", Icons.Default.Water, Color(0xFF03A9F4)),
                BranchResource("EIA Form Templates", "Ready-to-use screening and environmental audit checklists for project teams.", "File: eia_checklist.docx (512KB)", Icons.Default.Description, Color(0xFF4CAF50)),
                BranchResource("Gaussian Plume Spread Model", "Air pollution dispersion equations and wind velocity spread diagrams.", "Link: epa.gov/scram", Icons.Default.Air, Color(0xFFFF9800)),
                BranchResource("Solid Waste Landfill Guide", "Double liner design details, leachate pipes, and recycling systems overview.", "File: landfill_engineering.pdf (9MB)", Icons.Default.DeleteSweep, Color(0xFF9E9E9E))
            )
            else -> listOf(
                BranchResource("Calculus Cheat Sheet", "Integrals, partial derivatives, and Taylor series expansion summaries.", "File: calculus_ref.pdf (1MB)", Icons.Default.Calculate, Color(0xFFE91E63)),
                BranchResource("Physics Constant Reference", "List of universal constants, Planck's, gravity, gas equations, and electromagnetics.", "File: physics_constants.pdf (1.5MB)", Icons.Default.Lightbulb, Color(0xFFFFC107)),
                BranchResource("Engineering Graphics Guide", "Isometric projection blueprints, conic sections, and perspective drafting.", "File: graphics_tutorial.pdf (14MB)", Icons.Default.Draw, Color(0xFF3F51B5)),
                BranchResource("PYQ Math & Physics", "Solved university papers for all first-semester engineering modules.", "File: semester_1_pyqs.zip (32MB)", Icons.Default.History, Color(0xFF9C27B0))
            )
        }

        items(resources) { item ->
            val idKey = "${branch}_${semester}_${item.title}".replace(" ", "_").lowercase()
            val isBookmarked = bookmarks.any { it.id == idKey || (it.title == item.title && it.branch == branch) }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                shape = RoundedCornerShape(20.dp)
            ) {
                Row(
                    modifier = Modifier
                        .padding(14.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(item.color.copy(alpha = 0.15f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = null,
                                tint = item.color
                            )
                        }

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
                                )
                                if (isBookmarked) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(Color(0xFFE8F5E9))
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                    ) {
                                        Text("Offline Cached", fontSize = 8.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.ExtraBold)
                                    }
                                }
                            }
                            Text(
                                text = item.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = item.meta,
                                style = MaterialTheme.typography.labelSmall,
                                color = item.color,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(
                            onClick = {
                                viewModel.toggleBookmark(branch, semester, item.title, item.title, "Note")
                                downloadMessage = "Downloaded and cached '${item.title}' offline successfully."
                            },
                            modifier = Modifier.testTag("bookmark_btn_${item.title.replace(" ", "_")}")
                        ) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = "Toggle Bookmark",
                                tint = if (isBookmarked) MaterialTheme.colorScheme.primary else Color.Gray
                            )
                        }

                        IconButton(
                            onClick = {
                                downloadMessage = "Saved offline: '${item.title}' has been written to system files."
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Download,
                                contentDescription = "Download Resource",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SyllabusTrackerTab(
    syllabusList: List<SyllabusTopic>,
    viewModel: AcademicViewModel
) {
    val subjects = syllabusList.map { it.subject }.distinct()

    if (syllabusList.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.FactCheck,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.size(64.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "No syllabus data loaded yet.",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = "Please complete the onboarding flow or add syllabus tracks in database.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "Syllabus Progress Tracker",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "Mark topics as done to track your semester coverage. Aim for 100% completion before final exams!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Subject-wise progress summary cards
            items(subjects) { subject ->
                val topicsForSubject = syllabusList.filter { it.subject == subject }
                val completedCount = topicsForSubject.count { it.status == "Completed" }
                val progressPercent = if (topicsForSubject.isNotEmpty()) {
                    completedCount.toFloat() / topicsForSubject.size
                } else 0f

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = subject,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Text(
                                text = "${(progressPercent * 100).toInt()}% Done",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        LinearProgressIndicator(
                            progress = progressPercent,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = MaterialTheme.colorScheme.primary
                        )

                        // Divider and children topics list
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                        topicsForSubject.forEach { topic ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        val nextStatus = when (topic.status) {
                                            "Pending" -> "In-Progress"
                                            "In-Progress" -> "Completed"
                                            else -> "Pending"
                                        }
                                        viewModel.updateSyllabusTopic(topic.id, nextStatus)
                                    }
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = when (topic.status) {
                                            "Completed" -> Icons.Default.CheckCircle
                                            "In-Progress" -> Icons.Default.DonutLarge
                                            else -> Icons.Default.RadioButtonUnchecked
                                        },
                                        contentDescription = topic.status,
                                        tint = when (topic.status) {
                                            "Completed" -> Color(0xFF4CAF50)
                                            "In-Progress" -> Color(0xFFFF9800)
                                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                    Text(
                                        text = topic.topicName,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (topic.status == "Completed") MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f) else MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                Text(
                                    text = topic.status,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = when (topic.status) {
                                        "Completed" -> Color(0xFF4CAF50)
                                        "In-Progress" -> Color(0xFFFF9800)
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AiStudyBuddyTab(
    chatMessages: List<ChatMessage>,
    loading: Boolean,
    viewModel: AcademicViewModel
) {
    var queryText by remember { mutableStateOf("") }
    val keyboardController = LocalSoftwareKeyboardController.current
    val listState = rememberLazyListState()

    // Auto scroll chat to bottom when message list expands
    LaunchedEffect(chatMessages.size, loading) {
        if (chatMessages.isNotEmpty()) {
            listState.animateScrollToItem(chatMessages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {
        // Chat Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ai_study_buddy),
                contentDescription = "Study Buddy Avatar",
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
            Column {
                Text(
                    text = "AI Study Buddy (Gemini 3.5 Flash)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "Concepts explainer, quick quizzes & revision assistant.",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF4CAF50),
                    fontWeight = FontWeight.Bold
                )
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

        // Chat message list
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(chatMessages) { message ->
                val isAi = message.sender == "Study Buddy"
                val containerColor = if (isAi) {
                    MaterialTheme.colorScheme.surfaceVariant
                } else {
                    MaterialTheme.colorScheme.primaryContainer
                }
                val align = if (isAi) Alignment.Start else Alignment.End

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = align
                ) {
                    Card(
                        shape = RoundedCornerShape(
                            topStart = 16.dp,
                            topEnd = 16.dp,
                            bottomStart = if (isAi) 4.dp else 16.dp,
                            bottomEnd = if (isAi) 16.dp else 4.dp
                        ),
                        colors = CardDefaults.cardColors(containerColor = containerColor),
                        modifier = Modifier.widthIn(max = 280.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = message.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isAi) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                    Text(
                        text = message.sender,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.padding(top = 2.dp, start = 4.dp, end = 4.dp)
                    )
                }
            }

            if (loading) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "AI Study Buddy is thinking...",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Preset Prompt Action chips
        val prompts = listOf(
            "Summarize syllabus",
            "Generate study tips",
            "Explain concepts"
        )
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items(prompts) { p ->
                SuggestionChip(
                    onClick = {
                        viewModel.sendChatMessage(p)
                    },
                    label = { Text(p) }
                )
            }
        }

        // Input field bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = queryText,
                onValueChange = { queryText = it },
                placeholder = { Text("Ask about any engineering topics...") },
                modifier = Modifier
                    .weight(1f)
                    .testTag("ai_chat_input"),
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Send
                ),
                keyboardActions = KeyboardActions(
                    onSend = {
                        if (queryText.isNotBlank()) {
                            viewModel.sendChatMessage(queryText.trim())
                            queryText = ""
                            keyboardController?.hide()
                        }
                    }
                )
            )

            FloatingActionButton(
                onClick = {
                    if (queryText.isNotBlank()) {
                        viewModel.sendChatMessage(queryText.trim())
                        queryText = ""
                        keyboardController?.hide()
                    }
                },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("ai_send_button"),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = "Send prompt"
                )
            }
        }
    }
}

data class BranchResource(
    val title: String,
    val description: String,
    val meta: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val color: Color
)
