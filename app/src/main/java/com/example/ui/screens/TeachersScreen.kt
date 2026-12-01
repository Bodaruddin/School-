package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.data.local.TeacherEntity
import com.example.data.repository.SchoolRepository
import com.example.ui.components.AvatarView
import com.example.ui.components.CampusCard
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
fun TeachersManagementScreen(
    state: SchoolAppState,
    openAddImmediately: Boolean = false,
    onConsumeAddFlag: () -> Unit = {},
    onBack: () -> Unit,
    onSaveTeacher: (TeacherEntity) -> Unit,
    onDeleteTeacher: (TeacherEntity) -> Unit
) {
    val context = LocalContext.current
    val campus = LocalCampusColors.current
    var editingTeacher by remember(openAddImmediately) {
        mutableStateOf<TeacherEntity?>(if (openAddImmediately) blankTeacher() else null)
    }
    var permissionTarget by remember { mutableStateOf<TeacherEntity?>(null) }
    var generatedPdf by remember { mutableStateOf<Pair<String, File>?>(null) }

    if (openAddImmediately) onConsumeAddFlag()

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            SubScreenHeader(
                title = "Faculty & Permissions",
                subtitle = "${state.teachers.size} teachers registered",
                onBack = onBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { editingTeacher = blankTeacher() },
                containerColor = PrimaryPurple,
                contentColor = Color.White
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add Teacher")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(state.teachers, key = { it.id }) { teacher ->
                val historyCount = state.teacherAttendance.count { it.teacherId == teacher.id }
                CampusCard {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        AvatarView(name = teacher.fullName, photoUri = teacher.photoUri, size = 54.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(teacher.fullName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("${teacher.employeeId} • ${teacher.qualification}", style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
                            Text("Classes: ${teacher.assignedClassesCsv}", style = MaterialTheme.typography.labelSmall, color = PrimaryPurple)
                            Text("Subjects: ${teacher.assignedSubjectsCsv}", style = MaterialTheme.typography.labelSmall, color = campus.textSecondary)
                        }
                        StatusPill(
                            text = "$${String.format(Locale.US, "%.0f", teacher.salaryAmount)}/mo",
                            color = campus.success
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("Attendance logs: $historyCount • Joined: ${teacher.joiningDate}", style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { permissionTarget = teacher }, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Filled.Security, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Permissions")
                        }
                        OutlinedButton(onClick = {
                            val file = PdfAndExportUtils.generateIdCardPdf(
                                context, state.branding, "Faculty Identity Card",
                                teacher.fullName, teacher.employeeId,
                                teacher.qualification, "Classes: ${teacher.assignedClassesCsv}",
                                teacher.phone
                            )
                            generatedPdf = "Teacher ID Card" to file
                        }, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Filled.Badge, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("ID Card")
                        }
                        IconButton(onClick = { editingTeacher = teacher }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit teacher")
                        }
                        IconButton(onClick = { onDeleteTeacher(teacher) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete teacher", tint = campus.danger)
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(72.dp)) }
        }
    }

    editingTeacher?.let { tch ->
        TeacherFormDialog(
            initial = tch,
            onDismiss = { editingTeacher = null },
            onSave = { saved ->
                onSaveTeacher(saved)
                editingTeacher = null
            }
        )
    }

    permissionTarget?.let { tch ->
        TeacherPermissionsDialog(
            teacher = tch,
            onDismiss = { permissionTarget = null },
            onSave = { updated ->
                onSaveTeacher(updated)
                permissionTarget = null
            }
        )
    }

    generatedPdf?.let { (title, file) ->
        PdfReadyDialog(title = title, file = file, onDismiss = { generatedPdf = null })
    }
}

@Composable
private fun TeacherFormDialog(
    initial: TeacherEntity,
    onDismiss: () -> Unit,
    onSave: (TeacherEntity) -> Unit
) {
    var name by remember { mutableStateOf(initial.fullName) }
    var empId by remember { mutableStateOf(initial.employeeId) }
    var qual by remember { mutableStateOf(initial.qualification) }
    var phone by remember { mutableStateOf(initial.phone) }
    var email by remember { mutableStateOf(initial.email) }
    var classesCsv by remember { mutableStateOf(initial.assignedClassesCsv) }
    var subjectsCsv by remember { mutableStateOf(initial.assignedSubjectsCsv) }
    var salary by remember { mutableStateOf(initial.salaryAmount.toInt().toString()) }
    var dob by remember { mutableStateOf(initial.dateOfBirth) }
    var photoUri by remember { mutableStateOf(initial.photoUri) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { photoUri = it.toString() }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial.id.isBlank()) "Add Teacher" else "Edit Teacher", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AvatarView(name = name.ifBlank { "T" }, photoUri = photoUri, size = 48.dp)
                    OutlinedButton(onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
                        Icon(Icons.Filled.PhotoCamera, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Pick Photo")
                    }
                }
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name *") }, singleLine = true)
                OutlinedTextField(value = empId, onValueChange = { empId = it }, label = { Text("Employee ID *") }, singleLine = true)
                OutlinedTextField(value = qual, onValueChange = { qual = it }, label = { Text("Qualification") }, singleLine = true)
                OutlinedTextField(value = classesCsv, onValueChange = { classesCsv = it }, label = { Text("Assigned Classes (comma separated)") }, singleLine = true)
                OutlinedTextField(value = subjectsCsv, onValueChange = { subjectsCsv = it }, label = { Text("Assigned Subjects (comma separated)") }, singleLine = true)
                OutlinedTextField(value = salary, onValueChange = { salary = it }, label = { Text("Monthly Salary ($)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, singleLine = true)
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, singleLine = true)
                OutlinedTextField(value = dob, onValueChange = { dob = it }, label = { Text("DOB (yyyy-MM-dd)") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(
                    initial.copy(
                        fullName = name.trim(),
                        employeeId = empId.trim(),
                        qualification = qual.trim(),
                        assignedClassesCsv = classesCsv.trim(),
                        assignedSubjectsCsv = subjectsCsv.trim(),
                        salaryAmount = salary.toDoubleOrNull() ?: 4000.0,
                        phone = phone.trim(),
                        email = email.trim(),
                        dateOfBirth = dob.trim(),
                        photoUri = photoUri
                    )
                )
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun TeacherPermissionsDialog(
    teacher: TeacherEntity,
    onDismiss: () -> Unit,
    onSave: (TeacherEntity) -> Unit
) {
    var draft by remember { mutableStateOf(teacher) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${teacher.fullName} Permissions", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                PermissionSwitchRow("Manage Students", draft.canManageStudents) { draft = draft.copy(canManageStudents = it) }
                PermissionSwitchRow("Collect Fees", draft.canCollectFees) { draft = draft.copy(canCollectFees = it) }
                PermissionSwitchRow("Create Exams", draft.canCreateExams) { draft = draft.copy(canCreateExams = it) }
                PermissionSwitchRow("Enter Marks", draft.canEnterMarks) { draft = draft.copy(canEnterMarks = it) }
                PermissionSwitchRow("Edit Marks", draft.canEditMarks) { draft = draft.copy(canEditMarks = it) }
                PermissionSwitchRow("Take Attendance", draft.canTakeAttendance) { draft = draft.copy(canTakeAttendance = it) }
                PermissionSwitchRow("Edit Attendance", draft.canEditAttendance) { draft = draft.copy(canEditAttendance = it) }
                PermissionSwitchRow("Send Messages", draft.canSendMessages) { draft = draft.copy(canSendMessages = it) }
                PermissionSwitchRow("Promote Students", draft.canPromoteStudents) { draft = draft.copy(canPromoteStudents = it) }
                PermissionSwitchRow("View Financial Reports", draft.canViewFinancialReports) { draft = draft.copy(canViewFinancialReports = it) }
                PermissionSwitchRow("Manage Teachers", draft.canManageTeachers) { draft = draft.copy(canManageTeachers = it) }
            }
        },
        confirmButton = { Button(onClick = { onSave(draft) }) { Text("Apply Permissions") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun PermissionSwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

private fun blankTeacher() = TeacherEntity(
    id = "",
    employeeId = "EMP-${(202601..202699).random()}",
    fullName = "",
    qualification = "M.Sc., B.Ed",
    phone = "",
    email = "",
    address = "",
    assignedClassesCsv = "Class 10",
    assignedSubjectsCsv = "Mathematics",
    salaryAmount = 4200.0,
    joiningDate = SchoolRepository.todayDate(),
    dateOfBirth = "1991-08-20"
)
