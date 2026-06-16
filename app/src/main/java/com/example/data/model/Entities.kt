package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// --- DAILY PLANNER ---
@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val dueDate: Long, // timestamp
    val priority: String = "MEDIUM", // LOW, MEDIUM, HIGH
    val isCompleted: Boolean = false,
    val recurrence: String = "NONE", // NONE, DAILY, WEEKLY, MONTHLY
    val notes: String = ""
)

// --- SMART SHOPPING LIST ---
@Entity(tableName = "shopping_items")
data class ShoppingItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String = "Grocery", // Grocery, Dairy, Fruits/Veg, Stationery, Household, Others
    val isPurchased: Boolean = false,
    val frequentCount: Int = 1,
    val addedDate: Long = System.currentTimeMillis()
)

// --- FAMILY MEMORY VAULT ---
@Entity(tableName = "family_memories")
data class FamilyMemory(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val caption: String,
    val desc: String = "",
    val date: Long,
    val imageResName: String = "", // Reference to predefined local drawable / assets
    val isFavorite: Boolean = false,
    val category: String = "General" // Birthday, Anniversary, School, Trip, General
)

// --- HOUSEHOLD EXPENSE TRACKER ---
@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val amount: Double,
    val isIncome: Boolean, // true = Income, false = Expense
    val category: String, // Salary, Teaching Supplies, Groceries, Utilities, Leisure, Others
    val date: Long,
    val notes: String = ""
)

@Entity(tableName = "savings_goals")
data class SavingsGoal(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val targetAmount: Double,
    val currentAmount: Double,
    val dueDate: Long
)

// --- TEACHER TOOLKIT ---
@Entity(tableName = "classrooms")
data class Classroom(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String, // e.g. "Grade 9-A Math", "Grade 10-C Science"
    val subject: String
)

@Entity(tableName = "students")
data class Student(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val classroomId: Long,
    val name: String,
    val rollNumber: String,
    val notes: String = ""
)

@Entity(tableName = "attendance")
data class AttendanceRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val date: Long, // timestamp (date only, e.g. start of day)
    val isPresent: Boolean
)

@Entity(tableName = "homework")
data class Homework(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val classroomId: Long,
    val title: String,
    val description: String = "",
    val dueDate: Long,
    val subject: String = "",
    val isCompleted: Boolean = false // marked as checked by teacher
)

@Entity(tableName = "grade_records")
data class GradeRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val examName: String, // e.g., "Term 1 Test"
    val marksObtained: Double,
    val maxMarks: Double,
    val date: Long
)

val GradeRecord.percentage: Double
    get() = if (maxMarks > 0) (marksObtained / maxMarks) * 100.0 else 0.0

val GradeRecord.letterGrade: String
    get() = when {
        percentage >= 90.0 -> "A"
        percentage >= 80.0 -> "B"
        percentage >= 70.0 -> "C"
        percentage >= 60.0 -> "D"
        else -> "F"
    }

@Entity(tableName = "lesson_plans")
data class LessonPlan(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val classroomId: Long,
    val title: String,
    val topic: String,
    val date: Long,
    val notes: String = "",
    val durationMinutes: Int = 45
)

@Entity(tableName = "timetable_slots")
data class TimetableSlot(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dayOfWeek: Int, // 1 = Monday, 2 = Tuesday, ..., 5 = Friday
    val startTime: String, // e.g., "08:30 AM"
    val endTime: String, // e.g., "09:15 AM"
    val subject: String,
    val className: String,
    val roomNumber: String = ""
)

@Entity(tableName = "teacher_notes")
data class TeacherNote(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val date: Long = System.currentTimeMillis(),
    val isPinned: Boolean = false
)

@Entity(tableName = "school_events")
data class SchoolEvent(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val date: Long,
    val category: String = "PTA" // PTA, Function, Holiday, ExamSchedule
)
