package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ExpenseEntity
import com.example.data.local.FeePaymentEntity
import com.example.data.local.FeeTypeEntity
import com.example.data.local.StudentEntity
import com.example.data.model.PaymentMethod
import com.example.data.model.UserRole
import com.example.data.repository.SchoolRepository
import com.example.ui.components.CampusCard
import com.example.ui.components.CampusFormSheet
import com.example.ui.components.CampusLabeledField
import com.example.ui.components.CampusPageHeader
import com.example.ui.components.CampusPastelChip
import com.example.ui.components.CampusPillActionButton
import com.example.ui.components.CampusSearchBar
import com.example.ui.components.CampusSquareAvatar
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FinanceBarChartCard
import com.example.ui.components.PdfReadyDialog
import com.example.ui.components.StatKpiCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.LocalCampusColors
import com.example.ui.theme.MintGlow
import com.example.ui.theme.PrimaryPurple
import com.example.ui.theme.SecondaryBlue
import com.example.ui.theme.SkyGlow
import com.example.ui.viewmodel.SchoolAppState
import com.example.utils.PdfAndExportUtils
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private data class FinanceNavTab(
    val label: String,
    val icon: ImageVector
)

@Composable
fun FinanceManagementScreen(
    state: SchoolAppState,
    initialTab: Int = 0,
    onBack: (() -> Unit)? = null,
    onCollectFee: (StudentEntity, FeeTypeEntity, Double, Double, Double, String, String, (FeePaymentEntity) -> Unit) -> Unit,
    onSaveFeeType: (FeeTypeEntity) -> Unit,
    onSaveExpense: (ExpenseEntity) -> Unit,
    onDeleteExpense: (ExpenseEntity) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val campus = LocalCampusColors.current
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 4)) }
    var selectedPeriod by remember { mutableStateOf("This Year") }
    var selectedFeeFilter by remember { mutableStateOf("All fees") }
    var selectedTeacherFilter by remember { mutableStateOf("All teachers") }
    var showFeeFilterMenu by remember { mutableStateOf(false) }
    var showTeacherFilterMenu by remember { mutableStateOf(false) }
    var showStudentFeeReportSheet by remember { mutableStateOf(false) }
    var generatedPdf by remember { mutableStateOf<Pair<String, File>?>(null) }

    val periods = listOf("Week", "This Month", "This Year", "All Time")
    val today = remember { SchoolRepository.todayDate() }
    val weekCutoff = remember(today) {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -7)
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    val filteredPayments = remember(state.feePayments, selectedPeriod, selectedFeeFilter, selectedTeacherFilter, today, weekCutoff) {
        state.feePayments.filter { pay ->
            val periodOk = when (selectedPeriod) {
                "Week" -> pay.paymentDate >= weekCutoff
                "This Month" -> pay.paymentDate.take(7) == today.take(7)
                "This Year" -> pay.paymentDate.take(4) == today.take(4)
                else -> true
            }
            val feeOk = selectedFeeFilter == "All fees" || pay.feeTypeName.equals(selectedFeeFilter, ignoreCase = true)
            val teacherOk = selectedTeacherFilter == "All teachers" || pay.collectedBy.contains(selectedTeacherFilter, ignoreCase = true)
            periodOk && feeOk && teacherOk
        }
    }

    val filteredExpenses = remember(state.expenses, selectedPeriod, selectedTeacherFilter, today, weekCutoff) {
        state.expenses.filter { exp ->
            val periodOk = when (selectedPeriod) {
                "Week" -> exp.date >= weekCutoff
                "This Month" -> exp.date.take(7) == today.take(7)
                "This Year" -> exp.date.take(4) == today.take(4)
                else -> true
            }
            val teacherOk = selectedTeacherFilter == "All teachers" ||
                exp.recordedBy.contains(selectedTeacherFilter, ignoreCase = true) ||
                exp.title.contains(selectedTeacherFilter, ignoreCase = true)
            periodOk && teacherOk
        }
    }

    val totalCollected = remember(filteredPayments) { filteredPayments.sumOf { it.paidAmount } }
    val todaysCollected = remember(state.feePayments, today) {
        state.feePayments.filter { it.paymentDate == today }.sumOf { it.paidAmount }
    }
    val totalOutstanding = remember(filteredPayments) { filteredPayments.sumOf { it.dueAmount } }
    val totalExpenses = remember(filteredExpenses) { filteredExpenses.sumOf { it.amount } }
    val netBalance = totalCollected - totalExpenses

    val tabs = remember {
        listOf(
            FinanceNavTab("Overview", Icons.Filled.BarChart),
            FinanceNavTab("Salary", Icons.Filled.AccountBalanceWallet),
            FinanceNavTab("Collect", Icons.Filled.AttachMoney),
            FinanceNavTab("Types", Icons.Filled.LocalOffer),
            FinanceNavTab("Expenses", Icons.AutoMirrored.Filled.TrendingDown)
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        CampusPageHeader(
            title = "Finance",
            onBack = onBack
        )

        // Extended Deep Navy Finance Hero Banner matching the Finance screenshots
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF0A2264), Color(0xFF103185), Color(0xFF173D9E))
                    )
                )
                .drawBehind {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(SkyGlow.copy(alpha = 0.18f), Color.Transparent),
                            center = Offset(size.width * 0.85f, size.height * 0.15f),
                            radius = size.width * 0.55f
                        )
                    )
                }
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "SCHOOL FINANCE",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.70f),
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Financial Overview",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                    ) {
                        Text(
                            text = if (state.currentRole == UserRole.ADMIN) "Admin" else "Staff",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }

                // Period Pills: Week | This Month | This Year (gold active) | All Time
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    periods.forEach { period ->
                        val active = selectedPeriod == period
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { selectedPeriod = period },
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) ChampagneGold else Color.White.copy(alpha = 0.14f),
                            border = BorderStroke(
                                1.dp,
                                if (active) Color.White.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.18f)
                            )
                        ) {
                            Text(
                                text = period,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) Color(0xFF0A1D4E) else Color.White.copy(alpha = 0.90f),
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                // Filter Dropdown Pills: All fees | All teachers
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { showFeeFilterMenu = true },
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = selectedFeeFilter,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                        }
                        DropdownMenu(expanded = showFeeFilterMenu, onDismissRequest = { showFeeFilterMenu = false }) {
                            DropdownMenuItem(text = { Text("All fees") }, onClick = { selectedFeeFilter = "All fees"; showFeeFilterMenu = false })
                            state.feeTypes.forEach { ft ->
                                DropdownMenuItem(text = { Text(ft.name) }, onClick = { selectedFeeFilter = ft.name; showFeeFilterMenu = false })
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { showTeacherFilterMenu = true },
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = selectedTeacherFilter,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                        }
                        DropdownMenu(expanded = showTeacherFilterMenu, onDismissRequest = { showTeacherFilterMenu = false }) {
                            DropdownMenuItem(text = { Text("All teachers") }, onClick = { selectedTeacherFilter = "All teachers"; showTeacherFilterMenu = false })
                            state.teachers.forEach { t ->
                                DropdownMenuItem(text = { Text(t.fullName) }, onClick = { selectedTeacherFilter = t.fullName; showTeacherFilterMenu = false })
                            }
                        }
                    }
                }
            }
        }

        // 5-Tab Bar matching Finance screenshot: Overview | Salary | Collect | Types | Expenses
        Surface(
            color = if (campus.isDark) Color(0xFF101936) else Color.White,
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                tabs.forEachIndexed { idx, tab ->
                    val active = selectedTab == idx
                    val activeColor = if (campus.isDark) SkyGlow else Color(0xFF0C2B7A)
                    val inactiveColor = campus.textSecondary
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedTab = idx }
                            .padding(top = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = if (active) activeColor else inactiveColor,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) activeColor else inactiveColor,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(7.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.75f)
                                .height(2.5.dp)
                                .clip(RoundedCornerShape(50))
                                .background(if (active) activeColor else Color.Transparent)
                        )
                    }
                }
            }
        }

        when (selectedTab) {
            0 -> FinanceOverviewTab(
                state = state,
                payments = filteredPayments,
                expenses = filteredExpenses,
                totalCollected = totalCollected,
                totalExpenses = totalExpenses,
                netBalance = netBalance,
                onOpenStudentFeeReport = { showStudentFeeReportSheet = true },
                onDownloadReport = {
                    val file = PdfAndExportUtils.generateFinancialReportPdf(context, state.branding, filteredPayments, filteredExpenses)
                    generatedPdf = "Financial Report ($selectedPeriod)" to file
                },
                onExportCsv = {
                    val csv = PdfAndExportUtils.exportFinanceCsv(context, filteredPayments, filteredExpenses)
                    PdfAndExportUtils.shareFile(context, csv, "text/csv", "Export Finance CSV")
                    onShowMessage("Exported finance CSV report")
                },
                onManageCollect = { selectedTab = 2 },
                onOpenReceipt = { payment ->
                    val file = PdfAndExportUtils.generateFeeReceiptPdf(context, state.branding, payment)
                    generatedPdf = "Receipt ${payment.receiptNumber}" to file
                }
            )
            1 -> FinanceSalaryTab(
                state = state,
                expenses = filteredExpenses,
                onRecordSalary = { teacher ->
                    onSaveExpense(
                        ExpenseEntity(
                            id = "",
                            category = "Salary",
                            title = "Salary - ${teacher.fullName}",
                            amount = teacher.salaryAmount,
                            date = today,
                            paymentMethod = "Bank Transfer",
                            description = "Monthly salary payroll (${teacher.employeeId})",
                            recordedBy = state.currentUser?.fullName ?: "Admin"
                        )
                    )
                },
                onShowMessage = onShowMessage
            )
            2 -> CollectFeeTab(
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
            3 -> FeeTypesTab(
                state = state,
                onSaveFeeType = onSaveFeeType
            )
            4 -> ExpensesTab(
                state = state,
                expenses = filteredExpenses,
                totalExpenses = totalExpenses,
                onSaveExpense = onSaveExpense,
                onDeleteExpense = onDeleteExpense
            )
        }
    }

    if (showStudentFeeReportSheet) {
        StudentFeeReportModal(
            state = state,
            onDismiss = { showStudentFeeReportSheet = false },
            onExportPdf = {
                val file = PdfAndExportUtils.generateFinancialReportPdf(context, state.branding, state.feePayments, state.expenses)
                showStudentFeeReportSheet = false
                generatedPdf = "Student Fee Report" to file
            }
        )
    }

    generatedPdf?.let { (title, file) ->
        PdfReadyDialog(title = title, file = file, onDismiss = { generatedPdf = null })
    }
}

