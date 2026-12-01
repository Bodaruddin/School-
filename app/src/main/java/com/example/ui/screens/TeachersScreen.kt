package com.example.ui.screens

import android.net.Uri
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Class
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.TeacherEntity
import com.example.data.repository.SchoolRepository
import com.example.ui.components.CampusCard
import com.example.ui.components.CampusFormSheet
import com.example.ui.components.CampusLabeledField
import com.example.ui.components.CampusPastelChip
import com.example.ui.components.CampusPillActionButton
import com.example.ui.components.CampusSelectChip
import com.example.ui.components.CampusSquareAvatar
import com.example.ui.components.PdfReadyDialog
import com.example.ui.components.SubScreenHeader
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.LocalCampusColors
import com.example.ui.theme.MintGlow
import com.example.ui.theme.PrimaryPurple
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SecondaryBlue
import com.example.ui.theme.SkyGlow
import com.example.ui.viewmodel.SchoolAppState
import com.example.utils.PdfAndExportUtils
import java.io.File
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TeachersManagementScreen(
    state: SchoolAppState,
    openAddImmediately: Boolean = false,
    onConsumeAddFlag: () -> Unit = {},
    onBack: () -> Unit,
    onOpenClassManagement: () -> Unit = {},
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

    val availableClasses = remember(state.students, state.teachers, state.managedClasses) {
        val fromStudents = state.students.map { it.className.trim() }
        val fromTeachers = state.teachers.flatMap { t -> t.assignedClassesCsv.split(",").map { it.trim() } }
        (state.managedClasses + fromStudents + fromTeachers).filter { it.isNotBlank() }.distinct()
    }

    if (openAddImmediately) onConsumeAddFlag()

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenHeader(
            title = "Teachers",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Count + "Classes" + "+ Add Teacher" Pill Header Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${state.teachers.size} teachers",
                        style = MaterialTheme.typography.titleMedium,
                        color = campus.textSecondary,
                        fontWeight = FontWeight.Medium
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CampusPillActionButton(
                            text = "Classes",
                            icon = Icons.Filled.Class,
                            filled = false,
                            onClick = onOpenClassManagement
                        )
                        CampusPillActionButton(
                            text = "Add Teacher",
                            icon = Icons.Filled.Add,
                            filled = true,
                            onClick = { editingTeacher = blankTeacher() }
                        )
                    }
                }
            }

            items(state.teachers, key = { it.id }) { teacher ->
                val historyCount = state.teacherAttendance.count { it.teacherId == teacher.id }
                val permissionBadges = remember(teacher) {
                    buildList {
                        if (teacher.canManageStudents) add("Add Students" to SkyGlow)
                        if (teacher.canCollectFees) add("Collect Fees" to MintGlow)
                        if (teacher.canTakeAttendance) add("Attendance" to ChampagneGold)
                        if (teacher.canEditAttendance) add("Edit Att." to MintGlow)
                        if (teacher.canCreateExams) add("Exams" to SecondaryBlue)
                        if (teacher.canEnterMarks) add("Results" to RoyalPurple)
                        if (teacher.canEditMarks) add("Edit Marks" to SecondaryBlue)
                        if (teacher.canPromoteStudents) add("Promote" to campus.success)
                        if (teacher.canSendMessages) add("Messages" to ChampagneGold)
                        if (teacher.canViewFinancialReports) add("Finance" to PrimaryPurple)
                        if (teacher.canManageTeachers) add("Manage Staff" to RoyalPurple)
                    }
                }

                CampusCard(
                    onClick = { editingTeacher = teacher },
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CampusSquareAvatar(
                            name = teacher.fullName,
                            photoUri = teacher.photoUri,
                            size = 48.dp,
                            tintColor = Color(0xFF143B96)
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = teacher.fullName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = campus.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = teacher.assignedSubjectsCsv.ifBlank { teacher.qualification },
                                style = MaterialTheme.typography.bodySmall,
                                color = campus.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "@${teacher.employeeId} • ${teacher.assignedClassesCsv}",
                                style = MaterialTheme.typography.bodySmall,
                                color = campus.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "$${String.format(Locale.US, "%,.0f", teacher.salaryAmount)}/mo",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = campus.textPrimary
                            )
                            CampusPastelChip(
                                text = if (historyCount > 0) "Logs: $historyCount" else "Active",
                                color = if (historyCount > 0) campus.success else SecondaryBlue
                            )
                        }
                    }

                    if (permissionBadges.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        HorizontalDivider(color = campus.cardBorder.copy(alpha = 0.5f))
                        Spacer(Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                            verticalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            permissionBadges.forEach { (label, color) ->
                                CampusPastelChip(text = label, color = color)
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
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
                        }, modifier = Modifier.weight(0.9f)) {
                            Icon(Icons.Filled.Badge, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("ID Card")
                        }
                        IconButton(onClick = { editingTeacher = teacher }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit teacher", tint = campus.textSecondary)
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
            availableClasses = availableClasses,
            onOpenClassManagement = {
                editingTeacher = null
                onOpenClassManagement()
            },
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TeacherFormDialog(
    initial: TeacherEntity,
    availableClasses: List<String>,
    onOpenClassManagement: () -> Unit,
    onDismiss: () -> Unit,
    onSave: (TeacherEntity) -> Unit
) {
    val campus = LocalCampusColors.current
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
    var permsDraft by remember { mutableStateOf(initial) }

    val selectedClassSet = remember(classesCsv) {
        classesCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }.toSet()
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { photoUri = it.toString() }
    }

    CampusFormSheet(
        title = if (initial.id.isBlank()) "Add Teacher" else "Edit Teacher",
        saveLabel = if (initial.id.isBlank()) "Save Teacher" else "Save Changes",
        saveEnabled = name.isNotBlank() && empId.isNotBlank(),
        onDismiss = onDismiss,
        onSave = {
            onSave(
                permsDraft.copy(
                    id = initial.id,
                    fullName = name.trim(),
                    employeeId = empId.trim(),
                    qualification = qual.trim(),
                    assignedClassesCsv = classesCsv.trim(),
                    assignedSubjectsCsv = subjectsCsv.trim(),
                    salaryAmount = salary.toDoubleOrNull() ?: 4000.0,
                    phone = phone.trim(),
                    email = email.trim(),
                    dateOfBirth = dob.trim(),
                    photoUri = photoUri,
                    joiningDate = initial.joiningDate,
                    address = initial.address,
                    isActive = initial.isActive
                )
            )
        }
    ) {
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(92.dp)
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
                        contentDescription = "Teacher photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(
                            Icons.Filled.PhotoCamera,
                            contentDescription = "Upload Photo",
                            tint = if (campus.isDark) SkyGlow else Color(0xFF0C2A78),
                            modifier = Modifier.size(25.dp)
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
        CampusLabeledField("Employee ID *", empId, { empId = it }, "EMP202601", leadingPrefix = "#")
        CampusLabeledField("Teacher Name *", name, { name = it }, "Full name")
        CampusLabeledField("Qualification", qual, { qual = it }, "M.Sc., B.Ed")

        // Interactive Assigned Classes + Class Management Link
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Class Management (${selectedClassSet.size} assigned)",
                    style = MaterialTheme.typography.labelLarge,
                    color = campus.textPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                TextButton(onClick = onOpenClassManagement) {
                    Icon(Icons.Filled.Class, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Manage Classes", fontWeight = FontWeight.Bold)
                }
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                availableClasses.forEach { cls ->
                    val picked = selectedClassSet.any { it.equals(cls, ignoreCase = true) }
                    CampusSelectChip(
                        label = cls,
                        selected = picked,
                        onClick = {
                            val updated = selectedClassSet.toMutableList()
                            if (picked) {
                                updated.removeAll { it.equals(cls, ignoreCase = true) }
                            } else {
                                updated.add(cls)
                            }
                            classesCsv = updated.joinToString(", ")
                        }
                    )
                }
            }
            CampusLabeledField("Assigned Classes (comma separated)", classesCsv, { classesCsv = it }, "Class 10, Class 9")
        }

        CampusLabeledField("Assigned Subjects (comma separated)", subjectsCsv, { subjectsCsv = it }, "Mathematics, Physics")
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CampusLabeledField("Monthly Salary ($)", salary, { salary = it }, "4200", keyboardType = KeyboardType.Decimal, modifier = Modifier.weight(1f))
            CampusLabeledField("DOB (yyyy-MM-dd)", dob, { dob = it }, "1991-08-20", modifier = Modifier.weight(1f))
        }
        CampusLabeledField("Mobile Number", phone, { phone = it }, "10-digit number", keyboardType = KeyboardType.Phone)
        CampusLabeledField("Email", email, { email = it }, "teacher@school.edu", keyboardType = KeyboardType.Email)

        // Inline Teacher Permissions Section inside Add / Edit Teacher Sheet
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = if (campus.isDark) Color(0xFF152247) else Color(0xFFF5F7FC),
            border = BorderStroke(1.dp, campus.cardBorder.copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Filled.Security, contentDescription = null, tint = SecondaryBlue, modifier = Modifier.size(18.dp))
                        Text(
                            text = "Teacher Permissions",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = campus.textPrimary
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        TextButton(onClick = {
                            permsDraft = permsDraft.copy(
                                canManageStudents = true,
                                canCollectFees = true,
                                canCreateExams = true,
                                canEnterMarks = true,
                                canEditMarks = true,
                                canTakeAttendance = true,
                                canEditAttendance = true,
                                canSendMessages = true,
                                canPromoteStudents = true,
                                canViewFinancialReports = true,
                                canManageTeachers = true
                            )
                        }) { Text("Allow All") }
                    }
                }
                HorizontalDivider(color = campus.cardBorder.copy(alpha = 0.5f))
                PermissionSwitchRow("Manage Students", permsDraft.canManageStudents) { permsDraft = permsDraft.copy(canManageStudents = it) }
                PermissionSwitchRow("Collect Fees", permsDraft.canCollectFees) { permsDraft = permsDraft.copy(canCollectFees = it) }
                PermissionSwitchRow("Create Exams", permsDraft.canCreateExams) { permsDraft = permsDraft.copy(canCreateExams = it) }
                PermissionSwitchRow("Enter Marks", permsDraft.canEnterMarks) { permsDraft = permsDraft.copy(canEnterMarks = it) }
                PermissionSwitchRow("Edit Marks", permsDraft.canEditMarks) { permsDraft = permsDraft.copy(canEditMarks = it) }
                PermissionSwitchRow("Take Attendance", permsDraft.canTakeAttendance) { permsDraft = permsDraft.copy(canTakeAttendance = it) }
                PermissionSwitchRow("Edit Attendance", permsDraft.canEditAttendance) { permsDraft = permsDraft.copy(canEditAttendance = it) }
                PermissionSwitchRow("Send Messages", permsDraft.canSendMessages) { permsDraft = permsDraft.copy(canSendMessages = it) }
                PermissionSwitchRow("Promote Students", permsDraft.canPromoteStudents) { permsDraft = permsDraft.copy(canPromoteStudents = it) }
                PermissionSwitchRow("View Financial Reports", permsDraft.canViewFinancialReports) { permsDraft = permsDraft.copy(canViewFinancialReports = it) }
                PermissionSwitchRow("Manage Teachers", permsDraft.canManageTeachers) { permsDraft = permsDraft.copy(canManageTeachers = it) }
            }
        }
    }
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
