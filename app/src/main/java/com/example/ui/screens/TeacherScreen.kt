package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.MomCareViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun TeacherScreen(viewModel: MomCareViewModel) {
    val classrooms by viewModel.classrooms.collectAsState()
    val selectedClass by viewModel.selectedClassroom.collectAsState()

    var activeSubTool by remember { mutableStateOf<String?>(null) } // null = Main toolkit grid, or Class list
    var showAddClassDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.fillMaxSize().testTag("teacher_screen"),
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            // Main navigation back action
            if (activeSubTool != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clickable { activeSubTool = null }
                        .padding(vertical = 4.dp)
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Main Toolkit Room", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
                Spacer(modifier = Modifier.height(10.dp))
            } else {
                // Header
                Text(
                    text = "Teacher Toolkit Room",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Consolidated utilities for Mom's chemistry classes.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(14.dp))
            }

            if (activeSubTool == null) {
                // Class Selector Header
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("ACTIVE WORKING BLOCK", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            Text(
                                "Add Subject +",
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.clickable { showAddClassDialog = true }
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        if (classrooms.isEmpty()) {
                            Text("No teaching blocks added. Tab 'Add Subject' above.", fontSize = 12.sp, color = Color.Gray)
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                classrooms.forEach { cls ->
                                    val isSelected = selectedClass?.id == cls.id
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                if (isSelected) MaterialTheme.colorScheme.primary else Color.LightGray.copy(alpha = 0.25f)
                                            )
                                            .clickable { viewModel.selectClassroom(cls) }
                                            .padding(horizontal = 14.dp, vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = cls.name,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text("Academic Modules", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))

                // Toolkit utilities options
                val tools = listOf(
                    ToolModel("Class & Students", Icons.Default.PeopleOutline, "students", PastelBlue),
                    ToolModel("Attendance Tracker", Icons.Default.EventAvailable, "attendance", LavenderPrimary),
                    ToolModel("Homework Board", Icons.Default.MenuBook, "homework", PinkAccent),
                    ToolModel("Lesson Outlines", Icons.Default.BookmarkBorder, "lessons", Color(0xFF4CAF50)),
                    ToolModel("Exams & Grades", Icons.Default.Grading, "grades", Color(0xFFFF9800)),
                    ToolModel("Weekly Timetable", Icons.Default.Schedule, "timetable", Color(0xFFE91E63)),
                    ToolModel("Quick Notes", Icons.Default.NoteAlt, "notes", LavenderSecondary),
                    ToolModel("School Events", Icons.Default.Campaign, "events", PastelBlue)
                )

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(tools) { tool ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(1.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(95.dp)
                                .clickable {
                                    if (selectedClass != null || listOf("timetable", "notes", "events").contains(tool.id)) {
                                        activeSubTool = tool.id
                                    }
                                }
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp).fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(tool.color.copy(alpha = 0.12f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(tool.icon, contentDescription = null, tint = tool.color, modifier = Modifier.size(20.dp))
                                }
                                Column {
                                    Text(tool.title, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    if (selectedClass == null && !listOf("timetable", "notes", "events").contains(tool.id)) {
                                        Text("Select class first", fontSize = 9.sp, color = Color.Red, fontWeight = FontWeight.Bold)
                                    } else {
                                        Text("Click to open", fontSize = 9.sp, color = Color.Gray)
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Open Sub-Tool panel matching active toggle
                Box(modifier = Modifier.weight(1f)) {
                    when (activeSubTool) {
                        "students" -> SelectedClassStudentsView(viewModel)
                        "attendance" -> SelectedClassAttendanceView(viewModel)
                        "homework" -> SelectedClassHomeworkView(viewModel)
                        "lessons" -> SelectedClassLessonPlansView(viewModel)
                        "grades" -> SelectedClassGradesView(viewModel)
                        "timetable" -> TimetableView(viewModel)
                        "notes" -> TeacherNotesView(viewModel)
                        "events" -> SchoolEventsView(viewModel)
                    }
                }
            }
        }
    }

    if (showAddClassDialog) {
        var className by remember { mutableStateOf("") }
        var classSubject by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddClassDialog = false },
            title = { Text("Setup New Working Block", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = className,
                        onValueChange = { className = it },
                        label = { Text("Classroom Name") },
                        placeholder = { Text("e.g. Grade 9-A Chemistry") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("add_classroom_input")
                    )
                    OutlinedTextField(
                        value = classSubject,
                        onValueChange = { classSubject = it },
                        label = { Text("Subject Area") },
                        placeholder = { Text("e.g. Organic Science") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (className.isNotBlank() && classSubject.isNotBlank()) {
                        viewModel.addClassroom(className, classSubject)
                        showAddClassDialog = false
                    }
                }) {
                    Text("Save Subject")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddClassDialog = false }) {
                    Text("Discard")
                }
            }
        )
    }
}

// ------ TOOLKITS DETAILED IMPLEMENTATION SCREENS -------

@Composable
fun SelectedClassStudentsView(viewModel: MomCareViewModel) {
    val selectedClass by viewModel.selectedClassroom.collectAsState()
    val students by viewModel.studentsInSelectedClassroom.collectAsState()
    var showAddStudentDialog by remember { mutableStateOf(false) }

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("${selectedClass?.name} - Students", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Button(onClick = { showAddStudentDialog = true }, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)) {
                Text("+ Roll student", fontSize = 11.sp)
            }
        }
        Spacer(modifier = Modifier.height(10.dp))

        if (students.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                Text("No student accounts rolled in this class.", color = Color.Gray)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(students) { student ->
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(32.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(student.rollNumber, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(student.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                if (student.notes.isNotBlank()) {
                                    Text(student.notes, fontSize = 10.sp, color = Color.Gray)
                                }
                            }
                            IconButton(onClick = { viewModel.deleteStudent(student) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.LightGray, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddStudentDialog) {
        var name by remember { mutableStateOf("") }
        var rollNo by remember { mutableStateOf("") }
        var notes by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddStudentDialog = false },
            title = { Text("Enroll Student Candidate", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, singleLine = true)
                    OutlinedTextField(value = rollNo, onValueChange = { rollNo = it }, label = { Text("Roll Number") }, singleLine = true)
                    OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Parent Bio details") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (name.isNotBlank() && rollNo.isNotBlank()) {
                        viewModel.addStudentToSelectedClass(name, rollNo, notes)
                        showAddStudentDialog = false
                    }
                }) {
                    Text("Enroll")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddStudentDialog = false }) { Text("Discard") }
            }
        )
    }
}

@Composable
fun SelectedClassAttendanceView(viewModel: MomCareViewModel) {
    val selectedClass by viewModel.selectedClassroom.collectAsState()
    val students by viewModel.studentsInSelectedClassroom.collectAsState()
    val attendanceMap by viewModel.currentDayAttendance.collectAsState()
    val attendanceDate by viewModel.attendanceDate.collectAsState()

    LaunchedEffect(students, attendanceDate) {
        viewModel.loadAttendanceForDate()
    }

    val dateString = SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault()).format(Date(attendanceDate))

    Column {
        Text("${selectedClass?.name} - Attendance Tracker", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text("Active Date: $dateString", fontSize = 11.sp, color = Color.Gray)

        Spacer(modifier = Modifier.height(12.dp))

        if (students.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                Text("Enroll students before taking attendance.", color = Color.Gray)
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(students) { student ->
                    val isPresent = attendanceMap[student.id] ?: true
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(student.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("Roll: ${student.rollNumber}", fontSize = 10.sp, color = Color.Gray)
                            }
                            Button(
                                onClick = { viewModel.toggleStudentAttendance(student.id) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isPresent) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                                    contentColor = if (isPresent) Color(0xFF4CAF50) else Color(0xFFE51C23)
                                )
                            ) {
                                Text(if (isPresent) "PRESENT" else "ABSENT", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = { viewModel.saveAttendance() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save Attendance Records")
            }
        }
    }
}

@Composable
fun SelectedClassHomeworkView(viewModel: MomCareViewModel) {
    val selectedClass by viewModel.selectedClassroom.collectAsState()
    val homeworkList by viewModel.homeworkInSelectedClassroom.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("${selectedClass?.name} - Homework Assignments", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Button(onClick = { showAddDialog = true }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) {
                Text("+ Issue", fontSize = 11.sp)
            }
        }
        Spacer(modifier = Modifier.height(10.dp))

        if (homeworkList.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                Text("No homework issued to this class yet.", color = Color.Gray)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(homeworkList) { hm ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (hm.isCompleted) Color(0xFFFAF9FF) else MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = hm.isCompleted, onCheckedChange = { viewModel.toggleHomeworkCompletion(hm) })
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(hm.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(hm.description, fontSize = 11.sp, color = Color.Gray)
                                Text("Deadline: ${SimpleDateFormat("MMM dd", Locale.getDefault()).format(Date(hm.dueDate))}", fontSize = 9.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            }
                            IconButton(onClick = { viewModel.deleteHomework(hm) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.LightGray)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Issue Homework Assignment", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Topic Assignment") }, singleLine = true)
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description instructions") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank()) {
                        viewModel.addHomeworkToSelectedClass(title, desc, System.currentTimeMillis() + 86400000L, selectedClass?.subject ?: "")
                        showAddDialog = false
                    }
                }) {
                    Text("Issue")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Discard") }
            }
        )
    }
}

