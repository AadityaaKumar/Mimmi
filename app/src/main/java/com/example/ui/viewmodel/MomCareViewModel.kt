package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.*
import com.example.data.repository.AppRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar

@OptIn(ExperimentalCoroutinesApi::class)
class MomCareViewModel(private val repository: AppRepository) : ViewModel() {

    // --- DAILY PLANNER ---
    val tasks: StateFlow<List<Task>> = repository.allTasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addTask(title: String, dueDate: Long, priority: String, recurrence: String, notes: String = "") {
        viewModelScope.launch {
            repository.insertTask(Task(title = title, dueDate = dueDate, priority = priority, recurrence = recurrence, notes = notes))
        }
    }

    fun toggleTaskCompletion(task: Task) {
        viewModelScope.launch {
            repository.updateTask(task.copy(isCompleted = !task.isCompleted))
        }
    }

    fun updateTask(task: Task) {
        viewModelScope.launch {
            repository.updateTask(task)
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            repository.deleteTask(task)
        }
    }


    // --- SMART SHOPPING LIST ---
    val shoppingItems: StateFlow<List<ShoppingItem>> = repository.allShoppingItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addShoppingItem(name: String, category: String) {
        viewModelScope.launch {
            val existing = shoppingItems.value.firstOrNull { it.name.equals(name, ignoreCase = true) }
            if (existing != null) {
                repository.updateShoppingItem(existing.copy(frequentCount = existing.frequentCount + 1, isPurchased = false))
            } else {
                repository.insertShoppingItem(ShoppingItem(name = name, category = category))
            }
        }
    }

    fun toggleShoppingItem(item: ShoppingItem) {
        viewModelScope.launch {
            repository.updateShoppingItem(item.copy(isPurchased = !item.isPurchased))
        }
    }

    fun deleteShoppingItem(item: ShoppingItem) {
        viewModelScope.launch {
            repository.deleteShoppingItem(item)
        }
    }


    // --- FAMILY MEMORY VAULT ---
    val memories: StateFlow<List<FamilyMemory>> = repository.allMemories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addMemory(caption: String, desc: String, category: String, isFavorite: Boolean) {
        viewModelScope.launch {
            repository.insertMemory(FamilyMemory(caption = caption, desc = desc, date = System.currentTimeMillis(), category = category, isFavorite = isFavorite))
        }
    }

    fun toggleMemoryFavorite(memory: FamilyMemory) {
        viewModelScope.launch {
            repository.updateMemory(memory.copy(isFavorite = !memory.isFavorite))
        }
    }

    fun deleteMemory(memory: FamilyMemory) {
        viewModelScope.launch {
            repository.deleteMemory(memory)
        }
    }


