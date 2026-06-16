package com.example.data.dao

import androidx.room.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {

    // --- DAILY PLANNER ---
    @Query("SELECT * FROM tasks ORDER BY dueDate ASC")
    fun getAllTasks(): Flow<List<Task>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: Task): Long

    @Update
    suspend fun updateTask(task: Task): Int

    @Delete
    suspend fun deleteTask(task: Task): Int

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteTaskById(id: Long): Int


    // --- SMART SHOPPING LIST ---
    @Query("SELECT * FROM shopping_items ORDER BY isPurchased ASC, addedDate DESC")
    fun getAllShoppingItems(): Flow<List<ShoppingItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShoppingItem(item: ShoppingItem): Long

    @Update
    suspend fun updateShoppingItem(item: ShoppingItem): Int

    @Delete
    suspend fun deleteShoppingItem(item: ShoppingItem): Int

    @Query("DELETE FROM shopping_items WHERE id = :id")
    suspend fun deleteShoppingItemById(id: Long): Int


    // --- FAMILY MEMORY VAULT ---
    @Query("SELECT * FROM family_memories ORDER BY date DESC")
    fun getAllMemories(): Flow<List<FamilyMemory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMemory(memory: FamilyMemory): Long

    @Update
    suspend fun updateMemory(memory: FamilyMemory): Int

    @Delete
    suspend fun deleteMemory(memory: FamilyMemory): Int


    // --- HOUSEHOLD EXPENSE TRACKER ---
    @Query("SELECT * FROM transactions ORDER BY date DESC")
    fun getAllTransactions(): Flow<List<com.example.data.model.Transaction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: com.example.data.model.Transaction): Long

    @Update
    suspend fun updateTransaction(transaction: com.example.data.model.Transaction): Int

    @Delete
    suspend fun deleteTransaction(transaction: com.example.data.model.Transaction): Int

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteTransactionById(id: Long): Int


    // --- SAVINGS GOALS ---
    @Query("SELECT * FROM savings_goals ORDER BY dueDate ASC")
    fun getAllSavingsGoals(): Flow<List<SavingsGoal>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavingsGoal(goal: SavingsGoal): Long

    @Update
    suspend fun updateSavingsGoal(goal: SavingsGoal): Int

    @Delete
    suspend fun deleteSavingsGoal(goal: SavingsGoal): Int


    // --- CLASSROOMS ---
    @Query("SELECT * FROM classrooms ORDER BY name ASC")
    fun getAllClassrooms(): Flow<List<Classroom>>

    @Query("SELECT * FROM classrooms WHERE id = :id")
    suspend fun getClassroomById(id: Long): Classroom?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClassroom(classroom: Classroom): Long

    @Delete
    suspend fun deleteClassroom(classroom: Classroom): Int


    // --- STUDENTS ---
    @Query("SELECT * FROM students WHERE classroomId = :classroomId ORDER BY name ASC")
    fun getStudentsForClassroom(classroomId: Long): Flow<List<Student>>

    @Query("SELECT * FROM students WHERE id = :id")
    suspend fun getStudentById(id: Long): Student?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudent(student: Student): Long

    @Delete
    suspend fun deleteStudent(student: Student): Int


    // --- ATTENDANCE RECORDS ---
    @Query("SELECT * FROM attendance WHERE studentId = :studentId AND date = :date")
    suspend fun getAttendanceForStudentOnDate(studentId: Long, date: Long): AttendanceRecord?

    @Query("SELECT * FROM attendance WHERE date = :date")
    fun getAttendanceForDate(date: Long): Flow<List<AttendanceRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendanceRecord(record: AttendanceRecord): Long


    // --- HOMEWORK ---
    @Query("SELECT * FROM homework WHERE classroomId = :classroomId ORDER BY dueDate ASC")
    fun getHomeworkForClassroom(classroomId: Long): Flow<List<Homework>>

    @Query("SELECT * FROM homework ORDER BY dueDate ASC")
    fun getAllHomework(): Flow<List<Homework>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHomework(homework: Homework): Long

    @Update
    suspend fun updateHomework(homework: Homework): Int

    @Delete
    suspend fun deleteHomework(homework: Homework): Int


    // --- GRADE RECORDS ---
    @Query("SELECT * FROM grade_records WHERE studentId = :studentId ORDER BY date DESC")
    fun getGradesForStudent(studentId: Long): Flow<List<GradeRecord>>

    @Query("SELECT * FROM grade_records ORDER BY date DESC")
    fun getAllGrades(): Flow<List<GradeRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGradeRecord(record: GradeRecord): Long

    @Delete
    suspend fun deleteGradeRecord(record: GradeRecord): Int


    // --- LESSON PLANS ---
    @Query("SELECT * FROM lesson_plans WHERE classroomId = :classroomId ORDER BY date ASC")
    fun getLessonPlansForClassroom(classroomId: Long): Flow<List<LessonPlan>>

    @Query("SELECT * FROM lesson_plans ORDER BY date ASC")
    fun getAllLessonPlans(): Flow<List<LessonPlan>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLessonPlan(lessonPlan: LessonPlan): Long

    @Delete
    suspend fun deleteLessonPlan(lessonPlan: LessonPlan): Int


    // --- TIMETABLE SLOTS ---
    @Query("SELECT * FROM timetable_slots ORDER BY dayOfWeek ASC, startTime ASC")
    fun getAllTimetableSlots(): Flow<List<TimetableSlot>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimetableSlot(slot: TimetableSlot): Long

    @Delete
    suspend fun deleteTimetableSlot(slot: TimetableSlot): Int


    // --- TEACHER NOTES ---
    @Query("SELECT * FROM teacher_notes ORDER BY isPinned DESC, date DESC")
    fun getAllTeacherNotes(): Flow<List<TeacherNote>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTeacherNote(note: TeacherNote): Long

    @Update
    suspend fun updateTeacherNote(note: TeacherNote): Int

    @Delete
    suspend fun deleteTeacherNote(note: TeacherNote): Int


    // --- SCHOOL EVENTS ---
    @Query("SELECT * FROM school_events ORDER BY date ASC")
    fun getAllSchoolEvents(): Flow<List<SchoolEvent>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSchoolEvent(event: SchoolEvent): Long

    @Delete
    suspend fun deleteSchoolEvent(event: SchoolEvent): Int
}