@Composable
fun SelectedClassLessonPlansView(viewModel: MomCareViewModel) {
    val selectedClass by viewModel.selectedClassroom.collectAsState()
    val plans by viewModel.lessonPlansInSelectedClassroom.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("${selectedClass?.name} - Lesson Planner", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Button(onClick = { showAddDialog = true }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) {
                Text("+ Plan", fontSize = 11.sp)
            }
        }
        Spacer(modifier = Modifier.height(10.dp))

        if (plans.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                Text("No lecture plan outline mapped yet.", color = Color.Gray)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(plans) { plan ->
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(plan.title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                IconButton(onClick = { viewModel.deleteLessonPlan(plan) }) {
                                    Icon(Icons.Default.Delete, contentDescription = null, tint = Color.LightGray)
                                }
                            }
                            Text("Topic area: ${plan.topic}", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(plan.notes, fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var topic by remember { mutableStateOf("") }
        var notes by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Draft Lesson Outline", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Lecture Title") }, singleLine = true)
                    OutlinedTextField(value = topic, onValueChange = { topic = it }, label = { Text("Syllabus Topic") }, singleLine = true)
                    OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Teaching demonstrations / notes") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank() && topic.isNotBlank()) {
                        viewModel.addLessonPlanToSelectedClass(title, topic, System.currentTimeMillis(), notes)
                        showAddDialog = false
                    }
                }) {
                    Text("Draft")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Discard") }
            }
        )
    }
}

