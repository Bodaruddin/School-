package com.example.data.repository

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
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
import com.example.data.local.SchoolDao
import com.example.data.local.SchoolDatabase
import com.example.data.local.SeedData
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
import com.example.data.preferences.SessionPreferences
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.UUID

class SchoolRepository(
    private val context: Context,
    private val dao: SchoolDao = SchoolDatabase.getInstance(context).schoolDao(),
    val sessionPrefs: SessionPreferences = SessionPreferences(context)
) {
    suspend fun ensureSeeded() {
        SeedData.populateIfEmpty(dao)
    }

    // Network Connectivity Flow
    fun observeDeviceOnline(): Flow<Boolean> = callbackFlow {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        fun isCurrentlyOnline(): Boolean {
            val network = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(network) ?: return false
            return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        }
        trySend(isCurrentlyOnline())
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) { trySend(true) }
            override fun onLost(network: Network) { trySend(isCurrentlyOnline()) }
            override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
                trySend(caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET))
            }
        }
        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        try {
            cm.registerNetworkCallback(request, callback)
        } catch (_: Exception) {
            trySend(true)
        }
        awaitClose {
            try { cm.unregisterNetworkCallback(callback) } catch (_: Exception) {}
        }
    }.distinctUntilChanged()

    // Reactive Streams
    val allUsers = dao.observeAllUsers()
    val allStudents = dao.observeAllStudents()
    val allTeachers = dao.observeAllTeachers()
    val feeTypes = dao.observeFeeTypes()
    val feePayments = dao.observeFeePayments()
    val expenses = dao.observeExpenses()
    val studentAttendance = dao.observeStudentAttendance()
    val teacherAttendance = dao.observeTeacherAttendance()
    val holidays = dao.observeHolidays()
    val exams = dao.observeExams()
    val examSubjects = dao.observeExamSubjects()
    val examMarks = dao.observeExamMarks()
    val messages = dao.observeMessages()
    val notifications = dao.observeNotifications()
    val birthdayCards = dao.observeBirthdayCards()
    val branding = dao.observeBranding()
    val auditLogs = dao.observeAuditLogs()
    val syncOperations = dao.observeSyncOperations()

    // Authentication
    suspend fun authenticate(identifier: String, password: String): Result<UserAccountEntity> {
        ensureSeeded()
        val trimmed = identifier.trim()
        if (trimmed.isBlank() || password.isBlank()) {
            return Result.failure(IllegalArgumentException("Please enter your email/phone and password."))
        }
        val user = dao.findUserByIdentifier(trimmed)
            ?: return Result.failure(IllegalArgumentException("Account not found for \"$trimmed\"."))
        if (user.passwordHash != password) {
            return Result.failure(IllegalArgumentException("Incorrect password. Please try again."))
        }
        if (!user.isActive) {
            return Result.failure(IllegalStateException("This account has been deactivated by the administrator."))
        }
        logAudit(user.fullName, user.role, "User Login", "${user.role} signed in")
        return Result.success(user)
    }

    suspend fun getQuickDemoUser(role: UserRole): UserAccountEntity? {
        ensureSeeded()
        return dao.findFirstUserByRole(role.name)
    }

    suspend fun findUserById(userId: String): UserAccountEntity? {
        ensureSeeded()
        return dao.findUserById(userId)
    }

    suspend fun resetPassword(identifier: String, newPassword: String): Result<Unit> {
        ensureSeeded()
        val user = dao.findUserByIdentifier(identifier.trim())
            ?: return Result.failure(IllegalArgumentException("No active account matches \"$identifier\"."))
        if (newPassword.length < 6) {
            return Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
        }
        dao.updatePassword(user.id, newPassword)
        logAudit(user.fullName, user.role, "Password Reset", "Password updated for ${user.email}")
        return Result.success(Unit)
    }

    // Teacher permission enforcement helper
    fun hasTeacherPermission(teacher: TeacherEntity?, key: TeacherPermissionKey): Boolean {
        if (teacher == null || !teacher.isActive) return false
        return when (key) {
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
    }

    // Students
    suspend fun saveStudent(
        student: StudentEntity,
        actorName: String,
        actorRole: String,
        isOnline: Boolean
    ): Result<Unit> {
        if (student.fullName.isBlank() || student.admissionNumber.isBlank()) {
            return Result.failure(IllegalArgumentException("Student name and admission number are required."))
        }
        val finalStudent = if (student.id.isBlank()) {
            student.copy(id = "stu_${UUID.randomUUID().toString().take(8)}", updatedAt = System.currentTimeMillis())
        } else {
            student.copy(updatedAt = System.currentTimeMillis())
        }
        dao.upsertStudent(finalStudent)
        // Also ensure login account exists for student
        val existingUser = dao.findUserByIdentifier(finalStudent.email.ifBlank { finalStudent.admissionNumber })
        if (existingUser == null && finalStudent.email.isNotBlank()) {
            dao.insertUser(
                UserAccountEntity(
                    id = "usr_${finalStudent.id}",
                    role = UserRole.STUDENT.name,
                    email = finalStudent.email,
                    phone = finalStudent.phone,
                    passwordHash = "student123",
                    fullName = finalStudent.fullName,
                    linkedProfileId = finalStudent.id,
                    avatarUri = finalStudent.photoUri,
                    isActive = finalStudent.isActive
                )
            )
        }
        logAudit(actorName, actorRole, "Saved Student", "${finalStudent.fullName} (${finalStudent.className}-${finalStudent.section})")
        enqueueSync("Student", finalStudent.id, "UPSERT", finalStudent.fullName, isOnline)
        return Result.success(Unit)
    }

    suspend fun toggleStudentActive(student: StudentEntity, actorName: String, actorRole: String, isOnline: Boolean) {
        val updated = student.copy(isActive = !student.isActive, updatedAt = System.currentTimeMillis())
        dao.upsertStudent(updated)
        logAudit(actorName, actorRole, if (updated.isActive) "Activated Student" else "Deactivated Student", updated.fullName)
        enqueueSync("Student", updated.id, "UPSERT", "${updated.fullName} active=${updated.isActive}", isOnline)
    }

    suspend fun deleteStudent(student: StudentEntity, actorName: String, actorRole: String, isOnline: Boolean) {
        dao.deleteStudentById(student.id)
        logAudit(actorName, actorRole, "Deleted Student", "${student.fullName} (${student.admissionNumber})")
        enqueueSync("Student", student.id, "DELETE", student.fullName, isOnline)
    }

    suspend fun transferStudent(
        student: StudentEntity,
        newClass: String,
        newSection: String,
        actorName: String,
        actorRole: String,
        isOnline: Boolean
    ) {
        val updated = student.copy(
            className = newClass,
            section = newSection,
            previousHistory = listOfNotNull(
                student.previousHistory.takeIf { it.isNotBlank() },
                "Transferred from ${student.className} ${student.section} to $newClass $newSection"
            ).joinToString(" | "),
            updatedAt = System.currentTimeMillis()
        )
        dao.upsertStudent(updated)
        logAudit(actorName, actorRole, "Transferred Student", "${student.fullName} -> $newClass $newSection")
        enqueueSync("Student", updated.id, "UPSERT", "Transfer ${updated.fullName}", isOnline)
    }

    suspend fun promoteStudents(
        selectedStudents: List<StudentEntity>,
        destinationClass: String,
        destinationSession: String,
        markAsGraduated: Boolean,
        graduationYear: String,
        failedStudentIds: Set<String>,
        actorName: String,
        actorRole: String,
        isOnline: Boolean
    ): Int {
        var promotedCount = 0
        var nextRoll = 1
        val updatedList = selectedStudents.map { student ->
            val isFailed = failedStudentIds.contains(student.id)
            val historyEntry = "${student.academicSession}: ${student.className} ${student.section} (${if (isFailed) "Repeated" else if (markAsGraduated) "Graduated" else "Promoted"})"
            val updatedHistory = listOfNotNull(student.previousHistory.takeIf { it.isNotBlank() }, historyEntry).joinToString(" | ")
            if (isFailed) {
                student.copy(
                    academicSession = destinationSession,
                    previousHistory = updatedHistory,
                    updatedAt = System.currentTimeMillis()
                )
            } else if (markAsGraduated) {
                promotedCount++
                student.copy(
                    className = "Graduated",
                    academicSession = destinationSession,
                    isActive = false,
                    isGraduated = true,
                    graduationYear = graduationYear,
                    previousHistory = updatedHistory,
                    updatedAt = System.currentTimeMillis()
                )
            } else {
                promotedCount++
                val roll = nextRoll++
                student.copy(
                    className = destinationClass,
                    rollNumber = roll,
                    academicSession = destinationSession,
                    previousHistory = updatedHistory,
                    updatedAt = System.currentTimeMillis()
                )
            }
        }
        dao.upsertStudents(updatedList)
        logAudit(actorName, actorRole, "Student Promotion", "Processed ${selectedStudents.size} students ($promotedCount promoted/graduated)")
        enqueueSync("Promotion", UUID.randomUUID().toString().take(8), "UPSERT", "Promoted $promotedCount students", isOnline)
        return promotedCount
    }

    suspend fun importStudentsFromCsv(csvContent: String, session: String, actorName: String, actorRole: String, isOnline: Boolean): Result<Int> {
        val lines = csvContent.lines().map { it.trim() }.filter { it.isNotBlank() }
        if (lines.size < 2) return Result.failure(IllegalArgumentException("CSV must contain a header row and at least one student row."))
        val imported = mutableListOf<StudentEntity>()
        lines.drop(1).forEachIndexed { idx, line ->
            val cols = line.split(",").map { it.trim().trim('"') }
            if (cols.size >= 4 && cols[0].isNotBlank() && cols[1].isNotBlank()) {
                imported.add(
                    StudentEntity(
                        id = "stu_csv_${System.currentTimeMillis()}_$idx",
                        admissionNumber = cols[0],
                        fullName = cols[1],
                        className = cols[2].ifBlank { "Class 8" },
                        section = cols[3].ifBlank { "A" },
                        rollNumber = cols.getOrNull(4)?.toIntOrNull() ?: (idx + 1),
                        gender = cols.getOrNull(5) ?: "Other",
                        dateOfBirth = cols.getOrNull(6) ?: "2011-05-15",
                        bloodGroup = cols.getOrNull(7) ?: "O+",
                        address = cols.getOrNull(8) ?: "Campus City",
                        phone = cols.getOrNull(9) ?: "",
                        email = cols.getOrNull(10) ?: "${cols[0].lowercase()}@campuspulse.edu",
                        parentName = cols.getOrNull(11) ?: "Parent/Guardian",
                        parentPhone = cols.getOrNull(12) ?: "",
                        parentOccupation = cols.getOrNull(13) ?: "",
                        admissionDate = todayDate(),
                        academicSession = session
                    )
                )
            }
        }
        if (imported.isEmpty()) return Result.failure(IllegalArgumentException("No valid student rows found. Format: AdmissionNo,FullName,Class,Section,RollNo"))
        dao.upsertStudents(imported)
        logAudit(actorName, actorRole, "CSV Import", "Imported ${imported.size} students from CSV")
        enqueueSync("StudentBulk", "csv_${System.currentTimeMillis()}", "UPSERT", "Imported ${imported.size} students", isOnline)
        return Result.success(imported.size)
    }

    // Teachers
    suspend fun saveTeacher(teacher: TeacherEntity, actorName: String, actorRole: String, isOnline: Boolean): Result<Unit> {
        if (teacher.fullName.isBlank() || teacher.employeeId.isBlank()) {
            return Result.failure(IllegalArgumentException("Teacher name and Employee ID are required."))
        }
        val finalTeacher = if (teacher.id.isBlank()) {
            teacher.copy(id = "tch_${UUID.randomUUID().toString().take(8)}")
        } else teacher
        dao.upsertTeacher(finalTeacher)
        val existingUser = dao.findUserByIdentifier(finalTeacher.email.ifBlank { finalTeacher.employeeId })
        if (existingUser == null && finalTeacher.email.isNotBlank()) {
            dao.insertUser(
                UserAccountEntity(
                    id = "usr_${finalTeacher.id}",
                    role = UserRole.TEACHER.name,
                    email = finalTeacher.email,
                    phone = finalTeacher.phone,
                    passwordHash = "teacher123",
                    fullName = finalTeacher.fullName,
                    linkedProfileId = finalTeacher.id,
                    avatarUri = finalTeacher.photoUri,
                    isActive = finalTeacher.isActive
                )
            )
        }
        logAudit(actorName, actorRole, "Saved Teacher", "${finalTeacher.fullName} (${finalTeacher.employeeId})")
        enqueueSync("Teacher", finalTeacher.id, "UPSERT", finalTeacher.fullName, isOnline)
        return Result.success(Unit)
    }

    suspend fun deleteTeacher(teacher: TeacherEntity, actorName: String, actorRole: String, isOnline: Boolean) {
        dao.deleteTeacherById(teacher.id)
        logAudit(actorName, actorRole, "Deleted Teacher", teacher.fullName)
        enqueueSync("Teacher", teacher.id, "DELETE", teacher.fullName, isOnline)
    }

    // Fees & Expenses
    suspend fun saveFeeType(feeType: FeeTypeEntity, actorName: String, isOnline: Boolean) {
        val finalFeeType = if (feeType.id.isBlank()) feeType.copy(id = "ft_${UUID.randomUUID().toString().take(8)}") else feeType
        dao.upsertFeeType(finalFeeType)
        logAudit(actorName, "ADMIN", "Fee Type Saved", "${finalFeeType.name} ($${finalFeeType.defaultAmount})")
        enqueueSync("FeeType", finalFeeType.id, "UPSERT", finalFeeType.name, isOnline)
    }

    suspend fun collectFeePayment(
        student: StudentEntity,
        feeType: FeeTypeEntity,
        totalAmount: Double,
        discountAmount: Double,
        paidAmount: Double,
        paymentMethod: String,
        remarks: String,
        academicSession: String,
        collectedBy: String,
        actorRole: String,
        isOnline: Boolean
    ): Result<FeePaymentEntity> {
        if (paidAmount <= 0.0) {
            return Result.failure(IllegalArgumentException("Paid amount must be greater than zero."))
        }
        val netPayable = (totalAmount - discountAmount).coerceAtLeast(0.0)
        if (paidAmount > netPayable) {
            return Result.failure(IllegalArgumentException("Paid amount cannot exceed net payable ($$netPayable)."))
        }
        val today = todayDate()
        val duplicate = dao.findDuplicatePayment(student.id, feeType.id, today)
        if (duplicate != null && duplicate.paidAmount == paidAmount && duplicate.dueAmount == 0.0) {
            return Result.failure(IllegalStateException("Duplicate payment prevented: ${student.fullName} already paid ${feeType.name} today (${duplicate.receiptNumber})."))
        }
        val dueAmount = (netPayable - paidAmount).coerceAtLeast(0.0)
        val receiptNo = "RCP-${Calendar.getInstance().get(Calendar.YEAR)}-${(1000..9999).random()}"
        val payment = FeePaymentEntity(
            id = "fp_${UUID.randomUUID().toString().take(8)}",
            receiptNumber = receiptNo,
            studentId = student.id,
            studentName = student.fullName,
            className = student.className,
            feeTypeId = feeType.id,
            feeTypeName = feeType.name,
            totalAmount = totalAmount,
            discountAmount = discountAmount,
            paidAmount = paidAmount,
            dueAmount = dueAmount,
            paymentMethod = paymentMethod,
            paymentDate = today,
            academicSession = academicSession,
            remarks = remarks.ifBlank { if (dueAmount > 0) "Partial payment" else "Paid in full" },
            collectedBy = collectedBy
        )
        dao.insertFeePayment(payment)
        dao.insertNotification(
            NotificationEntity(
                id = "ntf_${UUID.randomUUID().toString().take(8)}",
                title = "Fee Receipt $receiptNo",
                body = "${student.fullName} paid $${String.format(Locale.US, "%.2f", paidAmount)} for ${feeType.name}",
                category = "Fee",
                targetRole = "STUDENT",
                targetUserId = student.id
            )
        )
        logAudit(collectedBy, actorRole, "Collected Fee", "$receiptNo • ${student.fullName} • $$paidAmount")
        enqueueSync("FeePayment", payment.id, "UPSERT", "$receiptNo ($${payment.paidAmount})", isOnline)
        return Result.success(payment)
    }

    suspend fun saveExpense(expense: ExpenseEntity, actorName: String, isOnline: Boolean): Result<Unit> {
        if (expense.title.isBlank() || expense.amount <= 0.0) {
            return Result.failure(IllegalArgumentException("Expense title and positive amount are required."))
        }
        val finalExpense = if (expense.id.isBlank()) {
            expense.copy(id = "exp_${UUID.randomUUID().toString().take(8)}")
        } else expense
        dao.upsertExpense(finalExpense)
        logAudit(actorName, "ADMIN", "Recorded Expense", "${finalExpense.title} ($${finalExpense.amount})")
        enqueueSync("Expense", finalExpense.id, "UPSERT", finalExpense.title, isOnline)
        return Result.success(Unit)
    }

    suspend fun deleteExpense(expense: ExpenseEntity, actorName: String, isOnline: Boolean) {
        dao.deleteExpense(expense.id)
        logAudit(actorName, "ADMIN", "Deleted Expense", expense.title)
        enqueueSync("Expense", expense.id, "DELETE", expense.title, isOnline)
    }

    // Attendance with Automatic Sunday & Holiday Guard + Duplicate Prevention
    fun isSunday(dateStr: String): Boolean {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val date = sdf.parse(dateStr) ?: return false
            val cal = Calendar.getInstance().apply { time = date }
            cal.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY
        } catch (_: Exception) {
            false
        }
    }

    suspend fun getHolidayNameForDate(dateStr: String): String? {
        if (isSunday(dateStr)) return "Sunday Weekly Holiday"
        return dao.getHolidayByDate(dateStr)?.title
    }

    suspend fun saveStudentAttendanceBatch(
        dateStr: String,
        entries: List<Pair<StudentEntity, AttendanceStatus>>,
        markedBy: String,
        actorRole: String,
        isOnline: Boolean
    ): Result<String> {
        val holidayName = getHolidayNameForDate(dateStr)
        val records = entries.map { (student, requestedStatus) ->
            // Automation rule: Never mark students absent on holidays or Sundays
            val safeStatus = if (holidayName != null) {
                AttendanceStatus.HOLIDAY
            } else {
                requestedStatus
            }
            // Prevent duplicates by deterministic composite ID & unique index
            val existing = dao.getStudentAttendanceForDate(student.id, dateStr)
            StudentAttendanceEntity(
                id = existing?.id ?: "att_${student.id}_$dateStr",
                studentId = student.id,
                studentName = student.fullName,
                className = student.className,
                section = student.section,
                date = dateStr,
                status = safeStatus.name,
                markedBy = markedBy,
                remarks = holidayName ?: ""
            )
        }
        dao.upsertStudentAttendance(records)
        val summary = if (holidayName != null) {
            "Marked ${records.size} students as HOLIDAY ($holidayName)"
        } else {
            "Saved attendance for ${records.size} students on $dateStr"
        }
        logAudit(markedBy, actorRole, "Student Attendance", summary)
        enqueueSync("StudentAttendance", dateStr, "UPSERT", summary, isOnline)
        return Result.success(summary)
    }

    // Teacher Face Attendance Check-In / Check-Out & Leave
    suspend fun recordTeacherFaceAttendance(
        teacher: TeacherEntity,
        isCheckOut: Boolean,
        biometricConsent: Boolean,
        configuredCheckInStart: String,
        isOnline: Boolean
    ): Result<TeacherAttendanceEntity> {
        if (!biometricConsent) {
            return Result.failure(IllegalArgumentException("Biometric consent is required before facial verification."))
        }
        val today = todayDate()
        val nowTime = SimpleDateFormat("HH:mm", Locale.US).format(Calendar.getInstance().time)
        val existing = dao.getTeacherAttendanceForDate(teacher.id, today)

        val record = if (isCheckOut) {
            if (existing == null || existing.checkInTime == null) {
                return Result.failure(IllegalStateException("Check-in first before recording check-out."))
            }
            existing.copy(checkOutTime = nowTime, biometricConsent = true)
        } else {
            val isLate = nowTime > configuredCheckInStart
            if (existing != null && existing.checkInTime != null) {
                return Result.failure(IllegalStateException("Already checked in today at ${existing.checkInTime}."))
            }
            TeacherAttendanceEntity(
                id = existing?.id ?: "ta_${teacher.id}_$today",
                teacherId = teacher.id,
                teacherName = teacher.fullName,
                date = today,
                checkInTime = nowTime,
                checkOutTime = existing?.checkOutTime,
                isLate = isLate,
                verificationMethod = "CameraX Face Verification",
                biometricConsent = true,
                remarks = if (isLate) "Late arrival (after $configuredCheckInStart)" else "On time"
            )
        }
        dao.upsertTeacherAttendance(record)
        logAudit(
            teacher.fullName,
            "TEACHER",
            if (isCheckOut) "Face Check-Out" else "Face Check-In",
            "${teacher.fullName} at $nowTime (${record.remarks})"
        )
        enqueueSync("TeacherAttendance", record.id, "UPSERT", "${teacher.fullName} $nowTime", isOnline)
        return Result.success(record)
    }

    suspend fun requestTeacherLeave(
        teacher: TeacherEntity,
        date: String,
        leaveType: String,
        remarks: String,
        isOnline: Boolean
    ) {
        val existing = dao.getTeacherAttendanceForDate(teacher.id, date)
        val record = (existing ?: TeacherAttendanceEntity(
            id = "ta_${teacher.id}_$date",
            teacherId = teacher.id,
            teacherName = teacher.fullName,
            date = date,
            checkInTime = null,
            checkOutTime = null
        )).copy(
            leaveType = leaveType,
            leaveStatus = "Pending",
            remarks = remarks
        )
        dao.upsertTeacherAttendance(record)
        logAudit(teacher.fullName, "TEACHER", "Leave Requested", "$leaveType on $date")
        enqueueSync("TeacherLeave", record.id, "UPSERT", "${teacher.fullName} leave", isOnline)
    }

    suspend fun updateTeacherLeaveStatus(record: TeacherAttendanceEntity, approved: Boolean, actorName: String, isOnline: Boolean) {
        val updated = record.copy(leaveStatus = if (approved) "Approved" else "Rejected")
        dao.upsertTeacherAttendance(updated)
        logAudit(actorName, "ADMIN", "Leave ${updated.leaveStatus}", "${record.teacherName} (${record.date})")
        enqueueSync("TeacherLeave", updated.id, "UPSERT", "${record.teacherName} ${updated.leaveStatus}", isOnline)
    }

    // Holidays
    suspend fun saveHoliday(holiday: HolidayEntity, actorName: String, isOnline: Boolean) {
        val finalHol = if (holiday.id.isBlank()) holiday.copy(id = "hol_${UUID.randomUUID().toString().take(8)}") else holiday
        dao.upsertHoliday(finalHol)
        dao.insertNotification(
            NotificationEntity(
                id = "ntf_${UUID.randomUUID().toString().take(8)}",
                title = "Holiday: ${finalHol.title}",
                body = "${finalHol.date} • ${finalHol.description}",
                category = "Holiday",
                targetRole = "ALL"
            )
        )
        logAudit(actorName, "ADMIN", "Holiday Saved", "${finalHol.title} (${finalHol.date})")
        enqueueSync("Holiday", finalHol.id, "UPSERT", finalHol.title, isOnline)
    }

    suspend fun deleteHoliday(holiday: HolidayEntity, actorName: String, isOnline: Boolean) {
        dao.deleteHoliday(holiday.id)
        logAudit(actorName, "ADMIN", "Deleted Holiday", holiday.title)
        enqueueSync("Holiday", holiday.id, "DELETE", holiday.title, isOnline)
    }

    // Examinations & Marks
    suspend fun saveExam(
        exam: ExamEntity,
        subjects: List<ExamSubjectEntity>,
        actorName: String,
        actorRole: String,
        isOnline: Boolean
    ): ExamEntity {
        val finalExam = if (exam.id.isBlank()) exam.copy(id = "exm_${UUID.randomUUID().toString().take(8)}") else exam
        dao.upsertExam(finalExam)
        if (subjects.isNotEmpty()) {
            val boundSubjects = subjects.map {
                it.copy(
                    id = it.id.ifBlank { "sub_${UUID.randomUUID().toString().take(8)}" },
                    examId = finalExam.id
                )
            }
            dao.upsertExamSubjects(boundSubjects)
        }
        logAudit(actorName, actorRole, "Exam Saved", finalExam.name)
        enqueueSync("Exam", finalExam.id, "UPSERT", finalExam.name, isOnline)
        return finalExam
    }

    suspend fun togglePublishExam(exam: ExamEntity, actorName: String, isOnline: Boolean) {
        val updated = exam.copy(isPublished = !exam.isPublished)
        dao.upsertExam(updated)
        if (updated.isPublished) {
            dao.insertNotification(
                NotificationEntity(
                    id = "ntf_${UUID.randomUUID().toString().take(8)}",
                    title = "Results Published: ${updated.name}",
                    body = "Marksheets for ${updated.classesCsv} are now available to view & download.",
                    category = "Exam",
                    targetRole = "ALL"
                )
            )
        }
        logAudit(actorName, "ADMIN", if (updated.isPublished) "Published Exam" else "Unpublished Exam", updated.name)
        enqueueSync("Exam", updated.id, "UPSERT", "${updated.name} published=${updated.isPublished}", isOnline)
    }

    suspend fun saveExamMarksBatch(marks: List<ExamMarkEntity>, actorName: String, actorRole: String, isOnline: Boolean) {
        if (marks.isEmpty()) return
        dao.upsertExamMarks(marks)
        logAudit(actorName, actorRole, "Entered Marks", "Saved ${marks.size} subject mark entries")
        enqueueSync("ExamMarks", marks.first().examSubjectId, "UPSERT", "${marks.size} marks", isOnline)
    }

    // Messages, Notifications, Birthdays
    suspend fun sendMessage(
        title: String,
        body: String,
        senderName: String,
        senderRole: String,
        audienceType: String,
        targetClass: String?,
        targetUserId: String?,
        attachmentLabel: String?,
        attachmentUri: String?,
        isOnline: Boolean
    ): Result<Unit> {
        if (title.isBlank() || body.isBlank()) {
            return Result.failure(IllegalArgumentException("Title and message body are required."))
        }
        val msg = MessageEntity(
            id = "msg_${UUID.randomUUID().toString().take(8)}",
            title = title.trim(),
            body = body.trim(),
            senderName = senderName,
            senderRole = senderRole,
            audienceType = audienceType,
            targetClass = targetClass,
            targetUserId = targetUserId,
            attachmentLabel = attachmentLabel,
            attachmentUri = attachmentUri
        )
        dao.insertMessage(msg)
        dao.insertNotification(
            NotificationEntity(
                id = "ntf_${UUID.randomUUID().toString().take(8)}",
                title = title.trim(),
                body = body.trim().take(120),
                category = "Message",
                targetRole = audienceType,
                targetUserId = targetUserId
            )
        )
        logAudit(senderName, senderRole, "Sent Message", "$title ($audienceType)")
        enqueueSync("Message", msg.id, "UPSERT", msg.title, isOnline)
        return Result.success(Unit)
    }

    suspend fun markMessageRead(id: String) = dao.markMessageRead(id)
    suspend fun markNotificationRead(id: String) = dao.markNotificationRead(id)
    suspend fun markAllNotificationsRead() = dao.markAllNotificationsRead()

    suspend fun sendBirthdayCard(card: BirthdayCardEntity, isOnline: Boolean) {
        val finalCard = if (card.id.isBlank()) card.copy(id = "bc_${UUID.randomUUID().toString().take(8)}") else card
        dao.insertBirthdayCard(finalCard)
        dao.insertNotification(
            NotificationEntity(
                id = "ntf_${UUID.randomUUID().toString().take(8)}",
                title = "Happy Birthday, ${finalCard.recipientName}!",
                body = finalCard.wishMessage,
                category = "Birthday",
                targetRole = "ALL",
                targetUserId = finalCard.recipientId
            )
        )
        logAudit(finalCard.createdBy, "STAFF", "Sent Birthday Card", "Birthday card to ${finalCard.recipientName}")
        enqueueSync("BirthdayCard", finalCard.id, "UPSERT", finalCard.recipientName, isOnline)
    }

    // Branding
    suspend fun saveBranding(branding: BrandingEntity, actorName: String, isOnline: Boolean) {
        dao.upsertBranding(branding)
        logAudit(actorName, "ADMIN", "Updated Branding", branding.schoolName)
        enqueueSync("Branding", "1", "UPSERT", branding.schoolName, isOnline)
    }

    // Sync Engine
    private suspend fun enqueueSync(
        entityType: String,
        entityId: String,
        operation: String,
        summary: String,
        isOnline: Boolean
    ) {
        val op = SyncOperationEntity(
            id = "sync_${UUID.randomUUID().toString().take(8)}",
            entityType = entityType,
            entityId = entityId,
            operation = operation,
            payloadSummary = summary,
            status = if (isOnline) SyncStatus.SYNCED.name else SyncStatus.PENDING.name,
            syncedAt = if (isOnline) System.currentTimeMillis() else null
        )
        dao.insertSyncOperation(op)
        if (isOnline) {
            sessionPrefs.updateLastSyncedAt(System.currentTimeMillis())
        }
    }

    suspend fun runManualSync(isOnline: Boolean): Result<Int> {
        if (!isOnline) {
            return Result.failure(IllegalStateException("Device is offline. Pending changes remain safely queued in SQLite."))
        }
        val pending = dao.getPendingSyncOperations()
        if (pending.isEmpty()) {
            sessionPrefs.updateLastSyncedAt(System.currentTimeMillis())
            return Result.success(0)
        }
        delay(450)
        val now = System.currentTimeMillis()
        val updated = pending.map {
            it.copy(status = SyncStatus.SYNCED.name, syncedAt = now, conflictNote = null)
        }
        dao.updateSyncOperations(updated)
        sessionPrefs.updateLastSyncedAt(now)
        return Result.success(updated.size)
    }

    suspend fun clearSyncedHistory() = dao.clearSyncedOperations()

    private suspend fun logAudit(actorName: String, actorRole: String, action: String, details: String) {
        dao.insertAuditLog(
            AuditLogEntity(
                id = "aud_${UUID.randomUUID().toString().take(8)}",
                actorName = actorName,
                actorRole = actorRole,
                action = action,
                details = details
            )
        )
    }

    companion object {
        fun todayDate(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Calendar.getInstance().time)
    }
}