    // --- HOUSEHOLD TRANSATIONS & SAVINGS ---
    val transactions: StateFlow<List<Transaction>> = repository.allTransactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savingsGoals: StateFlow<List<SavingsGoal>> = repository.allSavingsGoals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addTransaction(title: String, amount: Double, isIncome: Boolean, category: String, notes: String = "") {
        viewModelScope.launch {
            repository.insertTransaction(Transaction(title = title, amount = amount, isIncome = isIncome, category = category, date = System.currentTimeMillis(), notes = notes))
        }
    }

    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            repository.deleteTransaction(transaction)
        }
    }

    fun addSavingsGoal(name: String, targetAmount: Double, currentAmount: Double, dueDate: Long) {
        viewModelScope.launch {
            repository.insertSavingsGoal(SavingsGoal(name = name, targetAmount = targetAmount, currentAmount = currentAmount, dueDate = dueDate))
        }
    }

    fun depositToSavingsGoal(goal: SavingsGoal, amount: Double) {
        viewModelScope.launch {
            val updatedAmount = (goal.currentAmount + amount).coerceAtMost(goal.targetAmount)
            repository.updateSavingsGoal(goal.copy(currentAmount = updatedAmount))
        }
    }

    fun deleteSavingsGoal(goal: SavingsGoal) {
        viewModelScope.launch {
            repository.deleteSavingsGoal(goal)
        }
    }


    // --- CLASSROOMS & STUDENTS ---
    val classrooms: StateFlow<List<Classroom>> = repository.classrooms
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedClassroom = MutableStateFlow<Classroom?>(null)
    val selectedClassroom: StateFlow<Classroom?> = _selectedClassroom.asStateFlow()

    fun selectClassroom(classroom: Classroom?) {
        _selectedClassroom.value = classroom
    }

    fun addClassroom(name: String, subject: String) {
        viewModelScope.launch {
            val id = repository.insertClassroom(Classroom(name = name, subject = subject))
            if (_selectedClassroom.value == null) {
                _selectedClassroom.value = Classroom(id = id, name = name, subject = subject)
            }
        }
    }

    fun deleteClassroom(classroom: Classroom) {
        viewModelScope.launch {
            repository.deleteClassroom(classroom)
            if (_selectedClassroom.value?.id == classroom.id) {
                _selectedClassroom.value = null
            }
        }
    }

    // Students for current classroom
    val studentsInSelectedClassroom: StateFlow<List<Student>> = _selectedClassroom
        .flatMapLatest { classroom ->
            if (classroom != null) {
                repository.getStudentsForClassroom(classroom.id)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addStudentToSelectedClass(name: String, rollNo: String, notes: String = "") {
        val classroom = _selectedClassroom.value ?: return
        viewModelScope.launch {
            repository.insertStudent(Student(classroomId = classroom.id, name = name, rollNumber = rollNo, notes = notes))
        }
    }

    fun deleteStudent(student: Student) {
        viewModelScope.launch {
            repository.deleteStudent(student)
        }
    }


    // --- ATTENDANCE TRACKING ---
    private val _attendanceDate = MutableStateFlow<Long>(System.currentTimeMillis())
    val attendanceDate: StateFlow<Long> = _attendanceDate.asStateFlow()

    fun setAttendanceDate(timestamp: Long) {
        _attendanceDate.value = timestamp
    }

    // Map studentId to isPresent record on selected date
    private val _currentDayAttendance = MutableStateFlow<Map<Long, Boolean>>(emptyMap())
    val currentDayAttendance: StateFlow<Map<Long, Boolean>> = _currentDayAttendance.asStateFlow()

    fun loadAttendanceForDate() {
        val dateValue = _attendanceDate.value
        val students = studentsInSelectedClassroom.value
        viewModelScope.launch {
            val attendanceMap = mutableMapOf<Long, Boolean>()
            students.forEach { student ->
                val record = repository.getAttendanceForStudentOnDate(student.id, dateValue)
                attendanceMap[student.id] = record?.isPresent ?: true // default to present
            }
            _currentDayAttendance.value = attendanceMap
        }
    }

    fun toggleStudentAttendance(studentId: Long) {
        val current = _currentDayAttendance.value.toMutableMap()
        val currentStatus = current[studentId] ?: true
        current[studentId] = !currentStatus
        _currentDayAttendance.value = current
    }

    fun saveAttendance() {
        val dateValue = _attendanceDate.value
        viewModelScope.launch {
            _currentDayAttendance.value.forEach { (studentId, isPresent) ->
                // Check if existing record
                val existing = repository.getAttendanceForStudentOnDate(studentId, dateValue)
                val record = if (existing != null) {
                    existing.copy(isPresent = isPresent)
                } else {
                    AttendanceRecord(studentId = studentId, date = dateValue, isPresent = isPresent)
                }
                repository.insertAttendanceRecord(record)
            }
        }
    }


    // --- HOMEWORK ---
    val homeworkInSelectedClassroom: StateFlow<List<Homework>> = _selectedClassroom
        .flatMapLatest { classroom ->
            if (classroom != null) {
                repository.getHomeworkForClassroom(classroom.id)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addHomeworkToSelectedClass(title: String, desc: String, dueDate: Long, subject: String) {
        val classroom = _selectedClassroom.value ?: return
        viewModelScope.launch {
            repository.insertHomework(Homework(classroomId = classroom.id, title = title, description = desc, dueDate = dueDate, subject = subject))
        }
    }

    fun toggleHomeworkCompletion(homework: Homework) {
        viewModelScope.launch {
            repository.updateHomework(homework.copy(isCompleted = !homework.isCompleted))
        }
    }

    fun deleteHomework(homework: Homework) {
        viewModelScope.launch {
            repository.deleteHomework(homework)
        }
    }


    // --- EXAM & GRADES ---
    val allGrades: StateFlow<List<GradeRecord>> = repository.allGrades
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addGradeRecord(studentId: Long, examName: String, marks: Double, maxMarks: Double) {
        viewModelScope.launch {
            repository.insertGradeRecord(GradeRecord(studentId = studentId, examName = examName, marksObtained = marks, maxMarks = maxMarks, date = System.currentTimeMillis()))
        }
    }

    fun deleteGradeRecord(record: GradeRecord) {
        viewModelScope.launch {
            repository.deleteGradeRecord(record)
        }
    }


    // --- LESSON PLANS ---
    val lessonPlansInSelectedClassroom: StateFlow<List<LessonPlan>> = _selectedClassroom
        .flatMapLatest { classroom ->
            if (classroom != null) {
                repository.getLessonPlansForClassroom(classroom.id)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addLessonPlanToSelectedClass(title: String, topic: String, date: Long, notes: String) {
        val classroom = _selectedClassroom.value ?: return
        viewModelScope.launch {
            repository.insertLessonPlan(LessonPlan(classroomId = classroom.id, title = title, topic = topic, date = date, notes = notes))
        }
    }

    fun deleteLessonPlan(lessonPlan: LessonPlan) {
        viewModelScope.launch {
            repository.deleteLessonPlan(lessonPlan)
        }
    }


    // --- TIMETABLE SCHEDULER ---
    val timetableSlots: StateFlow<List<TimetableSlot>> = repository.allTimetableSlots
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addTimetableSlot(dayOfWeek: Int, start: String, end: String, subject: String, className: String, room: String) {
        viewModelScope.launch {
            repository.insertTimetableSlot(TimetableSlot(dayOfWeek = dayOfWeek, startTime = start, endTime = end, className = className, subject = subject, roomNumber = room))
        }
    }

    fun deleteTimetableSlot(slot: TimetableSlot) {
        viewModelScope.launch {
            repository.deleteTimetableSlot(slot)
        }
    }


    // --- TEACHER NOTES ---
    val notes: StateFlow<List<TeacherNote>> = repository.allTeacherNotes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addTeacherNote(title: String, content: String, isPinned: Boolean = false) {
        viewModelScope.launch {
            repository.insertTeacherNote(TeacherNote(title = title, content = content, isPinned = isPinned))
        }
    }

    fun toggleNotePin(note: TeacherNote) {
        viewModelScope.launch {
            repository.updateTeacherNote(note.copy(isPinned = !note.isPinned))
        }
    }

    fun deleteTeacherNote(note: TeacherNote) {
        viewModelScope.launch {
            repository.deleteTeacherNote(note)
        }
    }


    // --- CALENDAR & EVENTS ---
    val schoolEvents: StateFlow<List<SchoolEvent>> = repository.allSchoolEvents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addSchoolEvent(title: String, description: String, date: Long, category: String) {
        viewModelScope.launch {
            repository.insertSchoolEvent(SchoolEvent(title = title, description = description, date = date, category = category))
        }
    }

    fun deleteSchoolEvent(event: SchoolEvent) {
        viewModelScope.launch {
            repository.deleteSchoolEvent(event)
        }
    }


    // --- MOCK SMART VOICE ASSISTANT ---
    private val _voiceAssistantLog = MutableStateFlow<List<String>>(
        listOf("Hello Mom! Tap the microphone below or try typing a voice command.", "Example commands:", "• 'Add Organic Milk to shopping list'", "• 'Create task Grade Exams tomorrow'")
    )
    val voiceAssistantLog: StateFlow<List<String>> = _voiceAssistantLog.asStateFlow()

    fun processVoiceInput(input: String) {
        if (input.isBlank()) return

        val trimmed = input.trim()
        val log = _voiceAssistantLog.value.toMutableList()
        log.add("🎤 You said: \"$trimmed\"")

        // Parse command with intelligent heuristics
        var response = "I couldn't quite parse that. Try saying 'Add [item] to shopping list' or 'Create task [task title]'."

        val lower = trimmed.lowercase()
        when {
            lower.contains("add") && lower.contains("to shopping list") -> {
                val match = Regex("add (.*?) to shopping list", RegexOption.IGNORE_CASE).find(trimmed)
                val item = match?.groupValues?.get(1) ?: trimmed.replace("add", "", true).replace("to shopping list", "", true).trim()
                if (item.isNotBlank()) {
                    addShoppingItem(item.replace("list", "").trim(), "Grocery")
                    response = "🛒 Added \"$item\" to your Smart Shopping List!"
                }
            }
            lower.contains("create task") || lower.contains("add task") -> {
                val title = trimmed.replace("create task", "", true).replace("add task", "", true).trim()
                if (title.isNotBlank()) {
                    val cal = Calendar.getInstance()
                    if (lower.contains("tomorrow")) {
                        cal.add(Calendar.DAY_OF_YEAR, 1)
                    }
                    val cleanTitle = title.replace("tomorrow", "", true).trim()
                    addTask(cleanTitle, cal.timeInMillis, "MEDIUM", "NONE")
                    response = "📅 Added task \"$cleanTitle\" to your Daily Planner!"
                }
            }
            lower.contains("add class") || lower.contains("create class") -> {
                val match = trimmed.replace("add class", "", true).replace("create class", "", true).trim()
                if (match.isNotBlank()) {
                    addClassroom(match, "General")
                    response = "🏫 Created new class: \"$match\"!"
                }
            }
            lower.contains("add note") || lower.contains("create note") -> {
                val match = trimmed.replace("add note", "", true).replace("create note", "", true).trim()
                if (match.isNotBlank()) {
                    addTeacherNote("Quick Voice Note", match)
                    response = "📝 Saved a quick note: \"$match\"!"
                }
            }
            lower.contains("hello") || lower.contains("hi mom") -> {
                response = "Hi Mom! ❤️ I'm here to help you coordinate your busy day as a teacher and support our family."
            }
        }

        log.add("✨ Response: $response")
        _voiceAssistantLog.value = log
    }
}

class MomCareViewModelFactory(private val repository: AppRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MomCareViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MomCareViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
