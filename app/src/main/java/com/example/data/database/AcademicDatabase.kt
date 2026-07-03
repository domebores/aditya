package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.dao.*
import com.example.data.model.*

@Database(
    entities = [
        UserProfile::class,
        TimetableSlot::class,
        TaskItem::class,
        AttendanceRecord::class,
        GradeRecord::class,
        SyllabusTopic::class,
        DoubtQuestion::class,
        DoubtReply::class,
        PomodoroSession::class,
        BookmarkedResource::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AcademicDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao
    abstract fun timetableSlotDao(): TimetableSlotDao
    abstract fun taskItemDao(): TaskItemDao
    abstract fun attendanceRecordDao(): AttendanceRecordDao
    abstract fun gradeRecordDao(): GradeRecordDao
    abstract fun syllabusTopicDao(): SyllabusTopicDao
    abstract fun doubtQuestionDao(): DoubtQuestionDao
    abstract fun doubtReplyDao(): DoubtReplyDao
    abstract fun pomodoroSessionDao(): PomodoroSessionDao
    abstract fun bookmarkedResourceDao(): BookmarkedResourceDao

    companion object {
        @Volatile
        private var INSTANCE: AcademicDatabase? = null

        fun getDatabase(context: Context): AcademicDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AcademicDatabase::class.java,
                    "academic_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
