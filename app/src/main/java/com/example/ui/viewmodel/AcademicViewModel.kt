package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AcademicDatabase
import com.example.data.model.*
import com.example.data.repository.AcademicRepository
import com.example.data.api.GeminiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

sealed interface AppScreen {
    object Onboarding : AppScreen
    object Home : AppScreen
    object Academics : AppScreen
    object Tracker : AppScreen
    object Community : AppScreen
    object Profile : AppScreen
    object Planner : AppScreen
}

data class ChatMessage(
    val sender: String, // "User" or "Study Buddy"
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

class AcademicViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: AcademicRepository
    val userProfile: StateFlow<UserProfile?>
    val timetableSlots: StateFlow<List<TimetableSlot>>
    val tasks: StateFlow<List<TaskItem>>
    val attendanceRecords: StateFlow<List<AttendanceRecord>>
    val gradeRecords: StateFlow<List<GradeRecord>>
    val syllabusTopics: StateFlow<List<SyllabusTopic>>
    val doubts: StateFlow<List<DoubtQuestion>>
    val pomodoroSessions: StateFlow<List<PomodoroSession>>
    val bookmarkedResources: StateFlow<List<BookmarkedResource>>

    // App Navigation State
    private val _currentScreen = MutableStateFlow<AppScreen>(AppScreen.Onboarding)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _selectedAcademicTab = MutableStateFlow(0)
    val selectedAcademicTab: StateFlow<Int> = _selectedAcademicTab.asStateFlow()

    fun setAcademicTab(tabIndex: Int) {
        _selectedAcademicTab.value = tabIndex
    }

    // Pomodoro Focus Timer State
    private val _pomodoroSecondsLeft = MutableStateFlow(25 * 60)
    val pomodoroSecondsLeft: StateFlow<Int> = _pomodoroSecondsLeft.asStateFlow()

    private val _pomodoroIsRunning = MutableStateFlow(false)
    val pomodoroIsRunning: StateFlow<Boolean> = _pomodoroIsRunning.asStateFlow()

    private val _pomodoroIsBreak = MutableStateFlow(false)
    val pomodoroIsBreak: StateFlow<Boolean> = _pomodoroIsBreak.asStateFlow()

    private var pomodoroJob: Job? = null

    // Gemini AI Chat State
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage("Study Buddy", "Hello! I'm your AI Study Buddy. Ask me any concept questions, ask me to summarize notes, or generate a quick quiz!")
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _chatLoading = MutableStateFlow(false)
    val chatLoading: StateFlow<Boolean> = _chatLoading.asStateFlow()

    init {
        val database = AcademicDatabase.getDatabase(application)
        repository = AcademicRepository(
            userProfileDao = database.userProfileDao(),
            timetableSlotDao = database.timetableSlotDao(),
            taskItemDao = database.taskItemDao(),
            attendanceRecordDao = database.attendanceRecordDao(),
            gradeRecordDao = database.gradeRecordDao(),
            syllabusTopicDao = database.syllabusTopicDao(),
            doubtQuestionDao = database.doubtQuestionDao(),
            doubtReplyDao = database.doubtReplyDao(),
            pomodoroSessionDao = database.pomodoroSessionDao(),
            bookmarkedResourceDao = database.bookmarkedResourceDao()
        )

        userProfile = repository.userProfile.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

        timetableSlots = repository.allSlots.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        tasks = repository.allTasks.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        attendanceRecords = repository.allAttendance.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        gradeRecords = repository.allGrades.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        syllabusTopics = repository.allSyllabusTopics.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        doubts = repository.allDoubts.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        pomodoroSessions = repository.allSessions.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        bookmarkedResources = repository.allBookmarks.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Listen for onboarding status to direct navigation
        viewModelScope.launch {
            userProfile.collect { profile ->
                if (profile != null && profile.hasOnboarded) {
                    if (_currentScreen.value == AppScreen.Onboarding) {
                        _currentScreen.value = AppScreen.Home
                    }
                } else {
                    _currentScreen.value = AppScreen.Onboarding
                }
            }
        }
    }

    // Navigation Helper
    fun navigateTo(screen: AppScreen) {
        _currentScreen.value = screen
    }

    // Onboarding Actions
    fun onboardUser(name: String, college: String, year: Int, branch: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val profile = UserProfile(
                name = name,
                college = college,
                year = year,
                branch = branch,
                hasOnboarded = true,
                studyStreak = 1,
                lastStudyDate = getTodayDateString()
            )
            repository.saveUserProfile(profile)
            repository.prepopulateForBranch(branch)
        }
    }

    // Daily Study Check-In Streak
    fun performDailyCheckIn() {
        viewModelScope.launch(Dispatchers.IO) {
            val profile = userProfile.value ?: return@launch
            val today = getTodayDateString()
            if (profile.lastStudyDate == today) {
                // Already checked in today
                return@launch
            }

            val yesterday = getYesterdayDateString()
            val newStreak = if (profile.lastStudyDate == yesterday || profile.lastStudyDate.isEmpty()) {
                profile.studyStreak + 1
            } else {
                1 // streak broken, reset to 1
            }

            val updated = profile.copy(
                studyStreak = newStreak,
                lastStudyDate = today
            )
            repository.saveUserProfile(updated)
        }
    }

    // Timetable Actions
    fun addTimetableSlot(day: String, timeRange: String, subject: String, type: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.addSlot(TimetableSlot(dayOfWeek = day, timeRange = timeRange, subject = subject, slotType = type))
        }
    }

    fun deleteTimetableSlot(slot: TimetableSlot) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteSlot(slot)
        }
    }

    // Tasks Actions
    fun addTask(title: String, priority: String, subject: String, dueDate: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.addTask(TaskItem(title = title, priority = priority, subject = subject, dueDate = dueDate))
        }
    }

    fun toggleTaskCompletion(task: TaskItem) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateTask(task.copy(isCompleted = !task.isCompleted))
        }
    }

    fun deleteTask(task: TaskItem) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteTask(task)
        }
    }

    // Attendance Actions
    fun addAttendanceSubject(subject: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.addAttendance(AttendanceRecord(subject = subject, attended = 0, total = 0))
        }
    }

    fun logAttendance(record: AttendanceRecord, attended: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            val updated = record.copy(
                attended = record.attended + if (attended) 1 else 0,
                total = record.total + 1
            )
            repository.updateAttendance(updated)
        }
    }

    fun deleteAttendanceRecord(record: AttendanceRecord) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteAttendance(record)
        }
    }

    // Grades / CGPA Actions
    fun addGradeRecord(semester: Int, subject: String, grade: String, points: Double, credits: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.addGrade(GradeRecord(semester = semester, subject = subject, grade = grade, gradePoints = points, credits = credits))
        }
    }

    fun deleteGradeRecord(record: GradeRecord) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteGrade(record)
        }
    }

    // Syllabus Progress Actions
    fun updateSyllabusTopic(id: Int, status: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateSyllabusTopicStatus(id, status)
        }
    }

    // Doubt posting Actions
    fun postDoubt(questionText: String, category: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val branch = userProfile.value?.branch ?: "General"
            val doubt = DoubtQuestion(
                questionText = questionText,
                branch = branch,
                category = category
            )
            repository.addDoubt(doubt)

            // Simulate AI Study Buddy immediately generating a comprehensive answer
            delay(1500)
            val answer = GeminiClient.generateStudyBuddyResponse(
                prompt = questionText,
                contextText = "You are acting as a friendly mentor/academic tutor for $branch engineering."
            )
            val updatedDoubt = doubt.copy(
                isResolved = true,
                answerText = answer
            )
            // Query latest from db or we can update directly if we save the result
            // Since ID is autogenerated, let's fetch the latest posted doubt and update it
            val list = repository.allDoubts.firstOrNull() ?: emptyList()
            val posted = list.find { it.questionText == questionText }
            if (posted != null) {
                repository.updateDoubt(posted.copy(isResolved = true, answerText = answer))
            }
        }
    }

    // Pomodoro Focus Timer Logic
    fun togglePomodoro() {
        if (_pomodoroIsRunning.value) {
            stopPomodoro()
        } else {
            startPomodoro()
        }
    }

    private fun startPomodoro() {
        _pomodoroIsRunning.value = true
        pomodoroJob = viewModelScope.launch {
            while (_pomodoroSecondsLeft.value > 0) {
                delay(1000)
                _pomodoroSecondsLeft.value -= 1
            }
            // Timer Finished! Play sound/notification logic can go here
            if (!_pomodoroIsBreak.value) {
                // Was focus time, switch to break
                _pomodoroIsBreak.value = true
                _pomodoroSecondsLeft.value = 5 * 60 // 5 min break
                addPomodoroSession(25, isCompleted = true, isBreak = false)
                performDailyCheckIn() // Earn streak on completion!
            } else {
                // Was break, switch to focus
                _pomodoroIsBreak.value = false
                _pomodoroSecondsLeft.value = 25 * 60
                addPomodoroSession(5, isCompleted = true, isBreak = true)
            }
            _pomodoroIsRunning.value = false
        }
    }

    private fun stopPomodoro() {
        _pomodoroIsRunning.value = false
        pomodoroJob?.cancel()
        // Record an incomplete session if stopped halfway
        val minutesLeft = _pomodoroSecondsLeft.value / 60
        val duration = if (_pomodoroIsBreak.value) 5 - minutesLeft else 25 - minutesLeft
        if (duration > 0) {
            addPomodoroSession(duration, isCompleted = false, isBreak = _pomodoroIsBreak.value)
        }
    }

    fun resetPomodoro() {
        stopPomodoro()
        _pomodoroIsBreak.value = false
        _pomodoroSecondsLeft.value = 25 * 60
    }

    // Pomodoro session database logging
    fun addPomodoroSession(durationMinutes: Int, isCompleted: Boolean, isBreak: Boolean = false) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.addSession(
                PomodoroSession(
                    durationMinutes = durationMinutes,
                    isCompleted = isCompleted,
                    isBreak = isBreak
                )
            )
        }
    }

    fun clearPomodoroSessions() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.clearSessions()
        }
    }

    // Upvote and Doubt replies
    fun upvoteDoubt(doubt: DoubtQuestion) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateDoubt(doubt.copy(upvotes = doubt.upvotes + 1))
        }
    }

    fun addDoubtReply(doubtId: Int, author: String, replyText: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.addReply(
                DoubtReply(
                    doubtId = doubtId,
                    author = author,
                    replyText = replyText
                )
            )
        }
    }

    fun getRepliesForDoubt(doubtId: Int): Flow<List<DoubtReply>> {
        return repository.getRepliesForDoubt(doubtId)
    }

    // Resource Library and bookmarks
    fun toggleBookmark(branch: String, semester: Int, subject: String, title: String, type: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val id = "${branch}_${semester}_${subject}_${title}".replace(" ", "_").lowercase()
            val existing = bookmarkedResources.value.find { it.id == id }
            if (existing != null) {
                repository.deleteBookmark(existing)
            } else {
                repository.addBookmark(
                    BookmarkedResource(
                        id = id,
                        branch = branch,
                        semester = semester,
                        subject = subject,
                        title = title,
                        type = type,
                        isDownloaded = true // Mocked offline download capability
                    )
                )
            }
        }
    }

    // Profile fields and threshold updates
    fun updateAttendanceThreshold(threshold: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val current = userProfile.value ?: return@launch
            repository.saveUserProfile(current.copy(attendanceThreshold = threshold))
        }
    }

    fun updateProfileFields(name: String, college: String, branch: String, year: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val current = userProfile.value ?: return@launch
            val updated = current.copy(
                name = name,
                college = college,
                branch = branch,
                year = year
            )
            repository.saveUserProfile(updated)
            // If the branch changed, optionally repopulate
            if (current.branch != branch) {
                repository.prepopulateForBranch(branch)
            }
        }
    }

    // Chatbot actions
    fun sendChatMessage(text: String) {
        if (text.isBlank()) return

        val userMsg = ChatMessage("User", text)
        _chatMessages.value = _chatMessages.value + userMsg

        _chatLoading.value = true
        viewModelScope.launch {
            val branch = userProfile.value?.branch ?: "General Engineering"
            val college = userProfile.value?.college ?: "University"
            val yearStr = when (userProfile.value?.year) {
                1 -> "1st Year"
                2 -> "2nd Year"
                3 -> "3rd Year"
                4 -> "4th Year"
                else -> ""
            }

            val contextText = """
                You are a smart AI Study Buddy for an engineering student.
                Student profile:
                - Name: ${userProfile.value?.name ?: "Student"}
                - College: $college
                - Year: $yearStr
                - Branch: $branch
                Help them understand engineering concepts, summarize notes, solve problems, or provide study tips.
            """.trimIndent()

            val aiResponse = GeminiClient.generateStudyBuddyResponse(text, contextText)
            _chatMessages.value = _chatMessages.value + ChatMessage("Study Buddy", aiResponse)
            _chatLoading.value = false
        }
    }

    fun clearChat() {
        _chatMessages.value = listOf(
            ChatMessage("Study Buddy", "Chat cleared! Ask me anything about your current subject topics.")
        )
    }

    // Helper Date utilities
    private fun getTodayDateString(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date())
    }

    private fun getYesterdayDateString(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val cal = Calendar.getInstance()
        cal.add(Calendar.DATE, -1)
        return sdf.format(cal.time)
    }
}
