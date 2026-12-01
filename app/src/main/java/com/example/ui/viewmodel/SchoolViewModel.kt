package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AuditLogEntity
import com.example.data.local.BirthdayCardEntity
import com.example.data.local.BrandingEntity
import com.example.data.local.ExamEntity
import com.example.data.local.ExamMarkEntity
import com.example.data.local.ExamSubjectEntity
import com.example.data.local.ExpenseEntity
import com.example.data.local.FeePaymentEntity
import com.example.data.local.FeeTypeEntity
import com.example.data.local.HolidayEntity
import com.example.data.local.MessageEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.StudentAttendanceEntity
import com.example.data.local.StudentEntity
import com.example.data.local.SyncOperationEntity
import com.example.data.local.TeacherAttendanceEntity
import com.example.data.local.TeacherEntity
import com.example.data.local.UserAccountEntity
import com.example.data.model.AttendanceStatus
import com.example.data.model.SyncStatus
import com.example.data.model.TeacherPermissionKey
import com.example.data.model.UserRole
import com.example.data.repository.SchoolRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SchoolAppState(
    val isLoading: Boolean = true,
    val currentUser: UserAccountEntity? = null,
    val activeTeacher: TeacherEntity? = null,
    val activeStudent: StudentEntity? = null,
    val isDarkTheme: Boolean = false,
    val isDeviceOnline: Boolean = true,
    val offlineSimulation: Boolean = false,
    val isSyncing: Boolean = false,
    val selectedSession: String = "2026-2027",
    val rememberMe: Boolean = true,
    val rememberedIdentifier: String = "",
    val lastSyncedAt: Long = 0L,
    val branding: BrandingEntity = BrandingEntity(),
    val students: List<StudentEntity> = emptyList(),
    val teachers: List<TeacherEntity> = emptyList(),
    val feeTypes: List<FeeTypeEntity> = emptyList(),
    val feePayments: List<FeePaymentEntity> = emptyList(),
    val expenses: List<ExpenseEntity> = emptyList(),
    val studentAttendance: List<StudentAttendanceEntity> = emptyList(),
    val teacherAttendance: List<TeacherAttendanceEntity> = emptyList(),
    val holidays: List<HolidayEntity> = emptyList(),
    val exams: List<ExamEntity> = emptyList(),
    val examSubjects: List<ExamSubjectEntity> = emptyList(),
    val examMarks: List<ExamMarkEntity> = emptyList(),
    val messages: List<MessageEntity> = emptyList(),
    val notifications: List<NotificationEntity> = emptyList(),
    val birthdayCards: List<BirthdayCardEntity> = emptyList(),
    val auditLogs: List<AuditLogEntity> = emptyList(),
    val syncOperations: List<SyncOperationEntity> = emptyList(),
    val managedClasses: List<String> = DEFAULT_MANAGED_CLASSES
) {
    val isEffectivelyOnline: Boolean get() = isDeviceOnline && !offlineSimulation
    val pendingSyncCount: Int get() = syncOperations.count { it.status == SyncStatus.PENDING.name }
    val currentRole: UserRole? get() = currentUser?.let { role ->
        UserRole.entries.firstOrNull { it.name == role.role }
    }
    val unreadNotificationsCount: Int get() = notifications.count { !it.isRead }
}

