package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val college: String,
    val year: Int,
    val branch: String,
    val hasOnboarded: Boolean = true,
    val studyStreak: Int = 0,
    val lastStudyDate: String = "",
    val attendanceThreshold: Int = 75
)

@Entity(tableName = "timetable_slots")
data class TimetableSlot(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dayOfWeek: String, // "Monday", "Tuesday", etc.
    val timeRange: String, // "09:00 AM - 10:00 AM"
    val subject: String,
    val slotType: String // "Class", "Self-Study", "Break"
)

@Entity(tableName = "task_items")
data class TaskItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val priority: String, // "Assignment", "Lab", "Exam prep", "Project"
    val isCompleted: Boolean = false,
    val dueDate: Long,
    val subject: String
)

@Entity(tableName = "attendance_records")
data class AttendanceRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val subject: String,
    val attended: Int = 0,
    val total: Int = 0
)

@Entity(tableName = "grade_records")
data class GradeRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val semester: Int,
    val subject: String,
    val grade: String, // "A+", "A", "B+", etc.
    val gradePoints: Double,
    val credits: Int
)

@Entity(tableName = "syllabus_topics")
data class SyllabusTopic(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val branch: String,
    val subject: String,
    val topicName: String,
    val status: String // "Pending", "In-Progress", "Completed"
)

@Entity(tableName = "doubt_questions")
data class DoubtQuestion(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val questionText: String,
    val branch: String,
    val category: String, // "DSA", "Circuits", "AutoCAD", "Fieldwork", etc.
    val timestamp: Long = System.currentTimeMillis(),
    val author: String = "Me",
    val isResolved: Boolean = false,
    val answerText: String? = null,
    val upvotes: Int = 0
)

@Entity(tableName = "doubt_replies")
data class DoubtReply(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val doubtId: Int,
    val author: String,
    val replyText: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "pomodoro_sessions")
data class PomodoroSession(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val durationMinutes: Int,
    val isCompleted: Boolean,
    val isBreak: Boolean = false
)

@Entity(tableName = "bookmarked_resources")
data class BookmarkedResource(
    @PrimaryKey val id: String, // e.g. "branch_sem_subj_title"
    val branch: String,
    val semester: Int,
    val subject: String,
    val title: String,
    val type: String, // "Notes", "PYQ", "Lab Manual"
    val isDownloaded: Boolean = false
)
