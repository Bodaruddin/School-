package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Class
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.StudentEntity
import com.example.data.model.TeacherPermissionKey
import com.example.data.model.UserRole
import com.example.ui.components.CampusLuminousBackdrop
import com.example.ui.components.NotificationsBottomSheet
import com.example.ui.components.PdfReadyDialog
import com.example.ui.theme.CampusPulseTheme
import com.example.ui.theme.LocalCampusColors
import com.example.ui.theme.PrimaryPurple
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SkyGlow
import com.example.ui.viewmodel.SchoolAppState
import com.example.ui.viewmodel.SchoolViewModel
import java.io.File

private data class BottomNavTab(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val badgeCount: Int = 0
)

@Composable
fun CampusPulseApp(viewModel: SchoolViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarMsg by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val authError by viewModel.authError.collectAsStateWithLifecycle()
    val authSuccess by viewModel.authSuccess.collectAsStateWithLifecycle()
    val isAuthLoading by viewModel.isAuthLoading.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMsg) {
        snackbarMsg?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearSnackbar()
        }
    }

    CampusPulseTheme(
        darkTheme = state.isDarkTheme,
        accentPrimary = Color(state.branding.primaryHex)
    ) {
        if (state.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
            return@CampusPulseTheme
        }

        if (state.currentUser == null) {
            AuthScreen(
                branding = state.branding,
                rememberedIdentifier = state.rememberedIdentifier,
                initialRememberMe = state.rememberMe,
                isLoading = isAuthLoading,
                errorMessage = authError,
                successMessage = authSuccess,
                onLogin = viewModel::login,
                onQuickDemoLogin = viewModel::quickDemoLogin,
                onResetPassword = viewModel::resetPassword,
                onClearMessages = viewModel::clearAuthFeedback
            )
            return@CampusPulseTheme
        }

        val role = state.currentRole ?: UserRole.STUDENT
        AuthenticatedShell(
            role = role,
            state = state,
            viewModel = viewModel,
            snackbarHostState = snackbarHostState
        )
    }
}