class SchoolViewModel @JvmOverloads constructor(
    application: Application
) : AndroidViewModel(application) {

    private val repository = SchoolRepository(application.applicationContext)

    private val _isSyncing = MutableStateFlow(false)
    private val _selectedSession = MutableStateFlow("2026-2027")
    private val _isInitialized = MutableStateFlow(false)

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _authSuccess = MutableStateFlow<String?>(null)
    val authSuccess: StateFlow<String?> = _authSuccess.asStateFlow()

    private val _isAuthLoading = MutableStateFlow(false)
    val isAuthLoading: StateFlow<Boolean> = _isAuthLoading.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            val prefs = repository.sessionPrefs.preferencesFlow.first()
            if (prefs.rememberMe && prefs.loggedInUserId != null) {
                repository.findUserById(prefs.loggedInUserId)
            }
            _isInitialized.value = true
        }
    }

    private val coreBundleA = combine(
        repository.sessionPrefs.preferencesFlow,
        repository.observeDeviceOnline(),
        repository.allUsers,
        repository.studentsOrEmpty(),
        repository.allTeachers
    ) { prefs, online, users, students, teachers ->
        CoreBundleA(prefs, online, users, students, teachers)
    }

    private val coreBundleB = combine(
        repository.feeTypes,
        repository.feePayments,
        repository.expenses,
        repository.studentAttendance,
        repository.teacherAttendance
    ) { feeTypes, payments, expenses, stuAtt, tchAtt ->
        CoreBundleB(feeTypes, payments, expenses, stuAtt, tchAtt)
    }

    private val coreBundleC = combine(
        repository.holidays,
        repository.exams,
        repository.examSubjects,
        repository.examMarks,
        repository.messages
    ) { holidays, exams, subjects, marks, messages ->
        CoreBundleC(holidays, exams, subjects, marks, messages)
    }

    private val coreBundleD = combine(
        repository.notifications,
        repository.birthdayCards,
        repository.branding,
        repository.auditLogs,
        repository.syncOperations
    ) { notifications, cards, branding, logs, syncOps ->
        CoreBundleD(notifications, cards, branding ?: BrandingEntity(), logs, syncOps)
    }

    val uiState: StateFlow<SchoolAppState> = combine(
        coreBundleA,
        coreBundleB,
        coreBundleC,
        coreBundleD,
        combine(_isSyncing, _selectedSession, _isInitialized) { syncing, session, init ->
            Triple(syncing, session, init)
        }
    ) { a, b, c, d, flags ->
        val loggedInUser = a.prefs.loggedInUserId?.let { uid -> a.users.firstOrNull { it.id == uid } }
        val activeTeacher = if (loggedInUser?.role == UserRole.TEACHER.name) {
            a.teachers.firstOrNull { it.id == loggedInUser.linkedProfileId }
        } else null
        val activeStudent = if (loggedInUser?.role == UserRole.STUDENT.name) {
            a.students.firstOrNull { it.id == loggedInUser.linkedProfileId }
        } else null

        SchoolAppState(
            isLoading = !flags.third,
            currentUser = loggedInUser,
            activeTeacher = activeTeacher,
            activeStudent = activeStudent,
            isDarkTheme = a.prefs.darkMode,
            isDeviceOnline = a.isOnline,
            offlineSimulation = a.prefs.offlineModeOverride,
            isSyncing = flags.first,
            selectedSession = flags.second,
            rememberMe = a.prefs.rememberMe,
            rememberedIdentifier = a.prefs.rememberedIdentifier,
            lastSyncedAt = a.prefs.lastSyncedAt,
            branding = d.branding,
            students = a.students,
            teachers = a.teachers,
            feeTypes = b.feeTypes,
            feePayments = b.feePayments,
            expenses = b.expenses,
            studentAttendance = b.studentAttendance,
            teacherAttendance = b.teacherAttendance,
            holidays = c.holidays,
            exams = c.exams,
            examSubjects = c.examSubjects,
            examMarks = c.examMarks,
            messages = c.messages,
            notifications = d.notifications,
            birthdayCards = d.birthdayCards,
            auditLogs = d.auditLogs,
            syncOperations = d.syncOperations,
            managedClasses = a.prefs.managedClassesCsv?.let { raw ->
                raw.split("|").map { it.trim() }.filter { it.isNotBlank() }.distinct()
            } ?: (DEFAULT_MANAGED_CLASSES + a.students.map { it.className.trim() }).filter { it.isNotBlank() }.distinct()
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = SchoolAppState()
    )

    fun clearSnackbar() { _snackbarMessage.value = null }
    fun clearAuthFeedback() { _authError.value = null; _authSuccess.value = null }
    fun showMessage(msg: String) { _snackbarMessage.value = msg }

    fun setSelectedSession(session: String) {
        _selectedSession.value = session
    }

    fun toggleDarkTheme() {
        viewModelScope.launch {
            repository.sessionPrefs.setDarkMode(!uiState.value.isDarkTheme)
        }
    }

    fun toggleOfflineSimulation() {
        viewModelScope.launch {
            val next = !uiState.value.offlineSimulation
            repository.sessionPrefs.setOfflineOverride(next)
            _snackbarMessage.value = if (next) {
                "Offline Mode enabled. Changes will queue locally in SQLite."
            } else {
                "Online Mode restored. Ready to synchronize pending queue."
            }
        }
    }

    fun login(identifier: String, password: String, rememberMe: Boolean) {
        viewModelScope.launch {
            _isAuthLoading.value = true
            _authError.value = null
            _authSuccess.value = null
            val result = repository.authenticate(identifier, password)
            result.onSuccess { user ->
                repository.sessionPrefs.saveLoginSession(user.id, identifier, rememberMe)
                _authSuccess.value = "Welcome back, ${user.fullName}!"
            }.onFailure { err ->
                _authError.value = err.message ?: "Authentication failed"
            }
            _isAuthLoading.value = false
        }
    }

    fun quickDemoLogin(role: UserRole) {
        viewModelScope.launch {
            _isAuthLoading.value = true
            _authError.value = null
            val user = repository.getQuickDemoUser(role)
            if (user != null) {
                repository.sessionPrefs.saveLoginSession(user.id, user.email, true)
                _authSuccess.value = "Signed in as ${user.fullName}"
            } else {
                _authError.value = "Demo account unavailable."
            }
            _isAuthLoading.value = false
        }
    }

    fun resetPassword(identifier: String, newPassword: String) {
        viewModelScope.launch {
            val result = repository.resetPassword(identifier, newPassword)
            result.onSuccess {
                _authSuccess.value = "Password updated! You can now log in."
            }.onFailure { err ->
                _authError.value = err.message ?: "Unable to reset password."
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.sessionPrefs.clearSession()
            clearAuthFeedback()
        }
    }

    fun hasPermission(key: TeacherPermissionKey): Boolean {
        val state = uiState.value
        return when (state.currentRole) {
            UserRole.ADMIN -> true
            UserRole.TEACHER -> repository.hasTeacherPermission(state.activeTeacher, key)
            else -> false
        }
    }

    // Students
    fun saveStudent(student: StudentEntity) {
        val state = uiState.value
        if (!hasPermission(TeacherPermissionKey.MANAGE_STUDENTS)) {
            _snackbarMessage.value = "Permission denied: Manage Students is disabled."
            return
        }
        viewModelScope.launch {
            repository.saveStudent(
                student = student,
                actorName = state.currentUser?.fullName ?: "Staff",
                actorRole = state.currentRole?.name ?: "ADMIN",
                isOnline = state.isEffectivelyOnline
            ).onSuccess {
                _snackbarMessage.value = "Saved student ${student.fullName}"
            }.onFailure {
                _snackbarMessage.value = it.message ?: "Failed to save student"
            }
        }
    }

    fun toggleStudentActive(student: StudentEntity) {
        val state = uiState.value
        if (!hasPermission(TeacherPermissionKey.MANAGE_STUDENTS)) return
        viewModelScope.launch {
            repository.toggleStudentActive(student, state.currentUser?.fullName ?: "Admin", state.currentRole?.name ?: "ADMIN", state.isEffectivelyOnline)
            _snackbarMessage.value = "${student.fullName} marked ${if (!student.isActive) "Active" else "Inactive"}"
        }
    }

    fun deleteStudent(student: StudentEntity) {
        val state = uiState.value
        if (state.currentRole != UserRole.ADMIN) return
        viewModelScope.launch {
            repository.deleteStudent(student, state.currentUser?.fullName ?: "Admin", "ADMIN", state.isEffectivelyOnline)
            _snackbarMessage.value = "Removed ${student.fullName}"
        }
    }

    fun transferStudent(student: StudentEntity, newClass: String, newSection: String) {
        val state = uiState.value
        if (!hasPermission(TeacherPermissionKey.MANAGE_STUDENTS)) return
        viewModelScope.launch {
            repository.transferStudent(student, newClass, newSection, state.currentUser?.fullName ?: "Admin", state.currentRole?.name ?: "ADMIN", state.isEffectivelyOnline)
            _snackbarMessage.value = "Transferred ${student.fullName} to $newClass $newSection"
        }
    }

    fun addManagedClass(className: String) {
        val clean = className.trim()
        if (clean.isBlank()) return
        val current = uiState.value.managedClasses
        if (current.any { it.equals(clean, ignoreCase = true) }) {
            _snackbarMessage.value = "\"$clean\" already exists"
            return
        }
        viewModelScope.launch {
            repository.sessionPrefs.saveManagedClasses(current + clean)
            _snackbarMessage.value = "Added class \"$clean\""
        }
    }

    fun renameManagedClass(oldName: String, newName: String) {
        val cleanNew = newName.trim()
        if (cleanNew.isBlank() || cleanNew == oldName) return
        val state = uiState.value
        val updatedList = state.managedClasses.map { if (it == oldName) cleanNew else it }.distinct()
        viewModelScope.launch {
            repository.sessionPrefs.saveManagedClasses(updatedList)
            val actor = state.currentUser?.fullName ?: "Admin"
            val role = state.currentRole?.name ?: "ADMIN"
            state.students.filter { it.className.equals(oldName, ignoreCase = true) }.forEach { stu ->
                repository.saveStudent(stu.copy(className = cleanNew), actor, role, state.isEffectivelyOnline)
            }
            state.teachers.forEach { t ->
                val classes = t.assignedClassesCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }
                if (classes.any { it.equals(oldName, ignoreCase = true) }) {
                    val renamed = classes.map { if (it.equals(oldName, ignoreCase = true)) cleanNew else it }.distinct()
                    repository.saveTeacher(t.copy(assignedClassesCsv = renamed.joinToString(", ")), actor, role, state.isEffectivelyOnline)
                }
            }
            _snackbarMessage.value = "Renamed \"$oldName\" to \"$cleanNew\""
        }
    }

    fun deleteManagedClass(className: String) {
        val current = uiState.value.managedClasses
        val updated = current.filterNot { it.equals(className, ignoreCase = true) }
        viewModelScope.launch {
            repository.sessionPrefs.saveManagedClasses(updated)
            _snackbarMessage.value = "Removed \"$className\""
        }
    }

    fun promoteStudents(
        selectedStudents: List<StudentEntity>,
        destinationClass: String,
        destinationSession: String,
        markAsGraduated: Boolean,
        graduationYear: String,
        failedIds: Set<String>
    ) {
        val state = uiState.value
        if (!hasPermission(TeacherPermissionKey.PROMOTE_STUDENTS)) {
            _snackbarMessage.value = "Permission denied: Promote Students is disabled."
            return
        }
        viewModelScope.launch {
            val count = repository.promoteStudents(
                selectedStudents,
                destinationClass,
                destinationSession,
                markAsGraduated,
                graduationYear,
                failedIds,
                state.currentUser?.fullName ?: "Admin",
                state.currentRole?.name ?: "ADMIN",
                state.isEffectivelyOnline
            )
            _snackbarMessage.value = "Promotion complete ($count students updated)"
        }
    }

    fun importStudentsCsv(uri: Uri) {
        val state = uiState.value
        viewModelScope.launch {
            try {
                val content = getApplication<Application>().contentResolver.openInputStream(uri)?.bufferedReader()?.readText() ?: ""
                repository.importStudentsFromCsv(content, state.selectedSession, state.currentUser?.fullName ?: "Admin", state.currentRole?.name ?: "ADMIN", state.isEffectivelyOnline)
                    .onSuccess { count -> _snackbarMessage.value = "Imported $count students from CSV" }
                    .onFailure { _snackbarMessage.value = it.message ?: "CSV import failed" }
            } catch (e: Exception) {
                _snackbarMessage.value = "Could not read CSV file: ${e.message}"
            }
        }
    }

    // Teachers
    fun saveTeacher(teacher: TeacherEntity) {
        val state = uiState.value
        if (state.currentRole != UserRole.ADMIN && !hasPermission(TeacherPermissionKey.MANAGE_TEACHERS)) {
            _snackbarMessage.value = "Only administrators can modify teacher profiles."
            return
        }
        viewModelScope.launch {
            repository.saveTeacher(teacher, state.currentUser?.fullName ?: "Admin", state.currentRole?.name ?: "ADMIN", state.isEffectivelyOnline)
                .onSuccess { _snackbarMessage.value = "Saved teacher ${teacher.fullName}" }
                .onFailure { _snackbarMessage.value = it.message ?: "Failed to save teacher" }
        }
    }

    fun deleteTeacher(teacher: TeacherEntity) {
        val state = uiState.value
        if (state.currentRole != UserRole.ADMIN) return
        viewModelScope.launch {
            repository.deleteTeacher(teacher, state.currentUser?.fullName ?: "Admin", "ADMIN", state.isEffectivelyOnline)
            _snackbarMessage.value = "Deleted ${teacher.fullName}"
        }
    }

    // Fees & Expenses
    fun saveFeeType(feeType: FeeTypeEntity) {
        val state = uiState.value
        if (state.currentRole != UserRole.ADMIN) return
        viewModelScope.launch {
            repository.saveFeeType(feeType, state.currentUser?.fullName ?: "Admin", state.isEffectivelyOnline)
            _snackbarMessage.value = "Fee type \"${feeType.name}\" saved"
        }
    }

    fun collectFee(
        student: StudentEntity,
        feeType: FeeTypeEntity,
        totalAmount: Double,
        discount: Double,
        paidAmount: Double,
        method: String,
        remarks: String,
        onReceiptReady: (FeePaymentEntity) -> Unit = {}
    ) {
        val state = uiState.value
        if (!hasPermission(TeacherPermissionKey.COLLECT_FEES)) {
            _snackbarMessage.value = "Permission denied: Collect Fees is disabled."
            return
        }
        viewModelScope.launch {
            repository.collectFeePayment(
                student = student,
                feeType = feeType,
                totalAmount = totalAmount,
                discountAmount = discount,
                paidAmount = paidAmount,
                paymentMethod = method,
                remarks = remarks,
                academicSession = state.selectedSession,
                collectedBy = state.currentUser?.fullName ?: "Staff",
                actorRole = state.currentRole?.name ?: "ADMIN",
                isOnline = state.isEffectivelyOnline
            ).onSuccess { payment ->
                _snackbarMessage.value = "Receipt ${payment.receiptNumber} generated"
                onReceiptReady(payment)
            }.onFailure {
                _snackbarMessage.value = it.message ?: "Fee collection failed"
            }
        }
    }

    fun saveExpense(expense: ExpenseEntity) {
        val state = uiState.value
        if (state.currentRole != UserRole.ADMIN) return
        viewModelScope.launch {
            repository.saveExpense(expense, state.currentUser?.fullName ?: "Admin", state.isEffectivelyOnline)
                .onSuccess { _snackbarMessage.value = "Expense recorded" }
                .onFailure { _snackbarMessage.value = it.message ?: "Failed to save expense" }
        }
    }

    fun deleteExpense(expense: ExpenseEntity) {
        val state = uiState.value
        if (state.currentRole != UserRole.ADMIN) return
        viewModelScope.launch {
            repository.deleteExpense(expense, state.currentUser?.fullName ?: "Admin", state.isEffectivelyOnline)
            _snackbarMessage.value = "Expense removed"
        }
    }

    // Attendance
    suspend fun getHolidayNameForDate(date: String): String? = repository.getHolidayNameForDate(date)

    fun saveStudentAttendanceBatch(dateStr: String, entries: List<Pair<StudentEntity, AttendanceStatus>>) {
        val state = uiState.value
        if (!hasPermission(TeacherPermissionKey.TAKE_ATTENDANCE)) {
            _snackbarMessage.value = "Permission denied: Take Attendance is disabled."
            return
        }
        viewModelScope.launch {
            repository.saveStudentAttendanceBatch(
                dateStr = dateStr,
                entries = entries,
                markedBy = state.currentUser?.fullName ?: "Staff",
                actorRole = state.currentRole?.name ?: "ADMIN",
                isOnline = state.isEffectivelyOnline
            ).onSuccess { msg -> _snackbarMessage.value = msg }
        }
    }

    fun recordTeacherFaceCheckIn(teacher: TeacherEntity, isCheckOut: Boolean, consent: Boolean, onSuccess: (TeacherAttendanceEntity) -> Unit = {}) {
        val state = uiState.value
        viewModelScope.launch {
            repository.recordTeacherFaceAttendance(
                teacher = teacher,
                isCheckOut = isCheckOut,
                biometricConsent = consent,
                configuredCheckInStart = state.branding.teacherCheckInStart,
                isOnline = state.isEffectivelyOnline
            ).onSuccess { record ->
                val action = if (isCheckOut) "Checked out at ${record.checkOutTime}" else "Checked in at ${record.checkInTime}"
                _snackbarMessage.value = "${teacher.fullName}: $action"
                onSuccess(record)
            }.onFailure {
                _snackbarMessage.value = it.message ?: "Face check-in failed"
            }
        }
    }

    fun requestTeacherLeave(teacher: TeacherEntity, date: String, leaveType: String, remarks: String) {
        val state = uiState.value
        viewModelScope.launch {
            repository.requestTeacherLeave(teacher, date, leaveType, remarks, state.isEffectivelyOnline)
            _snackbarMessage.value = "Leave request submitted for $date"
        }
    }

    fun updateTeacherLeaveStatus(record: TeacherAttendanceEntity, approved: Boolean) {
        val state = uiState.value
        if (state.currentRole != UserRole.ADMIN) return
        viewModelScope.launch {
            repository.updateTeacherLeaveStatus(record, approved, state.currentUser?.fullName ?: "Admin", state.isEffectivelyOnline)
            _snackbarMessage.value = "Leave ${if (approved) "Approved" else "Rejected"}"
        }
    }

    // Holidays
    fun saveHoliday(holiday: HolidayEntity) {
        val state = uiState.value
        if (state.currentRole != UserRole.ADMIN) return
        viewModelScope.launch {
            repository.saveHoliday(holiday, state.currentUser?.fullName ?: "Admin", state.isEffectivelyOnline)
            _snackbarMessage.value = "Holiday saved: ${holiday.title}"
        }
    }

    fun deleteHoliday(holiday: HolidayEntity) {
        val state = uiState.value
        if (state.currentRole != UserRole.ADMIN) return
        viewModelScope.launch {
            repository.deleteHoliday(holiday, state.currentUser?.fullName ?: "Admin", state.isEffectivelyOnline)
            _snackbarMessage.value = "Holiday removed"
        }
    }

    // Exams & Marks
    fun saveExam(exam: ExamEntity, subjects: List<ExamSubjectEntity>) {
        val state = uiState.value
        if (!hasPermission(TeacherPermissionKey.CREATE_EXAMS)) {
            _snackbarMessage.value = "Permission denied: Create Exams is disabled."
            return
        }
        viewModelScope.launch {
            repository.saveExam(exam, subjects, state.currentUser?.fullName ?: "Staff", state.currentRole?.name ?: "ADMIN", state.isEffectivelyOnline)
            _snackbarMessage.value = "Examination \"${exam.name}\" saved"
        }
    }

    fun togglePublishExam(exam: ExamEntity) {
        val state = uiState.value
        if (state.currentRole != UserRole.ADMIN) return
        viewModelScope.launch {
            repository.togglePublishExam(exam, state.currentUser?.fullName ?: "Admin", state.isEffectivelyOnline)
            _snackbarMessage.value = if (!exam.isPublished) "Results published!" else "Results unpublished"
        }
    }

    fun saveExamMarks(marks: List<ExamMarkEntity>) {
        val state = uiState.value
        if (!hasPermission(TeacherPermissionKey.ENTER_MARKS)) {
            _snackbarMessage.value = "Permission denied: Enter Marks is disabled."
            return
        }
        viewModelScope.launch {
            repository.saveExamMarksBatch(marks, state.currentUser?.fullName ?: "Staff", state.currentRole?.name ?: "ADMIN", state.isEffectivelyOnline)
            _snackbarMessage.value = "Saved ${marks.size} mark entries"
        }
    }

    // Messages, Notifications, Birthdays, Branding
    fun sendMessage(
        title: String,
        body: String,
        audienceType: String,
        targetClass: String? = null,
        targetUserId: String? = null,
        attachmentLabel: String? = null,
        attachmentUri: String? = null
    ) {
        val state = uiState.value
        if (!hasPermission(TeacherPermissionKey.SEND_MESSAGES)) {
            _snackbarMessage.value = "Permission denied: Send Messages is disabled."
            return
        }
        viewModelScope.launch {
            repository.sendMessage(
                title = title,
                body = body,
                senderName = state.currentUser?.fullName ?: "Staff",
                senderRole = state.currentRole?.name ?: "ADMIN",
                audienceType = audienceType,
                targetClass = targetClass,
                targetUserId = targetUserId,
                attachmentLabel = attachmentLabel,
                attachmentUri = attachmentUri,
                isOnline = state.isEffectivelyOnline
            ).onSuccess {
                _snackbarMessage.value = "Message sent to $audienceType"
            }.onFailure {
                _snackbarMessage.value = it.message ?: "Failed to send message"
            }
        }
    }

    fun markMessageRead(id: String) = viewModelScope.launch { repository.markMessageRead(id) }
    fun markNotificationRead(id: String) = viewModelScope.launch { repository.markNotificationRead(id) }
    fun markAllNotificationsRead() = viewModelScope.launch { repository.markAllNotificationsRead() }

    fun sendBirthdayCard(card: BirthdayCardEntity) {
        val state = uiState.value
        viewModelScope.launch {
            repository.sendBirthdayCard(card, state.isEffectivelyOnline)
            _snackbarMessage.value = "Birthday card sent to ${card.recipientName}!"
        }
    }

    fun saveBranding(branding: BrandingEntity) {
        val state = uiState.value
        if (state.currentRole != UserRole.ADMIN) return
        viewModelScope.launch {
            repository.saveBranding(branding, state.currentUser?.fullName ?: "Admin", state.isEffectivelyOnline)
            _snackbarMessage.value = "School branding updated"
        }
    }

    fun syncNow() {
        val state = uiState.value
        viewModelScope.launch {
            _isSyncing.value = true
            repository.runManualSync(state.isEffectivelyOnline)
                .onSuccess { count ->
                    _snackbarMessage.value = if (count > 0) "Synchronized $count pending operations" else "Everything is up to date"
                }
                .onFailure {
                    _snackbarMessage.value = it.message ?: "Sync paused while offline"
                }
            _isSyncing.value = false
        }
    }

    fun clearSyncedHistory() = viewModelScope.launch { repository.clearSyncedHistory() }
}

