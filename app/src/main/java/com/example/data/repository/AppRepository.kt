package com.example.data.repository

import com.example.data.dao.AppDao
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

class AppRepository(private val appDao: AppDao) {

    // --- PLANNER ---
    val allTasks: Flow<List<Task>> = appDao.getAllTasks()
    suspend fun insertTask(task: Task): Long = appDao.insertTask(task)
    suspend fun updateTask(task: Task) = appDao.updateTask(task)
    suspend fun deleteTask(task: Task) = appDao.deleteTask(task)
    suspend fun deleteTaskById(id: Long) = appDao.deleteTaskById(id)

    // --- SHOPPING ---
    val allShoppingItems: Flow<List<ShoppingItem>> = appDao.getAllShoppingItems()
    suspend fun insertShoppingItem(item: ShoppingItem): Long = appDao.insertShoppingItem(item)
    suspend fun updateShoppingItem(item: ShoppingItem) = appDao.updateShoppingItem(item)
    suspend fun deleteShoppingItem(item: ShoppingItem) = appDao.deleteShoppingItem(item)
    suspend fun deleteShoppingItemById(id: Long) = appDao.deleteShoppingItemById(id)

    // --- MEMORIES ---
    val allMemories: Flow<List<FamilyMemory>> = appDao.getAllMemories()
    suspend fun insertMemory(memory: FamilyMemory): Long = appDao.insertMemory(memory)
    suspend fun updateMemory(memory: FamilyMemory) = appDao.updateMemory(memory)
    suspend fun deleteMemory(memory: FamilyMemory) = appDao.deleteMemory(memory)

    // --- EXPENSES ---
    val allTransactions: Flow<List<Transaction>> = appDao.getAllTransactions()
    suspend fun insertTransaction(transaction: Transaction): Long = appDao.insertTransaction(transaction)
    suspend fun updateTransaction(transaction: Transaction) = appDao.updateTransaction(transaction)
    suspend fun deleteTransaction(transaction: Transaction) = appDao.deleteTransaction(transaction)
    suspend fun deleteTransactionById(id: Long) = appDao.deleteTransactionById(id)

    // --- SAVINGS ---
    val allSavingsGoals: Flow<List<SavingsGoal>> = appDao.getAllSavingsGoals()
    suspend fun insertSavingsGoal(goal: SavingsGoal): Long = appDao.insertSavingsGoal(goal)
    suspend fun updateSavingsGoal(goal: SavingsGoal) = appDao.updateSavingsGoal(goal)
    suspend fun deleteSavingsGoal(goal: SavingsGoal) = appDao.deleteSavingsGoal(goal)

    // --- CLASSROOMS ---
    val classrooms: Flow<List<Classroom>> = appDao.getAllClassrooms()
    suspend fun getClassroomById(id: Long): Classroom? = appDao.getClassroomById(id)
    suspend fun insertClassroom(classroom: Classroom): Long = appDao.insertClassroom(classroom)
    suspend fun deleteClassroom(classroom: Classroom) = appDao.deleteClassroom(classroom)

    // --- STUDENTS ---
    fun getStudentsForClassroom(classroomId: Long): Flow<List<Student>> = appDao.getStudentsForClassroom(classroomId)
    suspend fun getStudentById(id: Long): Student? = appDao.getStudentById(id)
    suspend fun insertStudent(student: Student): Long = appDao.insertStudent(student)
    suspend fun deleteStudent(student: Student) = appDao.deleteStudent(student)

    // --- ATTENDANCE ---
    suspend fun getAttendanceForStudentOnDate(studentId: Long, date: Long): AttendanceRecord? =
        appDao.getAttendanceForStudentOnDate(studentId, date)
    fun getAttendanceForDate(date: Long): Flow<List<AttendanceRecord>> = appDao.getAttendanceForDate(date)
    suspend fun insertAttendanceRecord(record: AttendanceRecord): Long = appDao.insertAttendanceRecord(record)

    // --- HOMEWORK ---
    fun getHomeworkForClassroom(classroomId: Long): Flow<List<Homework>> = appDao.getHomeworkForClassroom(classroomId)
    val allHomework: Flow<List<Homework>> = appDao.getAllHomework()
    suspend fun insertHomework(homework: Homework): Long = appDao.insertHomework(homework)
    suspend fun updateHomework(homework: Homework) = appDao.updateHomework(homework)
    suspend fun deleteHomework(homework: Homework) = appDao.deleteHomework(homework)

    // --- GRADES ---
    fun getGradesForStudent(studentId: Long): Flow<List<GradeRecord>> = appDao.getGradesForStudent(studentId)
    val allGrades: Flow<List<GradeRecord>> = appDao.getAllGrades()
    suspend fun insertGradeRecord(record: GradeRecord): Long = appDao.insertGradeRecord(record)
    suspend fun deleteGradeRecord(record: GradeRecord) = appDao.deleteGradeRecord(record)

    // --- LESSON PLANS ---
    fun getLessonPlansForClassroom(classroomId: Long): Flow<List<LessonPlan>> = appDao.getLessonPlansForClassroom(classroomId)
    val allLessonPlans: Flow<List<LessonPlan>> = appDao.getAllLessonPlans()
    suspend fun insertLessonPlan(lessonPlan: LessonPlan): Long = appDao.insertLessonPlan(lessonPlan)
    suspend fun deleteLessonPlan(lessonPlan: LessonPlan) = appDao.deleteLessonPlan(lessonPlan)

    // --- TIMETABLE ---
    val allTimetableSlots: Flow<List<TimetableSlot>> = appDao.getAllTimetableSlots()
    suspend fun insertTimetableSlot(slot: TimetableSlot): Long = appDao.insertTimetableSlot(slot)
    suspend fun deleteTimetableSlot(slot: TimetableSlot) = appDao.deleteTimetableSlot(slot)

    // --- TEACHER NOTES ---
    val allTeacherNotes: Flow<List<TeacherNote>> = appDao.getAllTeacherNotes()
    suspend fun insertTeacherNote(note: TeacherNote): Long = appDao.insertTeacherNote(note)
    suspend fun updateTeacherNote(note: TeacherNote) = appDao.updateTeacherNote(note)
    suspend fun deleteTeacherNote(note: TeacherNote) = appDao.deleteTeacherNote(note)

    // --- SCHOOL EVENTS ---
    val allSchoolEvents: Flow<List<SchoolEvent>> = appDao.getAllSchoolEvents()
    suspend fun insertSchoolEvent(event: SchoolEvent): Long = appDao.insertSchoolEvent(event)
    suspend fun deleteSchoolEvent(event: SchoolEvent) = appDao.deleteSchoolEvent(event)
}
