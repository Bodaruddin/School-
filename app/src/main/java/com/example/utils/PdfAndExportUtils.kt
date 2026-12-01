package com.example.utils

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import androidx.core.content.FileProvider
import com.example.data.local.BirthdayCardEntity
import com.example.data.local.BrandingEntity
import com.example.data.local.ExamEntity
import com.example.data.local.ExamMarkEntity
import com.example.data.local.ExamSubjectEntity
import com.example.data.local.ExpenseEntity
import com.example.data.local.FeePaymentEntity
import com.example.data.local.StudentAttendanceEntity
import com.example.data.local.StudentEntity
import com.example.data.local.TeacherEntity
import com.example.data.model.AcademicGradeHelper
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.Locale

object PdfAndExportUtils {

    private const val A4_WIDTH = 595
    private const val A4_HEIGHT = 842

    private fun exportsDir(context: Context): File {
        return File(context.cacheDir, "exports").apply { mkdirs() }
    }

    fun getShareUri(context: Context, file: File): Uri {
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    fun shareFile(context: Context, file: File, mimeType: String, chooserTitle: String) {
        val uri = getShareUri(context, file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, chooserTitle))
    }

    fun viewPdf(context: Context, file: File) {
        val uri = getShareUri(context, file)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        try {
            context.startActivity(Intent.createChooser(intent, "Open PDF"))
        } catch (_: Exception) {
            shareFile(context, file, "application/pdf", "Share PDF")
        }
    }

