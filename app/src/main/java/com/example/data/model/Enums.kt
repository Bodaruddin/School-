package com.example.data.model

enum class UserRole(val label: String) {
    ADMIN("Administrator"),
    TEACHER("Teacher"),
    STUDENT("Student")
}

enum class AttendanceStatus(val label: String, val shortCode: String) {
    PRESENT("Present", "P"),
    ABSENT("Absent", "A"),
    LATE("Late", "L"),
    LEAVE("Leave", "LV"),
    HOLIDAY("Holiday", "H")
}

enum class PaymentMethod(val label: String) {
    CASH("Cash"),
    UPI("UPI"),
    BANK_TRANSFER("Bank Transfer"),
    ONLINE("Online Card")
}

enum class SyncStatus(val label: String) {
    PENDING("Pending"),
    SYNCED("Synced"),
    CONFLICT("Conflict")
}

enum class TeacherPermissionKey(val label: String) {
    MANAGE_STUDENTS("Manage Students"),
    COLLECT_FEES("Collect Fees"),
    CREATE_EXAMS("Create Exams"),
    ENTER_MARKS("Enter Marks"),
    EDIT_MARKS("Edit Marks"),
    TAKE_ATTENDANCE("Take Attendance"),
    EDIT_ATTENDANCE("Edit Attendance"),
    SEND_MESSAGES("Send Messages"),
    PROMOTE_STUDENTS("Promote Students"),
    VIEW_FINANCIAL_REPORTS("Financial Reports"),
    MANAGE_TEACHERS("Manage Teachers")
}

enum class BirthdayTemplateStyle(val label: String) {
    ROYAL_CELEBRATION("Royal Purple & Gold"),
    ELECTRIC_SCHOLAR("Electric Blue Crest"),
    NAVY_PRESTIGE("Midnight Navy Prestige")
}

object AcademicGradeHelper {
    fun calculateGrade(percentage: Double): String = when {
        percentage >= 90.0 -> "A+"
        percentage >= 80.0 -> "A"
        percentage >= 70.0 -> "B+"
        percentage >= 60.0 -> "B"
        percentage >= 50.0 -> "C"
        percentage >= 40.0 -> "D"
        else -> "F"
    }
}
