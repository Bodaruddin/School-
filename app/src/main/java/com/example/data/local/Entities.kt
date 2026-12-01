package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "user_accounts",
    indices = [Index(value = ["email"], unique = true)]
)
data class UserAccountEntity(
    @PrimaryKey val id: String,
    val role: String, // ADMIN, TEACHER, STUDENT
    val email: String,
    val phone: String,
    val passwordHash: String,
    val fullName: String,
    val linkedProfileId: String,
    val avatarUri: String? = null,
    val isActive: Boolean = true
)

@Entity(
    tableName = "students",
    indices = [Index(value = ["admissionNumber"], unique = true)]
)
data class StudentEntity(
    @PrimaryKey val id: String,
    val admissionNumber: String,
    val rollNumber: Int,
    val fullName: String,
    val className: String,
    val section: String,
    val academicSession: String,
    val gender: String,
    val dateOfBirth: String, // yyyy-MM-dd
    val bloodGroup: String,
    val address: String,
    val phone: String,
    val email: String,
    val parentName: String,
    val parentPhone: String,
    val parentOccupation: String,
    val admissionDate: String,
    val photoUri: String? = null,
    val isActive: Boolean = true,
    val isGraduated: Boolean = false,
    val graduationYear: String? = null,
    val previousHistory: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "teachers",
    indices = [Index(value = ["employeeId"], unique = true)]
)
data class TeacherEntity(
    @PrimaryKey val id: String,
    val employeeId: String,
    val fullName: String,
    val qualification: String,
    val phone: String,
    val email: String,
    val address: String,
    val assignedClassesCsv: String, // e.g., "Class 10,Class 9"
    val assignedSubjectsCsv: String, // e.g., "Mathematics,Physics"
    val salaryAmount: Double,
    val joiningDate: String,
    val dateOfBirth: String, // yyyy-MM-dd
    val photoUri: String? = null,
    val isActive: Boolean = true,
    // Granular Permissions controlled by Admin
    val canManageStudents: Boolean = true,
    val canCollectFees: Boolean = false,
    val canCreateExams: Boolean = true,
    val canEnterMarks: Boolean = true,
    val canEditMarks: Boolean = true,
    val canTakeAttendance: Boolean = true,
    val canEditAttendance: Boolean = true,
    val canSendMessages: Boolean = true,
    val canPromoteStudents: Boolean = false,
    val canViewFinancialReports: Boolean = false,
    val canManageTeachers: Boolean = false
)

@Entity(tableName = "fee_types")
data class FeeTypeEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String, // Tuition, Admission, Monthly, Annual, Examination, Transport, Custom
    val defaultAmount: Double,
    val frequency: String,
    val applicableClass: String, // "All" or specific class
    val isActive: Boolean = true
)

@Entity(
    tableName = "fee_payments",
    indices = [Index(value = ["receiptNumber"], unique = true)]
)
data class FeePaymentEntity(
    @PrimaryKey val id: String,
    val receiptNumber: String,
    val studentId: String,
    val studentName: String,
    val className: String,
    val feeTypeId: String,
    val feeTypeName: String,
    val totalAmount: Double,
    val discountAmount: Double,
    val paidAmount: Double,
    val dueAmount: Double,
    val paymentMethod: String,
    val paymentDate: String, // yyyy-MM-dd
    val academicSession: String,
    val remarks: String,
    val collectedBy: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey val id: String,
    val category: String,
    val title: String,
    val amount: Double,
    val date: String, // yyyy-MM-dd
    val paymentMethod: String,
    val description: String,
    val receiptUri: String? = null,
    val recordedBy: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "student_attendance",
    indices = [Index(value = ["studentId", "date"], unique = true)]
)
data class StudentAttendanceEntity(
    @PrimaryKey val id: String,
    val studentId: String,
    val studentName: String,
    val className: String,
    val section: String,
    val date: String, // yyyy-MM-dd
    val status: String, // PRESENT, ABSENT, LATE, LEAVE, HOLIDAY
    val markedBy: String,
    val remarks: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "teacher_attendance",
    indices = [Index(value = ["teacherId", "date"], unique = true)]
)
data class TeacherAttendanceEntity(
    @PrimaryKey val id: String,
    val teacherId: String,
    val teacherName: String,
    val date: String, // yyyy-MM-dd
    val checkInTime: String?,
    val checkOutTime: String?,
    val isLate: Boolean = false,
    val verificationMethod: String = "Biometric Face Scan",
    val biometricConsent: Boolean = true,
    val leaveType: String? = null,
    val leaveStatus: String? = null, // Pending, Approved, Rejected
    val remarks: String = ""
)