@Composable
private fun FinanceOverviewTab(
    state: SchoolAppState,
    payments: List<FeePaymentEntity>,
    expenses: List<ExpenseEntity>,
    totalCollected: Double,
    totalExpenses: Double,
    netBalance: Double,
    onOpenStudentFeeReport: () -> Unit,
    onDownloadReport: () -> Unit,
    onExportCsv: () -> Unit,
    onManageCollect: () -> Unit,
    onOpenReceipt: (FeePaymentEntity) -> Unit
) {
    val campus = LocalCampusColors.current
    val byFeeType = remember(payments) {
        payments.groupBy { it.feeTypeName }.mapValues { (_, list) -> list.sumOf { it.paidAmount } }
            .entries.sortedByDescending { it.value }
    }
    val maxFeeSum = byFeeType.firstOrNull()?.value?.coerceAtLeast(1.0) ?: 1.0

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 3-Column KPI Summary Row matching Finance Overview screenshot
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OverviewMetricCard(
                    label = "Fees Collected",
                    amount = totalCollected,
                    accent = campus.success,
                    icon = Icons.AutoMirrored.Filled.TrendingUp,
                    modifier = Modifier.weight(1f)
                )
                OverviewMetricCard(
                    label = "Total Expenses",
                    amount = totalExpenses,
                    accent = campus.danger,
                    icon = Icons.AutoMirrored.Filled.TrendingDown,
                    modifier = Modifier.weight(1f)
                )
                OverviewMetricCard(
                    label = "Net Balance",
                    amount = netBalance,
                    accent = SecondaryBlue,
                    icon = Icons.Filled.AccountBalanceWallet,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Student Fee Report Action Card
        item {
            CampusCard(onClick = onOpenStudentFeeReport) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(campus.success.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Description, contentDescription = null, tint = campus.success)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Student Fee Report", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = campus.textPrimary)
                        Text("View & export every student's fee status", style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
                    }
                    Icon(Icons.Filled.ChevronRight, contentDescription = "Open report", tint = campus.textSecondary)
                }
            }
        }

        // Download Financial Report Action Card
        item {
            CampusCard(onClick = onDownloadReport) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(SecondaryBlue.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.BarChart, contentDescription = null, tint = SecondaryBlue)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Download Financial Report", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = campus.textPrimary)
                        Text("Export summary PDF or share CSV", style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
                    }
                    IconButton(onClick = onExportCsv) {
                        Icon(Icons.Filled.CloudDownload, contentDescription = "Export CSV", tint = SecondaryBlue)
                    }
                }
            }
        }

        // Monthly Breakdown Bar Chart
        item {
            FinanceBarChartCard(
                title = "Monthly Breakdown",
                labels = listOf("Q1", "Q2", "Q3", "Current"),
                incomeValues = listOf(
                    (totalCollected * 0.20f).toFloat(),
                    (totalCollected * 0.26f).toFloat(),
                    (totalCollected * 0.22f).toFloat(),
                    (totalCollected * 0.32f).toFloat()
                ),
                expenseValues = listOf(
                    (totalExpenses * 0.18f).toFloat(),
                    (totalExpenses * 0.25f).toFloat(),
                    (totalExpenses * 0.24f).toFloat(),
                    (totalExpenses * 0.33f).toFloat()
                )
            )
        }

        // Collected by Fee Type
        item {
            CampusCard {
                Text("Collected by Fee Type", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = campus.textPrimary)
                Spacer(Modifier.height(10.dp))
                if (byFeeType.isEmpty()) {
                    Text("No payments recorded for this period yet.", style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
                } else {
                    byFeeType.forEach { (typeName, amount) ->
                        Column(modifier = Modifier.padding(vertical = 5.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(typeName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = campus.textPrimary)
                                Text(
                                    "$${String.format(Locale.US, "%.0f", amount)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = campus.textPrimary
                                )
                            }
                            Spacer(Modifier.height(5.dp))
                            LinearProgressIndicator(
                                progress = { (amount / maxFeeSum).toFloat().coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50)),
                                color = Color(0xFF0D2E80),
                                trackColor = campus.cardBorder.copy(alpha = 0.45f)
                            )
                        }
                    }
                }
            }
        }

        // Transactions (N) + Manage ->
        item {
            CampusCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Transactions (${payments.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = campus.textPrimary
                    )
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onManageCollect)
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("Manage", style = MaterialTheme.typography.labelLarge, color = SecondaryBlue, fontWeight = FontWeight.Bold)
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = SecondaryBlue, modifier = Modifier.size(16.dp))
                    }
                }
                Spacer(Modifier.height(10.dp))
                if (payments.isEmpty()) {
                    Text("No fee transactions match the selected filters.", style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
                } else {
                    payments.take(8).forEachIndexed { idx, pay ->
                        if (idx > 0) HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = campus.cardBorder.copy(alpha = 0.5f))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenReceipt(pay) }
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CampusSquareAvatar(
                                name = pay.studentName,
                                photoUri = null,
                                size = 42.dp,
                                tintColor = Color(0xFF0E2F82)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(pay.studentName, fontWeight = FontWeight.Bold, color = campus.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${pay.feeTypeName} • ${pay.paymentDate}", style = MaterialTheme.typography.bodySmall, color = campus.textSecondary, maxLines = 1)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    "+$${String.format(Locale.US, "%.0f", pay.paidAmount)}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = campus.success
                                )
                                Text(pay.paymentMethod, style = MaterialTheme.typography.labelSmall, color = campus.textSecondary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OverviewMetricCard(
    label: String,
    amount: Double,
    accent: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    val campus = LocalCampusColors.current
    CampusCard(modifier = modifier, contentPadding = PaddingValues(12.dp)) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(accent.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(17.dp))
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = campus.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = "$${String.format(Locale.US, "%.0f", amount)}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun FinanceSalaryTab(
    state: SchoolAppState,
    expenses: List<ExpenseEntity>,
    onRecordSalary: (com.example.data.local.TeacherEntity) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val campus = LocalCampusColors.current
    val totalPayroll = remember(state.teachers) { state.teachers.filter { it.isActive }.sumOf { it.salaryAmount } }
    val salaryExpenses = remember(expenses) { expenses.filter { it.category.equals("Salary", ignoreCase = true) } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            CampusCard(containerColor = DeepNavy) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Monthly Faculty Payroll", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.78f))
                        Text(
                            "$${String.format(Locale.US, "%.0f", totalPayroll)}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "${state.teachers.count { it.isActive }} active teachers • ${salaryExpenses.size} payouts logged",
                            style = MaterialTheme.typography.labelSmall,
                            color = MintGlow
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Payments, contentDescription = null, tint = Color.White)
                    }
                }
            }
        }

        if (state.teachers.isEmpty()) {
            item { EmptyStateCard("No Teachers Found", "Add teachers to manage monthly payroll.") }
        } else {
            items(state.teachers, key = { it.id }) { teacher ->
                val paidCount = salaryExpenses.count { it.title.contains(teacher.fullName, ignoreCase = true) }
                CampusCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CampusSquareAvatar(
                            name = teacher.fullName,
                            photoUri = teacher.photoUri,
                            size = 48.dp,
                            tintColor = SecondaryBlue
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(teacher.fullName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = campus.textPrimary)
                            Text("${teacher.assignedSubjectsCsv} • ${teacher.employeeId}", style = MaterialTheme.typography.bodySmall, color = campus.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Spacer(Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                CampusPastelChip("$${teacher.salaryAmount.toInt()}/mo", SecondaryBlue)
                                if (paidCount > 0) {
                                    CampusPastelChip("Paid ($paidCount)", campus.success)
                                } else {
                                    CampusPastelChip("Pending", campus.warning)
                                }
                            }
                        }
                        if (state.currentRole == UserRole.ADMIN) {
                            CampusPillActionButton(
                                text = "Pay",
                                icon = Icons.Filled.AttachMoney,
                                onClick = {
                                    onRecordSalary(teacher)
                                    onShowMessage("Logged salary payout for ${teacher.fullName}")
                                }
                            )
                        }
                    }
                }
            }
        }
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
                CampusSearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    placeholder = "Search Student or Class",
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
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0B2B7B)),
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
                    Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        CampusSquareAvatar(name = pay.studentName, photoUri = null, size = 44.dp, tintColor = Color(0xFF0E2F82))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(pay.studentName, fontWeight = FontWeight.Bold)
                            Text("${pay.feeTypeName} • ${pay.receiptNumber}", style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
                            Text("${pay.paymentDate} • ${pay.paymentMethod}", style = MaterialTheme.typography.labelSmall, color = PrimaryPurple)
                        }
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
                Text("${state.feeTypes.size} fee structures", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                if (state.currentRole == UserRole.ADMIN) {
                    CampusPillActionButton(
                        text = "New Fee",
                        icon = Icons.Filled.Add,
                        onClick = { showAdd = true }
                    )
                }
            }
        }
        items(state.feeTypes, key = { it.id }) { ft ->
            CampusCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(PrimaryPurple.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.LocalOffer, contentDescription = null, tint = PrimaryPurple, modifier = Modifier.size(20.dp))
                        }
                        Column {
                            Text(ft.name, fontWeight = FontWeight.Bold, color = campus.textPrimary)
                            Text("${ft.category} • ${ft.frequency} • ${ft.applicableClass}", style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
                        }
                    }
                    Text("$${String.format(Locale.US, "%.0f", ft.defaultAmount)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = PrimaryPurple)
                }
            }
        }
    }

    if (showAdd) {
        var name by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Tuition") }
        var amount by remember { mutableStateOf("250") }
        var frequency by remember { mutableStateOf("Monthly") }
        var applicableClass by remember { mutableStateOf("All") }

        CampusFormSheet(
            title = "Create Fee Type",
            saveLabel = "Save Fee Type",
            saveEnabled = name.isNotBlank(),
            onDismiss = { showAdd = false },
            onSave = {
                onSaveFeeType(
                    FeeTypeEntity(
                        id = "",
                        name = name.trim(),
                        category = category.trim().ifBlank { "Custom" },
                        defaultAmount = amount.toDoubleOrNull() ?: 100.0,
                        frequency = frequency.trim().ifBlank { "Monthly" },
                        applicableClass = applicableClass.trim().ifBlank { "All" }
                    )
                )
                showAdd = false
            }
        ) {
            CampusLabeledField("Fee Name *", name, { name = it }, "e.g. Monthly Tuition")
            CampusLabeledField("Category", category, { category = it }, "Tuition / Transport / Exam")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CampusLabeledField("Amount ($) *", amount, { amount = it }, "250", keyboardType = KeyboardType.Decimal, modifier = Modifier.weight(1f))
                CampusLabeledField("Frequency", frequency, { frequency = it }, "Monthly", modifier = Modifier.weight(1f))
            }
            CampusLabeledField("Applicable Class", applicableClass, { applicableClass = it }, "All or Class 10")
        }
    }
}

