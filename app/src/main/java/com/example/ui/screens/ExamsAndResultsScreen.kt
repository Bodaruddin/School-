package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Publish
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.ExamEntity
import com.example.data.local.ExamMarkEntity
import com.example.data.local.ExamSubjectEntity
import com.example.data.model.AcademicGradeHelper
import com.example.data.model.UserRole
import com.example.data.repository.SchoolRepository
import com.example.ui.components.CampusCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PdfReadyDialog
import com.example.ui.components.StatusPill
import com.example.ui.components.SubScreenHeader
import com.example.ui.theme.LocalCampusColors
import com.example.ui.theme.PrimaryPurple
import com.example.ui.viewmodel.SchoolAppState
import com.example.utils.PdfAndExportUtils
import java.io.File
import java.util.Locale

@Composable
fun ExamsAndResultsScreen(
    state: SchoolAppState,
    initialTab: Int = 0,
    canCreateExams: Boolean,
    canEnterMarks: Boolean,
    canEditMarks: Boolean,
    assignedClassesOnly: Set<String>? = null,
    onBack: () -> Unit,
    onSaveExam: (ExamEntity, List<ExamSubjectEntity>) -> Unit,
    onTogglePublish: (ExamEntity) -> Unit,
    onSaveMarks: (List<ExamMarkEntity>) -> Unit
) {
    val context = LocalContext.current
    val campus = LocalCampusColors.current
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) } // 0 Exams, 1 Enter Marks, 2 Results & PDF
    var showCreateExam by remember { mutableStateOf(false) }
    var generatedPdf by remember { mutableStateOf<Pair<String, File>?>(null) }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            SubScreenHeader(
                title = "Examinations & Results",
                subtitle = "${state.exams.size} exams • Session ${state.selectedSession}",
                onBack = onBack
            )
        },
        floatingActionButton = {
            if (canCreateExams && selectedTab == 0) {
                FloatingActionButton(
                    onClick = { showCreateExam = true },
                    containerColor = PrimaryPurple,
                    contentColor = Color.White
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Create Exam")
                }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Exams") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Enter Marks") })
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Marksheets") })
            }

            when (selectedTab) {
                0 -> ExamsListTab(
                    state = state,
                    onTogglePublish = onTogglePublish,
                    onOpenMarks = { selectedTab = 1 },
                    onGenerateBulkAdmitCards = { exam ->
                        val firstStudent = state.students.firstOrNull { it.isActive && !it.isGraduated }
                        if (firstStudent != null) {
                            val file = PdfAndExportUtils.generateAdmitCardPdf(
                                context, state.branding, exam, firstStudent,
                                state.examSubjects.filter { it.examId == exam.id }
                            )
                            generatedPdf = "Admit Card (${firstStudent.fullName})" to file
                        }
                    }
                )
                1 -> MarksEntryTab(
                    state = state,
                    canEnterMarks = canEnterMarks,
                    canEditMarks = canEditMarks,
                    assignedClassesOnly = assignedClassesOnly,
                    onSaveMarks = onSaveMarks
                )
                2 -> ResultsAndPdfTab(
                    state = state,
                    assignedClassesOnly = assignedClassesOnly,
                    onPdfGenerated = { title, file -> generatedPdf = title to file }
                )
            }
        }
    }

    if (showCreateExam) {
        CreateExamDialog(
            state = state,
            onDismiss = { showCreateExam = false },
            onSave = { exam, subjects ->
                onSaveExam(exam, subjects)
                showCreateExam = false
            }
        )
    }

    generatedPdf?.let { (title, file) ->
        PdfReadyDialog(title = title, file = file, onDismiss = { generatedPdf = null })
    }
}

