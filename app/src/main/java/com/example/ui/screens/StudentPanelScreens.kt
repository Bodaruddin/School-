package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AcademicGradeHelper
import com.example.ui.components.AvatarView
import com.example.ui.components.CampusCard
import com.example.ui.components.ClayPillButton
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.NotificationBellButton
import com.example.ui.components.OnlineOfflinePill
import com.example.ui.components.PdfReadyDialog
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
import com.example.utils.PdfAndExportUtils
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun StudentDashboardScreen(
    state: SchoolAppState,
    onOpenNotifications: () -> Unit,
    onOpenSyncCenter: () -> Unit,
    onNavigateRoute: (String) -> Unit
) {
    val campus = LocalCampusColors.current
    val student = state.activeStudent
    val myAtt = remember(state.studentAttendance, student) {
        state.studentAttendance.filter { it.studentId == student?.id }
    }
    val attPct = if (myAtt.isNotEmpty()) {
        (myAtt.count { it.status == "PRESENT" || it.status == "LATE" } * 100 / myAtt.size)
    } else 100

    val myFees = remember(state.feePayments, student) { state.feePayments.filter { it.studentId == student?.id } }
    val pendingFee = myFees.sumOf { it.dueAmount }

    val publishedExams = remember(state.exams) { state.exams.filter { it.isPublished } }
    val latestPublished = publishedExams.firstOrNull()
    val latestMarks = remember(state.examMarks, student, latestPublished) {
        state.examMarks.filter { it.studentId == student?.id && it.examId == latestPublished?.id }
    }
    val latestPct = if (latestMarks.isNotEmpty()) {
        (latestMarks.sumOf { it.obtainedMarks } * 100.0 / latestMarks.sumOf { it.maxMarks }.coerceAtLeast(1))
    } else null

    val upcomingExam = state.exams.firstOrNull { !it.isPublished } ?: state.exams.firstOrNull()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            CampusCard(contentPadding = PaddingValues(14.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AvatarView(name = student?.fullName ?: "Student", photoUri = student?.photoUri, size = 48.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Welcome, ${student?.fullName ?: "Student"}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("${student?.className ?: ""} • Roll ${student?.rollNumber ?: ""} • ${student?.admissionNumber ?: ""}", style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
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
                        title = "Attendance",
                        value = "$attPct%",
                        subtitle = "${myAtt.size} school days",
                        icon = Icons.Filled.FactCheck,
                        gradientColors = listOf(campus.success, MintGlow),
                        onClick = { onNavigateRoute("tab_stu_attendance") },
                        modifier = Modifier.weight(1f)
                    )
                    StatKpiCard(
                        title = "Pending Fee",
                        value = "$${String.format(Locale.US, "%.0f", pendingFee)}",
                        subtitle = if (pendingFee == 0.0) "All cleared" else "Balance due",
                        icon = Icons.Filled.AttachMoney,
                        gradientColors = if (pendingFee > 0) listOf(ChampagneGold, Color(0xFFEA580C)) else listOf(SecondaryBlue, SkyGlow),
                        onClick = { onNavigateRoute("tab_stu_fees") },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatKpiCard(
                        title = "Latest Result",
                        value = latestPct?.let { "${String.format(Locale.US, "%.1f", it)}%" } ?: "—",
                        subtitle = latestPublished?.name ?: "No results yet",
                        icon = Icons.AutoMirrored.Filled.Assignment,
                        gradientColors = listOf(PrimaryPurple, RoyalPurple),
                        onClick = { onNavigateRoute("tab_stu_results") },
                        modifier = Modifier.weight(1f)
                    )
                    StatKpiCard(
                        title = "Upcoming Exam",
                        value = upcomingExam?.startDate ?: "TBD",
                        subtitle = upcomingExam?.name ?: "None scheduled",
                        icon = Icons.Filled.Event,
                        gradientColors = listOf(Color(0xFF1A2957), PrimaryPurple),
                        onClick = { onNavigateRoute("tab_stu_results") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader("Student Services")
                val tiles = listOf(
                    Triple("My Attendance", Icons.Filled.FactCheck, MintGlow to "tab_stu_attendance"),
                    Triple("My Fees", Icons.Filled.AttachMoney, PrimaryPurple to "tab_stu_fees"),
                    Triple("My Results", Icons.AutoMirrored.Filled.Assignment, SecondaryBlue to "tab_stu_results"),
                    Triple("Admit Card", Icons.Filled.Badge, RoyalPurple to "tab_stu_results"),
                    Triple("Holiday List", Icons.Filled.CalendarMonth, ChampagneGold to "holidays"),
                    Triple("Notifications", Icons.Filled.Notifications, PrimaryPurple to "open_notifications"),
                    Triple("Messages", Icons.AutoMirrored.Filled.Chat, SkyGlow to "messages"),
                    Triple("Birthday Cards", Icons.Filled.Cake, RoyalPurple to "stu_birthdays")
                )
                tiles.chunked(2).forEach { row ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        row.forEach { (title, icon, pair) ->
                            QuickActionSquareTile(title, icon, pair.first, { onNavigateRoute(pair.second) }, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StudentAttendanceSelfScreen(state: SchoolAppState) {
    val campus = LocalCampusColors.current
    val student = state.activeStudent
    val myAtt = remember(state.studentAttendance, student) {
        state.studentAttendance.filter { it.studentId == student?.id }
    }
    val presentCount = myAtt.count { it.status == "PRESENT" || it.status == "LATE" }
    val pct = if (myAtt.isNotEmpty()) (presentCount * 100 / myAtt.size) else 100

    val cal = remember { Calendar.getInstance() }
    val monthLabel = remember { SimpleDateFormat("MMMM yyyy", Locale.US).format(cal.time) }
    val daysInMonth = remember { cal.getActualMaximum(Calendar.DAY_OF_MONTH) }
    val yearMonthPrefix = remember { SimpleDateFormat("yyyy-MM-", Locale.US).format(cal.time) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            CampusCard {
                Text("My Attendance ($pct%)", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("$monthLabel • $presentCount of ${myAtt.size} recorded days", style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
                Spacer(Modifier.height(10.dp))
                (1..daysInMonth).toList().chunked(7).forEach { week ->
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        week.forEach { day ->
                            val dayStr = "$yearMonthPrefix${day.toString().padStart(2, '0')}"
                            val rec = myAtt.firstOrNull { it.date == dayStr }
                            val bg = when (rec?.status) {
                                "PRESENT" -> campus.success.copy(alpha = 0.25f)
                                "ABSENT" -> campus.danger.copy(alpha = 0.25f)
                                "LATE", "HOLIDAY" -> campus.warning.copy(alpha = 0.25f)
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            }
                            Box(
                                modifier = Modifier.weight(1f).height(34.dp).clip(RoundedCornerShape(8.dp)).background(bg),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(day.toString(), style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        repeat(7 - week.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }

        if (myAtt.isEmpty()) {
            item { EmptyStateCard("No Attendance Yet", "Your daily attendance logs will appear here.") }
        } else {
            items(myAtt, key = { it.id }) { rec ->
                CampusCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text(rec.date, fontWeight = FontWeight.Bold)
                            if (rec.remarks.isNotBlank()) Text(rec.remarks, style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
                        }
                        StatusPill(
                            rec.status,
                            when (rec.status) {
                                "PRESENT" -> campus.success
                                "ABSENT" -> campus.danger
                                else -> campus.warning
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StudentResultsSelfScreen(state: SchoolAppState) {
    val context = LocalContext.current
    val campus = LocalCampusColors.current
    val student = state.activeStudent ?: return
    val publishedExams = remember(state.exams) { state.exams.filter { it.isPublished } }
    var generatedPdf by remember { mutableStateOf<Pair<String, File>?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("My Results, Admit Cards & Timetable", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }

        // Exam Timetable & Admit Cards
        items(state.exams, key = { "tt_${it.id}" }) { exam ->
            val subjects = state.examSubjects.filter { it.examId == exam.id && it.className == student.className }
            CampusCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(exam.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("${exam.startDate} to ${exam.endDate}", style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
                    }
                    StatusPill(if (exam.isPublished) "Published" else "Upcoming", if (exam.isPublished) campus.success else PrimaryPurple)
                }
                if (subjects.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    subjects.forEach { s ->
                        ProfileRow("${s.subjectName} (${s.examDate})", s.examTime)
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = {
                    val file = PdfAndExportUtils.generateAdmitCardPdf(context, state.branding, exam, student, subjects)
                    generatedPdf = "Admit Card - ${exam.name}" to file
                }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.Badge, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Download Admit Card PDF")
                }
            }
        }

        // Published Results
        items(publishedExams, key = { "res_${it.id}" }) { exam ->
            val marks = state.examMarks.filter { it.examId == exam.id && it.studentId == student.id }
            if (marks.isNotEmpty()) {
                val totalMax = marks.sumOf { it.maxMarks }.coerceAtLeast(1)
                val totalObt = marks.sumOf { it.obtainedMarks }
                val pct = totalObt * 100.0 / totalMax
                CampusCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${exam.name} Marksheet", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        StatusPill("${String.format(Locale.US, "%.1f", pct)}% (${AcademicGradeHelper.calculateGrade(pct)})", campus.success)
                    }
                    Spacer(Modifier.height(8.dp))
                    marks.forEach { m ->
                        ProfileRow(m.subjectName, "${m.obtainedMarks} / ${m.maxMarks}")
                    }
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = {
                        val file = PdfAndExportUtils.generateMarksheetPdf(context, state.branding, exam, student, marks)
                        generatedPdf = "Marksheet - ${exam.name}" to file
                    }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Filled.PictureAsPdf, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Download Official Marksheet PDF")
                    }
                }
            }
        }
    }

    generatedPdf?.let { (title, file) ->
        PdfReadyDialog(title = title, file = file, onDismiss = { generatedPdf = null })
    }
}

@Composable
fun StudentFeesSelfScreen(state: SchoolAppState) {
    val context = LocalContext.current
    val campus = LocalCampusColors.current
    val student = state.activeStudent ?: return
    val myFees = remember(state.feePayments, student) { state.feePayments.filter { it.studentId == student.id } }
    val totalPaid = myFees.sumOf { it.paidAmount }
    val totalDue = myFees.sumOf { it.dueAmount }
    var generatedPdf by remember { mutableStateOf<Pair<String, File>?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatKpiCard("Paid Fees", "$${String.format(Locale.US, "%.0f", totalPaid)}", "${myFees.size} receipts", Icons.Filled.AttachMoney, listOf(campus.success, MintGlow), modifier = Modifier.weight(1f))
                StatKpiCard("Pending Dues", "$${String.format(Locale.US, "%.0f", totalDue)}", if (totalDue == 0.0) "Cleared" else "Action needed", Icons.Filled.PictureAsPdf, if (totalDue > 0) listOf(ChampagneGold, Color(0xFFEA580C)) else listOf(SecondaryBlue, SkyGlow), modifier = Modifier.weight(1f))
            }
        }

        if (myFees.isEmpty()) {
            item { EmptyStateCard("No Fee Transactions", "Your fee receipts and payment history will appear here.") }
        } else {
            items(myFees, key = { it.id }) { pay ->
                CampusCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(pay.feeTypeName, fontWeight = FontWeight.Bold)
                            Text("${pay.receiptNumber} • ${pay.paymentDate} • ${pay.paymentMethod}", style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("$${String.format(Locale.US, "%.2f", pay.paidAmount)}", fontWeight = FontWeight.Bold, color = campus.success)
                            if (pay.dueAmount > 0) StatusPill("Due $${pay.dueAmount.toInt()}", campus.warning)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(onClick = {
                        val file = PdfAndExportUtils.generateFeeReceiptPdf(context, state.branding, pay)
                        generatedPdf = "Receipt ${pay.receiptNumber}" to file
                    }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Filled.PictureAsPdf, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Download Receipt PDF")
                    }
                }
            }
        }
    }

    generatedPdf?.let { (title, file) ->
        PdfReadyDialog(title = title, file = file, onDismiss = { generatedPdf = null })
    }
}

@Composable
fun StudentProfileSelfScreen(
    state: SchoolAppState,
    onToggleTheme: () -> Unit,
    onOpenBirthdayCards: () -> Unit,
    onLogout: () -> Unit
) {
    val campus = LocalCampusColors.current
    val student = state.activeStudent ?: return
    val myBirthdayCards = remember(state.birthdayCards, student) { state.birthdayCards.filter { it.recipientId == student.id } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            CampusCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    AvatarView(student.fullName, student.photoUri, size = 60.dp)
                    Column {
                        Text(student.fullName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("${student.className} - ${student.section} • Roll ${student.rollNumber}", style = MaterialTheme.typography.bodySmall, color = PrimaryPurple)
                        Text("Admission No: ${student.admissionNumber}", style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
                    }
                }
            }
        }

        item {
            CampusCard {
                Text("Personal & Guardian Details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                ProfileRow("Date of Birth", student.dateOfBirth)
                ProfileRow("Blood Group", student.bloodGroup)
                ProfileRow("Phone", student.phone)
                ProfileRow("Email", student.email)
                ProfileRow("Guardian", "${student.parentName} (${student.parentPhone})")
                if (student.previousHistory.isNotBlank()) {
                    ProfileRow("Previous Academics", student.previousHistory)
                }
            }
        }

        item {
            CampusCard(onClick = onOpenBirthdayCards) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Filled.Cake, null, tint = RoyalPurple)
                        Column {
                            Text("My Birthday Greeting Cards", fontWeight = FontWeight.Bold)
                            Text("${myBirthdayCards.size} cards received", style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
                        }
                    }
                    StatusPill("View", RoyalPurple)
                }
            }
        }

        item {
            CampusCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.DarkMode, null, tint = PrimaryPurple)
                        Text("Dark Theme")
                    }
                    Switch(checked = state.isDarkTheme, onCheckedChange = { onToggleTheme() })
                }
            }
        }

        item {
            ClayPillButton(
                text = "Sign Out",
                icon = Icons.Filled.Logout,
                onClick = onLogout,
                gradientColors = listOf(campus.danger, Color(0xFFB83245)),
                modifier = Modifier.fillMaxWidth().testTag("logout_button")
            )
        }
    }
}
