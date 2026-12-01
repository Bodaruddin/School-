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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.StudentEntity
import com.example.ui.components.AvatarView
import com.example.ui.components.CampusCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusPill
import com.example.ui.components.SubScreenHeader
import com.example.ui.theme.LocalCampusColors
import com.example.ui.theme.PrimaryPurple
import com.example.ui.viewmodel.SchoolAppState

@Composable
fun StudentPromotionScreen(
    state: SchoolAppState,
    onBack: () -> Unit,
    onPromote: (List<StudentEntity>, String, String, Boolean, String, Set<String>) -> Unit
) {
    val campus = LocalCampusColors.current
    val activeStudents = remember(state.students) { state.students.filter { it.isActive && !it.isGraduated } }
    val classes = remember(activeStudents) { activeStudents.map { it.className }.distinct().sorted() }
    var sourceClass by remember(classes) { mutableStateOf(classes.firstOrNull() ?: "Class 10") }
    var destinationClass by remember { mutableStateOf("Class 11") }
    var destinationSession by remember { mutableStateOf("2027-2028") }
    var markAsGraduated by remember { mutableStateOf(false) }
    var graduationYear by remember { mutableStateOf("2027") }
    var confirmDialog by remember { mutableStateOf(false) }

    val classStudents = remember(activeStudents, sourceClass) {
        activeStudents.filter { it.className == sourceClass }
    }
    val selectedIds = remember(classStudents) {
        mutableStateMapOf<String, Boolean>().apply { classStudents.forEach { put(it.id, true) } }
    }
    val failedIds = remember { mutableStateMapOf<String, Boolean>() }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenHeader(title = "Student Promotion", subtitle = "Bulk & individual session promotion", onBack = onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                CampusCard {
                    Text("Source Class", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(classes) { cls ->
                            FilterChip(selected = sourceClass == cls, onClick = { sourceClass = cls }, label = { Text(cls) })
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Graduate to Alumni Directory", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = markAsGraduated, onCheckedChange = { markAsGraduated = it })
                    }
                    if (markAsGraduated) {
                        OutlinedTextField(value = graduationYear, onValueChange = { graduationYear = it }, label = { Text("Passing Year") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    } else {
                        OutlinedTextField(value = destinationClass, onValueChange = { destinationClass = it }, label = { Text("Destination Class") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = destinationSession, onValueChange = { destinationSession = it }, label = { Text("Destination Academic Session") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            }

            items(classStudents, key = { it.id }) { stu ->
                val isSelected = selectedIds[stu.id] ?: false
                val isFailed = failedIds[stu.id] ?: false
                CampusCard {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = isSelected, onCheckedChange = { selectedIds[stu.id] = it })
                        Column(modifier = Modifier.weight(1f)) {
                            Text(stu.fullName, fontWeight = FontWeight.Bold)
                            Text("${stu.admissionNumber} • Roll ${stu.rollNumber}", style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
                        }
                        FilterChip(
                            selected = isFailed,
                            onClick = { failedIds[stu.id] = !isFailed },
                            label = { Text(if (isFailed) "Repeat Class" else "Pass") }
                        )
                    }
                }
            }

            item {
                val selectedStudents = classStudents.filter { selectedIds[it.id] == true }
                Button(
                    onClick = { confirmDialog = true },
                    enabled = selectedStudents.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Icon(Icons.Filled.TrendingUp, null)
                    Spacer(Modifier.width(6.dp))
                    Text("Promote ${selectedStudents.size} Students", fontWeight = FontWeight.Bold)
                }
            }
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
                    onPromote(selectedStudents, destinationClass, destinationSession, markAsGraduated, graduationYear, failedSet)
                    confirmDialog = false
                }) { Text("Confirm") }
            },
            dismissButton = { TextButton(onClick = { confirmDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun AlumniDirectoryScreen(
    state: SchoolAppState,
    onBack: () -> Unit
) {
    val campus = LocalCampusColors.current
    var search by remember { mutableStateOf("") }
    var selectedYear by remember { mutableStateOf("All") }
    val alumni = remember(state.students) { state.students.filter { it.isGraduated } }
    val years = remember(alumni) { listOf("All") + alumni.mapNotNull { it.graduationYear }.distinct().sortedDescending() }
    val filtered = remember(alumni, search, selectedYear) {
        alumni.filter {
            val yOk = selectedYear == "All" || it.graduationYear == selectedYear
            val q = search.trim().lowercase()
            val qOk = q.isEmpty() || it.fullName.lowercase().contains(q) || it.admissionNumber.lowercase().contains(q)
            yOk && qOk
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenHeader(title = "Alumni Network", subtitle = "${alumni.size} graduated alumni", onBack = onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("Search alumni...") },
                    leadingIcon = { Icon(Icons.Filled.Search, null) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(years) { yr ->
                        FilterChip(selected = selectedYear == yr, onClick = { selectedYear = yr }, label = { Text(if (yr == "All") "All Batches" else "Class of $yr") })
                    }
                }
            }
            if (filtered.isEmpty()) {
                item { EmptyStateCard("No Alumni Records", "Graduated students automatically appear here after promotion.") }
            } else {
                items(filtered, key = { it.id }) { alum ->
                    CampusCard {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            AvatarView(name = alum.fullName, photoUri = alum.photoUri, size = 48.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(alum.fullName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("Class of ${alum.graduationYear ?: "—"} • ${alum.admissionNumber}", style = MaterialTheme.typography.bodySmall, color = PrimaryPurple)
                                Text("DOB: ${alum.dateOfBirth} • ${alum.phone}", style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
                                if (alum.previousHistory.isNotBlank()) {
                                    Text(alum.previousHistory, style = MaterialTheme.typography.labelSmall, color = campus.textSecondary)
                                }
                            }
                            StatusPill("Alumni", campus.success)
                        }
                    }
                }
            }
        }
    }
}
