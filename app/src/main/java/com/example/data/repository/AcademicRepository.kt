package com.example.data.repository

import com.example.data.dao.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class AcademicRepository(
    private val userProfileDao: UserProfileDao,
    private val timetableSlotDao: TimetableSlotDao,
    private val taskItemDao: TaskItemDao,
    private val attendanceRecordDao: AttendanceRecordDao,
    private val gradeRecordDao: GradeRecordDao,
    private val syllabusTopicDao: SyllabusTopicDao,
    private val doubtQuestionDao: DoubtQuestionDao,
    private val doubtReplyDao: DoubtReplyDao,
    private val pomodoroSessionDao: PomodoroSessionDao,
    private val bookmarkedResourceDao: BookmarkedResourceDao
) {
    val userProfile: Flow<UserProfile?> = userProfileDao.getUserProfile()
    val allSlots: Flow<List<TimetableSlot>> = timetableSlotDao.getAllSlots()
    val allTasks: Flow<List<TaskItem>> = taskItemDao.getAllTasks()
    val allAttendance: Flow<List<AttendanceRecord>> = attendanceRecordDao.getAllAttendance()
    val allGrades: Flow<List<GradeRecord>> = gradeRecordDao.getAllGrades()
    val allSyllabusTopics: Flow<List<SyllabusTopic>> = syllabusTopicDao.getAllSyllabusTopics()
    val allDoubts: Flow<List<DoubtQuestion>> = doubtQuestionDao.getAllDoubts()
    val allSessions: Flow<List<PomodoroSession>> = pomodoroSessionDao.getAllSessions()
    val allBookmarks: Flow<List<BookmarkedResource>> = bookmarkedResourceDao.getAllBookmarks()

    fun getSyllabusTopicsByBranch(branch: String): Flow<List<SyllabusTopic>> {
        return syllabusTopicDao.getSyllabusTopicsByBranch(branch)
    }

    fun getRepliesForDoubt(doubtId: Int): Flow<List<DoubtReply>> {
        return doubtReplyDao.getRepliesForDoubt(doubtId)
    }

    suspend fun addReply(reply: DoubtReply) = doubtReplyDao.insertReply(reply)

    suspend fun addSession(session: PomodoroSession) = pomodoroSessionDao.insertSession(session)
    suspend fun clearSessions() = pomodoroSessionDao.deleteAllSessions()

    suspend fun addBookmark(bookmark: BookmarkedResource) = bookmarkedResourceDao.insertBookmark(bookmark)
    suspend fun deleteBookmark(bookmark: BookmarkedResource) = bookmarkedResourceDao.deleteBookmark(bookmark)

    suspend fun saveUserProfile(profile: UserProfile) {
        userProfileDao.insertOrUpdateProfile(profile)
    }

    suspend fun incrementStreak() {
        val current = userProfile.firstOrNull() ?: return
        val updated = current.copy(studyStreak = current.studyStreak + 1)
        userProfileDao.insertOrUpdateProfile(updated)
    }

    suspend fun resetStreak() {
        val current = userProfile.firstOrNull() ?: return
        val updated = current.copy(studyStreak = 0)
        userProfileDao.insertOrUpdateProfile(updated)
    }

    // Timetable
    suspend fun addSlot(slot: TimetableSlot) = timetableSlotDao.insertSlot(slot)
    suspend fun deleteSlot(slot: TimetableSlot) = timetableSlotDao.deleteSlot(slot)
    suspend fun clearTimetable() = timetableSlotDao.deleteAllSlots()

    // Tasks
    suspend fun addTask(task: TaskItem) = taskItemDao.insertTask(task)
    suspend fun updateTask(task: TaskItem) = taskItemDao.updateTask(task)
    suspend fun deleteTask(task: TaskItem) = taskItemDao.deleteTask(task)

    // Attendance
    suspend fun addAttendance(record: AttendanceRecord) = attendanceRecordDao.insertAttendance(record)
    suspend fun updateAttendance(record: AttendanceRecord) = attendanceRecordDao.updateAttendance(record)
    suspend fun deleteAttendance(record: AttendanceRecord) = attendanceRecordDao.deleteAttendance(record)

    // Grades
    suspend fun addGrade(record: GradeRecord) = gradeRecordDao.insertGrade(record)
    suspend fun deleteGrade(record: GradeRecord) = gradeRecordDao.deleteGrade(record)

    // Syllabus
    suspend fun addSyllabusTopic(topic: SyllabusTopic) = syllabusTopicDao.insertSyllabusTopic(topic)
    suspend fun updateSyllabusTopicStatus(id: Int, status: String) = syllabusTopicDao.updateSyllabusTopicStatus(id, status)
    suspend fun updateSyllabusTopic(topic: SyllabusTopic) = syllabusTopicDao.updateSyllabusTopic(topic)

    // Doubts
    suspend fun addDoubt(doubt: DoubtQuestion) = doubtQuestionDao.insertDoubt(doubt)
    suspend fun updateDoubt(doubt: DoubtQuestion) = doubtQuestionDao.updateDoubt(doubt)
    suspend fun deleteDoubt(doubt: DoubtQuestion) = doubtQuestionDao.deleteDoubt(doubt)

    // Prepopulate data based on branch
    suspend fun prepopulateForBranch(branch: String) {
        // Prepopulate Syllabus Topics
        val topics = mutableListOf<SyllabusTopic>()
        val subjects = when (branch) {
            "CSE/IT" -> listOf(
                "Data Structures" to listOf("Arrays & Hashing", "Linked Lists & Stacks", "Trees & Graphs", "Dynamic Programming"),
                "Database Systems" to listOf("SQL Queries", "Relational Algebra", "Database Normalization", "Indexing & Transactions"),
                "Computer Networks" to listOf("OSI Model Layers", "TCP/IP Protocols", "Routing Algorithms", "DNS & Network Security"),
                "Operating Systems" to listOf("Process Scheduling", "Virtual Memory & Paging", "Mutexes & Deadlocks", "File Systems Structure")
            )
            "ECE/EE" -> listOf(
                "Circuit Theory" to listOf("KCL & KVL Laws", "Thevenin & Norton Theorems", "Transient AC Analysis", "Two-Port Network Parameters"),
                "Control Systems" to listOf("Transfer Functions", "Block Diagram Reduction", "Root Locus & Bode Plots", "PID Controller Tuning"),
                "Analog Electronics" to listOf("BJT Amplifiers", "Diode Wave Shaping", "Operational Amplifiers", "Oscillators & Timers"),
                "Signals & Systems" to listOf("Continuous Fourier Transform", "Z-Transform Analysis", "Sampling Theorem", "LTI System Response")
            )
            "Mechanical" -> listOf(
                "Thermodynamics" to listOf("First & Second Laws", "Entropy & Irreversibility", "Rankine & Otto Cycles", "Refrigeration Systems"),
                "Fluid Mechanics" to listOf("Bernoulli's Equation", "Viscous Pipe Flow", "Boundary Layer Theory", "Centrifugal Pumps"),
                "Strength of Materials" to listOf("Stress-Strain Relations", "Torsion of Circular Shafts", "Bending & Shear Diagrams", "Deflection of Beams"),
                "CAD/CAM" to listOf("Geometric Modeling Techniques", "CNC G-Code Programming", "FEA Meshing & Boundary", "Rapid Prototyping Concepts")
            )
            "Civil" -> listOf(
                "Structural Analysis" to listOf("Truss Determinacy & Load Analysis", "Moment Distribution Method", "Influence Line Diagrams", "Stiffness Matrix Formulation"),
                "Concrete Technology" to listOf("Cement Chemistry & Properties", "Concrete Mix Proportioning", "Admixtures & Durability", "Reinforcement Rebar Design"),
                "Geotechnical Eng" to listOf("Soil Index & Textures", "Darcy's Seepage & Permeability", "One-Dimensional Consolidation", "Terzaghi Bearing Capacity"),
                "Surveying & GPS" to listOf("Theodolite Angular Surveys", "Differential Levelling Loops", "Total Station Coordinates", "GPS & GIS Systems Integration")
            )
            "Environmental" -> listOf(
                "Water Treatment" to listOf("Coagulation & Sedimentation", "Rapid Sand Filtration", "Chlorine Disinfection Chemistry", "Activated Sludge Systems"),
                "Air Pollution" to listOf("Particulate Cyclones & Filters", "Scrubbers & Absorbers", "Gaussian Plume Dispersion", "Carbon Capture Technologies"),
                "Solid Waste" to listOf("Sanitary Landfill Liners", "Composting Optimization", "Waste Characterization Methods", "E-Waste Recycling Frameworks"),
                "EIA & Policy" to listOf("EIA Screening & Scoping", "National Environmental Policies", "Life Cycle Assessment Protocols", "Environmental Audit Forms")
            )
            else -> listOf(
                "General Math" to listOf("Calculus & Limits", "Linear Algebra", "Probability & Distribution", "Differential Equations"),
                "Engineering Physics" to listOf("Wave Optics", "Electromagnetic Fields", "Quantum Basics", "Superconductors")
            )
        }

        for ((subject, subTopics) in subjects) {
            for (topicName in subTopics) {
                topics.add(
                    SyllabusTopic(
                        branch = branch,
                        subject = subject,
                        topicName = topicName,
                        status = "Pending"
                    )
                )
            }
        }
        syllabusTopicDao.insertAllSyllabusTopics(topics)

        // Prepopulate Attendance records
        val uniqueSubjects = subjects.map { it.first }.distinct()
        for (sub in uniqueSubjects) {
            attendanceRecordDao.insertAttendance(
                AttendanceRecord(subject = sub, attended = 15, total = 20) // Default 75%
            )
        }

        // Prepopulate default Timetable
        val defaultTimetable = listOf(
            TimetableSlot(dayOfWeek = "Monday", timeRange = "09:00 AM - 10:00 AM", subject = uniqueSubjects.getOrNull(0) ?: "Maths", slotType = "Class"),
            TimetableSlot(dayOfWeek = "Monday", timeRange = "10:15 AM - 11:15 AM", subject = uniqueSubjects.getOrNull(1) ?: "Physics", slotType = "Class"),
            TimetableSlot(dayOfWeek = "Monday", timeRange = "02:00 PM - 03:30 PM", subject = "Self-Study Slot", slotType = "Self-Study"),
            TimetableSlot(dayOfWeek = "Tuesday", timeRange = "09:00 AM - 10:00 AM", subject = uniqueSubjects.getOrNull(2) ?: "Chemistry", slotType = "Class"),
            TimetableSlot(dayOfWeek = "Tuesday", timeRange = "11:30 AM - 12:30 PM", subject = "Lab Session", slotType = "Class"),
            TimetableSlot(dayOfWeek = "Wednesday", timeRange = "10:15 AM - 11:15 AM", subject = uniqueSubjects.getOrNull(0) ?: "Maths", slotType = "Class"),
            TimetableSlot(dayOfWeek = "Wednesday", timeRange = "03:00 PM - 04:00 PM", subject = "Project Sync", slotType = "Self-Study"),
            TimetableSlot(dayOfWeek = "Thursday", timeRange = "09:00 AM - 10:00 AM", subject = uniqueSubjects.getOrNull(1) ?: "Physics", slotType = "Class"),
            TimetableSlot(dayOfWeek = "Friday", timeRange = "11:30 AM - 12:30 PM", subject = uniqueSubjects.getOrNull(3) ?: "Syllabus Catchup", slotType = "Class")
        )

        for (slot in defaultTimetable) {
            timetableSlotDao.insertSlot(slot)
        }

        // Prepopulate default Tasks
        val defaultTasks = listOf(
            TaskItem(title = "Complete Assignment 1", priority = "Assignment", isCompleted = false, dueDate = System.currentTimeMillis() + 86400000 * 3, subject = uniqueSubjects.getOrNull(0) ?: "Maths"),
            TaskItem(title = "Submit Lab Report", priority = "Lab", isCompleted = false, dueDate = System.currentTimeMillis() + 86400000 * 5, subject = uniqueSubjects.getOrNull(1) ?: "Physics"),
            TaskItem(title = "Revise for Semester Midterms", priority = "Exam prep", isCompleted = false, dueDate = System.currentTimeMillis() + 86400000 * 10, subject = uniqueSubjects.getOrNull(2) ?: "Chemistry")
        )

        for (task in defaultTasks) {
            taskItemDao.insertTask(task)
        }

        // Add pre-configured doubt post with senior mentor guidance
        doubtQuestionDao.insertDoubt(
            DoubtQuestion(
                questionText = "What are some highly recommended references and software tools for ${branch} engineering?",
                branch = branch,
                category = "General Guide",
                author = "Priyesh sir (Mentor)",
                isResolved = true,
                answerText = when (branch) {
                    "CSE/IT" -> "Highly recommend mastering Striver's SDE Sheet for DSA and LeetCode. For DBMS, practice SQL queries on Hackerrank. GitHub is your resume; make sure to commit projects regularly!"
                    "ECE/EE" -> "Ensure you get comfortable with LTSpice or Multisim for circuit design. MATLAB/Simulink is standard for control systems and digital signal processing."
                    "Mechanical" -> "Autodesk Fusion 360 and SolidWorks are industry standards for CAD. For FEA simulations, check out ANSYS Student. Make sure to review basic Rankine cycle formulas!"
                    "Civil" -> "AutoCAD is a must-know. For structural models, practice on STAAD Pro. Always keep an eye on safety codes (e.g., IS-456 or ACI codes)."
                    "Environmental" -> "Familiarize yourself with EPA wastewater standards and GIS maps. Study EIA reports on environmental project impact assessments. Real impact starts on the field!"
                    else -> "Focus on strong fundamental mathematics and physics. These form the base for all specialized engineering fields."
                }
            )
        )
    }
}