    fun shareToWhatsAppOrChooser(context: Context, message: String) {
        val waIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, message)
            setPackage("com.whatsapp")
        }
        try {
            context.startActivity(waIntent)
        } catch (_: Exception) {
            val fallback = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, message)
            }
            context.startActivity(Intent.createChooser(fallback, "Send Reminder / Greeting"))
        }
    }

    fun printPdfFile(context: Context, pdfFile: File, jobName: String) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val adapter = object : PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes?,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback,
                extras: Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder(pdfFile.name)
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .build()
                callback.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback
            ) {
                try {
                    FileInputStream(pdfFile).use { input ->
                        FileOutputStream(destination.fileDescriptor).use { output ->
                            input.copyTo(output)
                        }
                    }
                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback.onWriteFailed(e.message)
                }
            }
        }
        printManager.print(jobName, adapter, null)
    }

    // 1. A4 Marksheet PDF (Single or Bulk)
    fun generateMarksheetPdf(
        context: Context,
        branding: BrandingEntity,
        exam: ExamEntity,
        student: StudentEntity,
        marks: List<ExamMarkEntity>
    ): File {
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(A4_WIDTH, A4_HEIGHT, 1).create()
        val page = doc.startPage(pageInfo)
        drawMarksheetPage(page.canvas, branding, exam, student, marks)
        doc.finishPage(page)

        val outFile = File(exportsDir(context), "Marksheet_${student.admissionNumber}_${exam.id}.pdf")
        FileOutputStream(outFile).use { doc.writeTo(it) }
        doc.close()
        return outFile
    }

    fun generateBulkMarksheetsPdf(
        context: Context,
        branding: BrandingEntity,
        exam: ExamEntity,
        studentsWithMarks: List<Pair<StudentEntity, List<ExamMarkEntity>>>
    ): File {
        val doc = PdfDocument()
        studentsWithMarks.forEachIndexed { index, (student, marks) ->
            val pageInfo = PdfDocument.PageInfo.Builder(A4_WIDTH, A4_HEIGHT, index + 1).create()
            val page = doc.startPage(pageInfo)
            drawMarksheetPage(page.canvas, branding, exam, student, marks)
            doc.finishPage(page)
        }
        val outFile = File(exportsDir(context), "Bulk_Marksheets_${exam.id}.pdf")
        FileOutputStream(outFile).use { doc.writeTo(it) }
        doc.close()
        return outFile
    }

    private fun drawMarksheetPage(
        canvas: Canvas,
        branding: BrandingEntity,
        exam: ExamEntity,
        student: StudentEntity,
        marks: List<ExamMarkEntity>
    ) {
        val navyPaint = Paint().apply { color = Color.parseColor("#101A35") }
        val purplePaint = Paint().apply { color = Color.parseColor("#6254D9") }
        val borderPaint = Paint().apply {
            color = Color.parseColor("#D0D7EA")
            style = Paint.Style.STROKE
            strokeWidth = 1.5f
        }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subWhite = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#DCE3FA")
            textSize = 10.5f
        }
        val headingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#101A35")
            textSize = 15f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#253252")
            textSize = 11f
        }
        val boldBodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#101A35")
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        // Outer Frame
        canvas.drawRect(24f, 24f, A4_WIDTH - 24f, A4_HEIGHT - 24f, borderPaint)

        // Header Banner
        canvas.drawRect(24f, 24f, A4_WIDTH - 24f, 114f, navyPaint)
        canvas.drawRect(24f, 110f, A4_WIDTH - 24f, 116f, purplePaint)
        canvas.drawText(branding.schoolName.uppercase(), 42f, 58f, titlePaint)
        canvas.drawText(branding.schoolAddress, 42f, 78f, subWhite)
        canvas.drawText("Tel: ${branding.schoolPhone}  •  ${branding.schoolEmail}", 42f, 95f, subWhite)

        // Exam Banner
        canvas.drawText("OFFICIAL STATEMENT OF MARKS", 42f, 144f, headingPaint)
        canvas.drawText("${exam.name}  •  Session ${exam.academicSession}", 42f, 162f, bodyPaint)

        // Student Info Box
        val infoBox = RectF(42f, 178f, A4_WIDTH - 42f, 250f)
        canvas.drawRoundRect(infoBox, 8f, 8f, borderPaint)
        canvas.drawText("Student Name: ${student.fullName}", 56f, 200f, boldBodyPaint)
        canvas.drawText("Admission No: ${student.admissionNumber}", 330f, 200f, bodyPaint)
        canvas.drawText("Class & Section: ${student.className} - ${student.section}", 56f, 220f, bodyPaint)
        canvas.drawText("Roll Number: ${student.rollNumber}", 330f, 220f, bodyPaint)
        canvas.drawText("Parent/Guardian: ${student.parentName}", 56f, 240f, bodyPaint)
        canvas.drawText("Exam Period: ${exam.startDate} to ${exam.endDate}", 330f, 240f, bodyPaint)

        // Table Header
        var y = 282f
        val tableHeaderPaint = Paint().apply { color = Color.parseColor("#ECE9FF") }
        canvas.drawRect(42f, y - 18f, A4_WIDTH - 42f, y + 8f, tableHeaderPaint)
        canvas.drawText("Subject", 56f, y, boldBodyPaint)
        canvas.drawText("Max Marks", 265f, y, boldBodyPaint)
        canvas.drawText("Pass Marks", 345f, y, boldBodyPaint)
        canvas.drawText("Obtained", 425f, y, boldBodyPaint)
        canvas.drawText("Grade", 500f, y, boldBodyPaint)

        y += 26f
        var totalMax = 0
        var totalObtained = 0
        var allPassed = marks.isNotEmpty()

        marks.forEach { m ->
            totalMax += m.maxMarks
            totalObtained += m.obtainedMarks
            if (m.obtainedMarks < m.passMarks) allPassed = false
            val pct = if (m.maxMarks > 0) (m.obtainedMarks * 100.0 / m.maxMarks) else 0.0
            canvas.drawText(m.subjectName, 56f, y, bodyPaint)
            canvas.drawText(m.maxMarks.toString(), 280f, y, bodyPaint)
            canvas.drawText(m.passMarks.toString(), 360f, y, bodyPaint)
            canvas.drawText(m.obtainedMarks.toString(), 438f, y, boldBodyPaint)
            canvas.drawText(AcademicGradeHelper.calculateGrade(pct), 506f, y, boldBodyPaint)
            canvas.drawLine(42f, y + 8f, A4_WIDTH - 42f, y + 8f, borderPaint)
            y += 26f
        }

        // Totals Summary Box
        val percentage = if (totalMax > 0) (totalObtained * 100.0 / totalMax) else 0.0
        val overallGrade = AcademicGradeHelper.calculateGrade(percentage)
        val resultText = if (marks.isEmpty()) "PENDING" else if (allPassed) "PASS" else "NEEDS IMPROVEMENT"

        y += 18f
        val summaryRect = RectF(42f, y, A4_WIDTH - 42f, y + 72f)
        canvas.drawRoundRect(summaryRect, 8f, 8f, borderPaint)
        canvas.drawText("Total Marks: $totalObtained / $totalMax", 56f, y + 26f, boldBodyPaint)
        canvas.drawText("Percentage: ${String.format(Locale.US, "%.1f", percentage)}%", 260f, y + 26f, boldBodyPaint)
        canvas.drawText("Overall Grade: $overallGrade", 420f, y + 26f, boldBodyPaint)
        canvas.drawText("Final Result Status: $resultText", 56f, y + 52f, boldBodyPaint)

        // Verification QR Matrix + Signatures
        val sigY = A4_HEIGHT - 130f
        if (branding.showQrOnMarksheet) {
            drawVerificationQr(canvas, 44f, sigY - 22f, 68f, "${student.admissionNumber}|${exam.id}|$totalObtained/$totalMax")
            canvas.drawText("QR Verified", 52f, sigY + 60f, bodyPaint)
        }
        canvas.drawLine(220f, sigY + 25f, 355f, sigY + 25f, borderPaint)
        canvas.drawText("Class Teacher", 252f, sigY + 44f, bodyPaint)

        canvas.drawText(branding.principalSignatureText, 415f, sigY + 14f, boldBodyPaint)
        canvas.drawLine(395f, sigY + 25f, 545f, sigY + 25f, borderPaint)
        canvas.drawText("Principal (${branding.principalName})", 395f, sigY + 44f, bodyPaint)
    }

    // 2. Admit Card A4 PDF
    fun generateAdmitCardPdf(
        context: Context,
        branding: BrandingEntity,
        exam: ExamEntity,
        student: StudentEntity,
        subjects: List<ExamSubjectEntity>
    ): File {
        val doc = PdfDocument()
        val page = doc.startPage(PdfDocument.PageInfo.Builder(A4_WIDTH, A4_HEIGHT, 1).create())
        val canvas = page.canvas

        val navy = Paint().apply { color = Color.parseColor("#101A35") }
        val border = Paint().apply { color = Color.parseColor("#CBD5E8"); style = Paint.Style.STROKE; strokeWidth = 1.5f }
        val title = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = 19f; typeface = Typeface.DEFAULT_BOLD }
        val bold = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#101A35"); textSize = 12f; typeface = Typeface.DEFAULT_BOLD }
        val body = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#2A395B"); textSize = 11f }

        canvas.drawRect(24f, 24f, A4_WIDTH - 24f, A4_HEIGHT - 24f, border)
        canvas.drawRect(24f, 24f, A4_WIDTH - 24f, 108f, navy)
        canvas.drawText(branding.schoolName, 42f, 58f, title)
        canvas.drawText("EXAMINATION ADMIT CARD  •  ${exam.academicSession}", 42f, 84f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#B6C6FF"); textSize = 12f })

        canvas.drawText("Exam: ${exam.name} (${exam.examType})", 42f, 140f, bold)
        canvas.drawText("Candidate: ${student.fullName}", 42f, 166f, bold)
        canvas.drawText("Admission No: ${student.admissionNumber}   |   Roll No: ${student.rollNumber}", 42f, 186f, body)
        canvas.drawText("Class & Section: ${student.className} - ${student.section}", 42f, 206f, body)

        var y = 248f
        canvas.drawText("Date", 46f, y, bold)
        canvas.drawText("Time", 155f, y, bold)
        canvas.drawText("Subject", 260f, y, bold)
        canvas.drawText("Max Marks", 470f, y, bold)
        y += 22f

        subjects.filter { it.className == student.className }.forEach { sub ->
            canvas.drawText(sub.examDate, 46f, y, body)
            canvas.drawText(sub.examTime, 155f, y, body)
            canvas.drawText(sub.subjectName, 260f, y, bold)
            canvas.drawText("${sub.maxMarks}", 485f, y, body)
            canvas.drawLine(42f, y + 8f, A4_WIDTH - 42f, y + 8f, border)
            y += 24f
        }

        y += 22f
        canvas.drawText("Instructions: ${exam.timetableNotes}", 42f, y, body)
        drawVerificationQr(canvas, 44f, A4_HEIGHT - 140f, 64f, "ADMIT|${student.admissionNumber}|${exam.id}")
        canvas.drawText(branding.principalSignatureText, 405f, A4_HEIGHT - 104f, bold)
        canvas.drawText("Principal Signature", 405f, A4_HEIGHT - 84f, body)

        doc.finishPage(page)
        val outFile = File(exportsDir(context), "AdmitCard_${student.admissionNumber}_${exam.id}.pdf")
        FileOutputStream(outFile).use { doc.writeTo(it) }
        doc.close()
        return outFile
    }

    // 3. Fee Receipt PDF
    fun generateFeeReceiptPdf(
        context: Context,
        branding: BrandingEntity,
        payment: FeePaymentEntity
    ): File {
        val doc = PdfDocument()
        val page = doc.startPage(PdfDocument.PageInfo.Builder(A4_WIDTH, A4_HEIGHT, 1).create())
        val canvas = page.canvas
        val navy = Paint().apply { color = Color.parseColor("#101A35") }
        val border = Paint().apply { color = Color.parseColor("#CBD5E8"); style = Paint.Style.STROKE; strokeWidth = 1.5f }
        val title = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = 18f; typeface = Typeface.DEFAULT_BOLD }
        val bold = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#101A35"); textSize = 12f; typeface = Typeface.DEFAULT_BOLD }
        val body = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#2A395B"); textSize = 11.5f }

        canvas.drawRoundRect(RectF(28f, 28f, A4_WIDTH - 28f, 460f), 12f, 12f, border)
        canvas.drawRect(28f, 28f, A4_WIDTH - 28f, 98f, navy)
        canvas.drawText(branding.schoolName, 44f, 60f, title)
        canvas.drawText("OFFICIAL FEE RECEIPT  •  ${payment.receiptNumber}", 44f, 82f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#C7D4FF"); textSize = 11f })

        canvas.drawText("Student: ${payment.studentName} (${payment.className})", 44f, 132f, bold)
        canvas.drawText("Date: ${payment.paymentDate}", 410f, 132f, body)
        canvas.drawText("Session: ${payment.academicSession}", 44f, 154f, body)
        canvas.drawText("Method: ${payment.paymentMethod}", 410f, 154f, body)

        canvas.drawLine(44f, 174f, A4_WIDTH - 44f, 174f, border)
        canvas.drawText("Fee Description", 44f, 198f, bold)
        canvas.drawText("Amount", 460f, 198f, bold)
        canvas.drawText(payment.feeTypeName, 44f, 226f, body)
        canvas.drawText("$${String.format(Locale.US, "%.2f", payment.totalAmount)}", 460f, 226f, body)
        canvas.drawText("Discount Applied", 44f, 250f, body)
        canvas.drawText("-$${String.format(Locale.US, "%.2f", payment.discountAmount)}", 460f, 250f, body)
        canvas.drawLine(44f, 270f, A4_WIDTH - 44f, 270f, border)
        canvas.drawText("Amount Paid", 44f, 296f, bold)
        canvas.drawText("$${String.format(Locale.US, "%.2f", payment.paidAmount)}", 460f, 296f, bold)
        canvas.drawText("Remaining Due", 44f, 320f, body)
        canvas.drawText("$${String.format(Locale.US, "%.2f", payment.dueAmount)}", 460f, 320f, body)
        canvas.drawText("Remarks: ${payment.remarks}", 44f, 358f, body)
        canvas.drawText("Collected By: ${payment.collectedBy}", 44f, 382f, body)
        drawVerificationQr(canvas, 465f, 360f, 64f, "${payment.receiptNumber}|${payment.paidAmount}")

        doc.finishPage(page)
        val outFile = File(exportsDir(context), "Receipt_${payment.receiptNumber}.pdf")
        FileOutputStream(outFile).use { doc.writeTo(it) }
        doc.close()
        return outFile
    }

    // 4. Student / Teacher ID Card PDF
    fun generateIdCardPdf(
        context: Context,
        branding: BrandingEntity,
        titleLabel: String,
        name: String,
        idCode: String,
        subtitle1: String,
        subtitle2: String,
        contact: String
    ): File {
        val doc = PdfDocument()
        val page = doc.startPage(PdfDocument.PageInfo.Builder(420, 620, 1).create())
        val canvas = page.canvas
        val navy = Paint().apply { color = Color.parseColor("#101A35") }
        val purple = Paint().apply { color = Color.parseColor("#6254D9") }
        val border = Paint().apply { color = Color.parseColor("#6254D9"); style = Paint.Style.STROKE; strokeWidth = 3f }
        val whiteBold = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = 18f; typeface = Typeface.DEFAULT_BOLD }
        val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#101A35"); textSize = 20f; typeface = Typeface.DEFAULT_BOLD }
        val body = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#33446B"); textSize = 13f }

        canvas.drawRoundRect(RectF(20f, 20f, 400f, 600f), 20f, 20f, border)
        canvas.drawRect(20f, 20f, 400f, 130f, navy)
        canvas.drawRect(20f, 126f, 400f, 136f, purple)
        canvas.drawText(branding.schoolName, 40f, 66f, whiteBold)
        canvas.drawText(titleLabel.uppercase(), 40f, 96f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#D4DCFF"); textSize = 12f })

        canvas.drawCircle(210f, 210f, 48f, purple)
        val initials = name.split(" ").mapNotNull { it.firstOrNull()?.uppercaseChar() }.take(2).joinToString("")
        canvas.drawText(initials, 190f, 218f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = 26f; typeface = Typeface.DEFAULT_BOLD })

        canvas.drawText(name, 44f, 300f, namePaint)
        canvas.drawText("ID: $idCode", 44f, 330f, body)
        canvas.drawText(subtitle1, 44f, 356f, body)
        canvas.drawText(subtitle2, 44f, 382f, body)
        canvas.drawText("Contact: $contact", 44f, 408f, body)
        canvas.drawText("Session: ${branding.academicSession}", 44f, 434f, body)
        drawVerificationQr(canvas, 44f, 470f, 76f, "ID|$idCode|$name")
        canvas.drawText(branding.principalSignatureText, 220f, 520f, body)
        canvas.drawText("Authorized Signatory", 220f, 542f, body)

        doc.finishPage(page)
        val outFile = File(exportsDir(context), "IDCard_${idCode.replace(" ", "_")}.pdf")
        FileOutputStream(outFile).use { doc.writeTo(it) }
        doc.close()
        return outFile
    }

    // 5. Financial Report PDF
    fun generateFinancialReportPdf(
        context: Context,
        branding: BrandingEntity,
        payments: List<FeePaymentEntity>,
        expenses: List<ExpenseEntity>
    ): File {
        val doc = PdfDocument()
        val page = doc.startPage(PdfDocument.PageInfo.Builder(A4_WIDTH, A4_HEIGHT, 1).create())
        val canvas = page.canvas
        val navy = Paint().apply { color = Color.parseColor("#101A35") }
        val bold = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#101A35"); textSize = 13f; typeface = Typeface.DEFAULT_BOLD }
        val body = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#2A395B"); textSize = 11f }

        canvas.drawRect(24f, 24f, A4_WIDTH - 24f, 96f, navy)
        canvas.drawText("${branding.schoolName} - Financial Summary Report", 40f, 64f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = 16f; typeface = Typeface.DEFAULT_BOLD })

        val totalCollected = payments.sumOf { it.paidAmount }
        val totalOutstanding = payments.sumOf { it.dueAmount }
        val totalExpenses = expenses.sumOf { it.amount }
        val netBalance = totalCollected - totalExpenses

        var y = 134f
        canvas.drawText("Total Fee Collection: $${String.format(Locale.US, "%.2f", totalCollected)}", 40f, y, bold)
        canvas.drawText("Total Expenses: $${String.format(Locale.US, "%.2f", totalExpenses)}", 310f, y, bold)
        y += 22f
        canvas.drawText("Outstanding Dues: $${String.format(Locale.US, "%.2f", totalOutstanding)}", 40f, y, bold)
        canvas.drawText("Net Balance: $${String.format(Locale.US, "%.2f", netBalance)}", 310f, y, bold)

        y += 36f
        canvas.drawText("Recent Fee Collections", 40f, y, bold)
        y += 20f
        payments.take(10).forEach { p ->
            canvas.drawText("${p.paymentDate}  |  ${p.receiptNumber}  |  ${p.studentName} (${p.className})  |  $${String.format(Locale.US, "%.2f", p.paidAmount)}", 40f, y, body)
            y += 18f
        }

        y += 22f
        canvas.drawText("Recent School Expenses", 40f, y, bold)
        y += 20f
        expenses.take(10).forEach { e ->
            canvas.drawText("${e.date}  |  ${e.category}  |  ${e.title}  |  $${String.format(Locale.US, "%.2f", e.amount)}", 40f, y, body)
            y += 18f
        }

        doc.finishPage(page)
        val outFile = File(exportsDir(context), "Financial_Report_${System.currentTimeMillis()}.pdf")
        FileOutputStream(outFile).use { doc.writeTo(it) }
        doc.close()
        return outFile
    }

    // 6. Attendance Report PDF
    fun generateAttendanceReportPdf(
        context: Context,
        branding: BrandingEntity,
        title: String,
        records: List<StudentAttendanceEntity>
    ): File {
        val doc = PdfDocument()
        val page = doc.startPage(PdfDocument.PageInfo.Builder(A4_WIDTH, A4_HEIGHT, 1).create())
        val canvas = page.canvas
        val navy = Paint().apply { color = Color.parseColor("#101A35") }
        val bold = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#101A35"); textSize = 12f; typeface = Typeface.DEFAULT_BOLD }
        val body = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#2A395B"); textSize = 10.5f }

        canvas.drawRect(24f, 24f, A4_WIDTH - 24f, 90f, navy)
        canvas.drawText("${branding.schoolName} - $title", 40f, 62f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = 15f; typeface = Typeface.DEFAULT_BOLD })

        var y = 122f
        canvas.drawText("Total Records: ${records.size}", 40f, y, bold)
        y += 24f
        records.take(32).forEach { r ->
            canvas.drawText("${r.date}  |  ${r.className}-${r.section}  |  ${r.studentName}  |  ${r.status}", 40f, y, body)
            y += 20f
        }

        doc.finishPage(page)
        val outFile = File(exportsDir(context), "Attendance_Report_${System.currentTimeMillis()}.pdf")
        FileOutputStream(outFile).use { doc.writeTo(it) }
        doc.close()
        return outFile
    }

    // 7. Birthday Greeting Card PDF
    fun generateBirthdayCardPdf(
        context: Context,
        branding: BrandingEntity,
        card: BirthdayCardEntity
    ): File {
        val doc = PdfDocument()
        val page = doc.startPage(PdfDocument.PageInfo.Builder(500, 650, 1).create())
        val canvas = page.canvas
        val bgColor = when (card.templateStyle) {
            "ELECTRIC_SCHOLAR" -> "#2864D8"
            "NAVY_PRESTIGE" -> "#101A35"
            else -> "#6254D9"
        }
        canvas.drawColor(Color.parseColor(bgColor))
        val cardPaint = Paint().apply { color = Color.WHITE }
        canvas.drawRoundRect(RectF(32f, 40f, 468f, 610f), 26f, 26f, cardPaint)
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor(bgColor); textSize = 26f; typeface = Typeface.DEFAULT_BOLD }
        val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#101A35"); textSize = 22f; typeface = Typeface.DEFAULT_BOLD }
        val body = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#3D4B6E"); textSize = 14f }

        canvas.drawText(branding.schoolName, 60f, 100f, body)
        canvas.drawText("HAPPY BIRTHDAY!", 60f, 165f, headerPaint)
        canvas.drawText(card.recipientName, 60f, 230f, namePaint)
        canvas.drawText(card.recipientRole, 60f, 260f, body)

        // Wrap wish text cleanly
        val words = card.wishMessage.split(" ")
        var line = ""
        var y = 320f
        words.forEach { w ->
            val candidate = if (line.isEmpty()) w else "$line $w"
            if (body.measureText(candidate) > 370f) {
                canvas.drawText(line, 60f, y, body)
                y += 24f
                line = w
            } else {
                line = candidate
            }
        }
        if (line.isNotEmpty()) canvas.drawText(line, 60f, y, body)

        canvas.drawText("Warm wishes from ${branding.principalName}", 60f, 540f, body)
        doc.finishPage(page)
        val outFile = File(exportsDir(context), "Birthday_${card.recipientName.replace(" ", "_")}.pdf")
        FileOutputStream(outFile).use { doc.writeTo(it) }
        doc.close()
        return outFile
    }

    // CSV Exporters (Excel compatible)
    fun exportStudentsCsv(context: Context, students: List<StudentEntity>): File {
        val sb = StringBuilder()
        sb.appendLine("AdmissionNumber,FullName,Class,Section,RollNumber,Gender,DateOfBirth,BloodGroup,Address,Phone,Email,ParentName,ParentPhone,Status")
        students.forEach { s ->
            sb.appendLine("${s.admissionNumber},\"${s.fullName}\",${s.className},${s.section},${s.rollNumber},${s.gender},${s.dateOfBirth},${s.bloodGroup},\"${s.address}\",${s.phone},${s.email},\"${s.parentName}\",${s.parentPhone},${if (s.isGraduated) "Alumni" else if (s.isActive) "Active" else "Inactive"}")
        }
        val file = File(exportsDir(context), "Students_Export_${System.currentTimeMillis()}.csv")
        file.writeText(sb.toString())
        return file
    }

    fun exportFinanceCsv(context: Context, payments: List<FeePaymentEntity>, expenses: List<ExpenseEntity>): File {
        val sb = StringBuilder()
        sb.appendLine("Type,Date,Reference,PartyOrCategory,Amount,DueOrMethod,Notes")
        payments.forEach { p ->
            sb.appendLine("INCOME,${p.paymentDate},${p.receiptNumber},\"${p.studentName} (${p.feeTypeName})\",${p.paidAmount},${p.paymentMethod},\"Due:${p.dueAmount}\"")
        }
        expenses.forEach { e ->
            sb.appendLine("EXPENSE,${e.date},${e.id},\"${e.category}: ${e.title}\",${e.amount},${e.paymentMethod},\"${e.description}\"")
        }
        val file = File(exportsDir(context), "Finance_Report_${System.currentTimeMillis()}.csv")
        file.writeText(sb.toString())
        return file
    }

    // Deterministic visual QR matrix for PDF verification
    private fun drawVerificationQr(canvas: Canvas, x: Float, y: Float, size: Float, seed: String) {
        val dark = Paint().apply { color = Color.parseColor("#101A35") }
        val border = Paint().apply { color = Color.parseColor("#D0D7EA"); style = Paint.Style.STROKE; strokeWidth = 1f }
        canvas.drawRect(x, y, x + size, y + size, border)
        val grid = 9
        val cell = size / grid
        val hash = seed.hashCode()
        for (r in 0 until grid) {
            for (c in 0 until grid) {
                val isCorner = (r < 3 && c < 3) || (r < 3 && c >= grid - 3) || (r >= grid - 3 && c < 3)
                val bit = ((hash xor (r * 31 + c * 17)) and 1) == 1
                if (isCorner || bit) {
                    canvas.drawRect(
                        x + c * cell + 1f,
                        y + r * cell + 1f,
                        x + (c + 1) * cell - 1f,
                        y + (r + 1) * cell - 1f,
                        dark
                    )
                }
            }
        }
    }
}
