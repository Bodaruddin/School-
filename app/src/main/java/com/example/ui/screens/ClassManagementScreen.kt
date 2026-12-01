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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.StudentEntity
import com.example.data.local.TeacherEntity
import com.example.ui.components.CampusCard
import com.example.ui.components.CampusLabeledField
import com.example.ui.components.CampusPastelChip
import com.example.ui.components.CampusPillActionButton
import com.example.ui.components.CampusSelectChip
import com.example.ui.components.CampusSquareAvatar
import com.example.ui.components.CampusSquareIconButton
import com.example.ui.components.EmptyStateCard
import com.example.ui.theme.LocalCampusColors
import com.example.ui.theme.PrimaryPurple
import com.example.ui.theme.SecondaryBlue
import com.example.ui.viewmodel.SchoolAppState

@Composable
fun ClassManagementScreen(
    state: SchoolAppState,
    onBack: () -> Unit,
    onAddClass: (String) -> Unit,
    onRenameClass: (String, String) -> Unit,
    onDeleteClass: (String) -> Unit,
    onSaveTeacher: (TeacherEntity) -> Unit,
    onNavigateAddStudent: () -> Unit
) {
    val campus = LocalCampusColors.current
    var newClassInput by remember { mutableStateOf("") }
    var renamingClass by remember { mutableStateOf<String?>(null) }
    var deletingClass by remember { mutableStateOf<String?>(null) }
    var inspectingClass by remember { mutableStateOf<String?>(null) }

    val activeStudents = remember(state.students) {
        state.students.filter { it.isActive && !it.isGraduated }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Clean Top Bar matching Manage Classes screenshot
        Surface(
            color = if (campus.isDark) Color(0xFF0E1733) else Color.White,
            shadowElevation = 2.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .minimumInteractiveComponentSize()
                            .testTag("back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = if (campus.isDark) Color.White else Color(0xFF0A1D4E)
                        )
                    }
                    Text(
                        text = "Manage Classes",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (campus.isDark) Color.White else Color(0xFF0A1D4E),
                        textAlign = TextAlign.Center
                    )
                }
                HorizontalDivider(color = campus.cardBorder.copy(alpha = 0.6f))

                // Add New Class Inline Input Bar matching screenshot
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = newClassInput,
                        onValueChange = { newClassInput = it },
                        placeholder = {
                            Text(
                                text = "New class name (e.g. Class 11)...",
                                color = campus.textSecondary.copy(alpha = 0.78f),
                                maxLines = 1
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = if (campus.isDark) Color(0xFF162247) else Color(0xFFF3F6FC),
                            unfocusedContainerColor = if (campus.isDark) Color(0xFF141E3F) else Color(0xFFF3F6FC),
                            focusedBorderColor = PrimaryPurple,
                            unfocusedBorderColor = campus.cardBorder.copy(alpha = 0.75f)
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    CampusSquareIconButton(
                        icon = Icons.Filled.Add,
                        contentDescription = "Add class",
                        isPrimary = true,
                        onClick = {
                            val clean = newClassInput.trim()
                            if (clean.isNotEmpty()) {
                                onAddClass(clean)
                                newClassInput = ""
                            }
                        }
                    )
                }
                HorizontalDivider(color = campus.cardBorder.copy(alpha = 0.5f))
            }
        }

        // Scrollable 3D Glassy Class List matching screenshot
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            if (state.managedClasses.isEmpty()) {
                item {
                    EmptyStateCard("No Classes Yet", "Enter a class name above and tap + to create one.")
                }
            } else {
                items(state.managedClasses, key = { it }) { cls ->
                    CampusCard(
                        onClick = { inspectingClass = cls },
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (campus.isDark) SecondaryBlue.copy(alpha = 0.22f) else Color(0xFFEDF2FC)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Layers,
                                    contentDescription = cls,
                                    tint = if (campus.isDark) Color.White else Color(0xFF123691),
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Text(
                                text = cls,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = campus.textPrimary,
                                modifier = Modifier.weight(1f)
                            )

                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(
                                        if (campus.isDark) SecondaryBlue.copy(alpha = 0.24f) else Color(0xFFEDF2FC)
                                    )
                                    .clickable { renamingClass = cls },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Edit,
                                    contentDescription = "Edit $cls",
                                    tint = if (campus.isDark) Color.White else Color(0xFF123691),
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(
                                        if (campus.isDark) campus.danger.copy(alpha = 0.22f) else Color(0xFFFDECEC)
                                    )
                                    .clickable { deletingClass = cls },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Delete,
                                    contentDescription = "Delete $cls",
                                    tint = campus.danger,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }

    // Rename Class Dialog
    renamingClass?.let { oldName ->
        var updatedName by remember(oldName) { mutableStateOf(oldName) }
        AlertDialog(
            onDismissRequest = { renamingClass = null },
            title = { Text("Edit Class", fontWeight = FontWeight.Bold) },
            text = {
                CampusLabeledField(
                    label = "Class Name",
                    value = updatedName,
                    onValueChange = { updatedName = it },
                    placeholder = "e.g. Class 11"
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (updatedName.isNotBlank()) {
                            onRenameClass(oldName, updatedName.trim())
                        }
                        renamingClass = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0B2B7B))
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { renamingClass = null }) { Text("Cancel") }
            }
        )
    }

    // Delete Class Confirm Dialog
    deletingClass?.let { cls ->
        val enrolledCount = activeStudents.count { it.className.equals(cls, ignoreCase = true) }
        AlertDialog(
            onDismissRequest = { deletingClass = null },
            title = { Text("Delete \"$cls\"?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    if (enrolledCount > 0) {
                        "This class currently has $enrolledCount student(s). Deleting it removes \"$cls\" from the managed class list."
                    } else {
                        "Remove \"$cls\" from the school class list?"
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteClass(cls)
                        deletingClass = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = campus.danger)
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { deletingClass = null }) { Text("Cancel") }
            }
        )
    }

    // Class Detail Sheet on card tap (View Students & Assign Teachers)
    inspectingClass?.let { cls ->
        ClassDetailBottomSheet(
            className = cls,
            students = activeStudents.filter { it.className.equals(cls, ignoreCase = true) },
            teachers = state.teachers,
            onDismiss = { inspectingClass = null },
            onSaveTeacher = onSaveTeacher,
            onAddStudent = {
                inspectingClass = null
                onNavigateAddStudent()
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun ClassDetailBottomSheet(
    className: String,
    students: List<StudentEntity>,
    teachers: List<TeacherEntity>,
    onDismiss: () -> Unit,
    onSaveTeacher: (TeacherEntity) -> Unit,
    onAddStudent: () -> Unit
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(className, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = campus.textPrimary)
                    Text("${students.size} students enrolled", style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
                }
                CampusPillActionButton(text = "Add Student", icon = Icons.Filled.PersonAdd, onClick = onAddStudent)
            }
            HorizontalDivider(color = campus.cardBorder.copy(alpha = 0.6f))

            Text("Assigned Teachers", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = campus.textPrimary)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                teachers.forEach { t ->
                    val currentClasses = t.assignedClassesCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }
                    val isAssigned = currentClasses.any { it.equals(className, ignoreCase = true) }
                    CampusSelectChip(
                        label = t.fullName,
                        selected = isAssigned,
                        onClick = {
                            val updated = if (isAssigned) {
                                currentClasses.filterNot { it.equals(className, ignoreCase = true) }
                            } else {
                                currentClasses + className
                            }
                            onSaveTeacher(t.copy(assignedClassesCsv = updated.joinToString(", ")))
                        }
                    )
                }
            }

            if (students.isNotEmpty()) {
                HorizontalDivider(color = campus.cardBorder.copy(alpha = 0.5f))
                Text("Students", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = campus.textPrimary)
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().height(220.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(students, key = { it.id }) { stu ->
                        CampusCard(contentPadding = PaddingValues(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                CampusSquareAvatar(name = stu.fullName, photoUri = stu.photoUri, size = 38.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(stu.fullName, fontWeight = FontWeight.Bold, color = campus.textPrimary)
                                    Text("Sec ${stu.section} • Roll ${stu.rollNumber}", style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
                                }
                                CampusPastelChip("#${stu.admissionNumber}", SecondaryBlue)
                            }
                        }
                    }
                }
            }
        }
    }
}