@Composable
private fun AuthenticatedShell(
    role: UserRole,
    state: SchoolAppState,
    viewModel: SchoolViewModel,
    snackbarHostState: SnackbarHostState
) {
    val context = LocalContext.current
    val campus = LocalCampusColors.current
    var selectedTabIdx by remember(role) { mutableIntStateOf(0) }
    var subRoute by remember(role) { mutableStateOf<String?>(null) }
    var showNotifications by remember { mutableStateOf(false) }
    var openAddStudentTrigger by remember { mutableStateOf(false) }
    var openAddTeacherTrigger by remember { mutableStateOf(false) }
    var teacherSelectedStudent by remember { mutableStateOf<StudentEntity?>(null) }
    var studentPdfPreview by remember { mutableStateOf<Pair<String, File>?>(null) }

    val unreadMessages = remember(state.messages) { state.messages.count { !it.isRead } }

    val tabs = remember(role, unreadMessages) {
        when (role) {
            UserRole.ADMIN -> listOf(
                BottomNavTab("home", "Home", Icons.Filled.Home),
                BottomNavTab("students", "Students", Icons.Filled.School),
                BottomNavTab("attendance", "Attendance", Icons.Filled.Checklist),
                BottomNavTab("finance", "Finance", Icons.Filled.AccountBalanceWallet)
            )
            UserRole.TEACHER -> listOf(
                BottomNavTab("home", "Home", Icons.Filled.Home),
                BottomNavTab("classes", "Classes", Icons.Filled.Class),
                BottomNavTab("attendance", "Attendance", Icons.Filled.Checklist),
                BottomNavTab("messages", "Messages", Icons.AutoMirrored.Filled.Chat, unreadMessages)
            )
            UserRole.STUDENT -> listOf(
                BottomNavTab("home", "Home", Icons.Filled.Home),
                BottomNavTab("attendance", "Attendance", Icons.Filled.FactCheckCompat),
                BottomNavTab("results", "Results", Icons.AutoMirrored.Filled.Assignment),
                BottomNavTab("fees", "Fees", Icons.Filled.AttachMoney),
                BottomNavTab("profile", "Profile", Icons.Filled.Person)
            )
        }
    }

    if (subRoute != null) {
        BackHandler { subRoute = null }
    }
    if (teacherSelectedStudent != null) {
        BackHandler { teacherSelectedStudent = null }
    }

    val navigateHelper: (String) -> Unit = { route ->
        when (route) {
            "tab_students" -> { subRoute = null; selectedTabIdx = 1 }
            "tab_classes" -> { subRoute = null; selectedTabIdx = 1 }
            "tab_attendance" -> { subRoute = null; selectedTabIdx = 2 }
            "tab_finance" -> { subRoute = null; selectedTabIdx = 3 }
            "tab_messages" -> { subRoute = null; selectedTabIdx = 3 }
            "tab_stu_attendance" -> { subRoute = null; selectedTabIdx = 1 }
            "tab_stu_results" -> { subRoute = null; selectedTabIdx = 2 }
            "tab_stu_fees" -> { subRoute = null; selectedTabIdx = 3 }
            "open_notifications" -> showNotifications = true
            "add_student" -> { subRoute = null; openAddStudentTrigger = true; selectedTabIdx = 1 }
            "add_teacher" -> { openAddTeacherTrigger = true; subRoute = "teachers" }
            else -> subRoute = route
        }
    }

    val teacherAssignedClasses = remember(state.activeTeacher) {
        state.activeTeacher?.assignedClassesCsv?.split(",")?.map { it.trim() }?.filter { it.isNotBlank() }?.toSet()
    }

    CampusLuminousBackdrop {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 840.dp

            Scaffold(
                containerColor = Color.Transparent,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    if (!useRail && subRoute == null && teacherSelectedStudent == null) {
                        val dockShape = RoundedCornerShape(28.dp)
                        val dockTop = if (campus.isDark) Color(0xE0213060) else Color(0xFAFFFFFF)
                        val dockBottom = if (campus.isDark) Color(0xD40D1530) else Color(0xEBE3ECFF)
                        val dockGlow = if (campus.isDark) PrimaryPurple.copy(alpha = 0.42f) else campus.clayShadow.copy(alpha = 0.55f)

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .shadow(18.dp, dockShape, ambientColor = dockGlow, spotColor = dockGlow),
                                shape = dockShape,
                                color = Color.Transparent,
                                border = BorderStroke(
                                    1.35.dp,
                                    Brush.linearGradient(
                                        if (campus.isDark) {
                                            listOf(Color.White.copy(alpha = 0.42f), SkyGlow.copy(alpha = 0.36f), PrimaryPurple.copy(alpha = 0.38f))
                                        } else {
                                            listOf(Color.White, SkyGlow.copy(alpha = 0.40f), Color.White)
                                        }
                                    )
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Brush.linearGradient(listOf(dockTop, dockBottom)))
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    tabs.forEachIndexed { idx, tab ->
                                        val selected = selectedTabIdx == idx
                                        val itemShape = RoundedCornerShape(20.dp)
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .minimumInteractiveComponentSize()
                                                .then(
                                                    if (selected) {
                                                        Modifier.shadow(8.dp, itemShape, ambientColor = PrimaryPurple, spotColor = RoyalPurple)
                                                    } else {
                                                        Modifier
                                                    }
                                                )
                                                .clip(itemShape)
                                                .then(
                                                    if (selected) {
                                                        Modifier.background(
                                                            Brush.linearGradient(
                                                                listOf(
                                                                    lerp(PrimaryPurple, Color.White, 0.20f),
                                                                    PrimaryPurple,
                                                                    RoyalPurple
                                                                )
                                                            )
                                                        )
                                                    } else {
                                                        Modifier
                                                    }
                                                )
                                                .clickable { selectedTabIdx = idx; subRoute = null }
                                                .padding(vertical = 8.dp, horizontal = 4.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            BadgedBox(badge = {
                                                if (tab.badgeCount > 0) {
                                                    Badge(containerColor = campus.danger, contentColor = Color.White) {
                                                        Text(tab.badgeCount.toString())
                                                    }
                                                }
                                            }) {
                                                Icon(
                                                    imageVector = tab.icon,
                                                    contentDescription = tab.label,
                                                    tint = if (selected) Color.White else campus.textSecondary,
                                                    modifier = Modifier.size(21.dp)
                                                )
                                            }
                                            Text(
                                                text = tab.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (selected) Color.White else campus.textSecondary,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .statusBarsPadding()
                ) {
                if (useRail) {
                    NavigationRail(containerColor = campus.cardBackground) {
                        tabs.forEachIndexed { idx, tab ->
                            NavigationRailItem(
                                selected = selectedTabIdx == idx && subRoute == null,
                                onClick = { selectedTabIdx = idx; subRoute = null },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label, maxLines = 1) }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    // Student profile drilldown from Teacher Classes
                    if (teacherSelectedStudent != null) {
                        StudentProfileDetailScreen(
                            student = teacherSelectedStudent!!,
                            state = state,
                            onBack = { teacherSelectedStudent = null },
                            onPdfGenerated = { title, file -> studentPdfPreview = title to file }
                        )
                    } else if (subRoute != null) {
                        SubRouteContent(
                            route = subRoute!!,
                            role = role,
                            state = state,
                            viewModel = viewModel,
                            teacherAssignedClasses = teacherAssignedClasses,
                            openAddTeacherTrigger = openAddTeacherTrigger,
                            onConsumeTeacherAdd = { openAddTeacherTrigger = false },
                            onBack = { subRoute = null },
                            onNavigateRoute = navigateHelper
                        )
                    } else {
                        Crossfade(targetState = selectedTabIdx, label = "tabCrossfade") { tabIndex ->
                            when (role) {
                                UserRole.ADMIN -> when (tabIndex) {
                                    0 -> AdminDashboardScreen(
                                        state = state,
                                        onSelectSession = viewModel::setSelectedSession,
                                        onOpenNotifications = { showNotifications = true },
                                        onOpenSyncCenter = { subRoute = "sync_audit" },
                                        onToggleTheme = viewModel::toggleDarkTheme,
                                        onLogout = viewModel::logout,
                                        onNavigateRoute = navigateHelper,
                                        onRefreshSync = viewModel::syncNow
                                    )
                                    1 -> StudentsManagementScreen(
                                        state = state,
                                        openAddImmediately = openAddStudentTrigger,
                                        onConsumeAddFlag = { openAddStudentTrigger = false },
                                        canManage = true,
                                        onSaveStudent = viewModel::saveStudent,
                                        onToggleActive = viewModel::toggleStudentActive,
                                        onDeleteStudent = viewModel::deleteStudent,
                                        onTransferStudent = viewModel::transferStudent,
                                        onImportCsv = viewModel::importStudentsCsv,
                                        onOpenPromote = { subRoute = "promote" },
                                        onShowMessage = viewModel::showMessage
                                    )
                                    2 -> AttendanceManagementScreen(
                                        state = state,
                                        canTakeAttendance = true,
                                        onCheckHoliday = viewModel::getHolidayNameForDate,
                                        onSaveStudentAttendance = viewModel::saveStudentAttendanceBatch,
                                        onTeacherFaceCheckIn = { t, out, consent -> viewModel.recordTeacherFaceCheckIn(t, out, consent) },
                                        onRequestLeave = viewModel::requestTeacherLeave,
                                        onUpdateLeaveStatus = viewModel::updateTeacherLeaveStatus
                                    )
                                    3 -> FinanceManagementScreen(
                                        state = state,
                                        onCollectFee = { stu, ft, total, disc, paid, method, rem, cb ->
                                            viewModel.collectFee(stu, ft, total, disc, paid, method, rem, cb)
                                        },
                                        onSaveFeeType = viewModel::saveFeeType,
                                        onSaveExpense = viewModel::saveExpense,
                                        onDeleteExpense = viewModel::deleteExpense,
                                        onShowMessage = viewModel::showMessage
                                    )
                                }

                                UserRole.TEACHER -> when (tabIndex) {
                                    0 -> TeacherDashboardScreen(
                                        state = state,
                                        hasPermission = viewModel::hasPermission,
                                        onOpenNotifications = { showNotifications = true },
                                        onOpenSyncCenter = { subRoute = "sync_audit" },
                                        onToggleTheme = viewModel::toggleDarkTheme,
                                        onLogout = viewModel::logout,
                                        onNavigateRoute = navigateHelper
                                    )
                                    1 -> TeacherClassesScreen(
                                        state = state,
                                        onSelectStudent = { teacherSelectedStudent = it }
                                    )
                                    2 -> AttendanceManagementScreen(
                                        state = state,
                                        canTakeAttendance = viewModel.hasPermission(TeacherPermissionKey.TAKE_ATTENDANCE),
                                        assignedClassesOnly = teacherAssignedClasses,
                                        onCheckHoliday = viewModel::getHolidayNameForDate,
                                        onSaveStudentAttendance = viewModel::saveStudentAttendanceBatch,
                                        onTeacherFaceCheckIn = { t, out, consent -> viewModel.recordTeacherFaceCheckIn(t, out, consent) },
                                        onRequestLeave = viewModel::requestTeacherLeave,
                                        onUpdateLeaveStatus = viewModel::updateTeacherLeaveStatus
                                    )
                                    3 -> MessagesAndAnnouncementsScreen(
                                        state = state,
                                        canSend = viewModel.hasPermission(TeacherPermissionKey.SEND_MESSAGES),
                                        onSendMessage = viewModel::sendMessage,
                                        onMarkRead = viewModel::markMessageRead
                                    )
                                }

                                UserRole.STUDENT -> when (tabIndex) {
                                    0 -> StudentDashboardScreen(
                                        state = state,
                                        onOpenNotifications = { showNotifications = true },
                                        onOpenSyncCenter = { subRoute = "sync_audit" },
                                        onNavigateRoute = navigateHelper
                                    )
                                    1 -> StudentAttendanceSelfScreen(state = state)
                                    2 -> StudentResultsSelfScreen(state = state)
                                    3 -> StudentFeesSelfScreen(state = state)
                                    4 -> StudentProfileSelfScreen(
                                        state = state,
                                        onToggleTheme = viewModel::toggleDarkTheme,
                                        onOpenBirthdayCards = { subRoute = "stu_birthdays" },
                                        onLogout = viewModel::logout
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

    if (showNotifications) {
        NotificationsBottomSheet(
            notifications = state.notifications,
            onMarkRead = viewModel::markNotificationRead,
            onMarkAllRead = viewModel::markAllNotificationsRead,
            onDismiss = { showNotifications = false }
        )
    }

    studentPdfPreview?.let { (title, file) ->
        PdfReadyDialog(title = title, file = file, onDismiss = { studentPdfPreview = null })
    }
}

@Composable
private fun SubRouteContent(
    route: String,
    role: UserRole,
    state: SchoolAppState,
    viewModel: SchoolViewModel,
    teacherAssignedClasses: Set<String>?,
    openAddTeacherTrigger: Boolean,
    onConsumeTeacherAdd: () -> Unit,
    onBack: () -> Unit,
    onNavigateRoute: (String) -> Unit
) {
    when (route) {
        "teachers" -> TeachersManagementScreen(
            state = state,
            openAddImmediately = openAddTeacherTrigger,
            onConsumeAddFlag = onConsumeTeacherAdd,
            onBack = onBack,
            onOpenClassManagement = { onNavigateRoute("class_management") },
            onSaveTeacher = viewModel::saveTeacher,
            onDeleteTeacher = viewModel::deleteTeacher
        )
        "class_management" -> ClassManagementScreen(
            state = state,
            onBack = onBack,
            onAddClass = viewModel::addManagedClass,
            onRenameClass = viewModel::renameManagedClass,
            onDeleteClass = viewModel::deleteManagedClass,
            onSaveTeacher = viewModel::saveTeacher,
            onNavigateAddStudent = { onNavigateRoute("add_student") }
        )
        "exams", "results", "marks_entry" -> ExamsAndResultsScreen(
            state = state,
            initialTab = when (route) {
                "marks_entry" -> 1
                "results" -> 2
                else -> 0
            },
            canCreateExams = viewModel.hasPermission(TeacherPermissionKey.CREATE_EXAMS),
            canEnterMarks = viewModel.hasPermission(TeacherPermissionKey.ENTER_MARKS),
            canEditMarks = viewModel.hasPermission(TeacherPermissionKey.EDIT_MARKS),
            assignedClassesOnly = if (role == UserRole.TEACHER) teacherAssignedClasses else null,
            onBack = onBack,
            onSaveExam = viewModel::saveExam,
            onTogglePublish = viewModel::togglePublishExam,
            onSaveMarks = viewModel::saveExamMarks
        )
        "collect_fee", "add_expense", "finance_reports" -> FinanceManagementScreen(
            state = state,
            initialTab = when (route) {
                "add_expense" -> 4
                "finance_reports" -> 0
                else -> 2
            },
            onBack = onBack,
            onCollectFee = { stu, ft, total, disc, paid, method, rem, cb ->
                viewModel.collectFee(stu, ft, total, disc, paid, method, rem, cb)
            },
            onSaveFeeType = viewModel::saveFeeType,
            onSaveExpense = viewModel::saveExpense,
            onDeleteExpense = viewModel::deleteExpense,
            onShowMessage = viewModel::showMessage
        )
        "face_scan", "att_calendar" -> AttendanceManagementScreen(
            state = state,
            initialTab = if (route == "face_scan") 1 else 2,
            canTakeAttendance = viewModel.hasPermission(TeacherPermissionKey.TAKE_ATTENDANCE),
            assignedClassesOnly = if (role == UserRole.TEACHER) teacherAssignedClasses else null,
            onBack = onBack,
            onCheckHoliday = viewModel::getHolidayNameForDate,
            onSaveStudentAttendance = viewModel::saveStudentAttendanceBatch,
            onTeacherFaceCheckIn = { t, out, consent -> viewModel.recordTeacherFaceCheckIn(t, out, consent) },
            onRequestLeave = viewModel::requestTeacherLeave,
            onUpdateLeaveStatus = viewModel::updateTeacherLeaveStatus
        )
        "promote" -> StudentPromotionScreen(
            state = state,
            onBack = onBack,
            onPromote = viewModel::promoteStudents,
            onSaveTeacher = viewModel::saveTeacher
        )
        "alumni" -> AlumniDirectoryScreen(
            state = state,
            onBack = onBack,
            onOpenPromote = { onNavigateRoute("promote") },
            onShowMessage = viewModel::showMessage
        )
        "branding" -> BrandingSettingsScreen(
            state = state,
            onBack = onBack,
            onSaveBranding = viewModel::saveBranding
        )
        "holidays" -> HolidaysScreen(
            state = state,
            canEdit = role == UserRole.ADMIN,
            onBack = onBack,
            onSaveHoliday = viewModel::saveHoliday,
            onDeleteHoliday = viewModel::deleteHoliday
        )
        "birthdays", "stu_birthdays" -> BirthdayStudioScreen(
            state = state,
            canSendCards = role != UserRole.STUDENT,
            onBack = onBack,
            onSendCard = viewModel::sendBirthdayCard
        )
        "messages" -> MessagesAndAnnouncementsScreen(
            state = state,
            canSend = viewModel.hasPermission(TeacherPermissionKey.SEND_MESSAGES),
            showBack = true,
            onBack = onBack,
            onSendMessage = viewModel::sendMessage,
            onMarkRead = viewModel::markMessageRead
        )
        "sync_audit" -> SyncAndSettingsScreen(
            state = state,
            showBack = true,
            onBack = onBack,
            onToggleTheme = viewModel::toggleDarkTheme,
            onToggleOfflineSim = viewModel::toggleOfflineSimulation,
            onSyncNow = viewModel::syncNow,
            onClearSynced = viewModel::clearSyncedHistory,
            onLogout = viewModel::logout
        )
    }
}

private val Icons.Filled.FactCheckCompat: ImageVector
    get() = Icons.Filled.Checklist
