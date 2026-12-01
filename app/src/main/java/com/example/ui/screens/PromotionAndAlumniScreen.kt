package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.StudentEntity
import com.example.data.local.TeacherEntity
import com.example.data.model.TeacherPermissionKey
import com.example.ui.components.AvatarView
import com.example.ui.components.CampusCard
import com.example.ui.components.CampusFilterPill
import com.example.ui.components.CampusPastelChip
import com.example.ui.components.CampusPillActionButton
import com.example.ui.components.CampusSearchBar
import com.example.ui.components.CampusSelectChip
import com.example.ui.components.CampusSquareAvatar
import com.example.ui.components.CampusSquareIconButton
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SubScreenHeader
import com.example.ui.theme.LocalCampusColors
import com.example.ui.theme.PrimaryPurple
import com.example.ui.theme.SecondaryBlue
import com.example.ui.theme.SkyGlow
import com.example.ui.viewmodel.SchoolAppState
import com.example.utils.PdfAndExportUtils

@Composable
fun StudentPromotionScreen(
    state: SchoolAppState,
    onBack: () -> Unit,
    onPromote: (List<StudentEntity>, String, String, Boolean, String, Set<String>) -> Unit,
    onSaveTeacher: (TeacherEntity) -> Unit = {}
) {
    val campus = LocalCampusColors.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0 Promote Students, 1 Teacher Permissions

    val activeStudents = remember(state.students) { state.students.filter { it.isActive && !it.isGraduated } }
    val classes = remember(activeStudents, state.managedClasses) {
        (state.managedClasses + activeStudents.map { it.className }).filter { it.isNotBlank() }.distinct()
    }
    var sourceClass by remember { mutableStateOf("") }
    var destinationClass by remember { mutableStateOf("") }
    var destinationSession by remember { mutableStateOf("2027-2028") }
    var markAsGraduated by remember { mutableStateOf(false) }
    var graduationYear by remember { mutableStateOf("2027") }
    var showFromMenu by remember { mutableStateOf(false) }
    var showToMenu by remember { mutableStateOf(false) }
    var confirmDialog by remember { mutableStateOf(false) }

    val classStudents = remember(activeStudents, sourceClass) {
        if (sourceClass.isBlank()) emptyList() else activeStudents.filter { it.className == sourceClass }
    }
    val selectedIds = remember(classStudents) {
        mutableStateMapOf<String, Boolean>().apply { classStudents.forEach { put(it.id, true) } }
    }
    val failedIds = remember { mutableStateMapOf<String, Boolean>() }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenHeader(title = "Promote", onBack = onBack)

        // 2-Tab Bar matching Promote screenshot: Promote Students | Teacher Permissions
        Surface(
            color = if (campus.isDark) Color(0xFF101936) else Color.White,
            shadowElevation = 2.dp
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                val activeColor = if (campus.isDark) SkyGlow else Color(0xFF0C2B7A)
                listOf(
                    "Promote Students" to Icons.Filled.ArrowUpward,
                    "Teacher Permissions" to Icons.Filled.Security
                ).forEachIndexed { idx, (label, icon) ->
                    val active = selectedTab == idx
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedTab = idx }
                            .padding(top = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                tint = if (active) activeColor else campus.textSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) activeColor else campus.textSecondary,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(2.5.dp)
                                .background(if (active) activeColor else Color.Transparent)
                        )
                    }
                }
            }
        }

        if (selectedTab == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    CampusCard {
                        Text(
                            text = "Select Classes",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = campus.textPrimary
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // From Class Dropdown
                            Column(modifier = Modifier.weight(1f)) {
                                Text("From Class", style = MaterialTheme.typography.labelMedium, color = campus.textSecondary)
                                Spacer(Modifier.height(6.dp))
                                Box {
                                    ClassDropdownBox(
                                        text = sourceClass.ifBlank { "Select..." },
                                        hasValue = sourceClass.isNotBlank(),
                                        onClick = { showFromMenu = true }
                                    )
                                    DropdownMenu(expanded = showFromMenu, onDismissRequest = { showFromMenu = false }) {
                                        classes.forEach { cls ->
                                            val count = activeStudents.count { it.className == cls }
                                            DropdownMenuItem(
                                                text = { Text("$cls ($count)") },
                                                onClick = {
                                                    sourceClass = cls
                                                    if (destinationClass.isBlank()) {
                                                        val num = cls.filter { it.isDigit() }.toIntOrNull()
                                                        destinationClass = if (num != null && num < 12) "Class ${num + 1}" else "Alumni"
                                                        markAsGraduated = destinationClass == "Alumni"
                                                    }
                                                    showFromMenu = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .padding(top = 20.dp)
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(SecondaryBlue.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = "To",
                                    tint = SecondaryBlue,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            // To Class Dropdown
                            Column(modifier = Modifier.weight(1f)) {
                                Text("To Class", style = MaterialTheme.typography.labelMedium, color = campus.textSecondary)
                                Spacer(Modifier.height(6.dp))
                                Box {
                                    ClassDropdownBox(
                                        text = if (markAsGraduated) "Alumni ($graduationYear)" else destinationClass.ifBlank { "Select..." },
                                        hasValue = destinationClass.isNotBlank() || markAsGraduated,
                                        onClick = { showToMenu = true }
                                    )
                                    DropdownMenu(expanded = showToMenu, onDismissRequest = { showToMenu = false }) {
                                        DropdownMenuItem(
                                            text = { Text("Graduate to Alumni") },
                                            onClick = {
                                                markAsGraduated = true
                                                destinationClass = "Alumni"
                                                showToMenu = false
                                            }
                                        )
                                        classes.forEach { cls ->
                                            DropdownMenuItem(
                                                text = { Text(cls) },
                                                onClick = {
                                                    markAsGraduated = false
                                                    destinationClass = cls
                                                    showToMenu = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (sourceClass.isNotBlank()) {
                            Spacer(Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Graduate to Alumni Directory", style = MaterialTheme.typography.bodyMedium, color = campus.textPrimary)
                                Switch(checked = markAsGraduated, onCheckedChange = { markAsGraduated = it })
                            }
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                if (markAsGraduated) {
                                    OutlinedTextField(
                                        value = graduationYear,
                                        onValueChange = { graduationYear = it },
                                        label = { Text("Passing Year") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                OutlinedTextField(
                                    value = destinationSession,
                                    onValueChange = { destinationSession = it },
                                    label = { Text("Target Session") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                if (sourceClass.isBlank()) {
                    // Centered empty prompt matching the Promote screenshot
                    item {
                        CampusCard {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .border(2.dp, campus.textSecondary.copy(alpha = 0.55f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Filled.ArrowUpward,
                                        contentDescription = null,
                                        tint = campus.textSecondary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Text(
                                    text = "Select a class to begin promoting",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = campus.textSecondary,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                } else if (classStudents.isEmpty()) {
                    item { EmptyStateCard("No Students in $sourceClass", "Choose another class with enrolled students.") }
                } else {
                    items(classStudents, key = { it.id }) { stu ->
                        val isSelected = selectedIds[stu.id] ?: false
                        val isFailed = failedIds[stu.id] ?: false
                        CampusCard {
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = isSelected, onCheckedChange = { selectedIds[stu.id] = it })
                                CampusSquareAvatar(name = stu.fullName, photoUri = stu.photoUri, size = 40.dp)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(stu.fullName, fontWeight = FontWeight.Bold, color = campus.textPrimary)
                                    Text("${stu.admissionNumber} • Roll ${stu.rollNumber}", style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
                                }
                                FilterChip(
                                    selected = isFailed,
                                    onClick = { failedIds[stu.id] = !isFailed },
                                    label = { Text(if (isFailed) "Repeat" else "Pass") }
                                )
                            }
                        }
                    }

                    item {
                        val selectedStudents = classStudents.filter { selectedIds[it.id] == true }
                        Button(
                            onClick = { confirmDialog = true },
                            enabled = selectedStudents.isNotEmpty() && (markAsGraduated || destinationClass.isNotBlank()),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0B2B7B)),
                            modifier = Modifier.fillMaxWidth().height(50.dp)
                        ) {
                            Icon(Icons.Filled.TrendingUp, null)
                            Spacer(Modifier.width(6.dp))
                            Text("Promote ${selectedStudents.size} Students", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            TeacherPermissionsTab(
                teachers = state.teachers,
                onSaveTeacher = onSaveTeacher
            )
        }
    }

    if (confirmDialog) {
        val selectedStudents = classStudents.filter { selectedIds[it.id] == true }
        val failedSet = failedIds.filterValues { it }.keys
        AlertDialog(
            onDismissRequest = { confirmDialog = false },
            title = { Text("Confirm Promotion", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Proceed to ${if (markAsGraduated) "graduate" else "promote to $destinationClass"} ${selectedStudents.size - failedSet.size} students (${failedSet.size} marked repeat) for session $destinationSession? Previous academic records will be preserved."
                )
            },
            confirmButton = {
                Button(onClick = {
                    onPromote(selectedStudents, destinationClass.ifBlank { "Class 11" }, destinationSession, markAsGraduated, graduationYear, failedSet)
                    confirmDialog = false
                }) { Text("Confirm") }
            },
            dismissButton = { TextButton(onClick = { confirmDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun ClassDropdownBox(
    text: String,
    hasValue: Boolean,
    onClick: () -> Unit
) {
    val campus = LocalCampusColors.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (campus.isDark) Color(0xFF152247) else Color(0xFFF3F6FC),
        border = BorderStroke(1.dp, campus.cardBorder.copy(alpha = 0.7f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(Icons.Filled.Layers, contentDescription = null, tint = campus.textSecondary, modifier = Modifier.size(16.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = if (hasValue) campus.textPrimary else campus.textSecondary,
                fontWeight = if (hasValue) FontWeight.SemiBold else FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = campus.textSecondary, modifier = Modifier.size(17.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TeacherPermissionsTab(
    teachers: List<TeacherEntity>,
    onSaveTeacher: (TeacherEntity) -> Unit
) {
    val campus = LocalCampusColors.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (teachers.isEmpty()) {
            item { EmptyStateCard("No Teachers", "Add teachers first to configure role permissions.") }
        } else {
            items(teachers, key = { it.id }) { teacher ->
                CampusCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CampusSquareAvatar(name = teacher.fullName, photoUri = teacher.photoUri, size = 44.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(teacher.fullName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = campus.textPrimary)
                            Text("${teacher.assignedSubjectsCsv} • ${teacher.assignedClassesCsv}", style = MaterialTheme.typography.bodySmall, color = campus.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TeacherPermissionKey.entries.forEach { key ->
                            val enabled = when (key) {
                                TeacherPermissionKey.MANAGE_STUDENTS -> teacher.canManageStudents
                                TeacherPermissionKey.COLLECT_FEES -> teacher.canCollectFees
                                TeacherPermissionKey.CREATE_EXAMS -> teacher.canCreateExams
                                TeacherPermissionKey.ENTER_MARKS -> teacher.canEnterMarks
                                TeacherPermissionKey.EDIT_MARKS -> teacher.canEditMarks
                                TeacherPermissionKey.TAKE_ATTENDANCE -> teacher.canTakeAttendance
                                TeacherPermissionKey.EDIT_ATTENDANCE -> teacher.canEditAttendance
                                TeacherPermissionKey.SEND_MESSAGES -> teacher.canSendMessages
                                TeacherPermissionKey.PROMOTE_STUDENTS -> teacher.canPromoteStudents
                                TeacherPermissionKey.VIEW_FINANCIAL_REPORTS -> teacher.canViewFinancialReports
                                TeacherPermissionKey.MANAGE_TEACHERS -> teacher.canManageTeachers
                            }
                            CampusSelectChip(
                                label = key.label,
                                selected = enabled,
                                onClick = {
                                    val updated = when (key) {
                                        TeacherPermissionKey.MANAGE_STUDENTS -> teacher.copy(canManageStudents = !enabled)
                                        TeacherPermissionKey.COLLECT_FEES -> teacher.copy(canCollectFees = !enabled)
                                        TeacherPermissionKey.CREATE_EXAMS -> teacher.copy(canCreateExams = !enabled)
                                        TeacherPermissionKey.ENTER_MARKS -> teacher.copy(canEnterMarks = !enabled)
                                        TeacherPermissionKey.EDIT_MARKS -> teacher.copy(canEditMarks = !enabled)
                                        TeacherPermissionKey.TAKE_ATTENDANCE -> teacher.copy(canTakeAttendance = !enabled)
                                        TeacherPermissionKey.EDIT_ATTENDANCE -> teacher.copy(canEditAttendance = !enabled)
                                        TeacherPermissionKey.SEND_MESSAGES -> teacher.copy(canSendMessages = !enabled)
                                        TeacherPermissionKey.PROMOTE_STUDENTS -> teacher.copy(canPromoteStudents = !enabled)
                                        TeacherPermissionKey.VIEW_FINANCIAL_REPORTS -> teacher.copy(canViewFinancialReports = !enabled)
                                        TeacherPermissionKey.MANAGE_TEACHERS -> teacher.copy(canManageTeachers = !enabled)
                                    }
                                    onSaveTeacher(updated)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AlumniDirectoryScreen(
    state: SchoolAppState,
    onBack: () -> Unit,
    onOpenPromote: () -> Unit = {},
    onShowMessage: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val campus = LocalCampusColors.current
    var search by remember { mutableStateOf("") }
    var selectedYear by remember { mutableStateOf("All") }
    var inspectingAlum by remember { mutableStateOf<StudentEntity?>(null) }

    val alumni = remember(state.students) { state.students.filter { it.isGraduated } }
    val batches = remember(alumni) { alumni.mapNotNull { it.graduationYear }.distinct().sortedDescending() }
    val filterBatches = remember(batches) { listOf("All") + batches }
    val filtered = remember(alumni, search, selectedYear) {
        alumni.filter {
            val yOk = selectedYear == "All" || it.graduationYear == selectedYear
            val q = search.trim().lowercase()
            val qOk = q.isEmpty() || it.fullName.lowercase().contains(q) || it.admissionNumber.lowercase().contains(q)
            yOk && qOk
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenHeader(title = "Alumni", onBack = onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Search + Export + + Add Row matching Alumni screenshot
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CampusSearchBar(
                        query = search,
                        onQueryChange = { search = it },
                        placeholder = "Search alumni...",
                        modifier = Modifier.weight(1f)
                    )
                    CampusSquareIconButton(
                        icon = Icons.Filled.Share,
                        contentDescription = "Export alumni CSV",
                        onClick = {
                            val csv = PdfAndExportUtils.exportStudentsCsv(context, filtered)
                            PdfAndExportUtils.shareFile(context, csv, "text/csv", "Export Alumni Directory")
                            onShowMessage("Exported ${filtered.size} alumni records")
                        }
                    )
                    CampusPillActionButton(
                        text = "Add",
                        icon = Icons.Filled.Add,
                        filled = true,
                        onClick = onOpenPromote
                    )
                }
            }

            // Batch Filter Pills
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filterBatches) { yr ->
                        CampusFilterPill(
                            label = if (yr == "All") "All" else yr,
                            selected = selectedYear == yr,
                            onClick = { selectedYear = yr }
                        )
                    }
                }
            }

            // 3-Column Summary Strip Card: Total | Batches | Showing
            item {
                CampusCard(contentPadding = PaddingValues(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AlumniMetricColumn(
                            value = alumni.size.toString(),
                            label = "Total",
                            color = SecondaryBlue,
                            modifier = Modifier.weight(1f)
                        )
                        VerticalDivider(modifier = Modifier.height(32.dp), color = campus.cardBorder)
                        AlumniMetricColumn(
                            value = batches.size.toString(),
                            label = "Batches",
                            color = PrimaryPurple,
                            modifier = Modifier.weight(1f)
                        )
                        VerticalDivider(modifier = Modifier.height(32.dp), color = campus.cardBorder)
                        AlumniMetricColumn(
                            value = filtered.size.toString(),
                            label = "Showing",
                            color = campus.textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                item { EmptyStateCard("No Alumni Records", "Graduated students automatically appear here after promotion.") }
            } else {
                items(filtered, key = { it.id }) { alum ->
                    CampusCard(onClick = { inspectingAlum = alum }) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AvatarView(name = alum.fullName, photoUri = alum.photoUri, size = 48.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(alum.fullName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = campus.textPrimary)
                                Text(
                                    "${alum.className} • Batch ${alum.graduationYear ?: "—"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = campus.textSecondary
                                )
                                Text(
                                    "Roll ${alum.rollNumber} • ${alum.phone}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = campus.textSecondary
                                )
                            }
                            Icon(Icons.Filled.ChevronRight, contentDescription = "View details", tint = campus.textSecondary)
                        }
                    }
                }
            }
        }
    }

    inspectingAlum?.let { alum ->
        AlertDialog(
            onDismissRequest = { inspectingAlum = null },
            title = { Text(alum.fullName, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    CampusPastelChip("Class of ${alum.graduationYear ?: "Alumni"}", campus.success)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Text("Admission No: ${alum.admissionNumber}", style = MaterialTheme.typography.bodyMedium)
                    Text("Last Class: ${alum.className} (${alum.section})", style = MaterialTheme.typography.bodyMedium)
                    Text("Phone: ${alum.phone}", style = MaterialTheme.typography.bodyMedium)
                    Text("Parent: ${alum.parentName} (${alum.parentPhone})", style = MaterialTheme.typography.bodyMedium)
                    if (alum.previousHistory.isNotBlank()) {
                        Text("History: ${alum.previousHistory}", style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { inspectingAlum = null }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun AlumniMetricColumn(
    value: String,
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    val campus = LocalCampusColors.current
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = color)
        Text(label, style = MaterialTheme.typography.labelSmall, color = campus.textSecondary)
    }
}
