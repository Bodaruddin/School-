package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.local.StudentEntity
import com.example.data.local.TeacherAttendanceEntity
import com.example.data.local.TeacherEntity
import com.example.data.model.AttendanceStatus
import com.example.data.model.TeacherPermissionKey
import com.example.data.model.UserRole
import com.example.data.repository.SchoolRepository
import com.example.ui.components.AvatarView
import com.example.ui.components.CampusCard
import com.example.ui.components.CampusPageHeader
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PdfReadyDialog
import com.example.ui.components.StatusPill
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.LocalCampusColors
import com.example.ui.theme.PrimaryPurple
import com.example.ui.viewmodel.SchoolAppState
import com.example.utils.PdfAndExportUtils
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun AttendanceManagementScreen(
    state: SchoolAppState,
    initialTab: Int = 0,
    canTakeAttendance: Boolean,
    assignedClassesOnly: Set<String>? = null,
    onBack: (() -> Unit)? = null,
    onCheckHoliday: suspend (String) -> String?,
    onSaveStudentAttendance: (String, List<Pair<StudentEntity, AttendanceStatus>>) -> Unit,
    onTeacherFaceCheckIn: (TeacherEntity, Boolean, Boolean) -> Unit,
    onRequestLeave: (TeacherEntity, String, String, String) -> Unit,
    onUpdateLeaveStatus: (TeacherAttendanceEntity, Boolean) -> Unit
) {
    val context = LocalContext.current
    val campus = LocalCampusColors.current
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) } // 0 Students, 1 Face Scan, 2 Calendar & Reports
    var generatedPdf by remember { mutableStateOf<Pair<String, File>?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        CampusPageHeader(
            title = when {
                onBack != null && initialTab == 1 -> "Face Recognition"
                onBack != null && initialTab == 2 -> "Attendance Reports"
                else -> "Attendance"
            },
            onBack = onBack
        )
        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Students") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Face Scan") })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Calendar") })
        }

        when (selectedTab) {
            0 -> StudentAttendanceTab(
                state = state,
                canTakeAttendance = canTakeAttendance,
                assignedClassesOnly = assignedClassesOnly,
                onCheckHoliday = onCheckHoliday,
                onSaveStudentAttendance = onSaveStudentAttendance
            )
            1 -> TeacherFaceAttendanceTab(
                state = state,
                onTeacherFaceCheckIn = onTeacherFaceCheckIn,
                onRequestLeave = onRequestLeave,
                onUpdateLeaveStatus = onUpdateLeaveStatus
            )
            2 -> AttendanceCalendarAndReportTab(
                state = state,
                assignedClassesOnly = assignedClassesOnly,
                onExportPdf = { records ->
                    val file = PdfAndExportUtils.generateAttendanceReportPdf(context, state.branding, "Monthly Attendance Report", records)
                    generatedPdf = "Attendance Report" to file
                }
            )
        }
    }

    generatedPdf?.let { (title, file) ->
        PdfReadyDialog(title = title, file = file, onDismiss = { generatedPdf = null })
    }
}

