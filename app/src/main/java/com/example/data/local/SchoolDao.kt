package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SchoolDao {
    // User Accounts
    @Query("SELECT * FROM user_accounts")
    fun observeAllUsers(): Flow<List<UserAccountEntity>>

    @Query("SELECT * FROM user_accounts WHERE (LOWER(email) = LOWER(:identifier) OR phone = :identifier) AND isActive = 1 LIMIT 1")
    suspend fun findUserByIdentifier(identifier: String): UserAccountEntity?

    @Query("SELECT * FROM user_accounts WHERE id = :userId LIMIT 1")
    suspend fun findUserById(userId: String): UserAccountEntity?

    @Query("SELECT * FROM user_accounts WHERE role = :role AND isActive = 1 LIMIT 1")
    suspend fun findFirstUserByRole(role: String): UserAccountEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserAccountEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsers(users: List<UserAccountEntity>)

    @Query("UPDATE user_accounts SET passwordHash = :newPassword WHERE id = :userId")
    suspend fun updatePassword(userId: String, newPassword: String)

    // Students
    @Query("SELECT * FROM students ORDER BY className, section, rollNumber")
    fun observeAllStudents(): Flow<List<StudentEntity>>

    @Query("SELECT * FROM students WHERE id = :studentId LIMIT 1")
    suspend fun getStudentById(studentId: String): StudentEntity?

    @Query("SELECT * FROM students")
    suspend fun getAllStudentsOnce(): List<StudentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStudent(student: StudentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStudents(students: List<StudentEntity>)

    @Query("DELETE FROM students WHERE id = :studentId")
    suspend fun deleteStudentById(studentId: String)

    // Teachers
    @Query("SELECT * FROM teachers ORDER BY fullName")
    fun observeAllTeachers(): Flow<List<TeacherEntity>>

    @Query("SELECT * FROM teachers WHERE id = :teacherId LIMIT 1")
    suspend fun getTeacherById(teacherId: String): TeacherEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTeacher(teacher: TeacherEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTeachers(teachers: List<TeacherEntity>)

    @Query("DELETE FROM teachers WHERE id = :teacherId")
    suspend fun deleteTeacherById(teacherId: String)

    // Fee Types
    @Query("SELECT * FROM fee_types ORDER BY name")
    fun observeFeeTypes(): Flow<List<FeeTypeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFeeType(feeType: FeeTypeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFeeTypes(feeTypes: List<FeeTypeEntity>)

    @Query("DELETE FROM fee_types WHERE id = :id")
    suspend fun deleteFeeType(id: String)

    // Fee Payments
    @Query("SELECT * FROM fee_payments ORDER BY createdAt DESC")
    fun observeFeePayments(): Flow<List<FeePaymentEntity>>

    @Query("SELECT * FROM fee_payments WHERE studentId = :studentId AND feeTypeId = :feeTypeId AND paymentDate = :date LIMIT 1")
    suspend fun findDuplicatePayment(studentId: String, feeTypeId: String, date: String): FeePaymentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeePayment(payment: FeePaymentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeePayments(payments: List<FeePaymentEntity>)

    // Expenses
    @Query("SELECT * FROM expenses ORDER BY createdAt DESC")
    fun observeExpenses(): Flow<List<ExpenseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExpense(expense: ExpenseEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExpenses(expenses: List<ExpenseEntity>)

    @Query("DELETE FROM expenses WHERE id = :id")
    suspend fun deleteExpense(id: String)

    // Student Attendance
    @Query("SELECT * FROM student_attendance ORDER BY date DESC")
    fun observeStudentAttendance(): Flow<List<StudentAttendanceEntity>>

    @Query("SELECT * FROM student_attendance WHERE studentId = :studentId AND date = :date LIMIT 1")
    suspend fun getStudentAttendanceForDate(studentId: String, date: String): StudentAttendanceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStudentAttendance(records: List<StudentAttendanceEntity>)

    // Teacher Attendance
    @Query("SELECT * FROM teacher_attendance ORDER BY date DESC")
    fun observeTeacherAttendance(): Flow<List<TeacherAttendanceEntity>>

    @Query("SELECT * FROM teacher_attendance WHERE teacherId = :teacherId AND date = :date LIMIT 1")
    suspend fun getTeacherAttendanceForDate(teacherId: String, date: String): TeacherAttendanceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTeacherAttendance(record: TeacherAttendanceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTeacherAttendances(records: List<TeacherAttendanceEntity>)

    // Holidays
    @Query("SELECT * FROM holidays ORDER BY date ASC")
    fun observeHolidays(): Flow<List<HolidayEntity>>

    @Query("SELECT * FROM holidays WHERE date = :date LIMIT 1")
    suspend fun getHolidayByDate(date: String): HolidayEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHoliday(holiday: HolidayEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHolidays(holidays: List<HolidayEntity>)

    @Query("DELETE FROM holidays WHERE id = :id")
    suspend fun deleteHoliday(id: String)

    // Exams, Subjects, Marks
    @Query("SELECT * FROM exams ORDER BY startDate DESC")
    fun observeExams(): Flow<List<ExamEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExam(exam: ExamEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExams(exams: List<ExamEntity>)

    @Query("SELECT * FROM exam_subjects ORDER BY examDate ASC")
    fun observeExamSubjects(): Flow<List<ExamSubjectEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExamSubject(subject: ExamSubjectEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExamSubjects(subjects: List<ExamSubjectEntity>)

    @Query("SELECT * FROM exam_marks")
    fun observeExamMarks(): Flow<List<ExamMarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExamMark(mark: ExamMarkEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExamMarks(marks: List<ExamMarkEntity>)

    // Messages & Notifications
    @Query("SELECT * FROM messages ORDER BY timestamp DESC")
    fun observeMessages(): Flow<List<MessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessages(messages: List<MessageEntity>)

    @Query("UPDATE messages SET isRead = 1 WHERE id = :id")
    suspend fun markMessageRead(id: String)

    @Query("SELECT * FROM notifications ORDER BY timestamp DESC")
    fun observeNotifications(): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotifications(notifications: List<NotificationEntity>)

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markNotificationRead(id: String)

    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllNotificationsRead()

    // Birthday Cards
    @Query("SELECT * FROM birthday_cards ORDER BY sentAt DESC")
    fun observeBirthdayCards(): Flow<List<BirthdayCardEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBirthdayCard(card: BirthdayCardEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBirthdayCards(cards: List<BirthdayCardEntity>)

    // Branding
    @Query("SELECT * FROM branding WHERE id = 1 LIMIT 1")
    fun observeBranding(): Flow<BrandingEntity?>

    @Query("SELECT * FROM branding WHERE id = 1 LIMIT 1")
    suspend fun getBrandingOnce(): BrandingEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBranding(branding: BrandingEntity)

    // Audit Logs
    @Query("SELECT * FROM audit_logs ORDER BY timestamp DESC LIMIT 100")
    fun observeAuditLogs(): Flow<List<AuditLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLog(log: AuditLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLogs(logs: List<AuditLogEntity>)

    // Sync Queue
    @Query("SELECT * FROM sync_operations ORDER BY createdAt DESC")
    fun observeSyncOperations(): Flow<List<SyncOperationEntity>>

    @Query("SELECT * FROM sync_operations WHERE status = 'PENDING' ORDER BY createdAt ASC")
    suspend fun getPendingSyncOperations(): List<SyncOperationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSyncOperation(op: SyncOperationEntity)

    @Update
    suspend fun updateSyncOperations(ops: List<SyncOperationEntity>)

    @Query("DELETE FROM sync_operations WHERE status = 'SYNCED'")
    suspend fun clearSyncedOperations()
}