@Composable
fun SelectedClassGradesView(viewModel: MomCareViewModel) {
    val selectedClass by viewModel.selectedClassroom.collectAsState()
    val students by viewModel.studentsInSelectedClassroom.collectAsState()
    val grades by viewModel.allGrades.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("${selectedClass?.name} - Performance Ledger", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Button(onClick = { showAddDialog = true }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) {
                Text("+ Exam Result", fontSize = 11.sp)
            }
        }
        Spacer(modifier = Modifier.height(10.dp))

        if (grades.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                Text("No exam entries recorded.", color = Color.Gray)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(grades) { record ->
                    val studentName = students.firstOrNull { it.id == record.studentId }?.name ?: "Student Candidate"
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(36.dp).clip(CircleShape).background(Color(0xFFFFF3E0)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(record.letterGrade, fontWeight = FontWeight.Bold, color = Color(0xFFFF9800))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(studentName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("${record.examName} • Scored ${record.marksObtained}/${record.maxMarks}", fontSize = 11.sp, color = Color.Gray)
                            }
                            IconButton(onClick = { viewModel.deleteGradeRecord(record) }) {
                                Icon(Icons.Default.Delete, contentDescription = null, tint = Color.LightGray)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var studentSelected by remember { mutableStateOf<Student?>(null) }
        var examName by remember { mutableStateOf("") }
        var marks by remember { mutableStateOf("") }
        var maxMarks by remember { mutableStateOf("") }
        var dropdownExpanded by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Log Performance Record", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Manual Selector
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = studentSelected?.name ?: "Select student...",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Student") },
                            trailingIcon = { IconButton(onClick = { dropdownExpanded = true }) { Icon(Icons.Default.ArrowDropDown, contentDescription = null) } },
                            modifier = Modifier.fillMaxWidth().clickable { dropdownExpanded = true }
                        )
                        DropdownMenu(expanded = dropdownExpanded, onDismissRequest = { dropdownExpanded = false }) {
                            students.forEach { s ->
                                DropdownMenuItem(text = { Text(s.name) }, onClick = { studentSelected = s; dropdownExpanded = false })
                            }
                        }
                    }

                    OutlinedTextField(value = examName, onValueChange = { examName = it }, label = { Text("Assessment / Exam Name") }, singleLine = true)
                    OutlinedTextField(value = marks, onValueChange = { marks = it }, label = { Text("Marks Secured") }, singleLine = true)
                    OutlinedTextField(value = maxMarks, onValueChange = { maxMarks = it }, label = { Text("Max Marks Available") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val m = marks.toDoubleOrNull()
                    val mx = maxMarks.toDoubleOrNull()
                    val st = studentSelected
                    if (st != null && examName.isNotBlank() && m != null && mx != null) {
                        viewModel.addGradeRecord(st.id, examName, m, mx)
                        showAddDialog = false
                    }
                }) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Discard") }
            }
        )
    }
}

