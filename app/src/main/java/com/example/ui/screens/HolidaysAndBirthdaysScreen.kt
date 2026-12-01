package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.BirthdayCardEntity
import com.example.data.local.HolidayEntity
import com.example.data.model.BirthdayTemplateStyle
import com.example.data.model.UserRole
import com.example.data.repository.SchoolRepository
import com.example.ui.components.CampusCard
import com.example.ui.components.PdfReadyDialog
import com.example.ui.components.StatusPill
import com.example.ui.components.SubScreenHeader
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.LocalCampusColors
import com.example.ui.theme.PrimaryPurple
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SecondaryBlue
import com.example.ui.viewmodel.SchoolAppState
import com.example.utils.PdfAndExportUtils
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun HolidaysScreen(
    state: SchoolAppState,
    canEdit: Boolean,
    onBack: () -> Unit,
    onSaveHoliday: (HolidayEntity) -> Unit,
    onDeleteHoliday: (HolidayEntity) -> Unit
) {
    val campus = LocalCampusColors.current
    var editing by remember { mutableStateOf<HolidayEntity?>(null) }

    val cal = remember { Calendar.getInstance() }
    val monthLabel = remember { SimpleDateFormat("MMMM yyyy", Locale.US).format(cal.time) }
    val daysInMonth = remember { cal.getActualMaximum(Calendar.DAY_OF_MONTH) }
    val yearMonthPrefix = remember { SimpleDateFormat("yyyy-MM-", Locale.US).format(cal.time) }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            SubScreenHeader(
                title = "Holiday Calendar",
                subtitle = "Automatic Sunday & declared holidays",
                onBack = onBack
            )
        },
        floatingActionButton = {
            if (canEdit) {
                FloatingActionButton(
                    onClick = { editing = HolidayEntity("", "", SchoolRepository.todayDate(), "", "Academic") },
                    containerColor = PrimaryPurple,
                    contentColor = Color.White
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Add Holiday")
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                CampusCard {
                    Text("$monthLabel Calendar", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Amber = Sunday / Declared Holiday", style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
                    Spacer(Modifier.height(10.dp))
                    (1..daysInMonth).toList().chunked(7).forEach { week ->
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            week.forEach { day ->
                                val dayStr = "$yearMonthPrefix${day.toString().padStart(2, '0')}"
                                val dayCal = Calendar.getInstance().apply { set(Calendar.DAY_OF_MONTH, day) }
                                val isSunday = dayCal.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY
                                val isHol = state.holidays.any { it.date == dayStr }
                                val bg = if (isSunday || isHol) campus.warning.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceVariant
                                Box(
                                    modifier = Modifier.weight(1f).height(36.dp).clip(RoundedCornerShape(8.dp)).background(bg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(day.toString(), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                }
                            }
                            repeat(7 - week.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }

            items(state.holidays, key = { it.id }) { hol ->
                CampusCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(hol.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("${hol.date} • ${hol.category}", style = MaterialTheme.typography.bodySmall, color = PrimaryPurple)
                            if (hol.description.isNotBlank()) Text(hol.description, style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
                        }
                        if (canEdit) {
                            Row {
                                IconButton(onClick = { editing = hol }) { Icon(Icons.Filled.Edit, contentDescription = "Edit holiday") }
                                IconButton(onClick = { onDeleteHoliday(hol) }) { Icon(Icons.Filled.Delete, contentDescription = "Delete holiday", tint = campus.danger) }
                            }
                        }
                    }
                }
            }
        }
    }

    editing?.let { hol ->
        var title by remember { mutableStateOf(hol.title) }
        var date by remember { mutableStateOf(hol.date) }
        var desc by remember { mutableStateOf(hol.description) }
        var cat by remember { mutableStateOf(hol.category) }
        AlertDialog(
            onDismissRequest = { editing = null },
            title = { Text(if (hol.id.isBlank()) "Add Holiday" else "Edit Holiday", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Holiday Title *") }, singleLine = true)
                    OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Date (yyyy-MM-dd) *") }, singleLine = true)
                    OutlinedTextField(value = cat, onValueChange = { cat = it }, label = { Text("Category") }, singleLine = true)
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank()) {
                        onSaveHoliday(hol.copy(title = title.trim(), date = date.trim(), category = cat.trim(), description = desc.trim()))
                        editing = null
                    }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { editing = null }) { Text("Cancel") } }
        )
    }
}

private data class BirthdayPerson(
    val id: String,
    val name: String,
    val roleLabel: String,
    val birthDate: String,
    val monthDay: String
)

@Composable
fun BirthdayStudioScreen(
    state: SchoolAppState,
    canSendCards: Boolean,
    onBack: () -> Unit,
    onSendCard: (BirthdayCardEntity) -> Unit
) {
    val context = LocalContext.current
    val campus = LocalCampusColors.current
    val todayMd = remember { SchoolRepository.todayDate().substring(5) }
    val people = remember(state.students, state.teachers) {
        val stu = state.students.map {
            BirthdayPerson(
                it.id, it.fullName,
                if (it.isGraduated) "Alumni • Batch ${it.graduationYear ?: ""}" else "Student • ${it.className} ${it.section}",
                it.dateOfBirth, it.dateOfBirth.drop(5)
            )
        }
        val tch = state.teachers.map {
            BirthdayPerson(it.id, it.fullName, "Faculty • ${it.assignedSubjectsCsv}", it.dateOfBirth, it.dateOfBirth.drop(5))
        }
        (stu + tch).sortedBy { if (it.monthDay >= todayMd) "0${it.monthDay}" else "1${it.monthDay}" }
    }

    var selectedPerson by remember(people) { mutableStateOf(people.firstOrNull()) }
    var selectedStyle by remember { mutableStateOf(BirthdayTemplateStyle.ROYAL_CELEBRATION) }
    var customWish by remember { mutableStateOf("Wishing you a wonderful birthday filled with knowledge, joy, and bright achievements!") }
    var generatedPdf by remember { mutableStateOf<Pair<String, File>?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenHeader(title = "Birthday Studio", subtitle = "Student, Teacher & Alumni celebrations", onBack = onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (canSendCards && selectedPerson != null) {
                item {
                    val person = selectedPerson!!
                    val cardBg = when (selectedStyle) {
                        BirthdayTemplateStyle.ROYAL_CELEBRATION -> listOf(PrimaryPurple, RoyalPurple)
                        BirthdayTemplateStyle.ELECTRIC_SCHOLAR -> listOf(SecondaryBlue, Color(0xFF4783F5))
                        BirthdayTemplateStyle.NAVY_PRESTIGE -> listOf(DeepNavy, Color(0xFF283C6E))
                    }
                    CampusCard {
                        Text("Live Birthday Card Preview", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(Brush.linearGradient(cardBg))
                        ) {
                            Column {
                                Image(
                                    painter = painterResource(id = R.drawable.img_birthday_banner),
                                    contentDescription = "Birthday banner",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxWidth().height(110.dp)
                                )
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(state.branding.schoolName, style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.85f))
                                    Text("Happy Birthday, ${person.name}!", style = MaterialTheme.typography.headlineSmall, color = Color.White, fontWeight = FontWeight.Bold)
                                    Text(person.roleLabel, style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.85f))
                                    Text(customWish, style = MaterialTheme.typography.bodyMedium, color = Color.White)
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(BirthdayTemplateStyle.entries) { style ->
                                FilterChip(
                                    selected = selectedStyle == style,
                                    onClick = { selectedStyle = style },
                                    label = { Text(style.label) }
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = customWish,
                            onValueChange = { customWish = it },
                            label = { Text("Custom Birthday Wish") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    onSendCard(
                                        BirthdayCardEntity(
                                            id = "",
                                            recipientId = person.id,
                                            recipientName = person.name,
                                            recipientRole = person.roleLabel,
                                            birthDate = person.birthDate,
                                            wishMessage = customWish,
                                            templateStyle = selectedStyle.name,
                                            createdBy = state.currentUser?.fullName ?: "Staff"
                                        )
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.Send, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Send Card")
                            }
                            OutlinedButton(
                                onClick = {
                                    val card = BirthdayCardEntity("", person.id, person.name, person.roleLabel, person.birthDate, customWish, selectedStyle.name, state.currentUser?.fullName ?: "Staff")
                                    val file = PdfAndExportUtils.generateBirthdayCardPdf(context, state.branding, card)
                                    generatedPdf = "Birthday Card - ${person.name}" to file
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.PictureAsPdf, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Download")
                            }
                            OutlinedButton(
                                onClick = {
                                    PdfAndExportUtils.shareToWhatsAppOrChooser(
                                        context,
                                        "🎉 Happy Birthday ${person.name}! From ${state.branding.schoolName}: $customWish"
                                    )
                                }
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = "WhatsApp Share")
                            }
                        }
                    }
                }
            }

            item { Text("Today's & Upcoming Birthdays", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }

            items(people) { person ->
                val isToday = person.monthDay == todayMd
                CampusCard(onClick = { selectedPerson = person }) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Filled.Cake, contentDescription = null, tint = if (isToday) campus.success else RoyalPurple)
                            Column {
                                Text(person.name, fontWeight = FontWeight.Bold)
                                Text(person.roleLabel, style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
                            }
                        }
                        StatusPill(if (isToday) "Today!" else person.monthDay, if (isToday) campus.success else PrimaryPurple)
                    }
                }
            }

            if (state.birthdayCards.isNotEmpty()) {
                item { Text("Sent Greeting Cards", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
                items(state.birthdayCards, key = { it.id }) { card ->
                    CampusCard {
                        Text("${card.recipientName} (${card.recipientRole})", fontWeight = FontWeight.Bold)
                        Text(card.wishMessage, style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
                    }
                }
            }
        }
    }

    generatedPdf?.let { (title, file) ->
        PdfReadyDialog(title = title, file = file, onDismiss = { generatedPdf = null })
    }
}