@Composable
private fun ExpensesTab(
    state: SchoolAppState,
    expenses: List<ExpenseEntity>,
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
                        CampusPillActionButton(
                            text = "Add Expense",
                            icon = Icons.Filled.Add,
                            filled = false,
                            onClick = { showAdd = true }
                        )
                    }
                }
            }
        }

        if (expenses.isEmpty()) {
            item { EmptyStateCard("No Expenses Yet", "Tap Add Expense to track campus expenditures.") }
        } else {
            items(expenses, key = { it.id }) { exp ->
                CampusCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(exp.title, fontWeight = FontWeight.Bold, color = campus.textPrimary)
                            Text("${exp.category} • ${exp.date} • ${exp.paymentMethod}", style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
                            if (exp.description.isNotBlank()) Text(exp.description, style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
                            if (!exp.receiptUri.isNullOrBlank()) {
                                Spacer(Modifier.height(4.dp))
                                CampusPastelChip("Receipt Attached", campus.success)
                            }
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

        CampusFormSheet(
            title = "Add Campus Expense",
            saveLabel = "Save Expense",
            saveEnabled = title.isNotBlank() && (amount.toDoubleOrNull() ?: 0.0) > 0.0,
            onDismiss = { showAdd = false },
            onSave = {
                onSaveExpense(
                    ExpenseEntity(
                        id = "",
                        category = category.trim().ifBlank { "General" },
                        title = title.trim(),
                        amount = amount.toDoubleOrNull() ?: 0.0,
                        date = SchoolRepository.todayDate(),
                        paymentMethod = method.trim().ifBlank { "Bank Transfer" },
                        description = desc.trim(),
                        receiptUri = receiptUri,
                        recordedBy = state.currentUser?.fullName ?: "Admin"
                    )
                )
                showAdd = false
            }
        ) {
            CampusLabeledField("Expense Title *", title, { title = it }, "e.g. Electricity Bill")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CampusLabeledField("Category", category, { category = it }, "Utilities", modifier = Modifier.weight(1f))
                CampusLabeledField("Amount ($) *", amount, { amount = it }, "0.00", keyboardType = KeyboardType.Decimal, modifier = Modifier.weight(1f))
            }
            CampusLabeledField("Payment Method", method, { method = it }, "Bank Transfer / Cash / UPI")
            CampusLabeledField("Description", desc, { desc = it }, "Optional notes", singleLine = false)
            OutlinedButton(
                onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (receiptUri == null) "Upload Receipt Image" else "Receipt Attached ✓")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StudentFeeReportModal(
    state: SchoolAppState,
    onDismiss: () -> Unit,
    onExportPdf: () -> Unit
) {
    val campus = LocalCampusColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val students = remember(state.students) { state.students.filter { !it.isGraduated } }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = null,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = if (campus.isDark) Color(0xFF0E1733) else Color.White
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Student Fee Report", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = campus.textPrimary)
                    Text("${students.size} enrolled students", style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
                }
                CampusPillActionButton(text = "PDF Report", icon = Icons.Filled.PictureAsPdf, onClick = onExportPdf)
            }
            HorizontalDivider(color = campus.cardBorder.copy(alpha = 0.6f))
            LazyColumn(
                modifier = Modifier.fillMaxWidth().height(380.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(students, key = { it.id }) { stu ->
                    val pays = state.feePayments.filter { it.studentId == stu.id }
                    val paid = pays.sumOf { it.paidAmount }
                    val due = pays.sumOf { it.dueAmount }
                    val payable = paid + due
                    CampusCard(contentPadding = PaddingValues(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(stu.fullName, fontWeight = FontWeight.Bold, color = campus.textPrimary)
                                Text("${stu.className} • Roll ${stu.rollNumber}", style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Paid $${paid.toInt()} / $${payable.toInt()}", style = MaterialTheme.typography.labelLarge, color = campus.success, fontWeight = FontWeight.Bold)
                                Text(
                                    text = if (due > 0) "Due $${due.toInt()}" else "Cleared",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (due > 0) campus.danger else campus.textSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
