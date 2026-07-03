package com.example.data.dao

import androidx.room.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun getUserProfile(): Flow<UserProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProfile(profile: UserProfile)

    @Update
    suspend fun updateProfile(profile: UserProfile)
}

@Dao
interface TimetableSlotDao {
    @Query("SELECT * FROM timetable_slots ORDER BY id ASC")
    fun getAllSlots(): Flow<List<TimetableSlot>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSlot(slot: TimetableSlot)

    @Delete
    suspend fun deleteSlot(slot: TimetableSlot)

    @Query("DELETE FROM timetable_slots")
    suspend fun deleteAllSlots()
}

@Dao
interface TaskItemDao {
    @Query("SELECT * FROM task_items ORDER BY dueDate ASC, id DESC")
    fun getAllTasks(): Flow<List<TaskItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskItem)

    @Update
    suspend fun updateTask(task: TaskItem)

    @Delete
    suspend fun deleteTask(task: TaskItem)
}

@Dao
interface AttendanceRecordDao {
    @Query("SELECT * FROM attendance_records ORDER BY subject ASC")
    fun getAllAttendance(): Flow<List<AttendanceRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendance(record: AttendanceRecord)

    @Update
    suspend fun updateAttendance(record: AttendanceRecord)

    @Delete
    suspend fun deleteAttendance(record: AttendanceRecord)
}

@Dao
interface GradeRecordDao {
    @Query("SELECT * FROM grade_records ORDER BY semester ASC, id ASC")
    fun getAllGrades(): Flow<List<GradeRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGrade(record: GradeRecord)

    @Delete
    suspend fun deleteGrade(record: GradeRecord)
}

@Dao
interface SyllabusTopicDao {
    @Query("SELECT * FROM syllabus_topics ORDER BY subject ASC, id ASC")
    fun getAllSyllabusTopics(): Flow<List<SyllabusTopic>>

    @Query("SELECT * FROM syllabus_topics WHERE branch = :branch ORDER BY subject ASC, id ASC")
    fun getSyllabusTopicsByBranch(branch: String): Flow<List<SyllabusTopic>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSyllabusTopic(topic: SyllabusTopic)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllSyllabusTopics(topics: List<SyllabusTopic>)

    @Update
    suspend fun updateSyllabusTopic(topic: SyllabusTopic)

    @Query("UPDATE syllabus_topics SET status = :status WHERE id = :id")
    suspend fun updateSyllabusTopicStatus(id: Int, status: String)
}

@Dao
interface DoubtQuestionDao {
    @Query("SELECT * FROM doubt_questions ORDER BY timestamp DESC")
    fun getAllDoubts(): Flow<List<DoubtQuestion>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDoubt(doubt: DoubtQuestion)

    @Update
    suspend fun updateDoubt(doubt: DoubtQuestion)

    @Delete
    suspend fun deleteDoubt(doubt: DoubtQuestion)
}

@Dao
interface DoubtReplyDao {
    @Query("SELECT * FROM doubt_replies WHERE doubtId = :doubtId ORDER BY timestamp ASC")
    fun getRepliesForDoubt(doubtId: Int): Flow<List<DoubtReply>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReply(reply: DoubtReply)
}

@Dao
interface PomodoroSessionDao {
    @Query("SELECT * FROM pomodoro_sessions ORDER BY timestamp DESC")
    fun getAllSessions(): Flow<List<PomodoroSession>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: PomodoroSession)

    @Query("DELETE FROM pomodoro_sessions")
    suspend fun deleteAllSessions()
}

@Dao
interface BookmarkedResourceDao {
    @Query("SELECT * FROM bookmarked_resources")
    fun getAllBookmarks(): Flow<List<BookmarkedResource>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkedResource)

    @Delete
    suspend fun deleteBookmark(bookmark: BookmarkedResource)
}