@Entity(tableName = "holidays")
data class HolidayEntity(
    @PrimaryKey val id: String,
    val title: String,
    val date: String, // yyyy-MM-dd
    val description: String,
    val category: String // National, Academic, Festival
)

@Entity(tableName = "exams")
data class ExamEntity(
    @PrimaryKey val id: String,
    val name: String,
    val examType: String, // First Unit Test, Second Unit Test, Half Yearly, Annual Examination, Custom
    val academicSession: String,
    val startDate: String,
    val endDate: String,
    val classesCsv: String,
    val isPublished: Boolean = false,
    val timetableNotes: String = ""
)

@Entity(tableName = "exam_subjects")
data class ExamSubjectEntity(
    @PrimaryKey val id: String,
    val examId: String,
    val className: String,
    val subjectName: String,
    val assignedTeacherId: String,
    val examDate: String,
    val examTime: String,
    val maxMarks: Int,
    val passMarks: Int
)

@Entity(
    tableName = "exam_marks",
    indices = [Index(value = ["examSubjectId", "studentId"], unique = true)]
)
data class ExamMarkEntity(
    @PrimaryKey val id: String,
    val examId: String,
    val examSubjectId: String,
    val studentId: String,
    val studentName: String,
    val className: String,
    val section: String,
    val subjectName: String,
    val obtainedMarks: Int,
    val maxMarks: Int,
    val passMarks: Int,
    val enteredBy: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey val id: String,
    val title: String,
    val body: String,
    val senderName: String,
    val senderRole: String,
    val audienceType: String, // ALL, CLASS, TEACHERS, STUDENTS, INDIVIDUAL
    val targetClass: String? = null,
    val targetUserId: String? = null,
    val attachmentLabel: String? = null,
    val attachmentUri: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,
    val title: String,
    val body: String,
    val category: String, // Fee, Exam, Holiday, Attendance, System
    val targetRole: String, // ALL, ADMIN, TEACHER, STUDENT
    val targetUserId: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)

@Entity(tableName = "birthday_cards")
data class BirthdayCardEntity(
    @PrimaryKey val id: String,
    val recipientId: String,
    val recipientName: String,
    val recipientRole: String,
    val birthDate: String,
    val wishMessage: String,
    val templateStyle: String,
    val createdBy: String,
    val sentAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "branding")
data class BrandingEntity(
    @PrimaryKey val id: Int = 1,
    val schoolName: String = "CampusPulse Academy",
    val schoolAddress: String = "740 Innovation Parkway, Metro City 94107",
    val schoolPhone: String = "+1 (555) 234-8910",
    val schoolEmail: String = "office@campuspulse.edu",
    val academicSession: String = "2026-2027",
    val logoUri: String? = null,
    val principalName: String = "Dr. Evelyn Vance",
    val principalSignatureText: String = "E. Vance, Ph.D.",
    val teacherCheckInStart: String = "08:30",
    val teacherCheckOutTime: String = "15:30",
    val primaryHex: Long = 0xFF6254D9,
    val showQrOnMarksheet: Boolean = true,
    val showLogoOnReceipt: Boolean = true,
    val birthdayTemplateDefault: String = "ROYAL_CELEBRATION"
)

@Entity(tableName = "audit_logs")
data class AuditLogEntity(
    @PrimaryKey val id: String,
    val actorName: String,
    val actorRole: String,
    val action: String,
    val details: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "sync_operations")
data class SyncOperationEntity(
    @PrimaryKey val id: String,
    val entityType: String,
    val entityId: String,
    val operation: String, // UPSERT, DELETE
    val payloadSummary: String,
    val status: String, // PENDING, SYNCED, CONFLICT
    val createdAt: Long = System.currentTimeMillis(),
    val syncedAt: Long? = null,
    val conflictNote: String? = null
)
