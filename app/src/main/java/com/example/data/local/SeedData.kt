package com.example.data.local

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object SeedData {
    private fun dateOffset(daysOffset: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, daysOffset)
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    private fun birthdayOffset(daysOffset: Int, birthYear: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, daysOffset)
        cal.set(Calendar.YEAR, birthYear)
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    suspend fun populateIfEmpty(dao: SchoolDao) {
        if (dao.getBrandingOnce() != null) return

        val today = dateOffset(0)
        val yesterday = dateOffset(-1)
        val twoDaysAgo = dateOffset(-2)
        val now = System.currentTimeMillis()

        dao.upsertBranding(BrandingEntity())

        // Users (Admin, Teachers, Student)
        dao.insertUsers(
            listOf(
                UserAccountEntity(
                    id = "usr_admin",
                    role = "ADMIN",
                    email = "admin@campuspulse.edu",
                    phone = "9800000001",
                    passwordHash = "admin123",
                    fullName = "Dr. Evelyn Vance",
                    linkedProfileId = "admin_01"
                ),
                UserAccountEntity(
                    id = "usr_teacher_1",
                    role = "TEACHER",
                    email = "sarah.jenkins@campuspulse.edu",
                    phone = "9800000011",
                    passwordHash = "teacher123",
                    fullName = "Sarah Jenkins",
                    linkedProfileId = "tch_01"
                ),
                UserAccountEntity(
                    id = "usr_teacher_2",
                    role = "TEACHER",
                    email = "marcus.chen@campuspulse.edu",
                    phone = "9800000012",
                    passwordHash = "teacher123",
                    fullName = "Marcus Chen",
                    linkedProfileId = "tch_02"
                ),
                UserAccountEntity(
                    id = "usr_student_1",
                    role = "STUDENT",
                    email = "aarav.sharma@campuspulse.edu",
                    phone = "9800000101",
                    passwordHash = "student123",
                    fullName = "Aarav Sharma",
                    linkedProfileId = "stu_01"
                )
            )
        )

        // Teachers
        dao.upsertTeachers(
            listOf(
                TeacherEntity(
                    id = "tch_01",
                    employeeId = "EMP-2021-001",
                    fullName = "Sarah Jenkins",
                    qualification = "M.Sc. Mathematics, B.Ed",
                    phone = "+1 555-301-1011",
                    email = "sarah.jenkins@campuspulse.edu",
                    address = "42 Oakridge Ave, Metro City",
                    assignedClassesCsv = "Class 10,Class 9",
                    assignedSubjectsCsv = "Mathematics,Applied Calculus",
                    salaryAmount = 4800.0,
                    joiningDate = "2021-06-15",
                    dateOfBirth = birthdayOffset(0, 1990), // Today's birthday!
                    canManageStudents = true,
                    canCollectFees = true,
                    canCreateExams = true,
                    canEnterMarks = true,
                    canEditMarks = true,
                    canTakeAttendance = true,
                    canEditAttendance = true,
                    canSendMessages = true,
                    canPromoteStudents = true,
                    canViewFinancialReports = false
                ),
                TeacherEntity(
                    id = "tch_02",
                    employeeId = "EMP-2022-004",
                    fullName = "Marcus Chen",
                    qualification = "M.Tech Computer Science",
                    phone = "+1 555-301-1012",
                    email = "marcus.chen@campuspulse.edu",
                    address = "118 Maple Court, Metro City",
                    assignedClassesCsv = "Class 10,Class 8",
                    assignedSubjectsCsv = "Physics,Computer Science",
                    salaryAmount = 4500.0,
                    joiningDate = "2022-04-01",
                    dateOfBirth = birthdayOffset(4, 1989),
                    canManageStudents = false,
                    canCollectFees = false,
                    canCreateExams = false,
                    canEnterMarks = true,
                    canEditMarks = false,
                    canTakeAttendance = true,
                    canEditAttendance = false,
                    canSendMessages = true,
                    canPromoteStudents = false,
                    canViewFinancialReports = false
                ),
                TeacherEntity(
                    id = "tch_03",
                    employeeId = "EMP-2020-008",
                    fullName = "Priya Nair",
                    qualification = "M.A. English Literature",
                    phone = "+1 555-301-1013",
                    email = "priya.nair@campuspulse.edu",
                    address = "89 Crescent Way, Metro City",
                    assignedClassesCsv = "Class 9,Class 8",
                    assignedSubjectsCsv = "English Literature,History",
                    salaryAmount = 4350.0,
                    joiningDate = "2020-07-10",
                    dateOfBirth = birthdayOffset(12, 1987)
                ),
                TeacherEntity(
                    id = "tch_04",
                    employeeId = "EMP-2023-012",
                    fullName = "David Morales",
                    qualification = "M.Sc. Chemistry",
                    phone = "+1 555-301-1014",
                    email = "david.morales@campuspulse.edu",
                    address = "15 Cedar Blvd, Metro City",
                    assignedClassesCsv = "Class 10",
                    assignedSubjectsCsv = "Chemistry,Biology",
                    salaryAmount = 4600.0,
                    joiningDate = "2023-01-12",
                    dateOfBirth = birthdayOffset(19, 1992)
                )
            )
        )

        // Students (Active + 1 Inactive + 2 Alumni)
        dao.upsertStudents(
            listOf(
                StudentEntity(
                    id = "stu_01",
                    admissionNumber = "ADM-2024-101",
                    rollNumber = 1,
                    fullName = "Aarav Sharma",
                    className = "Class 10",
                    section = "A",
                    academicSession = "2026-2027",
                    gender = "Male",
                    dateOfBirth = birthdayOffset(0, 2010), // Today's birthday!
                    bloodGroup = "O+",
                    address = "214 Skyline Towers, Metro City",
                    phone = "+1 555-400-0101",
                    email = "aarav.sharma@campuspulse.edu",
                    parentName = "Rajesh Sharma",
                    parentPhone = "+1 555-700-0101",
                    parentOccupation = "Software Architect",
                    admissionDate = "2024-04-02",
                    previousHistory = "2025-2026: Class 9 A (92.4%, Promoted)"
                ),
                StudentEntity(
                    id = "stu_02",
                    admissionNumber = "ADM-2024-102",
                    rollNumber = 2,
                    fullName = "Maya Lin",
                    className = "Class 10",
                    section = "A",
                    academicSession = "2026-2027",
                    gender = "Female",
                    dateOfBirth = birthdayOffset(2, 2010),
                    bloodGroup = "A+",
                    address = "78 Harbor View, Metro City",
                    phone = "+1 555-400-0102",
                    email = "maya.lin@campuspulse.edu",
                    parentName = "Wei Lin",
                    parentPhone = "+1 555-700-0102",
                    parentOccupation = "Civil Engineer",
                    admissionDate = "2024-04-03",
                    previousHistory = "2025-2026: Class 9 A (94.1%, Promoted)"
                ),
                StudentEntity(
                    id = "stu_03",
                    admissionNumber = "ADM-2024-103",
                    rollNumber = 3,
                    fullName = "Liam O'Connor",
                    className = "Class 10",
                    section = "A",
                    academicSession = "2026-2027",
                    gender = "Male",
                    dateOfBirth = birthdayOffset(7, 2010),
                    bloodGroup = "B+",
                    address = "311 Pinecrest Rd, Metro City",
                    phone = "+1 555-400-0103",
                    email = "liam.oconnor@campuspulse.edu",
                    parentName = "Claire O'Connor",
                    parentPhone = "+1 555-700-0103",
                    parentOccupation = "Pediatrician",
                    admissionDate = "2024-04-05",
                    previousHistory = "2025-2026: Class 9 A (86.5%, Promoted)"
                ),
                StudentEntity(
                    id = "stu_04",
                    admissionNumber = "ADM-2024-104",
                    rollNumber = 1,
                    fullName = "Zara Al-Mansoor",
                    className = "Class 10",
                    section = "B",
                    academicSession = "2026-2027",
                    gender = "Female",
                    dateOfBirth = birthdayOffset(5, 2010),
                    bloodGroup = "AB+",
                    address = "905 Emerald Heights, Metro City",
                    phone = "+1 555-400-0104",
                    email = "zara.almansoor@campuspulse.edu",
                    parentName = "Tariq Al-Mansoor",
                    parentPhone = "+1 555-700-0104",
                    parentOccupation = "Financial Analyst",
                    admissionDate = "2024-04-06"
                ),
                StudentEntity(
                    id = "stu_05",
                    admissionNumber = "ADM-2025-201",
                    rollNumber = 1,
                    fullName = "Noah Brooks",
                    className = "Class 9",
                    section = "A",
                    academicSession = "2026-2027",
                    gender = "Male",
                    dateOfBirth = birthdayOffset(10, 2011),
                    bloodGroup = "O-",
                    address = "64 Willowbrook Lane, Metro City",
                    phone = "+1 555-400-0201",
                    email = "noah.brooks@campuspulse.edu",
                    parentName = "Hannah Brooks",
                    parentPhone = "+1 555-700-0201",
                    parentOccupation = "UX Designer",
                    admissionDate = "2025-04-01"
                ),
                StudentEntity(
                    id = "stu_06",
                    admissionNumber = "ADM-2025-202",
                    rollNumber = 2,
                    fullName = "Ananya Verma",
                    className = "Class 9",
                    section = "A",
                    academicSession = "2026-2027",
                    gender = "Female",
                    dateOfBirth = birthdayOffset(1, 2011),
                    bloodGroup = "B+",
                    address = "19 Lakeview Terrace, Metro City",
                    phone = "+1 555-400-0202",
                    email = "ananya.verma@campuspulse.edu",
                    parentName = "Vikram Verma",
                    parentPhone = "+1 555-700-0202",
                    parentOccupation = "Surgeon",
                    admissionDate = "2025-04-02"
                ),
                StudentEntity(
                    id = "stu_07",
                    admissionNumber = "ADM-2025-203",
                    rollNumber = 3,
                    fullName = "Ethan Rivera",
                    className = "Class 9",
                    section = "B",
                    academicSession = "2026-2027",
                    gender = "Male",
                    dateOfBirth = birthdayOffset(14, 2011),
                    bloodGroup = "A-",
                    address = "402 Summit Drive, Metro City",
                    phone = "+1 555-400-0203",
                    email = "ethan.rivera@campuspulse.edu",
                    parentName = "Carlos Rivera",
                    parentPhone = "+1 555-700-0203",
                    parentOccupation = "Operations Director",
                    admissionDate = "2025-04-04"
                ),
                StudentEntity(
                    id = "stu_08",
                    admissionNumber = "ADM-2026-301",
                    rollNumber = 1,
                    fullName = "Sophia Patel",
                    className = "Class 8",
                    section = "A",
                    academicSession = "2026-2027",
                    gender = "Female",
                    dateOfBirth = birthdayOffset(3, 2012),
                    bloodGroup = "O+",
                    address = "55 Grand Park, Metro City",
                    phone = "+1 555-400-0301",
                    email = "sophia.patel@campuspulse.edu",
                    parentName = "Neha Patel",
                    parentPhone = "+1 555-700-0301",
                    parentOccupation = "Pharmacist",
                    admissionDate = "2026-04-01"
                ),
                StudentEntity(
                    id = "stu_09",
                    admissionNumber = "ADM-2026-302",
                    rollNumber = 2,
                    fullName = "Lucas Meyer",
                    className = "Class 8",
                    section = "A",
                    academicSession = "2026-2027",
                    gender = "Male",
                    dateOfBirth = birthdayOffset(25, 2012),
                    bloodGroup = "A+",
                    address = "122 Forest Ave, Metro City",
                    phone = "+1 555-400-0302",
                    email = "lucas.meyer@campuspulse.edu",
                    parentName = "Jonas Meyer",
                    parentPhone = "+1 555-700-0302",
                    parentOccupation = "Architect",
                    admissionDate = "2026-04-02",
                    isActive = false
                ),
                StudentEntity(
                    id = "stu_10",
                    admissionNumber = "ADM-2022-018",
                    rollNumber = 12,
                    fullName = "Elena Rostova",
                    className = "Graduated",
                    section = "A",
                    academicSession = "2025-2026",
                    gender = "Female",
                    dateOfBirth = birthdayOffset(0, 2008),
                    bloodGroup = "B+",
                    address = "810 Royal Oaks, Metro City",
                    phone = "+1 555-400-0901",
                    email = "elena.rostova@alumni.campuspulse.edu",
                    parentName = "Sergei Rostov",
                    parentPhone = "+1 555-700-0901",
                    parentOccupation = "Professor",
                    admissionDate = "2022-04-01",
                    isActive = false,
                    isGraduated = true,
                    graduationYear = "2026",
                    previousHistory = "2025-2026: Class 10 A (96.2%, Valedictorian)"
                ),
                StudentEntity(
                    id = "stu_11",
                    admissionNumber = "ADM-2021-009",
                    rollNumber = 5,
                    fullName = "Daniel Kim",
                    className = "Graduated",
                    section = "B",
                    academicSession = "2024-2025",
                    gender = "Male",
                    dateOfBirth = birthdayOffset(6, 2007),
                    bloodGroup = "O+",
                    address = "47 Meadow Lane, Metro City",
                    phone = "+1 555-400-0902",
                    email = "daniel.kim@alumni.campuspulse.edu",
                    parentName = "Minjun Kim",
                    parentPhone = "+1 555-700-0902",
                    parentOccupation = "Biotech Researcher",
                    admissionDate = "2021-04-01",
                    isActive = false,
                    isGraduated = true,
                    graduationYear = "2025",
                    previousHistory = "2024-2025: Class 10 B (91.0%, Graduated)"
                )
            )
        )

        // Fee Types
        dao.upsertFeeTypes(
            listOf(
                FeeTypeEntity("ft_tuition", "Monthly Tuition Fee", "Tuition", 450.0, "Monthly", "All"),
                FeeTypeEntity("ft_annual", "Annual Development Fee", "Annual", 1200.0, "Yearly", "All"),
                FeeTypeEntity("ft_exam", "Examination Fee", "Examination", 150.0, "Per Exam", "All"),
                FeeTypeEntity("ft_transport", "Campus Shuttle Transport", "Transport", 180.0, "Monthly", "All"),
                FeeTypeEntity("ft_admission", "New Admission Registration", "Admission", 850.0, "One-Time", "All")
            )
        )

        // Fee Payments
        dao.insertFeePayments(
            listOf(
                FeePaymentEntity("fp_01", "RCP-2026-1001", "stu_01", "Aarav Sharma", "Class 10", "ft_tuition", "Monthly Tuition Fee", 450.0, 0.0, 450.0, 0.0, "UPI", today, "2026-2027", "Term 2 tuition cleared", "Dr. Evelyn Vance", now - 3600_000L),
                FeePaymentEntity("fp_02", "RCP-2026-1002", "stu_02", "Maya Lin", "Class 10", "ft_tuition", "Monthly Tuition Fee", 450.0, 50.0, 400.0, 0.0, "Bank Transfer", today, "2026-2027", "Merit scholarship discount applied", "Dr. Evelyn Vance", now - 7200_000L),
                FeePaymentEntity("fp_03", "RCP-2026-1003", "stu_01", "Aarav Sharma", "Class 10", "ft_exam", "Examination Fee", 150.0, 0.0, 100.0, 50.0, "Cash", yesterday, "2026-2027", "Partial payment - balance $50 due", "Sarah Jenkins", now - 86400_000L),
                FeePaymentEntity("fp_04", "RCP-2026-1004", "stu_03", "Liam O'Connor", "Class 10", "ft_annual", "Annual Development Fee", 1200.0, 0.0, 900.0, 300.0, "Online Card", twoDaysAgo, "2026-2027", "Installment 1 of 2", "Dr. Evelyn Vance", now - 172800_000L),
                FeePaymentEntity("fp_05", "RCP-2026-1005", "stu_05", "Noah Brooks", "Class 9", "ft_tuition", "Monthly Tuition Fee", 450.0, 0.0, 450.0, 0.0, "UPI", dateOffset(-15), "2026-2027", "Paid on time", "Dr. Evelyn Vance", now - 15 * 86400_000L),
                FeePaymentEntity("fp_06", "RCP-2026-1006", "stu_06", "Ananya Verma", "Class 9", "ft_transport", "Campus Shuttle Transport", 180.0, 0.0, 180.0, 0.0, "Cash", dateOffset(-32), "2026-2027", "Route B pass", "Dr. Evelyn Vance", now - 32 * 86400_000L),
                FeePaymentEntity("fp_07", "RCP-2026-1007", "stu_08", "Sophia Patel", "Class 8", "ft_admission", "New Admission Registration", 850.0, 50.0, 650.0, 150.0, "Bank Transfer", dateOffset(-45), "2026-2027", "Sibling discount", "Dr. Evelyn Vance", now - 45 * 86400_000L)
            )
        )

        // Expenses
        dao.upsertExpenses(
            listOf(
                ExpenseEntity("exp_01", "Infrastructure", "Smartboard Lab Calibration", 620.0, today, "Bank Transfer", "Annual AV calibration for Class 10 & 9 labs", null, "Dr. Evelyn Vance", now - 5400_000L),
                ExpenseEntity("exp_02", "Utilities", "Campus Electricity & Fiber", 480.0, yesterday, "Online Card", "Monthly campus power & gigabit internet", null, "Dr. Evelyn Vance", now - 90000_000L),
                ExpenseEntity("exp_03", "Supplies", "Science Lab Reagents & Kits", 340.0, dateOffset(-14), "UPI", "Chemistry & Biology practical glassware", null, "Dr. Evelyn Vance", now - 14 * 86400_000L),
                ExpenseEntity("exp_04", "Events", "Annual STEM Olympiad Prizes", 510.0, dateOffset(-35), "Bank Transfer", "Trophies, certificates, and refreshments", null, "Dr. Evelyn Vance", now - 35 * 86400_000L)
            )
        )

        // Student Attendance (Today & recent days)
        val activeStudents = listOf(
            "stu_01" to ("Aarav Sharma" to ("Class 10" to "A")),
            "stu_02" to ("Maya Lin" to ("Class 10" to "A")),
            "stu_03" to ("Liam O'Connor" to ("Class 10" to "A")),
            "stu_04" to ("Zara Al-Mansoor" to ("Class 10" to "B")),
            "stu_05" to ("Noah Brooks" to ("Class 9" to "A")),
            "stu_06" to ("Ananya Verma" to ("Class 9" to "A")),
            "stu_07" to ("Ethan Rivera" to ("Class 9" to "B")),
            "stu_08" to ("Sophia Patel" to ("Class 8" to "A"))
        )
        val attRecords = mutableListOf<StudentAttendanceEntity>()
        activeStudents.forEachIndexed { idx, (sid, info) ->
            val (name, clsSec) = info
            val statusToday = when (idx) {
                2 -> "LATE"
                6 -> "ABSENT"
                else -> "PRESENT"
            }
            attRecords.add(
                StudentAttendanceEntity(
                    id = "att_${sid}_$today",
                    studentId = sid,
                    studentName = name,
                    className = clsSec.first,
                    section = clsSec.second,
                    date = today,
                    status = statusToday,
                    markedBy = "Sarah Jenkins"
                )
            )
            attRecords.add(
                StudentAttendanceEntity(
                    id = "att_${sid}_$yesterday",
                    studentId = sid,
                    studentName = name,
                    className = clsSec.first,
                    section = clsSec.second,
                    date = yesterday,
                    status = if (idx == 4) "LEAVE" else "PRESENT",
                    markedBy = "Sarah Jenkins"
                )
            )
        }
        dao.upsertStudentAttendance(attRecords)

        // Teacher Attendance
        dao.upsertTeacherAttendances(
            listOf(
                TeacherAttendanceEntity("ta_01_$yesterday", "tch_01", "Sarah Jenkins", yesterday, "08:22", "15:35", false, "Biometric Face Scan", true, null, null, "On time"),
                TeacherAttendanceEntity("ta_02_$yesterday", "tch_02", "Marcus Chen", yesterday, "08:41", "15:30", true, "Biometric Face Scan", true, null, null, "Traffic delay")
            )
        )

        // Holidays
        dao.upsertHolidays(
            listOf(
                HolidayEntity("hol_01", "Winter Founders Day", dateOffset(6), "Annual founder's assembly & cultural showcase holiday.", "Academic"),
                HolidayEntity("hol_02", "Mid-Term Wellness Break", dateOffset(16), "Campus closed for mid-term faculty & student rest.", "Academic"),
                HolidayEntity("hol_03", "National Science Heritage Day", dateOffset(28), "National observance holiday.", "National")
            )
        )

        // Exams, Subjects, Marks
        dao.upsertExams(
            listOf(
                ExamEntity(
                    id = "exm_01",
                    name = "Half Yearly Examination",
                    examType = "Half Yearly",
                    academicSession = "2026-2027",
                    startDate = dateOffset(-10),
                    endDate = dateOffset(-3),
                    classesCsv = "Class 10,Class 9,Class 8",
                    isPublished = true,
                    timetableNotes = "Reporting time 08:45 AM. Bring Admit Card and blue/black ballpoint pen."
                ),
                ExamEntity(
                    id = "exm_02",
                    name = "Second Unit Test",
                    examType = "Second Unit Test",
                    academicSession = "2026-2027",
                    startDate = dateOffset(9),
                    endDate = dateOffset(13),
                    classesCsv = "Class 10,Class 9",
                    isPublished = false,
                    timetableNotes = "45-minute objective + structured assessment."
                )
            )
        )

        dao.upsertExamSubjects(
            listOf(
                ExamSubjectEntity("sub_101", "exm_01", "Class 10", "Mathematics", "tch_01", dateOffset(-10), "09:00 AM", 100, 35),
                ExamSubjectEntity("sub_102", "exm_01", "Class 10", "Physics", "tch_02", dateOffset(-8), "09:00 AM", 100, 35),
                ExamSubjectEntity("sub_103", "exm_01", "Class 10", "Computer Science", "tch_02", dateOffset(-6), "09:00 AM", 100, 35),
                ExamSubjectEntity("sub_104", "exm_01", "Class 10", "Chemistry", "tch_04", dateOffset(-4), "09:00 AM", 100, 35),
                ExamSubjectEntity("sub_105", "exm_01", "Class 9", "Mathematics", "tch_01", dateOffset(-10), "09:00 AM", 100, 35),
                ExamSubjectEntity("sub_106", "exm_01", "Class 9", "English Literature", "tch_03", dateOffset(-7), "09:00 AM", 100, 35),
                ExamSubjectEntity("sub_201", "exm_02", "Class 10", "Mathematics", "tch_01", dateOffset(9), "09:30 AM", 50, 18),
                ExamSubjectEntity("sub_202", "exm_02", "Class 10", "Physics", "tch_02", dateOffset(11), "09:30 AM", 50, 18)
            )
        )

        dao.upsertExamMarks(
            listOf(
                ExamMarkEntity("mk_101_01", "exm_01", "sub_101", "stu_01", "Aarav Sharma", "Class 10", "A", "Mathematics", 94, 100, 35, "Sarah Jenkins"),
                ExamMarkEntity("mk_102_01", "exm_01", "sub_102", "stu_01", "Aarav Sharma", "Class 10", "A", "Physics", 89, 100, 35, "Marcus Chen"),
                ExamMarkEntity("mk_103_01", "exm_01", "sub_103", "stu_01", "Aarav Sharma", "Class 10", "A", "Computer Science", 97, 100, 35, "Marcus Chen"),
                ExamMarkEntity("mk_104_01", "exm_01", "sub_104", "stu_01", "Aarav Sharma", "Class 10", "A", "Chemistry", 88, 100, 35, "David Morales"),
                ExamMarkEntity("mk_101_02", "exm_01", "sub_101", "stu_02", "Maya Lin", "Class 10", "A", "Mathematics", 96, 100, 35, "Sarah Jenkins"),
                ExamMarkEntity("mk_102_02", "exm_01", "sub_102", "stu_02", "Maya Lin", "Class 10", "A", "Physics", 91, 100, 35, "Marcus Chen"),
                ExamMarkEntity("mk_101_03", "exm_01", "sub_101", "stu_03", "Liam O'Connor", "Class 10", "A", "Mathematics", 78, 100, 35, "Sarah Jenkins"),
                ExamMarkEntity("mk_105_05", "exm_01", "sub_105", "stu_05", "Noah Brooks", "Class 9", "A", "Mathematics", 85, 100, 35, "Sarah Jenkins")
            )
        )

        // Messages & Notifications
        dao.insertMessages(
            listOf(
                MessageEntity("msg_01", "Half Yearly Results Published", "Report cards for Class 10, 9 & 8 Half Yearly Examinations are now live for PDF download and parent review.", "Dr. Evelyn Vance", "ADMIN", "ALL", null, null, "Exam_Schedule.pdf", null, now - 3600_000L, false),
                MessageEntity("msg_02", "Class 10 Physics Lab Practical", "Please bring your lab journals and calculators tomorrow at 10:00 AM in Lab 2.", "Marcus Chen", "TEACHER", "CLASS", "Class 10", null, null, null, now - 14400_000L, false),
                MessageEntity("msg_03", "Tuition Fee Reminder", "Kindly clear the remaining balance of $50 for Examination Fee by Friday.", "Accounts Office", "ADMIN", "INDIVIDUAL", "Class 10", "stu_01", null, null, now - 43200_000L, false)
            )
        )

        dao.insertNotifications(
            listOf(
                NotificationEntity("ntf_01", "Half Yearly Marks Published", "Aarav Sharma scored 92.0% (Grade A+) overall.", "Exam", "ALL", null, now - 3600_000L, false),
                NotificationEntity("ntf_02", "Today's Fee Collection", "$850.00 collected across 2 verified receipts today.", "Fee", "ADMIN", null, now - 7200_000L, false),
                NotificationEntity("ntf_03", "Upcoming Holiday: Winter Founders Day", "Campus will remain closed on ${dateOffset(6)}.", "Holiday", "ALL", null, now - 21600_000L, false)
            )
        )

        dao.insertBirthdayCards(
            listOf(
                BirthdayCardEntity(
                    id = "bc_01",
                    recipientId = "stu_01",
                    recipientName = "Aarav Sharma",
                    recipientRole = "Student • Class 10 A",
                    birthDate = birthdayOffset(0, 2010),
                    wishMessage = "Wishing you a brilliant year ahead filled with curiosity, joy, and academic excellence!",
                    templateStyle = "ROYAL_CELEBRATION",
                    createdBy = "Dr. Evelyn Vance",
                    sentAt = now - 1800_000L
                )
            )
        )

        dao.insertAuditLogs(
            listOf(
                AuditLogEntity("aud_01", "Dr. Evelyn Vance", "ADMIN", "Published Results", "Half Yearly Examination results published for Class 10, 9 & 8", now - 3600_000L),
                AuditLogEntity("aud_02", "Dr. Evelyn Vance", "ADMIN", "Fee Collected", "Collected $450.00 from Aarav Sharma (RCP-2026-1001)", now - 5400_000L),
                AuditLogEntity("aud_03", "Sarah Jenkins", "TEACHER", "Attendance Saved", "Marked Class 10 A attendance for $today", now - 10800_000L)
            )
        )
    }
}
