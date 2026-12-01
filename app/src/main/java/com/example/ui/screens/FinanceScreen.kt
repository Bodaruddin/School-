package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.ExpenseEntity
import com.example.data.local.FeePaymentEntity
import com.example.data.local.FeeTypeEntity
import com.example.data.local.StudentEntity
import com.example.data.model.PaymentMethod
import com.example.data.model.UserRole
import com.example.data.repository.SchoolRepository
import com.example.ui.components.CampusCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FinanceBarChartCard
import com.example.ui.components.PdfReadyDialog
import com.example.ui.components.StatKpiCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.LocalCampusColors
import com.example.ui.theme.PrimaryPurple
import com.example.ui.theme.SecondaryBlue
import com.example.ui.viewmodel.SchoolAppState
import com.example.utils.PdfAndExportUtils
import java.io.File
import java.util.Locale

@Composable
fun FinanceManagementScreen(
    state: SchoolAppState,
    initialTab: Int = 0,
    onCollectFee: (StudentEntity, FeeTypeEntity, Double, Double, Double, String, String, (FeePaymentEntity) -> Unit) -> Unit,
    onSaveFeeType: (FeeTypeEntity) -> Unit,
    onSaveExpense: (ExpenseEntity) -> Unit,
    onDeleteExpense: (ExpenseEntity) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val campus = LocalCampusColors.current
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) } // 0 Collect, 1 Fee Types, 2 Expenses, 3 Reports
    var generatedPdf by remember { mutableStateOf<Pair<String, File>?>(null) }

    val totalCollected = remember(state.feePayments) { state.feePayments.sumOf { it.paidAmount } }
    val today = remember { SchoolRepository.todayDate() }
    val todaysCollected = remember(state.feePayments, today) { state.feePayments.filter { it.paymentDate == today }.sumOf { it.paidAmount } }
    val totalOutstanding = remember(state.feePayments) { state.feePayments.sumOf { it.dueAmount } }
    val totalExpenses = remember(state.expenses) { state.expenses.sumOf { it.amount } }
    val netBalance = totalCollected - totalExpenses

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            listOf("Collect", "Types", "Expenses", "Reports").forEachIndexed { idx, title ->
                Tab(selected = selectedTab == idx, onClick = { selectedTab = idx }, text = { Text(title) })
            }
        }

        when (selectedTab) {
            0 -> CollectFeeTab(
                state = state,
                totalCollected = totalCollected,
                todaysCollected = todaysCollected,
                totalOutstanding = totalOutstanding,
                onCollectFee = { stu, ft, total, disc, paid, method, remarks ->
                    onCollectFee(stu, ft, total, disc, paid, method, remarks) { payment ->
                        val file = PdfAndExportUtils.generateFeeReceiptPdf(context, state.branding, payment)
                        generatedPdf = "Receipt ${payment.receiptNumber}" to file
                    }
                },
                onOpenReceipt = { payment ->
                    val file = PdfAndExportUtils.generateFeeReceiptPdf(context, state.branding, payment)
                    generatedPdf = "Receipt ${payment.receiptNumber}" to file
                }
            )
            1 -> FeeTypesTab(
                state = state,
                onSaveFeeType = onSaveFeeType
            )
            2 -> ExpensesTab(
                state = state,
                totalExpenses = totalExpenses,
                onSaveExpense = onSaveExpense,
                onDeleteExpense = onDeleteExpense
            )
            3 -> FinancialReportsTab(
                state = state,
                totalCollected = totalCollected,
                totalExpenses = totalExpenses,
                totalOutstanding = totalOutstanding,
                netBalance = netBalance,
                onPdfGenerated = { title, file -> generatedPdf = title to file },
                onShowMessage = onShowMessage
            )
        }
    }

    generatedPdf?.let { (title, file) ->
        PdfReadyDialog(title = title, file = file, onDismiss = { generatedPdf = null })
    }
}

