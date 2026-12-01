package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.StudentEntity
import com.example.data.model.AcademicGradeHelper
import com.example.data.model.UserRole
import com.example.data.repository.SchoolRepository
import com.example.ui.components.AvatarView
import com.example.ui.components.CampusCard
import com.example.ui.components.CampusFilterPill
import com.example.ui.components.CampusFormSheet
import com.example.ui.components.CampusLabeledField
import com.example.ui.components.CampusPageHeader
import com.example.ui.components.CampusPastelChip
import com.example.ui.components.CampusSearchBar
import com.example.ui.components.CampusSquareAvatar
import com.example.ui.components.CampusSquareIconButton
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PdfReadyDialog
import com.example.ui.components.StatusPill
import com.example.ui.components.SubScreenHeader
import com.example.ui.theme.LocalCampusColors
import com.example.ui.theme.PrimaryPurple
import com.example.ui.theme.SecondaryBlue
import com.example.ui.theme.SkyGlow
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
    var activeTab by remember { mutableIntStateOf(0) } // 0 Active, 1 Inactive
    var editingStudent by remember(openAddImmediately) {
        mutableStateOf<StudentEntity?>(if (openAddImmediately) blankStudent(state.selectedSession) else null)
    }
    var selectedProfileStudent by remember { mutableStateOf<StudentEntity?>(null) }
    var initialProfileTab by remember { mutableIntStateOf(0) }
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
            initialTab = initialProfileTab,
            onBack = { selectedProfileStudent = null },
            onEdit = if (canManage) { { editingStudent = freshStudent } } else null,
            onPdfGenerated = { title, file -> generatedPdf = title to file }
        )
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

    val filtered = remember(nonGraduated, search, selectedClass, activeTab) {
        nonGraduated.filter { stu ->
            val tabOk = if (activeTab == 0) stu.isActive else !stu.isActive
            val clsOk = selectedClass == "All" || stu.className == selectedClass
            val q = search.trim().lowercase()
            val qOk = q.isEmpty() || stu.fullName.lowercase().contains(q) ||
                stu.admissionNumber.lowercase().contains(q) ||
                stu.phone.lowercase().contains(q)
            tabOk && clsOk && qOk
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        CampusPageHeader(
            title = "Students",
            trailing = {
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (canManage) {
                        IconButton(onClick = { csvLauncher.launch(arrayOf("text/*", "text/csv", "application/csv")) }) {
                            Icon(Icons.Filled.UploadFile, contentDescription = "Import CSV", tint = Color.White)
                        }
                    }
                    IconButton(onClick = {
                        val csvFile = PdfAndExportUtils.exportStudentsCsv(context, filtered)
                        PdfAndExportUtils.shareFile(context, csvFile, "text/csv", "Export Students CSV/Excel")
                        onShowMessage("Exported ${filtered.size} students to CSV")
                    }) {
                        Icon(Icons.Filled.Download, contentDescription = "Export CSV", tint = Color.White)
                    }
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Search + Promote/Layers + Add Button Row (Matching Screenshot)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CampusSearchBar(
                        query = search,
                        onQueryChange = { search = it },
                        placeholder = "Search students...",
                        modifier = Modifier.weight(1f).testTag("student_search_input")
                    )
                    if (canManage) {
                        CampusSquareIconButton(
                            icon = Icons.Filled.Layers,
                            contentDescription = "Promote Students",
                            onClick = onOpenPromote
                        )
                        CampusSquareIconButton(
                            icon = Icons.Filled.Add,
                            contentDescription = "Add Student",
                            isPrimary = true,
                            onClick = { editingStudent = blankStudent(state.selectedSession) },
                            modifier = Modifier.testTag("add_student_fab")
                        )
                    }
                }
            }

            // Class Filter Pills + Student Count & Active/Inactive Switch
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(classOptions) { cls ->
                            CampusFilterPill(
                                label = cls,
                                selected = selectedClass == cls,
                                onClick = { selectedClass = cls }
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${filtered.size} students",
                            style = MaterialTheme.typography.bodyMedium,
                            color = campus.textSecondary,
                            fontWeight = FontWeight.Medium
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            CampusFilterPill(
                                label = "Active (${nonGraduated.count { it.isActive }})",
                                selected = activeTab == 0,
                                onClick = { activeTab = 0 }
                            )
                            CampusFilterPill(
                                label = "Inactive (${nonGraduated.count { !it.isActive }})",
                                selected = activeTab == 1,
                                onClick = { activeTab = 1 }
                            )
                        }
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
                    val studentFees = remember(state.feePayments, student.id) {
                        state.feePayments.filter { it.studentId == student.id }
                    }
                    val totalPayable = studentFees.sumOf { (it.totalAmount - it.discountAmount).coerceAtLeast(0.0) }
                    val totalPaid = studentFees.sumOf { it.paidAmount }
                    val totalDue = studentFees.sumOf { it.dueAmount }
                    var menuOpen by remember { mutableStateOf(false) }

                    CampusCard(
                        onClick = {
                            initialProfileTab = 0
                            selectedProfileStudent = student
                        },
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        // Top Row: Square Avatar + Name/Class/Admission + Compact Action Icons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CampusSquareAvatar(
                                name = student.fullName,
                                photoUri = student.photoUri,
                                size = 48.dp,
                                tintColor = Color(0xFF143B96)
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = student.fullName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = campus.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${student.className} • ${student.section} • Roll: ${student.rollNumber}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = campus.textSecondary
                                )
                                Text(
                                    text = "Adm: ${student.admissionNumber}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (campus.isDark) SkyGlow else Color(0xFF143B96),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                // Attendance / Schedule Icon
                                SmallTintedActionButton(
                                    icon = Icons.Filled.CalendarMonth,
                                    contentDescription = "Attendance",
                                    tint = Color(0xFF0EA5E9),
                                    onClick = {
                                        initialProfileTab = 1
                                        selectedProfileStudent = student
                                    }
                                )
                                if (canManage) {
                                    SmallTintedActionButton(
                                        icon = Icons.Filled.Edit,
                                        contentDescription = "Edit Student",
                                        tint = Color(0xFF4F5D75),
                                        onClick = { editingStudent = student }
                                    )
                                }
                                Box {
                                    SmallTintedActionButton(
                                        icon = if (state.currentRole == UserRole.ADMIN && !canManage) Icons.Filled.MoreVert else Icons.Filled.Delete,
                                        contentDescription = "More or Delete",
                                        tint = campus.danger,
                                        onClick = { menuOpen = true }
                                    )
                                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                                        DropdownMenuItem(
                                            text = { Text("View Full Profile") },
                                            onClick = {
                                                menuOpen = false
                                                initialProfileTab = 0
                                                selectedProfileStudent = student
                                            }
                                        )
                                        if (canManage) {
                                            DropdownMenuItem(
                                                text = { Text("Edit Student") },
                                                leadingIcon = { Icon(Icons.Filled.Edit, null) },
                                                onClick = { menuOpen = false; editingStudent = student }
                                            )
                                            DropdownMenuItem(
                                                text = { Text(if (student.isActive) "Deactivate" else "Activate") },
                                                onClick = { menuOpen = false; onToggleActive(student) }
                                            )
                                            DropdownMenuItem(
                                                text = { Text("Transfer Class/Sec") },
                                                leadingIcon = { Icon(Icons.Filled.SwapHoriz, null) },
                                                onClick = { menuOpen = false; transferTarget = student }
                                            )
                                        }
                                        DropdownMenuItem(
                                            text = { Text("ID Card PDF") },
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
                                            text = { Text("Admit Card PDF") },
                                            leadingIcon = { Icon(Icons.Filled.PictureAsPdf, null) },
                                            onClick = {
                                                menuOpen = false
                                                val exam = state.exams.firstOrNull()
                                                if (exam != null) {
                                                    val file = PdfAndExportUtils.generateAdmitCardPdf(
                                                        context, state.branding, exam, student,
                                                        state.examSubjects.filter { it.examId == exam.id }
                                                    )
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

                        Spacer(Modifier.height(10.dp))
                        HorizontalDivider(color = campus.cardBorder.copy(alpha = 0.55f))
                        Spacer(Modifier.height(8.dp))

                        // Guardian & Mobile Metadata
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Guardian:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = campus.textPrimary)
                                Text(student.parentName.ifBlank { "—" }, style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Mobile:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = campus.textPrimary)
                                Text(student.phone.ifBlank { student.parentPhone }.ifBlank { "—" }, style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        HorizontalDivider(color = campus.cardBorder.copy(alpha = 0.55f))
                        Spacer(Modifier.height(10.dp))

                        // Bottom Financial Strip: PAYABLE / PAID / BALANCE + Status Pill
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                                FeeSummaryStat(
                                    label = "PAYABLE",
                                    amount = "$${String.format(Locale.US, "%.0f", totalPayable)}",
                                    valueColor = campus.textPrimary
                                )
                                FeeSummaryStat(
                                    label = "PAID",
                                    amount = "$${String.format(Locale.US, "%.0f", totalPaid)}",
                                    valueColor = campus.success
                                )
                                FeeSummaryStat(
                                    label = "BALANCE",
                                    amount = "$${String.format(Locale.US, "%.0f", totalDue)}",
                                    valueColor = if (totalDue > 0) campus.danger else campus.textPrimary
                                )
                            }
                            CampusPastelChip(
                                text = when {
                                    !student.isActive -> "Inactive"
                                    totalDue > 0 -> "Pending"
                                    totalPayable > 0 -> "Paid"
                                    else -> "Active"
                                },
                                color = when {
                                    !student.isActive -> campus.warning
                                    totalDue > 0 -> campus.danger
                                    else -> campus.success
                                }
                            )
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
private fun SmallTintedActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    tint: Color,
    onClick: () -> Unit
) {
    val campus = LocalCampusColors.current
    Surface(
        modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = tint.copy(alpha = if (campus.isDark) 0.22f else 0.12f),
        border = BorderStroke(0.8.dp, tint.copy(alpha = 0.24f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun FeeSummaryStat(
    label: String,
    amount: String,
    valueColor: Color
) {
    val campus = LocalCampusColors.current
    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = campus.textSecondary,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = amount,
            style = MaterialTheme.typography.titleSmall,
            color = valueColor,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun StudentProfileDetailScreen(
    student: StudentEntity,
    state: SchoolAppState,
    initialTab: Int = 0,
    onBack: () -> Unit,
    onEdit: (() -> Unit)? = null,
    onPdfGenerated: (String, File) -> Unit
) {
    val context = LocalContext.current
    val campus = LocalCampusColors.current
    var tab by remember(initialTab) { mutableIntStateOf(initialTab) } // 0 Info, 1 Attendance, 2 Fees, 3 Results, 4 Docs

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
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit", tint = Color.White)
                    }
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
    val campus = LocalCampusColors.current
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

    CampusFormSheet(
        title = if (initial.id.isBlank()) "Add Student" else "Edit Student",
        saveLabel = if (initial.id.isBlank()) "Save Student" else "Save Changes",
        onDismiss = onDismiss,
        onSave = {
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
        }
    ) {
        // Centered Circular Photo Uploader (Matching Add Student Screenshot)
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(if (campus.isDark) Color(0xFF17254D) else Color(0xFFEEF3FD))
                    .border(1.2.dp, if (campus.isDark) SkyGlow.copy(alpha = 0.35f) else Color(0xFFDCE5F7), CircleShape)
                    .clickable {
                        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                contentAlignment = Alignment.Center
            ) {
                if (!photoUri.isNullOrBlank()) {
                    AsyncImage(
                        model = Uri.parse(photoUri),
                        contentDescription = "Student photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Filled.PhotoCamera,
                            contentDescription = "Upload Photo",
                            tint = if (campus.isDark) SkyGlow else Color(0xFF0C2A78),
                            modifier = Modifier.size(26.dp)
                        )
                        Text(
                            text = "Upload Photo",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (campus.isDark) SkyGlow else Color(0xFF0C2A78),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        CampusLabeledField(
            label = "Admission No (auto-generated)",
            value = admissionNo,
            onValueChange = { admissionNo = it },
            placeholder = "ADM2026001",
            leadingPrefix = "#"
        )
        CampusLabeledField(
            label = "Student Name *",
            value = fullName,
            onValueChange = { fullName = it },
            placeholder = "Full name"
        )
        CampusLabeledField(
            label = "Father's / Guardian Name *",
            value = parentName,
            onValueChange = { parentName = it },
            placeholder = "Father's full name"
        )
        CampusLabeledField(
            label = "Mobile Number",
            value = phone,
            onValueChange = { phone = it },
            placeholder = "10-digit number",
            keyboardType = KeyboardType.Phone
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CampusLabeledField(
                label = "Class *",
                value = className,
                onValueChange = { className = it },
                placeholder = "Class 10",
                modifier = Modifier.weight(1.2f)
            )
            CampusLabeledField(
                label = "Section",
                value = section,
                onValueChange = { section = it },
                placeholder = "A",
                modifier = Modifier.weight(0.7f)
            )
            CampusLabeledField(
                label = "Roll Number *",
                value = rollText,
                onValueChange = { rollText = it.filter { c -> c.isDigit() } },
                placeholder = "1",
                keyboardType = KeyboardType.Number,
                modifier = Modifier.weight(0.8f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CampusLabeledField(
                label = "DOB (yyyy-MM-dd)",
                value = dob,
                onValueChange = { dob = it },
                placeholder = "2011-05-14",
                modifier = Modifier.weight(1f)
            )
            CampusLabeledField(
                label = "Gender",
                value = gender,
                onValueChange = { gender = it },
                placeholder = "Female",
                modifier = Modifier.weight(0.8f)
            )
        }
        CampusLabeledField(
            label = "Guardian Mobile",
            value = parentPhone,
            onValueChange = { parentPhone = it },
            placeholder = "Parent phone number",
            keyboardType = KeyboardType.Phone
        )
        CampusLabeledField(
            label = "Email",
            value = email,
            onValueChange = { email = it },
            placeholder = "student@school.edu",
            keyboardType = KeyboardType.Email
        )
        CampusLabeledField(
            label = "Address",
            value = address,
            onValueChange = { address = it },
            placeholder = "Residential address",
            singleLine = false
        )
    }
}

private fun blankStudent(session: String) = StudentEntity(
    id = "",
    admissionNumber = "ADM${(20260001..20260999).random()}",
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