@Composable
private fun ExamsListTab(
    state: SchoolAppState,
    onTogglePublish: (ExamEntity) -> Unit,
    onOpenMarks: () -> Unit,
    onGenerateBulkAdmitCards: (ExamEntity) -> Unit
) {
    val campus = LocalCampusColors.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(state.exams, key = { it.id }) { exam ->
            val subjects = state.examSubjects.filter { it.examId == exam.id }
            CampusCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(exam.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("${exam.examType} • ${exam.academicSession}", style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
                        Text("${exam.startDate} to ${exam.endDate} • Classes: ${exam.classesCsv}", style = MaterialTheme.typography.labelSmall, color = PrimaryPurple)
                    }
                    StatusPill(
                        if (exam.isPublished) "Published" else "Draft",
                        if (exam.isPublished) campus.success else campus.warning
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text("${subjects.size} scheduled subjects", style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onOpenMarks, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.Edit, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Marks")
                    }
                    OutlinedButton(onClick = { onGenerateBulkAdmitCards(exam) }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.PictureAsPdf, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Admit Card")
                    }
                    if (state.currentRole == UserRole.ADMIN) {
                        Button(onClick = { onTogglePublish(exam) }, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Filled.Publish, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (exam.isPublished) "Unpublish" else "Publish")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MarksEntryTab(
    state: SchoolAppState,
    canEnterMarks: Boolean,
    canEditMarks: Boolean,
    assignedClassesOnly: Set<String>?,
    onSaveMarks: (List<ExamMarkEntity>) -> Unit
) {
    val campus = LocalCampusColors.current
    var selectedExam by remember(state.exams) { mutableStateOf(state.exams.firstOrNull()) }
    val subjectsForExam = remember(state.examSubjects, selectedExam, assignedClassesOnly) {
        state.examSubjects.filter {
            it.examId == selectedExam?.id && (assignedClassesOnly == null || assignedClassesOnly.contains(it.className))
        }
    }
    var selectedSubject by remember(subjectsForExam) { mutableStateOf(subjectsForExam.firstOrNull()) }
    val classStudents = remember(state.students, selectedSubject) {
        state.students.filter { it.isActive && !it.isGraduated && it.className == selectedSubject?.className }
    }

    val scoreInputs = remember(selectedSubject, state.examMarks) {
        mutableStateMapOf<String, String>().apply {
            classStudents.forEach { stu ->
                val existing = state.examMarks.firstOrNull { it.examSubjectId == selectedSubject?.id && it.studentId == stu.id }
                put(stu.id, existing?.obtainedMarks?.toString() ?: "")
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            CampusCard {
                Text("Select Exam & Subject", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(state.exams) { exam ->
                        FilterChip(selected = selectedExam?.id == exam.id, onClick = { selectedExam = exam }, label = { Text(exam.name) })
                    }
                }
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(subjectsForExam) { sub ->
                        FilterChip(selected = selectedSubject?.id == sub.id, onClick = { selectedSubject = sub }, label = { Text("${sub.subjectName} (${sub.className})") })
                    }
                }
                selectedSubject?.let { sub ->
                    Text("Max Marks: ${sub.maxMarks} • Pass Marks: ${sub.passMarks}", style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
                }
            }
        }

        if (selectedSubject == null || classStudents.isEmpty()) {
            item { EmptyStateCard("No Subject / Students", "Select an exam and subject with enrolled students.") }
        } else {
            items(classStudents, key = { it.id }) { stu ->
                val sub = selectedSubject!!
                val existing = state.examMarks.firstOrNull { it.examSubjectId == sub.id && it.studentId == stu.id }
                val lockedByEditPerm = existing != null && !canEditMarks
                val inputVal = scoreInputs[stu.id] ?: ""
                val numVal = inputVal.toIntOrNull() ?: 0
                val pct = if (sub.maxMarks > 0) (numVal * 100.0 / sub.maxMarks) else 0.0

                CampusCard {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(stu.fullName, fontWeight = FontWeight.Bold)
                            Text("Roll ${stu.rollNumber} • Grade ${AcademicGradeHelper.calculateGrade(pct)}", style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
                        }
                        OutlinedTextField(
                            value = inputVal,
                            onValueChange = { raw ->
                                val digits = raw.filter { it.isDigit() }
                                val clamped = digits.toIntOrNull()?.coerceAtMost(sub.maxMarks)?.toString() ?: ""
                                scoreInputs[stu.id] = clamped
                            },
                            enabled = canEnterMarks && !lockedByEditPerm,
                            label = { Text("/ ${sub.maxMarks}") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.width(105.dp)
                        )
                    }
                }
            }

            if (canEnterMarks) {
                item {
                    Button(
                        onClick = {
                            val sub = selectedSubject!!
                            val exam = selectedExam!!
                            val toSave = classStudents.mapNotNull { stu ->
                                val score = scoreInputs[stu.id]?.toIntOrNull() ?: return@mapNotNull null
                                ExamMarkEntity(
                                    id = "mk_${sub.id}_${stu.id}",
                                    examId = exam.id,
                                    examSubjectId = sub.id,
                                    studentId = stu.id,
                                    studentName = stu.fullName,
                                    className = stu.className,
                                    section = stu.section,
                                    subjectName = sub.subjectName,
                                    obtainedMarks = score,
                                    maxMarks = sub.maxMarks,
                                    passMarks = sub.passMarks,
                                    enteredBy = state.currentUser?.fullName ?: "Staff"
                                )
                            }
                            onSaveMarks(toSave)
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        Text("Save Subject Marks", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultsAndPdfTab(
    state: SchoolAppState,
    assignedClassesOnly: Set<String>?,
    onPdfGenerated: (String, File) -> Unit
) {
    val context = LocalContext.current
    val campus = LocalCampusColors.current
    var selectedExam by remember(state.exams) { mutableStateOf(state.exams.firstOrNull()) }

    val studentsInScope = remember(state.students, selectedExam, assignedClassesOnly) {
        val examClasses = selectedExam?.classesCsv?.split(",")?.map { it.trim() }?.toSet() ?: emptySet()
        state.students.filter { stu ->
            stu.isActive && !stu.isGraduated &&
                (examClasses.isEmpty() || examClasses.contains(stu.className)) &&
                (assignedClassesOnly == null || assignedClassesOnly.contains(stu.className))
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            CampusCard {
                Text("Select Examination", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(state.exams) { exam ->
                        FilterChip(selected = selectedExam?.id == exam.id, onClick = { selectedExam = exam }, label = { Text(exam.name) })
                    }
                }
                Spacer(Modifier.height(8.dp))
                selectedExam?.let { exam ->
                    Button(
                        onClick = {
                            val bulkList = studentsInScope.map { stu ->
                                stu to state.examMarks.filter { it.examId == exam.id && it.studentId == stu.id }
                            }.filter { it.second.isNotEmpty() }
                            if (bulkList.isNotEmpty()) {
                                val file = PdfAndExportUtils.generateBulkMarksheetsPdf(context, state.branding, exam, bulkList)
                                onPdfGenerated("Bulk Marksheets (${bulkList.size} students)", file)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.PictureAsPdf, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Download Bulk Class Marksheets (A4 PDF)")
                    }
                }
            }
        }

        items(studentsInScope, key = { it.id }) { stu ->
            val exam = selectedExam ?: return@items
            val marks = state.examMarks.filter { it.examId == exam.id && it.studentId == stu.id }
            val totalMax = marks.sumOf { it.maxMarks }.coerceAtLeast(1)
            val totalObt = marks.sumOf { it.obtainedMarks }
            val pct = totalObt * 100.0 / totalMax
            val passed = marks.isNotEmpty() && marks.all { it.obtainedMarks >= it.passMarks }

            CampusCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${stu.fullName} (${stu.className}-${stu.section})", fontWeight = FontWeight.Bold)
                        Text(
                            if (marks.isEmpty()) "No marks entered yet" else "Total: $totalObt / $totalMax • ${String.format(Locale.US, "%.1f", pct)}% • Grade ${AcademicGradeHelper.calculateGrade(pct)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = campus.textSecondary
                        )
                    }
                    StatusPill(
                        if (marks.isEmpty()) "Pending" else if (passed) "Pass" else "Fail",
                        if (marks.isEmpty()) campus.warning else if (passed) campus.success else campus.danger
                    )
                }
                if (marks.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = {
                            val file = PdfAndExportUtils.generateMarksheetPdf(context, state.branding, exam, stu, marks)
                            onPdfGenerated("Marksheet - ${stu.fullName}", file)
                        }, modifier = Modifier.weight(1f)) { Text("Individual PDF") }
                        OutlinedButton(onClick = {
                            val allMarks = state.examMarks.filter { it.studentId == stu.id }
                            val file = PdfAndExportUtils.generateMarksheetPdf(context, state.branding, exam.copy(name = "Combined Transcript"), stu, allMarks)
                            onPdfGenerated("Combined Transcript - ${stu.fullName}", file)
                        }, modifier = Modifier.weight(1f)) { Text("Combined PDF") }
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateExamDialog(
    state: SchoolAppState,
    onDismiss: () -> Unit,
    onSave: (ExamEntity, List<ExamSubjectEntity>) -> Unit
) {
    val defaultTypes = listOf("First Unit Test", "Second Unit Test", "Half Yearly", "Annual Examination", "Custom")
    var examType by remember { mutableStateOf(defaultTypes[1]) }
    var examName by remember { mutableStateOf("Second Unit Test") }
    var classesCsv by remember { mutableStateOf("Class 10,Class 9") }
    var startDate by remember { mutableStateOf(SchoolRepository.todayDate()) }
    var endDate by remember { mutableStateOf(SchoolRepository.todayDate()) }
    var subjectName by remember { mutableStateOf("Mathematics") }
    var maxMarks by remember { mutableStateOf("100") }
    var passMarks by remember { mutableStateOf("35") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Examination", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(defaultTypes) { t ->
                        FilterChip(
                            selected = examType == t,
                            onClick = { examType = t; if (t != "Custom") examName = t },
                            label = { Text(t) }
                        )
                    }
                }
                OutlinedTextField(value = examName, onValueChange = { examName = it }, label = { Text("Exam Name *") }, singleLine = true)
                OutlinedTextField(value = classesCsv, onValueChange = { classesCsv = it }, label = { Text("Classes (comma separated)") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = startDate, onValueChange = { startDate = it }, label = { Text("Start Date") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = endDate, onValueChange = { endDate = it }, label = { Text("End Date") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = subjectName, onValueChange = { subjectName = it }, label = { Text("Initial Subject") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = maxMarks, onValueChange = { maxMarks = it.filter { c -> c.isDigit() } }, label = { Text("Max Marks") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = passMarks, onValueChange = { passMarks = it.filter { c -> c.isDigit() } }, label = { Text("Pass Marks") }, singleLine = true, modifier = Modifier.weight(1f))
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val exam = ExamEntity(
                    id = "",
                    name = examName.trim().ifBlank { examType },
                    examType = examType,
                    academicSession = state.selectedSession,
                    startDate = startDate,
                    endDate = endDate,
                    classesCsv = classesCsv,
                    isPublished = false,
                    timetableNotes = "Arrive 15 minutes before exam start."
                )
                val firstClass = classesCsv.split(",").firstOrNull()?.trim().orEmpty().ifBlank { "Class 10" }
                val sub = ExamSubjectEntity(
                    id = "",
                    examId = "",
                    className = firstClass,
                    subjectName = subjectName.trim().ifBlank { "Mathematics" },
                    assignedTeacherId = state.teachers.firstOrNull()?.id ?: "tch_01",
                    examDate = startDate,
                    examTime = "09:00 AM",
                    maxMarks = maxMarks.toIntOrNull() ?: 100,
                    passMarks = passMarks.toIntOrNull() ?: 35
                )
                onSave(exam, listOf(sub))
            }) { Text("Create Exam") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
