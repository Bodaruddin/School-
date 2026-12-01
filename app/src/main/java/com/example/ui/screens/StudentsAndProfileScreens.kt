package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.StudentEntity
import com.example.data.model.AcademicGradeHelper
import com.example.data.model.TeacherPermissionKey
import com.example.data.model.UserRole
import com.example.data.repository.SchoolRepository
import com.example.ui.components.AvatarView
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
fun StudentsManagementScreen(
    state: SchoolAppState,
    openAddImmediately: Boolean = false,
    onConsumeAddFlag: () -> Unit = {},
    canManage: Boolean,
    assignedClassesOnly: Set<String>? = null,
    onSaveStudent: (StudentEntity) -> Unit,
    onToggleActive: (StudentEntity) -> Unit,
    onDeleteStudent: (StudentEntity) -> Unit,
    onTransferStudent: (StudentEntity, String, String) -> Unit,
    onImportCsv: (Uri) -> Unit,
    onOpenPromote: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val campus = LocalCampusColors.current
    var search by remember { mutableStateOf("") }
    var selectedClass by remember { mutableStateOf("All") }
    var selectedSection by remember { mutableStateOf("All") }
    var activeTab by remember { mutableIntStateOf(0) } // 0 Active, 1 Inactive
    var editingStudent by remember(openAddImmediately) {
        mutableStateOf<StudentEntity?>(if (openAddImmediately) blankStudent(state.selectedSession) else null)
    }
    var selectedProfileStudent by remember { mutableStateOf<StudentEntity?>(null) }
    var transferTarget by remember { mutableStateOf<StudentEntity?>(null) }
    var generatedPdf by remember { mutableStateOf<Pair<String, File>?>(null) }

    if (openAddImmediately) onConsumeAddFlag()

    val csvLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { onImportCsv(it) }
    }

    if (selectedProfileStudent != null) {
        val freshStudent = state.students.firstOrNull { it.id == selectedProfileStudent!!.id } ?: selectedProfileStudent!!
        BackHandler { selectedProfileStudent = null }
        StudentProfileDetailScreen(
            student = freshStudent,
            state = state,
            onBack = { selectedProfileStudent = null },
            onEdit = { editingStudent = freshStudent },
            onPdfGenerated = { title, file -> generatedPdf = title to file }
        )
        generatedPdf?.let { (title, file) ->
            PdfReadyDialog(title = title, file = file, onDismiss = { generatedPdf = null })
        }
        return
    }

    val nonGraduated = remember(state.students, assignedClassesOnly) {
        state.students.filter { stu ->
            !stu.isGraduated && (assignedClassesOnly == null || assignedClassesOnly.contains(stu.className))
        }
    }
    val classOptions = remember(nonGraduated) { listOf("All") + nonGraduated.map { it.className }.distinct().sorted() }
    val sectionOptions = remember(nonGraduated) { listOf("All") + nonGraduated.map { it.section }.distinct().sorted() }

    val filtered = remember(nonGraduated, search, selectedClass, selectedSection, activeTab) {
        nonGraduated.filter { stu ->
            val tabOk = if (activeTab == 0) stu.isActive else !stu.isActive
            val clsOk = selectedClass == "All" || stu.className == selectedClass
            val secOk = selectedSection == "All" || stu.section == selectedSection
            val q = search.trim().lowercase()
            val qOk = q.isEmpty() || stu.fullName.lowercase().contains(q) || stu.admissionNumber.lowercase().contains(q)
            tabOk && clsOk && secOk && qOk
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        floatingActionButton = {
            if (canManage) {
                FloatingActionButton(
                    onClick = { editingStudent = blankStudent(state.selectedSession) },
                    containerColor = PrimaryPurple,
                    contentColor = Color.White,
                    modifier = Modifier.testTag("add_student_fab")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Add Student")
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Students Directory", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = campus.textPrimary)
                        Text("${filtered.size} shown • ${nonGraduated.size} total enrolled", style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (canManage) {
                            IconButton(onClick = { csvLauncher.launch(arrayOf("text/*", "text/csv", "application/csv")) }) {
                                Icon(Icons.Filled.UploadFile, contentDescription = "Import CSV", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                        IconButton(onClick = {
                            val csvFile = PdfAndExportUtils.exportStudentsCsv(context, filtered)
                            PdfAndExportUtils.shareFile(context, csvFile, "text/csv", "Export Students CSV/Excel")
                            onShowMessage("Exported ${filtered.size} students to CSV")
                        }) {
                            Icon(Icons.Filled.Download, contentDescription = "Export CSV", tint = campus.success)
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("Search name or admission number...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().testTag("student_search_input")
                )
            }

            item {
                TabRow(selectedTabIndex = activeTab, containerColor = Color.Transparent) {
                    Tab(selected = activeTab == 0, onClick = { activeTab = 0 }, text = { Text("Active (${nonGraduated.count { it.isActive }})") })
                    Tab(selected = activeTab == 1, onClick = { activeTab = 1 }, text = { Text("Inactive (${nonGraduated.count { !it.isActive }})") })
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(classOptions) { cls ->
                        FilterChip(
                            selected = selectedClass == cls,
                            onClick = { selectedClass = cls },
                            label = { Text(cls) }
                        )
                    }
                    items(sectionOptions.filter { it != "All" }) { sec ->
                        FilterChip(
                            selected = selectedSection == sec,
                            onClick = { selectedSection = if (selectedSection == sec) "All" else sec },
                            label = { Text("Sec $sec") }
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "No Students Found",
                        message = "Try clearing filters or add a new student record.",
                        actionLabel = if (canManage) "Add Student" else null,
                        onAction = { editingStudent = blankStudent(state.selectedSession) }
                    )
                }
            } else {
                items(filtered, key = { it.id }) { student ->
                    var menuOpen by remember { mutableStateOf(false) }
                    CampusCard(onClick = { selectedProfileStudent = student }) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AvatarView(name = student.fullName, photoUri = student.photoUri, size = 50.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(student.fullName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = campus.textPrimary)
                                Text("${student.admissionNumber} • ${student.className} - ${student.section}", style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
                                Text("Roll No: ${student.rollNumber}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                            StatusPill(
                                text = if (student.isActive) "Active" else "Inactive",
                                color = if (student.isActive) campus.success else campus.danger
                            )
                            Box {
                                IconButton(onClick = { menuOpen = true }) {
                                    Icon(Icons.Filled.MoreVert, contentDescription = "Actions")
                                }
                                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                                    DropdownMenuItem(text = { Text("View Full Profile") }, onClick = { menuOpen = false; selectedProfileStudent = student })
                                    if (canManage) {
                                        DropdownMenuItem(text = { Text("Edit Student") }, leadingIcon = { Icon(Icons.Filled.Edit, null) }, onClick = { menuOpen = false; editingStudent = student })
                                        DropdownMenuItem(text = { Text(if (student.isActive) "Deactivate" else "Activate") }, onClick = { menuOpen = false; onToggleActive(student) })
                                        DropdownMenuItem(text = { Text("Transfer Class/Sec") }, leadingIcon = { Icon(Icons.Filled.SwapHoriz, null) }, onClick = { menuOpen = false; transferTarget = student })
                                        DropdownMenuItem(text = { Text("Promote Students") }, onClick = { menuOpen = false; onOpenPromote() })
                                    }
                                    DropdownMenuItem(
                                        text = { Text("Generate ID Card PDF") },
                                        leadingIcon = { Icon(Icons.Filled.Badge, null) },
                                        onClick = {
                                            menuOpen = false
                                            val file = PdfAndExportUtils.generateIdCardPdf(
                                                context, state.branding, "Student Identity Card",
                                                student.fullName, student.admissionNumber,
                                                "Class: ${student.className} - ${student.section}",
                                                "Roll No: ${student.rollNumber} | Blood: ${student.bloodGroup}",
                                                student.parentPhone.ifBlank { student.phone }
                                            )
                                            generatedPdf = "Student ID Card" to file
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Generate Admit Card PDF") },
                                        leadingIcon = { Icon(Icons.Filled.PictureAsPdf, null) },
                                        onClick = {
                                            menuOpen = false
                                            val exam = state.exams.firstOrNull()
                                            if (exam != null) {
                                                val file = PdfAndExportUtils.generateAdmitCardPdf(context, state.branding, exam, student, state.examSubjects.filter { it.examId == exam.id })
                                                generatedPdf = "Admit Card" to file
                                            } else onShowMessage("No exam scheduled yet.")
                                        }
                                    )
                                    if (state.currentRole == UserRole.ADMIN) {
                                        DropdownMenuItem(
                                            text = { Text("Delete Student", color = campus.danger) },
                                            leadingIcon = { Icon(Icons.Filled.Delete, null, tint = campus.danger) },
                                            onClick = { menuOpen = false; onDeleteStudent(student) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(72.dp)) }
        }
    }

    editingStudent?.let { stu ->
        StudentFormDialog(
            initial = stu,
            onDismiss = { editingStudent = null },
            onSave = { saved ->
                onSaveStudent(saved)
                editingStudent = null
            }
        )
    }

    transferTarget?.let { stu ->
        var newClass by remember { mutableStateOf(stu.className) }
        var newSection by remember { mutableStateOf(stu.section) }
        AlertDialog(
            onDismissRequest = { transferTarget = null },
            title = { Text("Transfer ${stu.fullName}", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = newClass, onValueChange = { newClass = it }, label = { Text("Destination Class") }, singleLine = true)
                    OutlinedTextField(value = newSection, onValueChange = { newSection = it }, label = { Text("Destination Section") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = { onTransferStudent(stu, newClass, newSection); transferTarget = null }) { Text("Confirm Transfer") }
            },
            dismissButton = { TextButton(onClick = { transferTarget = null }) { Text("Cancel") } }
        )
    }

    generatedPdf?.let { (title, file) ->
        PdfReadyDialog(title = title, file = file, onDismiss = { generatedPdf = null })
    }
}

@Composable
fun StudentProfileDetailScreen(
    student: StudentEntity,
    state: SchoolAppState,
    onBack: () -> Unit,
    onEdit: (() -> Unit)? = null,
    onPdfGenerated: (String, File) -> Unit
) {
    val context = LocalContext.current
    val campus = LocalCampusColors.current
    var tab by remember { mutableIntStateOf(0) } // 0 Info, 1 Attendance, 2 Fees, 3 Results, 4 Docs

    val studentAtt = remember(state.studentAttendance, student.id) { state.studentAttendance.filter { it.studentId == student.id } }
    val studentFees = remember(state.feePayments, student.id) { state.feePayments.filter { it.studentId == student.id } }
    val studentMarks = remember(state.examMarks, student.id) { state.examMarks.filter { it.studentId == student.id } }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenHeader(
            title = student.fullName,
            subtitle = "${student.className} - ${student.section} • ${student.admissionNumber}",
            onBack = onBack,
            trailing = {
                if (onEdit != null) {
                    IconButton(onClick = onEdit) { Icon(Icons.Filled.Edit, contentDescription = "Edit") }
                }
            }
        )
        TabRow(selectedTabIndex = tab) {
            listOf("Info", "Attend", "Fees", "Results", "Docs").forEachIndexed { idx, label ->
                Tab(selected = tab == idx, onClick = { tab = idx }, text = { Text(label, style = MaterialTheme.typography.labelSmall) })
            }
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                CampusCard {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        AvatarView(name = student.fullName, photoUri = student.photoUri, size = 64.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(student.fullName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text("Roll No: ${student.rollNumber} • Session ${student.academicSession}", style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
                            Spacer(Modifier.height(4.dp))
                            StatusPill(if (student.isGraduated) "Alumni" else if (student.isActive) "Active" else "Inactive", if (student.isActive) campus.success else campus.warning)
                        }
                    }
                }
            }

            when (tab) {
                0 -> {
                    item {
                        CampusCard {
                            Text("Personal & Admission Details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            ProfileRow("Gender", student.gender)
                            ProfileRow("Date of Birth", student.dateOfBirth)
                            ProfileRow("Blood Group", student.bloodGroup)
                            ProfileRow("Admission Date", student.admissionDate)
                            ProfileRow("Address", student.address)
                            ProfileRow("Email", student.email)
                            ProfileRow("Phone", student.phone)
                        }
                    }
                    item {
                        CampusCard {
                            Text("Parent / Guardian Information", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            ProfileRow("Guardian Name", student.parentName)
                            ProfileRow("Guardian Phone", student.parentPhone)
                            ProfileRow("Occupation", student.parentOccupation)
                            if (student.previousHistory.isNotBlank()) {
                                ProfileRow("Academic History", student.previousHistory)
                            }
                        }
                    }
                }
                1 -> {
                    val present = studentAtt.count { it.status == "PRESENT" || it.status == "LATE" }
                    val pct = if (studentAtt.isNotEmpty()) (present * 100 / studentAtt.size) else 0
                    item {
                        CampusCard {
                            Text("Attendance Summary: $pct% ($present / ${studentAtt.size} days)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                    items(studentAtt) { rec ->
                        CampusCard {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(rec.date, fontWeight = FontWeight.SemiBold)
                                StatusPill(rec.status, if (rec.status == "PRESENT") campus.success else if (rec.status == "ABSENT") campus.danger else campus.warning)
                            }
                        }
                    }
                }
                2 -> {
                    val paid = studentFees.sumOf { it.paidAmount }
                    val due = studentFees.sumOf { it.dueAmount }
                    item {
                        CampusCard {
                            ProfileRow("Total Paid", "$${String.format(Locale.US, "%.2f", paid)}")
                            ProfileRow("Outstanding Due", "$${String.format(Locale.US, "%.2f", due)}")
                        }
                    }
                    items(studentFees) { pay ->
                        CampusCard {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column {
                                    Text(pay.feeTypeName, fontWeight = FontWeight.Bold)
                                    Text("${pay.receiptNumber} • ${pay.paymentDate} • ${pay.paymentMethod}", style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
                                }
                                OutlinedButton(onClick = {
                                    val file = PdfAndExportUtils.generateFeeReceiptPdf(context, state.branding, pay)
                                    onPdfGenerated("Receipt ${pay.receiptNumber}", file)
                                }) { Text("Receipt") }
                            }
                        }
                    }
                }
                3 -> {
                    val grouped = studentMarks.groupBy { it.examId }
                    if (grouped.isEmpty()) {
                        item { EmptyStateCard("No Exam Marks", "No examination marks recorded yet.") }
                    } else {
                        grouped.forEach { (examId, marks) ->
                            val exam = state.exams.firstOrNull { it.id == examId }
                            val totalMax = marks.sumOf { it.maxMarks }.coerceAtLeast(1)
                            val totalObt = marks.sumOf { it.obtainedMarks }
                            val pct = totalObt * 100.0 / totalMax
                            item {
                                CampusCard {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(exam?.name ?: "Exam", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        StatusPill("${String.format(Locale.US, "%.1f", pct)}% (${AcademicGradeHelper.calculateGrade(pct)})", campus.success)
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    marks.forEach { m ->
                                        ProfileRow(m.subjectName, "${m.obtainedMarks} / ${m.maxMarks}")
                                    }
                                    if (exam != null) {
                                        Spacer(Modifier.height(8.dp))
                                        Button(onClick = {
                                            val file = PdfAndExportUtils.generateMarksheetPdf(context, state.branding, exam, student, marks)
                                            onPdfGenerated("Marksheet - ${student.fullName}", file)
                                        }, modifier = Modifier.fillMaxWidth()) {
                                            Icon(Icons.Filled.PictureAsPdf, null)
                                            Spacer(Modifier.width(6.dp))
                                            Text("Download A4 Marksheet PDF")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                4 -> {
                    item {
                        CampusCard {
                            Text("Official Student Documents", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(10.dp))
                            Button(onClick = {
                                val file = PdfAndExportUtils.generateIdCardPdf(
                                    context, state.branding, "Student Identity Card",
                                    student.fullName, student.admissionNumber,
                                    "Class: ${student.className} - ${student.section}",
                                    "Roll No: ${student.rollNumber}", student.parentPhone
                                )
                                onPdfGenerated("Student ID Card", file)
                            }, modifier = Modifier.fillMaxWidth()) { Text("Generate Student ID Card PDF") }
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(onClick = {
                                val exam = state.exams.firstOrNull()
                                if (exam != null) {
                                    val file = PdfAndExportUtils.generateAdmitCardPdf(context, state.branding, exam, student, state.examSubjects.filter { it.examId == exam.id })
                                    onPdfGenerated("Exam Admit Card", file)
                                }
                            }, modifier = Modifier.fillMaxWidth()) { Text("Generate Exam Admit Card PDF") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileRow(label: String, value: String) {
    val campus = LocalCampusColors.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
        Spacer(Modifier.width(12.dp))
        Text(value.ifBlank { "—" }, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = campus.textPrimary)
    }
}

@Composable
private fun StudentFormDialog(
    initial: StudentEntity,
    onDismiss: () -> Unit,
    onSave: (StudentEntity) -> Unit
) {
    var fullName by remember { mutableStateOf(initial.fullName) }
    var admissionNo by remember { mutableStateOf(initial.admissionNumber) }
    var className by remember { mutableStateOf(initial.className) }
    var section by remember { mutableStateOf(initial.section) }
    var rollText by remember { mutableStateOf(initial.rollNumber.toString()) }
    var dob by remember { mutableStateOf(initial.dateOfBirth) }
    var gender by remember { mutableStateOf(initial.gender) }
    var phone by remember { mutableStateOf(initial.phone) }
    var email by remember { mutableStateOf(initial.email) }
    var parentName by remember { mutableStateOf(initial.parentName) }
    var parentPhone by remember { mutableStateOf(initial.parentPhone) }
    var address by remember { mutableStateOf(initial.address) }
    var photoUri by remember { mutableStateOf(initial.photoUri) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { photoUri = it.toString() }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial.id.isBlank()) "Add Student" else "Edit Student", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AvatarView(name = fullName.ifBlank { "New" }, photoUri = photoUri, size = 48.dp)
                    OutlinedButton(onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
                        Icon(Icons.Filled.PhotoCamera, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Pick Photo")
                    }
                }
                OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Full Name *") }, singleLine = true)
                OutlinedTextField(value = admissionNo, onValueChange = { admissionNo = it }, label = { Text("Admission No *") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = className, onValueChange = { className = it }, label = { Text("Class") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = section, onValueChange = { section = it }, label = { Text("Sec") }, singleLine = true, modifier = Modifier.weight(0.6f))
                    OutlinedTextField(value = rollText, onValueChange = { rollText = it.filter { c -> c.isDigit() } }, label = { Text("Roll") }, singleLine = true, modifier = Modifier.weight(0.6f))
                }
                OutlinedTextField(value = dob, onValueChange = { dob = it }, label = { Text("DOB (yyyy-MM-dd)") }, singleLine = true)
                OutlinedTextField(value = gender, onValueChange = { gender = it }, label = { Text("Gender") }, singleLine = true)
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, singleLine = true)
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, singleLine = true)
                OutlinedTextField(value = parentName, onValueChange = { parentName = it }, label = { Text("Parent Name") }, singleLine = true)
                OutlinedTextField(value = parentPhone, onValueChange = { parentPhone = it }, label = { Text("Parent Phone") }, singleLine = true)
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Address") })
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(
                    initial.copy(
                        fullName = fullName.trim(),
                        admissionNumber = admissionNo.trim(),
                        className = className.trim().ifBlank { "Class 10" },
                        section = section.trim().ifBlank { "A" },
                        rollNumber = rollText.toIntOrNull() ?: 1,
                        dateOfBirth = dob.trim().ifBlank { "2011-01-01" },
                        gender = gender.trim().ifBlank { "Other" },
                        phone = phone.trim(),
                        email = email.trim(),
                        parentName = parentName.trim(),
                        parentPhone = parentPhone.trim(),
                        address = address.trim(),
                        photoUri = photoUri
                    )
                )
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

private fun blankStudent(session: String) = StudentEntity(
    id = "",
    admissionNumber = "ADM-${(202600..202699).random()}",
    rollNumber = 1,
    fullName = "",
    className = "Class 10",
    section = "A",
    academicSession = session,
    gender = "Female",
    dateOfBirth = "2011-05-14",
    bloodGroup = "O+",
    address = "",
    phone = "",
    email = "",
    parentName = "",
    parentPhone = "",
    parentOccupation = "",
    admissionDate = SchoolRepository.todayDate()
)
