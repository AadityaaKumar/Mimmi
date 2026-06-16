package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.dao.AppDao
import com.example.data.model.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar

@Database(
    entities = [
        Task::class,
        ShoppingItem::class,
        FamilyMemory::class,
        Transaction::class,
        SavingsGoal::class,
        Classroom::class,
        Student::class,
        AttendanceRecord::class,
        Homework::class,
        GradeRecord::class,
        LessonPlan::class,
        TimetableSlot::class,
        TeacherNote::class,
        SchoolEvent::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDao(): AppDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "mom_care_db"
                )
                    .addCallback(AppDatabaseCallback(scope))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class AppDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateDatabase(database.appDao())
                }
            }
        }

        suspend fun populateDatabase(dao: AppDao) {
            val today = System.currentTimeMillis()
            val cal = Calendar.getInstance()

            // 1. Pre-populate Planner Tasks
            dao.insertTask(Task(title = "Syllabus review for Term-1 Tests", dueDate = today + 2 * 3600_000, priority = "HIGH", notes = "Include chemistry syllabus updates"))
            dao.insertTask(Task(title = "Buy fresh lavender or roses for desk", dueDate = today + 4 * 3600_000, priority = "LOW"))
            dao.insertTask(Task(title = "Review Aadityaa's research draft", dueDate = today + 24 * 3600_000, priority = "MEDIUM", notes = "Review before he sends to college reviewer"))
            dao.insertTask(Task(title = "Call grandma for weekly update", dueDate = today + 48 * 3600_000, priority = "LOW"))

            // 2. Pre-populate Shopping List
            dao.insertShoppingItem(ShoppingItem(name = "Organic Green Tea", category = "Grocery", isPurchased = false, frequentCount = 5))
            dao.insertShoppingItem(ShoppingItem(name = "Almond Milk (Unsweetened)", category = "Dairy", isPurchased = false, frequentCount = 3))
            dao.insertShoppingItem(ShoppingItem(name = "A4 Printing Paper", category = "Stationery", isPurchased = true, frequentCount = 2))
            dao.insertShoppingItem(ShoppingItem(name = "Fresh Strawberries", category = "Fruits/Veg", isPurchased = false, frequentCount = 4))
            dao.insertShoppingItem(ShoppingItem(name = "Premium Sticky Notes", category = "Stationery", isPurchased = false, frequentCount = 1))

            // 3. Pre-populate Classrooms
            val classId1 = dao.insertClassroom(Classroom(name = "Grade A - Chemistry", subject = "Science"))
            val classId2 = dao.insertClassroom(Classroom(name = "Grade B - Physics", subject = "Science"))

            // 4. Pre-populate Students & Grades & Attendance
            val studentsClass1 = listOf("Aanya Sharma", "Amit Patel", "Kabir Roy", "Diya Mehta", "Zayn Malik")
            studentsClass1.forEachIndexed { index, name ->
                val stdId = dao.insertStudent(Student(classroomId = classId1, name = name, rollNumber = "S10${index + 1}"))
                dao.insertAttendanceRecord(AttendanceRecord(studentId = stdId, date = today, isPresent = index % 4 != 0))
                dao.insertGradeRecord(GradeRecord(studentId = stdId, examName = "Unit Test 1", marksObtained = 17.0 + index, maxMarks = 20.0, date = today - 1000000))
            }

            val studentsClass2 = listOf("Liam Neeson", "Sofia Vergara", "Olivia Rodrigo", "Rohan Das")
            studentsClass2.forEachIndexed { index, name ->
                val stdId = dao.insertStudent(Student(classroomId = classId2, name = name, rollNumber = "S20${index + 1}"))
                dao.insertAttendanceRecord(AttendanceRecord(studentId = stdId, date = today, isPresent = true))
                dao.insertGradeRecord(GradeRecord(studentId = stdId, examName = "Midterm Exam", marksObtained = 78.0 + (index * 4), maxMarks = 100.0, date = today - 2000000))
            }

            // 5. Pre-populate Homework
            dao.insertHomework(Homework(classroomId = classId1, title = "Electrochemistry Exercise 3", description = "Solve problems 1-12 in notes", dueDate = today + 24 * 3600_000, subject = "Chemistry"))
            dao.insertHomework(Homework(classroomId = classId2, title = "Newton's Laws Project Outline", description = "Submit a 1-page proposal", dueDate = today + 48 * 3600_000, subject = "Physics", isCompleted = true))

            // 6. Pre-populate Lesson Plans
            dao.insertLessonPlan(LessonPlan(classroomId = classId1, title = "Introduction to Catalysis", topic = "Chemical Kinetics", date = today, notes = "Bring Demo catalysts (platinum grid, yeast experiment)"))
            dao.insertLessonPlan(LessonPlan(classroomId = classId2, title = "Torque and Angular Acceleration", topic = "Rotational Mechanics", date = today + 24 * 3600_000, notes = "Use spinning bicycle wheel demo"))

            // 7. Pre-populate Timetable Slots (1 = Mon, 2 = Tue, 3 = Wed, 4 = Thu, 5 = Fri)
            dao.insertTimetableSlot(TimetableSlot(dayOfWeek = 1, startTime = "08:30 AM", endTime = "09:15 AM", subject = "Chemistry", className = "Grade A", roomNumber = "Lab 4"))
            dao.insertTimetableSlot(TimetableSlot(dayOfWeek = 1, startTime = "10:30 AM", endTime = "11:15 AM", subject = "Physics", className = "Grade B", roomNumber = "Room 302"))
            dao.insertTimetableSlot(TimetableSlot(dayOfWeek = 2, startTime = "09:15 AM", endTime = "10:00 AM", subject = "Chemistry", className = "Grade A", roomNumber = "Lab 4"))
            dao.insertTimetableSlot(TimetableSlot(dayOfWeek = 3, startTime = "08:30 AM", endTime = "09:15 AM", subject = "Physics", className = "Grade B", roomNumber = "Room 302"))
            dao.insertTimetableSlot(TimetableSlot(dayOfWeek = 4, startTime = "11:15 AM", endTime = "12:00 PM", subject = "Chemistry Seminar", className = "Grade A", roomNumber = "Auditorium"))
            dao.insertTimetableSlot(TimetableSlot(dayOfWeek = 5, startTime = "01:30 PM", endTime = "02:15 PM", subject = "Doubt Clearing Session", className = "Grade B", roomNumber = "Room 302"))

            // 8. Pre-populate Transactions
            dao.insertTransaction(Transaction(title = "Monthly School Salary", amount = 4200.0, isIncome = true, category = "Salary", date = today - 5 * 86400_000))
            dao.insertTransaction(Transaction(title = "Whole Foods Grocery Stocking", amount = 142.50, isIncome = false, category = "Groceries", date = today - 3 * 86400_000))
            dao.insertTransaction(Transaction(title = "Laboratory Demonstration Kit", amount = 35.00, isIncome = false, category = "Teaching Supplies", date = today - 2 * 86400_000))
            dao.insertTransaction(Transaction(title = "Cozy Corner Lavender Candle", amount = 18.00, isIncome = false, category = "Leisure", date = today - 1 * 86400_000))

            // 9. Savings goals
            dao.insertSavingsGoal(SavingsGoal(name = "Family Summer Getaway", targetAmount = 2500.0, currentAmount = 1800.0, dueDate = today + 90 * 86400_000L))
            dao.insertSavingsGoal(SavingsGoal(name = "Advanced Interactive Smart Monitor", targetAmount = 600.0, currentAmount = 150.0, dueDate = today + 45 * 86400_000L))

            // 10. Pre-populate Family Memories
            dao.insertMemory(FamilyMemory(caption = "Graduation Hug", desc = "When I walked the stage and saw Mom's proud, teary-eyed smile. Best day of my life.", date = today - 30 * 86400_000, category = "Daily", isFavorite = true))
            dao.insertMemory(FamilyMemory(caption = "Warm Sunday Pancake Breakfast", desc = "Messy kitchens, endless maple syrup, and classical music playing softly in the background.", date = today - 15 * 86400_000, category = "Daily"))
            dao.insertMemory(FamilyMemory(caption = "Mom's 42nd Birthday Celebration Idea", desc = "Draft outline for the perfect family get-together. Aadityaa's secret planning board!", date = today - 1 * 86400_000, category = "Birthday", isFavorite = true))

            // 11. Pre-populate School Events
            dao.insertSchoolEvent(SchoolEvent(title = "General PTA Session (Chemistry Updates)", description = "Meet with parents of Grade-A block to discuss upcoming Term 1 finals.", date = today + 3 * 86400_000, category = "PTA"))
            dao.insertSchoolEvent(SchoolEvent(title = "Annual Science Fair Exhibition", description = "Student projects displayed in the main hall. Chief Guest visiting after lunch.", date = today + 7 * 86400_000, category = "Function"))
            dao.insertSchoolEvent(SchoolEvent(title = "National Teacher Day Holiday", description = "School off for students. Rest and self-care day!", date = today + 14 * 86400_000, category = "Holiday"))

            // 12. Pre-populate Teacher Notes
            dao.insertTeacherNote(TeacherNote(title = "Ideas for Science Lab upgrade", content = "1. Ask desk for localized fume exhaust tubes.\n2. Purchase updated molecular model kits for grade 10 organic group.", date = today - 2 * 3600_000, isPinned = true))
            dao.insertTeacherNote(TeacherNote(title = "Encouragement note for Zayn", content = "Zayn was struggling with chemistry equations last week, but got 100% on the atomic model practice today! Write a gold star note on his handbook.", date = today - 1 * 3600_000))
        }
    }
}