@Composable
private fun CollectFeeTab(
    state: SchoolAppState,
    totalCollected: Double,
    todaysCollected: Double,
    totalOutstanding: Double,
    onCollectFee: (StudentEntity, FeeTypeEntity, Double, Double, Double, String, String) -> Unit,
    onOpenReceipt: (FeePaymentEntity) -> Unit
) {
    val context = LocalContext.current
    val campus = LocalCampusColors.current
    val activeStudents = remember(state.students) { state.students.filter { it.isActive && !it.isGraduated } }
    var searchQuery by remember { mutableStateOf("") }
    val matchingStudents = remember(activeStudents, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) activeStudents else activeStudents.filter {
            it.fullName.lowercase().contains(q) || it.admissionNumber.lowercase().contains(q) || it.className.lowercase().contains(q)
        }
    }
    var selectedStudent by remember(matchingStudents) { mutableStateOf(matchingStudents.firstOrNull()) }
    var selectedFeeType by remember(state.feeTypes) { mutableStateOf(state.feeTypes.firstOrNull()) }
    var amountText by remember(selectedFeeType) { mutableStateOf(selectedFeeType?.defaultAmount?.toInt()?.toString() ?: "450") }
    var discountText by remember { mutableStateOf("0") }
    var paidText by remember(selectedFeeType) { mutableStateOf(selectedFeeType?.defaultAmount?.toInt()?.toString() ?: "450") }
    var selectedMethod by remember { mutableStateOf(PaymentMethod.UPI.label) }
    var remarks by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatKpiCard(
                    title = "Total Collection",
                    value = "$${String.format(Locale.US, "%.0f", totalCollected)}",
                    subtitle = "Today $${String.format(Locale.US, "%.0f", todaysCollected)}",
                    icon = Icons.Filled.AttachMoney,
                    gradientColors = listOf(campus.success, Color(0xFF14855B)),
                    modifier = Modifier.weight(1f)
                )
                StatKpiCard(
                    title = "Outstanding Dues",
                    value = "$${String.format(Locale.US, "%.0f", totalOutstanding)}",
                    subtitle = "Pending balances",
                    icon = Icons.Filled.Receipt,
                    gradientColors = listOf(campus.warning, Color(0xFFD9831A)),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            CampusCard {
                Text("Collect Fee Payment", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Search Student or Class") },
                    leadingIcon = { Icon(Icons.Filled.Search, null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(matchingStudents) { stu ->
                        FilterChip(
                            selected = selectedStudent?.id == stu.id,
                            onClick = { selectedStudent = stu },
                            label = { Text("${stu.fullName} (${stu.className})") }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("Fee Type", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(state.feeTypes) { ft ->
                        FilterChip(
                            selected = selectedFeeType?.id == ft.id,
                            onClick = {
                                selectedFeeType = ft
                                amountText = ft.defaultAmount.toInt().toString()
                                paidText = ft.defaultAmount.toInt().toString()
                            },
                            label = { Text("${ft.name} ($${ft.defaultAmount.toInt()})") }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it },
                        label = { Text("Total ($)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = discountText,
                        onValueChange = { discountText = it },
                        label = { Text("Discount ($)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = paidText,
                        onValueChange = { paidText = it },
                        label = { Text("Paying ($)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text("Payment Method", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(PaymentMethod.entries) { method ->
                        FilterChip(
                            selected = selectedMethod == method.label,
                            onClick = { selectedMethod = method.label },
                            label = { Text(method.label) }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = remarks,
                    onValueChange = { remarks = it },
                    label = { Text("Remarks (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        val stu = selectedStudent ?: return@Button
                        val ft = selectedFeeType ?: return@Button
                        val total = amountText.toDoubleOrNull() ?: ft.defaultAmount
                        val disc = discountText.toDoubleOrNull() ?: 0.0
                        val paid = paidText.toDoubleOrNull() ?: 0.0
                        onCollectFee(stu, ft, total, disc, paid, selectedMethod, remarks)
                    },
                    enabled = selectedStudent != null && selectedFeeType != null,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("collect_fee_submit")
                ) {
                    Text("Collect Fee & Generate Receipt", fontWeight = FontWeight.Bold)
                }
            }
        }

        item { Text("Recent Payment History", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }

        items(state.feePayments.take(20), key = { it.id }) { pay ->
            CampusCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(pay.studentName, fontWeight = FontWeight.Bold)
                        Text("${pay.feeTypeName} • ${pay.receiptNumber}", style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
                        Text("${pay.paymentDate} • ${pay.paymentMethod}", style = MaterialTheme.typography.labelSmall, color = PrimaryPurple)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("$${String.format(Locale.US, "%.2f", pay.paidAmount)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = campus.success)
                        if (pay.dueAmount > 0) {
                            StatusPill("Due $${pay.dueAmount.toInt()}", campus.warning)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { onOpenReceipt(pay) }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.PictureAsPdf, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Receipt PDF")
                    }
                    if (pay.dueAmount > 0) {
                        OutlinedButton(onClick = {
                            PdfAndExportUtils.shareToWhatsAppOrChooser(
                                context,
                                "Fee Reminder from ${state.branding.schoolName}: Dear Parent of ${pay.studentName}, an amount of $${pay.dueAmount} is pending for ${pay.feeTypeName} (Ref: ${pay.receiptNumber})."
                            )
                        }, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Filled.Share, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("WhatsApp Due")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FeeTypesTab(
    state: SchoolAppState,
    onSaveFeeType: (FeeTypeEntity) -> Unit
) {
    var showAdd by remember { mutableStateOf(false) }
    val campus = LocalCampusColors.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Configured Fee Structures", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                if (state.currentRole == UserRole.ADMIN) {
                    Button(onClick = { showAdd = true }) {
                        Icon(Icons.Filled.Add, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("New Fee")
                    }
                }
            }
        }
        items(state.feeTypes, key = { it.id }) { ft ->
            CampusCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text(ft.name, fontWeight = FontWeight.Bold)
                        Text("${ft.category} • ${ft.frequency} • ${ft.applicableClass}", style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
                    }
                    Text("$${String.format(Locale.US, "%.2f", ft.defaultAmount)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = PrimaryPurple)
                }
            }
        }
    }

    if (showAdd) {
        var name by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Custom") }
        var amount by remember { mutableStateOf("250") }
        var frequency by remember { mutableStateOf("Monthly") }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Create Fee Type", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Fee Name") }, singleLine = true)
                    OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category (Tuition/Custom/etc)") }, singleLine = true)
                    OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("Default Amount ($)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                    OutlinedTextField(value = frequency, onValueChange = { frequency = it }, label = { Text("Frequency") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (name.isNotBlank()) {
                        onSaveFeeType(FeeTypeEntity("", name.trim(), category.trim(), amount.toDoubleOrNull() ?: 100.0, frequency.trim(), "All"))
                        showAdd = false
                    }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun ExpensesTab(
    state: SchoolAppState,
    totalExpenses: Double,
    onSaveExpense: (ExpenseEntity) -> Unit,
    onDeleteExpense: (ExpenseEntity) -> Unit
) {
    val campus = LocalCampusColors.current
    var showAdd by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            CampusCard(containerColor = DeepNavy) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("Total Recorded Expenses", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.78f))
                        Text("$${String.format(Locale.US, "%.2f", totalExpenses)}", style = MaterialTheme.typography.headlineMedium, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    if (state.currentRole == UserRole.ADMIN) {
                        Button(onClick = { showAdd = true }) {
                            Icon(Icons.Filled.Add, null)
                            Spacer(Modifier.width(4.dp))
                            Text("Add Expense")
                        }
                    }
                }
            }
        }

        if (state.expenses.isEmpty()) {
            item { EmptyStateCard("No Expenses Yet", "Tap Add Expense to track campus expenditures.") }
        } else {
            items(state.expenses, key = { it.id }) { exp ->
                CampusCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(exp.title, fontWeight = FontWeight.Bold)
                            Text("${exp.category} • ${exp.date} • ${exp.paymentMethod}", style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
                            if (exp.description.isNotBlank()) Text(exp.description, style = MaterialTheme.typography.bodySmall)
                            if (!exp.receiptUri.isNullOrBlank()) StatusPill("Receipt Attached", campus.success)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("-$${String.format(Locale.US, "%.2f", exp.amount)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = campus.danger)
                            if (state.currentRole == UserRole.ADMIN) {
                                IconButton(onClick = { onDeleteExpense(exp) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete expense", tint = campus.danger)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        var title by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Utilities") }
        var amount by remember { mutableStateOf("") }
        var method by remember { mutableStateOf("Bank Transfer") }
        var desc by remember { mutableStateOf("") }
        var receiptUri by remember { mutableStateOf<String?>(null) }

        val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            uri?.let { receiptUri = it.toString() }
        }

        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Add Campus Expense", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Expense Title *") }, singleLine = true)
                    OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, singleLine = true)
                    OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("Amount ($) *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                    OutlinedTextField(value = method, onValueChange = { method = it }, label = { Text("Payment Method") }, singleLine = true)
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") })
                    OutlinedButton(onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
                        Text(if (receiptUri == null) "Upload Receipt Image" else "Receipt Attached ✓")
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSaveExpense(
                        ExpenseEntity(
                            id = "",
                            category = category.trim().ifBlank { "General" },
                            title = title.trim(),
                            amount = amount.toDoubleOrNull() ?: 0.0,
                            date = SchoolRepository.todayDate(),
                            paymentMethod = method.trim(),
                            description = desc.trim(),
                            receiptUri = receiptUri,
                            recordedBy = state.currentUser?.fullName ?: "Admin"
                        )
                    )
                    showAdd = false
                }) { Text("Save Expense") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun FinancialReportsTab(
    state: SchoolAppState,
    totalCollected: Double,
    totalExpenses: Double,
    totalOutstanding: Double,
    netBalance: Double,
    onPdfGenerated: (String, File) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val campus = LocalCampusColors.current
    val classWise = remember(state.feePayments) {
        state.feePayments.groupBy { it.className }.mapValues { (_, list) -> list.sumOf { it.paidAmount } }
    }
    val maxClassAmt = classWise.values.maxOrNull()?.coerceAtLeast(1.0) ?: 1.0

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            CampusCard {
                Text("Financial Summary", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                ProfileRow("Total Fee Collection", "$${String.format(Locale.US, "%.2f", totalCollected)}")
                ProfileRow("Total Expenses", "$${String.format(Locale.US, "%.2f", totalExpenses)}")
                ProfileRow("Outstanding Fees", "$${String.format(Locale.US, "%.2f", totalOutstanding)}")
                ProfileRow("Net Balance", "$${String.format(Locale.US, "%.2f", netBalance)}")
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {
                        val file = PdfAndExportUtils.generateFinancialReportPdf(context, state.branding, state.feePayments, state.expenses)
                        onPdfGenerated("Financial Report", file)
                    }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.PictureAsPdf, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("PDF Report")
                    }
                    OutlinedButton(onClick = {
                        val csv = PdfAndExportUtils.exportFinanceCsv(context, state.feePayments, state.expenses)
                        PdfAndExportUtils.shareFile(context, csv, "text/csv", "Export Finance Excel/CSV")
                        onShowMessage("Exported finance CSV report")
                    }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.Download, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Excel/CSV")
                    }
                }
            }
        }

        item {
            FinanceBarChartCard(
                title = "Income vs Expense Overview",
                labels = listOf("Q1", "Q2", "Q3", "Current"),
                incomeValues = listOf((totalCollected * 0.2f).toFloat(), (totalCollected * 0.25f).toFloat(), (totalCollected * 0.23f).toFloat(), (totalCollected * 0.32f).toFloat()),
                expenseValues = listOf((totalExpenses * 0.18f).toFloat(), (totalExpenses * 0.26f).toFloat(), (totalExpenses * 0.24f).toFloat(), (totalExpenses * 0.32f).toFloat())
            )
        }

        item {
            CampusCard {
                Text("Class-Wise Collection", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                classWise.forEach { (cls, amt) ->
                    Column(modifier = Modifier.padding(vertical = 5.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(cls, fontWeight = FontWeight.SemiBold)
                            Text("$${String.format(Locale.US, "%.2f", amt)}", color = SecondaryBlue, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { (amt / maxClassAmt).toFloat().coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                            color = PrimaryPurple
                        )
                    }
                }
            }
        }
    }
}