private val DEFAULT_MANAGED_CLASSES = listOf(
    "Class 1", "Class 2", "Class 3", "Class 4", "Class 5",
    "Class 6", "Class 7", "Class 8", "Class 9", "Class 10", "Nursery"
)

private fun SchoolRepository.studentsOrEmpty() = allStudents

private data class CoreBundleA(
    val prefs: com.example.data.preferences.AppSessionPreferences,
    val isOnline: Boolean,
    val users: List<UserAccountEntity>,
    val students: List<StudentEntity>,
    val teachers: List<TeacherEntity>
)

private data class CoreBundleB(
    val feeTypes: List<FeeTypeEntity>,
    val feePayments: List<FeePaymentEntity>,
    val expenses: List<ExpenseEntity>,
    val studentAttendance: List<StudentAttendanceEntity>,
    val teacherAttendance: List<TeacherAttendanceEntity>
)

private data class CoreBundleC(
    val holidays: List<HolidayEntity>,
    val exams: List<ExamEntity>,
    val examSubjects: List<ExamSubjectEntity>,
    val examMarks: List<ExamMarkEntity>,
    val messages: List<MessageEntity>
)

private data class CoreBundleD(
    val notifications: List<NotificationEntity>,
    val birthdayCards: List<BirthdayCardEntity>,
    val branding: BrandingEntity,
    val auditLogs: List<AuditLogEntity>,
    val syncOperations: List<SyncOperationEntity>
)