@Composable
private fun StudentAttendanceTab(
    state: SchoolAppState,
    canTakeAttendance: Boolean,
    assignedClassesOnly: Set<String>?,
    onCheckHoliday: suspend (String) -> String?,
    onSaveStudentAttendance: (String, List<Pair<StudentEntity, AttendanceStatus>>) -> Unit
) {
    val campus = LocalCampusColors.current
    val activeStudents = remember(state.students, assignedClassesOnly) {
        state.students.filter { it.isActive && !it.isGraduated && (assignedClassesOnly == null || assignedClassesOnly.contains(it.className)) }
    }
    val classes = remember(activeStudents) { activeStudents.map { it.className }.distinct().sorted() }
    var selectedClass by remember(classes) { mutableStateOf(classes.firstOrNull() ?: "Class 10") }
    val sections = remember(activeStudents, selectedClass) {
        listOf("All") + activeStudents.filter { it.className == selectedClass }.map { it.section }.distinct().sorted()
    }
    var selectedSection by remember { mutableStateOf("All") }

    val dateOptions = remember {
        (-2..1).map { offset ->
            val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, offset) }
            SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
        }
    }
    var selectedDate by remember { mutableStateOf(SchoolRepository.todayDate()) }
    var holidayName by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(selectedDate, state.holidays) {
        holidayName = onCheckHoliday(selectedDate)
    }

    val filteredStudents = remember(activeStudents, selectedClass, selectedSection) {
        activeStudents.filter { it.className == selectedClass && (selectedSection == "All" || it.section == selectedSection) }
    }

    val statusMap = remember { mutableStateMapOf<String, AttendanceStatus>() }
    LaunchedEffect(filteredStudents, selectedDate, state.studentAttendance, holidayName) {
        filteredStudents.forEach { stu ->
            val existing = state.studentAttendance.firstOrNull { it.studentId == stu.id && it.date == selectedDate }
            statusMap[stu.id] = when {
                holidayName != null -> AttendanceStatus.HOLIDAY
                existing != null -> AttendanceStatus.entries.firstOrNull { it.name == existing.status } ?: AttendanceStatus.PRESENT
                else -> AttendanceStatus.PRESENT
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
                Text("Select Date & Class", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(dateOptions) { dt ->
                        val label = if (dt == SchoolRepository.todayDate()) "Today ($dt)" else dt
                        FilterChip(selected = selectedDate == dt, onClick = { selectedDate = dt }, label = { Text(label) })
                    }
                }
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(classes) { cls ->
                        FilterChip(selected = selectedClass == cls, onClick = { selectedClass = cls; selectedSection = "All" }, label = { Text(cls) })
                    }
                    items(sections.filter { it != "All" }) { sec ->
                        FilterChip(selected = selectedSection == sec, onClick = { selectedSection = if (selectedSection == sec) "All" else sec }, label = { Text("Sec $sec") })
                    }
                }
            }
        }

        if (holidayName != null) {
            item {
                CampusCard(containerColor = campus.warning.copy(alpha = 0.14f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Filled.EventBusy, contentDescription = null, tint = campus.warning)
                        Column {
                            Text("Holiday Protection Active", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = campus.warning)
                            Text("$holidayName • Students cannot be marked Absent on holidays or Sundays.", style = MaterialTheme.typography.bodySmall, color = campus.textPrimary)
                        }
                    }
                }
            }
        } else if (canTakeAttendance && filteredStudents.isNotEmpty()) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { filteredStudents.forEach { statusMap[it.id] = AttendanceStatus.PRESENT } },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.DoneAll, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Mark All Present")
                    }
                    Button(
                        onClick = {
                            val entries = filteredStudents.map { it to (statusMap[it.id] ?: AttendanceStatus.PRESENT) }
                            onSaveStudentAttendance(selectedDate, entries)
                        },
                        modifier = Modifier.weight(1f).testTag("save_attendance_button")
                    ) {
                        Text("Save Attendance")
                    }
                }
            }
        }

        if (filteredStudents.isEmpty()) {
            item { EmptyStateCard("No Students in Class", "Select another class or add active students.") }
        } else {
            items(filteredStudents, key = { it.id }) { stu ->
                val currentStatus = statusMap[stu.id] ?: AttendanceStatus.PRESENT
                CampusCard {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AvatarView(name = stu.fullName, photoUri = stu.photoUri, size = 42.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(stu.fullName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("Roll ${stu.rollNumber} • ${stu.className}-${stu.section}", style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
                        }
                        StatusPill(
                            text = currentStatus.label,
                            color = when (currentStatus) {
                                AttendanceStatus.PRESENT -> campus.success
                                AttendanceStatus.ABSENT -> campus.danger
                                AttendanceStatus.LATE -> campus.warning
                                else -> PrimaryPurple
                            }
                        )
                    }
                    if (holidayName == null && canTakeAttendance) {
                        Spacer(Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(
                                AttendanceStatus.PRESENT to campus.success,
                                AttendanceStatus.ABSENT to campus.danger,
                                AttendanceStatus.LATE to campus.warning,
                                AttendanceStatus.LEAVE to PrimaryPurple
                            ).forEach { (statusOption, color) ->
                                val selected = currentStatus == statusOption
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { statusMap[stu.id] = statusOption },
                                    color = if (selected) color else color.copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = statusOption.shortCode,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) Color.White else color,
                                        textAlign = TextAlign.Center,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TeacherFaceAttendanceTab(
    state: SchoolAppState,
    onTeacherFaceCheckIn: (TeacherEntity, Boolean, Boolean) -> Unit,
    onRequestLeave: (TeacherEntity, String, String, String) -> Unit,
    onUpdateLeaveStatus: (TeacherAttendanceEntity, Boolean) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val campus = LocalCampusColors.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasCameraPermission = granted
    }

    val selectableTeachers = remember(state.teachers, state.activeTeacher) {
        if (state.activeTeacher != null) listOf(state.activeTeacher) else state.teachers.filter { it.isActive }
    }
    var selectedTeacher by remember(selectableTeachers) { mutableStateOf(selectableTeachers.firstOrNull()) }
    var biometricConsent by remember { mutableStateOf(false) }
    var faceVerifiedBanner by remember { mutableStateOf<String?>(null) }
    var showLeaveDialog by remember { mutableStateOf(false) }

    val today = remember { SchoolRepository.todayDate() }
    val todayRecord = selectedTeacher?.let { t ->
        state.teacherAttendance.firstOrNull { it.teacherId == t.id && it.date == today }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            CampusCard(containerColor = DeepNavy) {
                Text("Biometric Face Verification", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
                Text(
                    "Configured shift: ${state.branding.teacherCheckInStart} – ${state.branding.teacherCheckOutTime} (Late arrival auto-detected)",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.78f)
                )
                Spacer(Modifier.height(14.dp))

                // CameraX Preview Box with Oval Face Positioning Guide
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFF0A1022)),
                    contentAlignment = Alignment.Center
                ) {
                    if (hasCameraPermission) {
                        AndroidView(
                            factory = { ctx ->
                                val previewView = PreviewView(ctx)
                                val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                                cameraProviderFuture.addListener({
                                    try {
                                        val cameraProvider = cameraProviderFuture.get()
                                        val preview = Preview.Builder().build().also {
                                            it.surfaceProvider = previewView.surfaceProvider
                                        }
                                        val selector = if (cameraProvider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA)) {
                                            CameraSelector.DEFAULT_FRONT_CAMERA
                                        } else {
                                            CameraSelector.DEFAULT_BACK_CAMERA
                                        }
                                        cameraProvider.unbindAll()
                                        cameraProvider.bindToLifecycle(lifecycleOwner, selector, preview)
                                    } catch (_: Exception) {
                                    }
                                }, ContextCompat.getMainExecutor(ctx))
                                previewView
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Icon(Icons.Filled.Face, contentDescription = null, tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(48.dp))
                            Text("Camera permission needed for live face positioning guide", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                            Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) {
                                Icon(Icons.Filled.CameraAlt, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Enable Camera Preview")
                            }
                        }
                    }

                    // Oval Face Positioning Guide Overlay
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val ovalW = size.width * 0.48f
                        val ovalH = size.height * 0.72f
                        drawOval(
                            color = if (biometricConsent) Color(0xFF19A873) else Color(0xFF8051D9),
                            topLeft = androidx.compose.ui.geometry.Offset((size.width - ovalW) / 2f, (size.height - ovalH) / 2f),
                            size = androidx.compose.ui.geometry.Size(ovalW, ovalH),
                            style = Stroke(width = 5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 12f)))
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = biometricConsent, onCheckedChange = { biometricConsent = it })
                    Text(
                        "I consent to on-device facial verification for attendance check-in/out.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }

                if (selectableTeachers.size > 1) {
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(selectableTeachers) { t ->
                            FilterChip(
                                selected = selectedTeacher?.id == t.id,
                                onClick = { selectedTeacher = t },
                                label = { Text(t.fullName) }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                selectedTeacher?.let { t ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                onTeacherFaceCheckIn(t, false, biometricConsent)
                                if (biometricConsent) faceVerifiedBanner = "Face verified for ${t.fullName}"
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = campus.success),
                            modifier = Modifier.weight(1f).testTag("face_checkin_button")
                        ) {
                            Text("Face Check-In")
                        }
                        Button(
                            onClick = {
                                onTeacherFaceCheckIn(t, true, biometricConsent)
                                if (biometricConsent) faceVerifiedBanner = "Check-out verified for ${t.fullName}"
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                            modifier = Modifier.weight(1f).testTag("face_checkout_button")
                        ) {
                            Text("Face Check-Out")
                        }
                    }
                    if (todayRecord != null) {
                        Spacer(Modifier.height(8.dp))
                        Surface(color = Color.White.copy(alpha = 0.12f), shape = RoundedCornerShape(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Today: In ${todayRecord.checkInTime ?: "--"} • Out ${todayRecord.checkOutTime ?: "--"}",
                                    color = Color.White,
                                    style = MaterialTheme.typography.bodySmall
                                )
                                StatusPill(
                                    text = if (todayRecord.isLate) "Late" else "On Time",
                                    color = if (todayRecord.isLate) campus.warning else campus.success
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Faculty Attendance & Leaves", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                selectedTeacher?.let { t ->
                    OutlinedButton(onClick = { showLeaveDialog = true }) { Text("Request Leave") }
                }
            }
        }

        items(state.teacherAttendance.take(15), key = { it.id }) { rec ->
            CampusCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(rec.teacherName, fontWeight = FontWeight.Bold)
                        Text(
                            if (rec.leaveType != null) "${rec.date} • Leave: ${rec.leaveType}" else "${rec.date} • In: ${rec.checkInTime ?: "-"} | Out: ${rec.checkOutTime ?: "-"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = campus.textSecondary
                        )
                        if (rec.remarks.isNotBlank()) {
                            Text(rec.remarks, style = MaterialTheme.typography.labelSmall, color = campus.textSecondary)
                        }
                    }
                    if (rec.leaveStatus != null) {
                        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            StatusPill(rec.leaveStatus, if (rec.leaveStatus == "Approved") campus.success else if (rec.leaveStatus == "Rejected") campus.danger else campus.warning)
                            if (state.currentRole == UserRole.ADMIN && rec.leaveStatus == "Pending") {
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    TextButton(onClick = { onUpdateLeaveStatus(rec, true) }) { Text("Approve") }
                                    TextButton(onClick = { onUpdateLeaveStatus(rec, false) }) { Text("Reject", color = campus.danger) }
                                }
                            }
                        }
                    } else {
                        StatusPill(if (rec.isLate) "Late" else "Present", if (rec.isLate) campus.warning else campus.success)
                    }
                }
            }
        }
    }

    if (showLeaveDialog && selectedTeacher != null) {
        var leaveDate by remember { mutableStateOf(SchoolRepository.todayDate()) }
        var leaveType by remember { mutableStateOf("Casual Leave") }
        var remarks by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showLeaveDialog = false },
            title = { Text("Apply Teacher Leave", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = leaveDate, onValueChange = { leaveDate = it }, label = { Text("Date (yyyy-MM-dd)") }, singleLine = true)
                    OutlinedTextField(value = leaveType, onValueChange = { leaveType = it }, label = { Text("Leave Type") }, singleLine = true)
                    OutlinedTextField(value = remarks, onValueChange = { remarks = it }, label = { Text("Reason / Remarks") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    onRequestLeave(selectedTeacher!!, leaveDate, leaveType, remarks)
                    showLeaveDialog = false
                }) { Text("Submit") }
            },
            dismissButton = { TextButton(onClick = { showLeaveDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun AttendanceCalendarAndReportTab(
    state: SchoolAppState,
    assignedClassesOnly: Set<String>?,
    onExportPdf: (List<com.example.data.local.StudentAttendanceEntity>) -> Unit
) {
    val campus = LocalCampusColors.current
    val relevantRecords = remember(state.studentAttendance, assignedClassesOnly) {
        state.studentAttendance.filter { assignedClassesOnly == null || assignedClassesOnly.contains(it.className) }
    }
    val total = relevantRecords.size.coerceAtLeast(1)
    val presentOrLate = relevantRecords.count { it.status == "PRESENT" || it.status == "LATE" }
    val pct = (presentOrLate * 100 / total)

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
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("Monthly Attendance", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("$monthLabel • Overall $pct%", style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
                    }
                    Button(onClick = { onExportPdf(relevantRecords) }) {
                        Icon(Icons.Filled.PictureAsPdf, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("PDF")
                    }
                }
                Spacer(Modifier.height(12.dp))
                // 7-day calendar grid
                val days = (1..daysInMonth).toList()
                days.chunked(7).forEach { week ->
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        week.forEach { day ->
                            val dayStr = "$yearMonthPrefix${day.toString().padStart(2, '0')}"
                            val dateCal = Calendar.getInstance().apply { set(Calendar.DAY_OF_MONTH, day) }
                            val isSunday = dateCal.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY
                            val isDeclaredHoliday = state.holidays.any { it.date == dayStr }
                            val hasRecords = relevantRecords.any { it.date == dayStr }
                            val bg = when {
                                isSunday || isDeclaredHoliday -> campus.warning.copy(alpha = 0.2f)
                                hasRecords -> campus.success.copy(alpha = 0.2f)
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            }
                            Box(
                                modifier = Modifier.weight(1f).height(36.dp).clip(RoundedCornerShape(8.dp)).background(bg),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(day.toString(), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        repeat(7 - week.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }

        items(relevantRecords.take(25), key = { it.id }) { rec ->
            CampusCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text(rec.studentName, fontWeight = FontWeight.Bold)
                        Text("${rec.date} • ${rec.className}-${rec.section}", style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
                    }
                    StatusPill(
                        rec.status,
                        when (rec.status) {
                            "PRESENT" -> campus.success
                            "ABSENT" -> campus.danger
                            "LATE" -> campus.warning
                            else -> PrimaryPurple
                        }
                    )
                }
            }
        }
    }
}