@Composable
fun TimetableView(viewModel: MomCareViewModel) {
    val timetable by viewModel.timetableSlots.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    val daysText = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday")

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Weekly School Timetable", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Button(onClick = { showAddDialog = true }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) {
                Text("+ Slot", fontSize = 11.sp)
            }
        }
        Spacer(modifier = Modifier.height(10.dp))

        if (timetable.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                Text("Timetable is vacant. Click '+' to load hours.", color = Color.Gray)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                daysText.forEachIndexed { index, day ->
                    val daySlots = timetable.filter { it.dayOfWeek == index + 1 }
                    if (daySlots.isNotEmpty()) {
                        item {
                            Text(day, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                        items(daySlots) { slot ->
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Schedule, contentDescription = null, tint = PastelBlue, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${slot.startTime} - ${slot.endTime}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                                        Text("${slot.subject} (${slot.className})", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        if (slot.roomNumber.isNotBlank()) {
                                            Text("Room: ${slot.roomNumber}", fontSize = 10.sp, color = Color.Gray)
                                        }
                                    }
                                    IconButton(onClick = { viewModel.deleteTimetableSlot(slot) }) {
                                        Icon(Icons.Default.Delete, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var selectedDayIndex by remember { mutableIntStateOf(1) }
        var start by remember { mutableStateOf("") }
        var end by remember { mutableStateOf("") }
        var subject by remember { mutableStateOf("") }
        var className by remember { mutableStateOf("") }
        var room by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Schedule Timetable Period", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column {
                        Text("Day of week", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            (1..5).forEach { d ->
                                FilterChip(
                                    selected = selectedDayIndex == d,
                                    onClick = { selectedDayIndex = d },
                                    label = { Text(daysText[d - 1].take(3)) }
                                )
                            }
                        }
                    }

                    OutlinedTextField(value = start, onValueChange = { start = it }, label = { Text("Start Time (e.g., 08:30 AM)") }, singleLine = true)
                    OutlinedTextField(value = end, onValueChange = { end = it }, label = { Text("End Time (e.g., 09:15 AM)") }, singleLine = true)
                    OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject Area") }, singleLine = true)
                    OutlinedTextField(value = className, onValueChange = { className = it }, label = { Text("Working Block Grade") }, singleLine = true)
                    OutlinedTextField(value = room, onValueChange = { room = it }, label = { Text("Room / Hall") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (start.isNotBlank() && end.isNotBlank() && subject.isNotBlank() && className.isNotBlank()) {
                        viewModel.addTimetableSlot(selectedDayIndex, start, end, subject, className, room)
                        showAddDialog = false
                    }
                }) {
                    Text("Schedule")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Discard") }
            }
        )
    }
}

@Composable
fun TeacherNotesView(viewModel: MomCareViewModel) {
    val notes by viewModel.notes.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Quick School Notes", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Button(onClick = { showAddDialog = true }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) {
                Text("+ Note", fontSize = 11.sp)
            }
        }
        Spacer(modifier = Modifier.height(10.dp))

        if (notes.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                Text("Notes desk is vacant.", color = Color.Gray)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(notes) { note ->
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { viewModel.toggleNotePin(note) }) {
                                        Icon(
                                            imageVector = if (note.isPinned) Icons.Default.PushPin else Icons.Default.PushPin,
                                            contentDescription = null,
                                            tint = if (note.isPinned) PinkAccent else Color.LightGray
                                        )
                                    }
                                    Text(note.title, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                                }
                                IconButton(onClick = { viewModel.deleteTeacherNote(note) }) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = Color.LightGray)
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(note.content, fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var body by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Log Desk Note", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true)
                    OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Body content notes...") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank() && body.isNotBlank()) {
                        viewModel.addTeacherNote(title, body)
                        showAddDialog = false
                    }
                }) {
                    Text("Pin Note")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Discard") }
            }
        )
    }
}

