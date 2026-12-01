package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Publish
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ExamEntity
import com.example.data.local.ExamMarkEntity
import com.example.data.local.ExamSubjectEntity
import com.example.data.model.AcademicGradeHelper
import com.example.data.model.UserRole
import com.example.data.repository.SchoolRepository
import com.example.ui.components.CampusCard
import com.example.ui.components.CampusFormSheet
import com.example.ui.components.CampusLabeledField
import com.example.ui.components.CampusPastelChip
import com.example.ui.components.CampusPillActionButton
import com.example.ui.components.CampusSelectChip
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PdfReadyDialog
import com.example.ui.components.StatusPill
import com.example.ui.components.SubScreenHeader
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.LocalCampusColors
import com.example.ui.theme.MintGlow
import com.example.ui.theme.PrimaryPurple
import com.example.ui.theme.SecondaryBlue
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
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) } // 0 Exams, 1 Enter Marks, 2 Marksheets
    var showExamEditor by remember { mutableStateOf(false) }
    var editingExam by remember { mutableStateOf<ExamEntity?>(null) }
    var showSubjectsDirectory by remember { mutableStateOf(false) }
    var generatedPdf by remember { mutableStateOf<Pair<String, File>?>(null) }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            SubScreenHeader(
                title = "Exams",
                subtitle = "Session ${state.selectedSession}",
                onBack = onBack
            )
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
                    canCreateExams = canCreateExams,
                    onOpenSubjects = { showSubjectsDirectory = true },
                    onCreateExam = {
                        editingExam = null
                        showExamEditor = true
                    },
                    onEditExam = { exam ->
                        editingExam = exam
                        showExamEditor = true
                    },
                    onTogglePublish = onTogglePublish,
                    onOpenCombinedResults = { selectedTab = 2 },
                    onOpenClassAllMarks = { selectedTab = 1 },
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

    if (showExamEditor) {
        val existingSubjects = remember(editingExam, state.examSubjects) {
            editingExam?.let { ex -> state.examSubjects.filter { it.examId == ex.id } } ?: emptyList()
        }
        ExamEditorSheet(
            state = state,
            existingExam = editingExam,
            existingSubjects = existingSubjects,
            onDismiss = { showExamEditor = false },
            onSave = { exam, subjects ->
                onSaveExam(exam, subjects)
                showExamEditor = false
            }
        )
    }

    if (showSubjectsDirectory) {
        SubjectsOverviewSheet(
            state = state,
            onDismiss = { showSubjectsDirectory = false },
            onEnterMarks = {
                showSubjectsDirectory = false
                selectedTab = 1
            }
        )
    }

    generatedPdf?.let { (title, file) ->
        PdfReadyDialog(title = title, file = file, onDismiss = { generatedPdf = null })
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExamsListTab(
    state: SchoolAppState,
    canCreateExams: Boolean,
    onOpenSubjects: () -> Unit,
    onCreateExam: () -> Unit,
    onEditExam: (ExamEntity) -> Unit,
    onTogglePublish: (ExamEntity) -> Unit,
    onOpenCombinedResults: () -> Unit,
    onOpenClassAllMarks: () -> Unit,
    onGenerateBulkAdmitCards: (ExamEntity) -> Unit
) {
    val campus = LocalCampusColors.current
    val subjectChipPalette = remember {
        listOf(
            SecondaryBlue,
            PrimaryPurple,
            MintGlow,
            ChampagneGold,
            Color(0xFFEC4899)
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Count + Subjects + Create Exam Header Row matching the Exams screenshot
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${state.exams.size} exams",
                    style = MaterialTheme.typography.bodyMedium,
                    color = campus.textSecondary,
                    fontWeight = FontWeight.Medium
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CampusPillActionButton(
                        text = "Subjects",
                        icon = Icons.Filled.MenuBook,
                        filled = false,
                        onClick = onOpenSubjects
                    )
                    if (canCreateExams) {
                        CampusPillActionButton(
                            text = "Create Exam",
                            icon = Icons.Filled.Add,
                            filled = true,
                            onClick = onCreateExam
                        )
                    }
                }
            }
        }

        // QUICK ACTIONS 2-Column Featured Cards
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "QUICK ACTIONS",
                    style = MaterialTheme.typography.labelMedium,
                    color = campus.textSecondary,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ExamQuickActionCard(
                        title = "Combined Results",
                        subtitle = "All exams in one",
                        accent = campus.success,
                        icon = Icons.Filled.WorkspacePremium,
                        onClick = onOpenCombinedResults,
                        modifier = Modifier.weight(1f)
                    )
                    ExamQuickActionCard(
                        title = "Class All Marks",
                        subtitle = "Bulk enter & view marks",
                        accent = SecondaryBlue,
                        icon = Icons.Filled.FactCheck,
                        onClick = onOpenClassAllMarks,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            Text(
                text = "ALL EXAMS",
                style = MaterialTheme.typography.labelMedium,
                color = campus.textSecondary,
                fontWeight = FontWeight.Bold
            )
        }

        if (state.exams.isEmpty()) {
            item { EmptyStateCard("No Exams Created", "Tap + Create Exam to schedule your first exam.") }
        } else {
            items(state.exams, key = { it.id }) { exam ->
                val subjects = state.examSubjects.filter { it.examId == exam.id }
                val distinctSubjectNames = subjects.map { it.subjectName }.distinct()
                val marksCount = state.examMarks.count { it.examId == exam.id }
                val examClasses = exam.classesCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }.toSet()
                val enrolledInScope = state.students.count { it.isActive && !it.isGraduated && (examClasses.isEmpty() || examClasses.contains(it.className)) }
                val expectedCount = (enrolledInScope * distinctSubjectNames.size.coerceAtLeast(1)).coerceAtLeast(marksCount)

                CampusCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(SecondaryBlue.copy(alpha = 0.13f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MenuBook,
                                contentDescription = exam.name,
                                tint = SecondaryBlue,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = exam.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = campus.textPrimary
                            )
                            Text(
                                text = "${exam.classesCsv} • ${exam.startDate}",
                                style = MaterialTheme.typography.bodySmall,
                                color = campus.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (canCreateExams) {
                            IconButton(onClick = { onEditExam(exam) }, modifier = Modifier.size(36.dp)) {
                                Icon(Icons.Filled.Edit, contentDescription = "Edit exam", tint = SecondaryBlue, modifier = Modifier.size(18.dp))
                            }
                        }
                        IconButton(onClick = { onGenerateBulkAdmitCards(exam) }, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Filled.PictureAsPdf, contentDescription = "Admit Card PDF", tint = PrimaryPurple, modifier = Modifier.size(18.dp))
                        }
                        if (state.currentRole == UserRole.ADMIN) {
                            IconButton(onClick = { onTogglePublish(exam) }, modifier = Modifier.size(36.dp)) {
                                Icon(
                                    Icons.Filled.Publish,
                                    contentDescription = if (exam.isPublished) "Unpublish" else "Publish",
                                    tint = if (exam.isPublished) campus.success else campus.warning,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FlowRow(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val shown = distinctSubjectNames.take(3)
                            val overflow = distinctSubjectNames.size - shown.size
                            shown.forEachIndexed { idx, subName ->
                                CampusPastelChip(
                                    text = subName,
                                    color = subjectChipPalette[idx % subjectChipPalette.size]
                                )
                            }
                            if (overflow > 0) {
                                CampusPastelChip(
                                    text = "+$overflow",
                                    color = campus.textSecondary
                                )
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "$marksCount/$expectedCount results",
                                style = MaterialTheme.typography.labelSmall,
                                color = campus.textSecondary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (exam.isPublished) "Published" else "Draft",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (exam.isPublished) campus.success else campus.warning,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExamQuickActionCard(
    title: String,
    subtitle: String,
    accent: Color,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val campus = LocalCampusColors.current
    CampusCard(
        modifier = modifier,
        onClick = onClick,
        containerColor = accent.copy(alpha = if (campus.isDark) 0.18f else 0.08f),
        contentPadding = PaddingValues(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(19.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = campus.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = campus.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = campus.textSecondary, modifier = Modifier.size(18.dp))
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
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0B2B7B)),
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
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0B2B7B)),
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

private data class SubjectScheduleDraft(
    val date: String,
    val maxMarks: String,
    val startTime: String,
    val endTime: String
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExamEditorSheet(
    state: SchoolAppState,
    existingExam: ExamEntity?,
    existingSubjects: List<ExamSubjectEntity>,
    onDismiss: () -> Unit,
    onSave: (ExamEntity, List<ExamSubjectEntity>) -> Unit
) {
    val campus = LocalCampusColors.current
    val baseClasses = remember(state.students, state.managedClasses) {
        (state.managedClasses + state.students.map { it.className }).filter { it.isNotBlank() }.distinct()
    }
    val initialClasses = remember(existingExam) {
        existingExam?.classesCsv?.split(",")?.map { it.trim() }?.filter { it.isNotBlank() }?.toSet()
            ?: setOf("Class 10")
    }
    val initialSubjects = remember(existingSubjects) {
        existingSubjects.map { it.subjectName }.distinct().ifEmpty { listOf("Mathematics", "Science") }
    }
    var customSubjectList by remember(initialSubjects) {
        mutableStateOf(
            (listOf("Mathematics", "Science", "English", "Hindi", "Social Studies", "Physics", "Chemistry", "Computer Science") + initialSubjects).distinct()
        )
    }

    var examName by remember(existingExam) { mutableStateOf(existingExam?.name ?: "First Unit Test") }
    var defaultDate by remember(existingExam) { mutableStateOf(existingExam?.startDate ?: SchoolRepository.todayDate()) }
    var defaultMaxMarks by remember(existingSubjects) {
        mutableStateOf(existingSubjects.firstOrNull()?.maxMarks?.toString() ?: "100")
    }
    var selectedClasses by remember { mutableStateOf(initialClasses) }
    var selectedSubjects by remember { mutableStateOf(initialSubjects.toSet()) }
    var showNewSubjectInput by remember { mutableStateOf(false) }
    var newSubjectName by remember { mutableStateOf("") }

    val subjectSchedules = remember(existingSubjects) {
        mutableStateMapOf<String, SubjectScheduleDraft>().apply {
            initialSubjects.forEach { subName ->
                val match = existingSubjects.firstOrNull { it.subjectName == subName }
                val timeParts = match?.examTime?.split("-")
                put(
                    subName,
                    SubjectScheduleDraft(
                        date = match?.examDate ?: defaultDate,
                        maxMarks = match?.maxMarks?.toString() ?: defaultMaxMarks,
                        startTime = timeParts?.getOrNull(0)?.trim() ?: "09:00 AM",
                        endTime = timeParts?.getOrNull(1)?.trim() ?: "12:00 PM"
                    )
                )
            }
        }
    }

    CampusFormSheet(
        title = if (existingExam == null) "Create Exam" else "Edit Exam",
        saveLabel = if (existingExam == null) "Create Exam" else "Save Changes",
        saveEnabled = examName.isNotBlank() && selectedClasses.isNotEmpty() && selectedSubjects.isNotEmpty(),
        onDismiss = onDismiss,
        onSave = {
            val classesCsv = selectedClasses.joinToString(", ")
            val exam = ExamEntity(
                id = existingExam?.id ?: "",
                name = examName.trim(),
                examType = existingExam?.examType ?: "Custom",
                academicSession = existingExam?.academicSession ?: state.selectedSession,
                startDate = defaultDate.trim().ifBlank { SchoolRepository.todayDate() },
                endDate = subjectSchedules.values.maxOfOrNull { it.date } ?: defaultDate,
                classesCsv = classesCsv,
                isPublished = existingExam?.isPublished ?: false,
                timetableNotes = existingExam?.timetableNotes ?: "Arrive 15 minutes before exam start."
            )
            val builtSubjects = mutableListOf<ExamSubjectEntity>()
            selectedClasses.forEach { cls ->
                selectedSubjects.forEach { subName ->
                    val draft = subjectSchedules[subName] ?: SubjectScheduleDraft(defaultDate, defaultMaxMarks, "09:00 AM", "12:00 PM")
                    val existingSub = existingSubjects.firstOrNull { it.className == cls && it.subjectName == subName }
                    val maxM = draft.maxMarks.toIntOrNull() ?: defaultMaxMarks.toIntOrNull() ?: 100
                    builtSubjects += ExamSubjectEntity(
                        id = existingSub?.id ?: "",
                        examId = existingExam?.id ?: "",
                        className = cls,
                        subjectName = subName,
                        assignedTeacherId = existingSub?.assignedTeacherId ?: (state.teachers.firstOrNull()?.id ?: "tch_01"),
                        examDate = draft.date.trim().ifBlank { defaultDate },
                        examTime = "${draft.startTime.trim()} - ${draft.endTime.trim()}",
                        maxMarks = maxM,
                        passMarks = (maxM * 35) / 100
                    )
                }
            }
            onSave(exam, builtSubjects)
        }
    ) {
        CampusLabeledField("Exam Name *", examName, { examName = it }, "e.g. Half Yearly Examination")

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CampusLabeledField(
                label = "Default Date",
                value = defaultDate,
                onValueChange = { defaultDate = it },
                placeholder = "yyyy-MM-dd",
                modifier = Modifier.weight(1f)
            )
            CampusLabeledField(
                label = "Default Max Marks",
                value = defaultMaxMarks,
                onValueChange = { defaultMaxMarks = it.filter { ch -> ch.isDigit() } },
                placeholder = "100",
                keyboardType = KeyboardType.Number,
                modifier = Modifier.weight(1f)
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Classes * (${selectedClasses.size} selected)",
                style = MaterialTheme.typography.labelLarge,
                color = campus.textPrimary,
                fontWeight = FontWeight.SemiBold
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                baseClasses.forEach { cls ->
                    val isSelected = selectedClasses.contains(cls)
                    CampusSelectChip(
                        label = cls,
                        selected = isSelected,
                        onClick = {
                            selectedClasses = if (isSelected && selectedClasses.size > 1) {
                                selectedClasses - cls
                            } else {
                                selectedClasses + cls
                            }
                        }
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Subjects * (${selectedSubjects.size} selected)",
                    style = MaterialTheme.typography.labelLarge,
                    color = campus.textPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                CampusPillActionButton(
                    text = "New",
                    icon = Icons.Filled.Add,
                    filled = false,
                    onClick = { showNewSubjectInput = !showNewSubjectInput }
                )
            }
            if (showNewSubjectInput) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newSubjectName,
                        onValueChange = { newSubjectName = it },
                        placeholder = { Text("Subject name") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            val clean = newSubjectName.trim()
                            if (clean.isNotEmpty()) {
                                customSubjectList = (customSubjectList + clean).distinct()
                                selectedSubjects = selectedSubjects + clean
                                subjectSchedules.putIfAbsent(
                                    clean,
                                    SubjectScheduleDraft(defaultDate, defaultMaxMarks, "09:00 AM", "12:00 PM")
                                )
                                newSubjectName = ""
                                showNewSubjectInput = false
                            }
                        },
                        shape = RoundedCornerShape(14.dp)
                    ) { Text("Add") }
                }
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                customSubjectList.forEach { subName ->
                    val isSelected = selectedSubjects.contains(subName)
                    CampusSelectChip(
                        label = subName,
                        selected = isSelected,
                        onClick = {
                            if (isSelected && selectedSubjects.size > 1) {
                                selectedSubjects = selectedSubjects - subName
                            } else {
                                selectedSubjects = selectedSubjects + subName
                                subjectSchedules.putIfAbsent(
                                    subName,
                                    SubjectScheduleDraft(defaultDate, defaultMaxMarks, "09:00 AM", "12:00 PM")
                                )
                            }
                        }
                    )
                }
            }
        }

        // Per-Subject Schedule Sub-Cards matching Edit Exam screenshot
        selectedSubjects.forEach { subName ->
            val draft = subjectSchedules[subName] ?: SubjectScheduleDraft(defaultDate, defaultMaxMarks, "09:00 AM", "12:00 PM")
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (campus.isDark) Color(0xFF152247) else Color(0xFFF6F8FE),
                border = BorderStroke(1.dp, campus.cardBorder.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(subName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = campus.textPrimary)
                        if (selectedSubjects.size > 1) {
                            IconButton(
                                onClick = { selectedSubjects = selectedSubjects - subName },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = "Remove $subName", tint = campus.textSecondary, modifier = Modifier.size(17.dp))
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CampusLabeledField(
                            label = "DATE",
                            value = draft.date,
                            onValueChange = { subjectSchedules[subName] = draft.copy(date = it) },
                            modifier = Modifier.weight(1f)
                        )
                        CampusLabeledField(
                            label = "MAX MARKS",
                            value = draft.maxMarks,
                            onValueChange = { subjectSchedules[subName] = draft.copy(maxMarks = it.filter { c -> c.isDigit() }) },
                            keyboardType = KeyboardType.Number,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CampusLabeledField(
                            label = "START TIME",
                            value = draft.startTime,
                            onValueChange = { subjectSchedules[subName] = draft.copy(startTime = it) },
                            modifier = Modifier.weight(1f)
                        )
                        CampusLabeledField(
                            label = "END TIME",
                            value = draft.endTime,
                            onValueChange = { subjectSchedules[subName] = draft.copy(endTime = it) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SubjectsOverviewSheet(
    state: SchoolAppState,
    onDismiss: () -> Unit,
    onEnterMarks: () -> Unit
) {
    val campus = LocalCampusColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = null,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = if (campus.isDark) Color(0xFF0E1733) else Color.White
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Exam Subjects & Schedule", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = campus.textPrimary)
                    Text("${state.examSubjects.size} subject schedules", style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
                }
                CampusPillActionButton(text = "Enter Marks", onClick = onEnterMarks)
            }
            HorizontalDivider(color = campus.cardBorder.copy(alpha = 0.6f))
            LazyColumn(modifier = Modifier.fillMaxWidth().height(340.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.examSubjects, key = { it.id }) { sub ->
                    val examTitle = state.exams.firstOrNull { it.id == sub.examId }?.name ?: "Exam"
                    CampusCard(contentPadding = PaddingValues(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${sub.subjectName} (${sub.className})", fontWeight = FontWeight.Bold, color = campus.textPrimary)
                                Text("$examTitle • ${sub.examDate} • ${sub.examTime}", style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
                            }
                            CampusPastelChip("Max ${sub.maxMarks}", SecondaryBlue)
                        }
                    }
                }
            }
        }
    }
}
