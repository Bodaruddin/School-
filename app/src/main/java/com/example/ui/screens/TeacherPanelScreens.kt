package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Class
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.unit.dp
import com.example.data.local.StudentEntity
import com.example.data.model.AttendanceStatus
import com.example.data.model.TeacherPermissionKey
import com.example.data.repository.SchoolRepository
import com.example.ui.components.AvatarView
import com.example.ui.components.CampusCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.NotificationBellButton
import com.example.ui.components.OnlineOfflinePill
import com.example.ui.components.QuickActionSquareTile
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatKpiCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.LocalCampusColors
import com.example.ui.theme.MintGlow
import com.example.ui.theme.PrimaryPurple
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SecondaryBlue
import com.example.ui.theme.SkyGlow
import com.example.ui.viewmodel.SchoolAppState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TeacherDashboardScreen(
    state: SchoolAppState,
    hasPermission: (TeacherPermissionKey) -> Boolean,
    onOpenNotifications: () -> Unit,
    onOpenSyncCenter: () -> Unit,
    onToggleTheme: () -> Unit,
    onLogout: () -> Unit,
    onNavigateRoute: (String) -> Unit
) {
    val campus = LocalCampusColors.current
    val teacher = state.activeTeacher
    val assignedClasses = remember(teacher) {
        teacher?.assignedClassesCsv?.split(",")?.map { it.trim() }?.filter { it.isNotBlank() }?.toSet() ?: emptySet()
    }
    val myStudents = remember(state.students, assignedClasses) {
        state.students.filter { it.isActive && !it.isGraduated && assignedClasses.contains(it.className) }
    }
    val today = remember { SchoolRepository.todayDate() }
    val todayFormatted = remember { SimpleDateFormat("EEE, MMM d, yyyy", Locale.US).format(Date()) }
    val todaysAtt = remember(state.studentAttendance, myStudents, today) {
        val ids = myStudents.map { it.id }.toSet()
        state.studentAttendance.filter { it.date == today && ids.contains(it.studentId) }
    }
    val attPct = if (todaysAtt.isNotEmpty()) {
        (todaysAtt.count { it.status == AttendanceStatus.PRESENT.name || it.status == AttendanceStatus.LATE.name } * 100 / todaysAtt.size)
    } else 0

    val pendingMarks = remember(state.examSubjects, state.examMarks, myStudents, assignedClasses) {
        val mySubjects = state.examSubjects.filter { assignedClasses.contains(it.className) }
        val expectedEntries = mySubjects.sumOf { sub -> myStudents.count { it.className == sub.className } }
        val entered = state.examMarks.count { m -> mySubjects.any { it.id == m.examSubjectId } }
        (expectedEntries - entered).coerceAtLeast(0)
    }

    var accountMenuOpen by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            CampusCard(contentPadding = PaddingValues(14.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable { accountMenuOpen = true }
                                .testTag("teacher_profile_menu_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            AvatarView(name = teacher?.fullName ?: "Teacher", photoUri = teacher?.photoUri, size = 46.dp)
                        }
                        DropdownMenu(
                            expanded = accountMenuOpen,
                            onDismissRequest = { accountMenuOpen = false }
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                                Text(teacher?.fullName ?: "Teacher", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(teacher?.email ?: "Faculty Panel", style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
                            }
                            HorizontalDivider()
                            DropdownMenuItem(
                                text = { Text(if (state.isDarkTheme) "Light Theme" else "Dark Theme") },
                                leadingIcon = { Icon(Icons.Filled.DarkMode, contentDescription = null) },
                                onClick = { accountMenuOpen = false; onToggleTheme() }
                            )
                            DropdownMenuItem(
                                text = { Text("Sync & Settings") },
                                leadingIcon = { Icon(Icons.Filled.Settings, contentDescription = null) },
                                onClick = { accountMenuOpen = false; onOpenSyncCenter() }
                            )
                            HorizontalDivider()
                            DropdownMenuItem(
                                text = { Text("Logout", color = campus.danger, fontWeight = FontWeight.SemiBold) },
                                leadingIcon = { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Logout", tint = campus.danger) },
                                onClick = { accountMenuOpen = false; onLogout() },
                                modifier = Modifier.testTag("teacher_header_logout_item")
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Hello, ${teacher?.fullName ?: "Teacher"}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(todayFormatted, style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
                    }
                    OnlineOfflinePill(state.isEffectivelyOnline, state.isSyncing, state.pendingSyncCount, onOpenSyncCenter)
                    NotificationBellButton(state.unreadNotificationsCount, onOpenNotifications)
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatKpiCard(
                        title = "Assigned Classes",
                        value = assignedClasses.size.toString(),
                        subtitle = assignedClasses.joinToString(", ").ifBlank { "None" },
                        icon = Icons.Filled.Class,
                        gradientColors = listOf(PrimaryPurple, RoyalPurple),
                        onClick = { onNavigateRoute("tab_classes") },
                        modifier = Modifier.weight(1f)
                    )
                    StatKpiCard(
                        title = "My Students",
                        value = myStudents.size.toString(),
                        subtitle = "Active in classes",
                        icon = Icons.Filled.Groups,
                        gradientColors = listOf(SecondaryBlue, SkyGlow),
                        onClick = { onNavigateRoute("tab_classes") },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatKpiCard(
                        title = "Today's Attendance",
                        value = "$attPct%",
                        subtitle = "${todaysAtt.size} marked today",
                        icon = Icons.Filled.FactCheck,
                        gradientColors = listOf(campus.success, MintGlow),
                        onClick = { onNavigateRoute("tab_attendance") },
                        modifier = Modifier.weight(1f)
                    )
                    StatKpiCard(
                        title = "Pending Marks",
                        value = pendingMarks.toString(),
                        subtitle = "Entries remaining",
                        icon = Icons.Filled.PendingActions,
                        gradientColors = listOf(Color(0xFF1A2957), PrimaryPurple),
                        onClick = { if (hasPermission(TeacherPermissionKey.ENTER_MARKS)) onNavigateRoute("marks_entry") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader("Quick Actions")
                val permittedActions = buildList {
                    if (hasPermission(TeacherPermissionKey.TAKE_ATTENDANCE)) add(Triple("Take Attendance", Icons.Filled.Checklist, PrimaryPurple to "tab_attendance"))
                    if (hasPermission(TeacherPermissionKey.ENTER_MARKS)) add(Triple("Enter Marks", Icons.Filled.EditNote, SecondaryBlue to "marks_entry"))
                    if (hasPermission(TeacherPermissionKey.CREATE_EXAMS)) add(Triple("Exams & Marks", Icons.AutoMirrored.Filled.Assignment, RoyalPurple to "exams"))
                    if (hasPermission(TeacherPermissionKey.COLLECT_FEES)) add(Triple("Collect Fee", Icons.Filled.AttachMoney, campus.success to "collect_fee"))
                    if (hasPermission(TeacherPermissionKey.PROMOTE_STUDENTS)) add(Triple("Promote Students", Icons.Filled.TrendingUp, SkyGlow to "promote"))
                    if (hasPermission(TeacherPermissionKey.SEND_MESSAGES)) add(Triple("Send Message", Icons.AutoMirrored.Filled.Chat, SecondaryBlue to "tab_messages"))
                    add(Triple("Attendance Report", Icons.Filled.FactCheck, MintGlow to "att_calendar"))
                    add(Triple("Face Check-In", Icons.Filled.Face, PrimaryPurple to "face_scan"))
                    add(Triple("Holiday List", Icons.Filled.CalendarMonth, ChampagneGold to "holidays"))
                    add(Triple("Birthday Studio", Icons.Filled.Cake, RoyalPurple to "birthdays"))
                    if (hasPermission(TeacherPermissionKey.VIEW_FINANCIAL_REPORTS)) {
                        add(Triple("Salary & Finance", Icons.Filled.Payments, campus.success to "finance_reports"))
                    }
                    add(Triple("Sync & Settings", Icons.Filled.Settings, Color(0xFF1F3066) to "sync_audit"))
                    add(
                        Triple(
                            if (state.isDarkTheme) "Light Theme" else "Dark Theme",
                            if (state.isDarkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                            ChampagneGold to "toggle_theme"
                        )
                    )
                    add(Triple("Sign Out", Icons.AutoMirrored.Filled.Logout, campus.danger to "logout"))
                }
                permittedActions.chunked(3).forEach { rowItems ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        rowItems.forEach { (lbl, icon, pair) ->
                            QuickActionSquareTile(
                                label = lbl,
                                icon = icon,
                                accentColor = pair.first,
                                onClick = {
                                    when (pair.second) {
                                        "toggle_theme" -> onToggleTheme()
                                        "logout" -> onLogout()
                                        else -> onNavigateRoute(pair.second)
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(3 - rowItems.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }

        item {
            CampusCard {
                Text("Personal Faculty Summary", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                ProfileRow("Employee ID", teacher?.employeeId ?: "—")
                ProfileRow("Subjects", teacher?.assignedSubjectsCsv ?: "—")
                ProfileRow("Attendance Days", state.teacherAttendance.count { it.teacherId == teacher?.id }.toString())
                if (hasPermission(TeacherPermissionKey.VIEW_FINANCIAL_REPORTS)) {
                    ProfileRow("Monthly Salary", "$${String.format(Locale.US, "%.2f", teacher?.salaryAmount ?: 0.0)}")
                }
            }
        }
    }
}

@Composable
fun TeacherClassesScreen(
    state: SchoolAppState,
    onSelectStudent: (StudentEntity) -> Unit
) {
    val campus = LocalCampusColors.current
    val teacher = state.activeTeacher
    val assignedClasses = remember(teacher) {
        teacher?.assignedClassesCsv?.split(",")?.map { it.trim() }?.filter { it.isNotBlank() }?.toSet() ?: emptySet()
    }
    var selectedClass by remember(assignedClasses) { mutableStateOf("All") }
    val students = remember(state.students, assignedClasses, selectedClass) {
        state.students.filter {
            it.isActive && !it.isGraduated && assignedClasses.contains(it.className) &&
                (selectedClass == "All" || it.className == selectedClass)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Assigned Classes & Students", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("Subjects: ${teacher?.assignedSubjectsCsv ?: "—"}", style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item { FilterChip(selected = selectedClass == "All", onClick = { selectedClass = "All" }, label = { Text("All Assigned") }) }
                items(assignedClasses.toList()) { cls ->
                    FilterChip(selected = selectedClass == cls, onClick = { selectedClass = cls }, label = { Text(cls) })
                }
            }
        }

        if (students.isEmpty()) {
            item { EmptyStateCard("No Assigned Students", "No active students found in your assigned classes.") }
        } else {
            items(students, key = { it.id }) { stu ->
                CampusCard(onClick = { onSelectStudent(stu) }) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        AvatarView(stu.fullName, stu.photoUri, size = 46.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(stu.fullName, fontWeight = FontWeight.Bold)
                            Text("${stu.className}-${stu.section} • Roll ${stu.rollNumber} • ${stu.admissionNumber}", style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
                        }
                        StatusPill("View", PrimaryPurple)
                    }
                }
            }
        }
    }
}