@Composable
fun SchoolEventsView(viewModel: MomCareViewModel) {
    val events by viewModel.schoolEvents.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("School Calendar Events", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Button(onClick = { showAddDialog = true }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) {
                Text("+ Event", fontSize = 11.sp)
            }
        }
        Spacer(modifier = Modifier.height(10.dp))

        if (events.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                Text("No calendar schedules present.", color = Color.Gray)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(events) { ev ->
                    val sdf = SimpleDateFormat("MMM dd, yyyy h:mm a", Locale.getDefault()).format(Date(ev.date))
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(36.dp).clip(RoundedCornerShape(8.dp)).background(PastelBlue.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Event, contentDescription = null, tint = PastelBlue)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ev.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(ev.description, fontSize = 11.sp, color = Color.Gray)
                                Text(sdf, fontSize = 9.sp, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                            }
                            IconButton(onClick = { viewModel.deleteSchoolEvent(ev) }) {
                                Icon(Icons.Default.Delete, contentDescription = null, tint = Color.LightGray)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("PTA") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Log New Calendar Event", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Event Name") }, singleLine = true)
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") })
                    Column {
                        Text("Category Tag", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf("PTA", "Holiday", "Function", "ExamSchedule").forEach { cat ->
                                FilterChip(
                                    selected = category == cat,
                                    onClick = { category = cat },
                                    label = { Text(cat) }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank()) {
                        viewModel.addSchoolEvent(title, desc, System.currentTimeMillis() + 86400000L * 3L, category)
                        showAddDialog = false
                    }
                }) {
                    Text("Schedule")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Discard") }
            }
        )
    }
}

// Data holder
data class ToolModel(
    val title: String,
    val icon: ImageVector,
    val id: String,
    val color: Color
)
