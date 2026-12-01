package com.example.ui.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.UserRole
import com.example.ui.components.CampusCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusPill
import com.example.ui.components.SubScreenHeader
import com.example.ui.theme.LocalCampusColors
import com.example.ui.theme.PrimaryPurple
import com.example.ui.viewmodel.SchoolAppState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MessagesAndAnnouncementsScreen(
    state: SchoolAppState,
    canSend: Boolean,
    showBack: Boolean = false,
    onBack: () -> Unit = {},
    onSendMessage: (title: String, body: String, audienceType: String, targetClass: String?, targetUserId: String?, attachmentLabel: String?, attachmentUri: String?) -> Unit,
    onMarkRead: (String) -> Unit
) {
    val campus = LocalCampusColors.current
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var audience by remember { mutableStateOf("ALL") }
    var targetClass by remember { mutableStateOf("Class 10") }
    var targetUserId by remember { mutableStateOf<String?>(null) }
    var attachmentLabel by remember { mutableStateOf<String?>(null) }
    var attachmentUri by remember { mutableStateOf<String?>(null) }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let {
            attachmentUri = it.toString()
            attachmentLabel = "Attached Image"
        }
    }
    val docPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let {
            attachmentUri = it.toString()
            attachmentLabel = "Attached PDF Document"
        }
    }

    val visibleMessages = remember(state.messages, state.currentRole, state.activeStudent, state.activeTeacher) {
        when (state.currentRole) {
            UserRole.ADMIN -> state.messages
            UserRole.TEACHER -> {
                val teacherClasses = state.activeTeacher?.assignedClassesCsv?.split(",")?.map { it.trim() }?.toSet() ?: emptySet()
                state.messages.filter {
                    it.audienceType in listOf("ALL", "TEACHERS") ||
                        (it.audienceType == "CLASS" && teacherClasses.contains(it.targetClass)) ||
                        it.targetUserId == state.activeTeacher?.id
                }
            }
            UserRole.STUDENT -> {
                val stu = state.activeStudent
                state.messages.filter {
                    it.audienceType in listOf("ALL", "STUDENTS") ||
                        (it.audienceType == "CLASS" && it.targetClass == stu?.className) ||
                        it.targetUserId == stu?.id
                }
            }
            null -> emptyList()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        if (showBack) {
            SubScreenHeader(title = "Messages & Notices", subtitle = "Announcements, reminders & attachments", onBack = onBack)
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (canSend) {
                item {
                    CampusCard {
                        Text("Compose Announcement / Message", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(listOf("ALL", "CLASS", "TEACHERS", "STUDENTS", "INDIVIDUAL")) { aud ->
                                FilterChip(selected = audience == aud, onClick = { audience = aud }, label = { Text(aud) })
                            }
                        }
                        if (audience == "CLASS") {
                            Spacer(Modifier.height(6.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(listOf("Class 10", "Class 9", "Class 8")) { cls ->
                                    FilterChip(selected = targetClass == cls, onClick = { targetClass = cls }, label = { Text(cls) })
                                }
                            }
                        } else if (audience == "INDIVIDUAL") {
                            Spacer(Modifier.height(6.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(state.students.filter { it.isActive }) { stu ->
                                    FilterChip(selected = targetUserId == stu.id, onClick = { targetUserId = stu.id }, label = { Text(stu.fullName) })
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Subject / Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Message Body") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Filled.Image, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Image")
                            }
                            OutlinedButton(onClick = { docPicker.launch(arrayOf("application/pdf")) }, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Filled.AttachFile, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("PDF")
                            }
                        }
                        attachmentLabel?.let { lbl ->
                            Spacer(Modifier.height(4.dp))
                            StatusPill(lbl, PrimaryPurple)
                        }
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = {
                                onSendMessage(
                                    title, body, audience,
                                    if (audience == "CLASS") targetClass else null,
                                    if (audience == "INDIVIDUAL") targetUserId else null,
                                    attachmentLabel, attachmentUri
                                )
                                title = ""
                                body = ""
                                attachmentLabel = null
                                attachmentUri = null
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Filled.Send, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Send Message", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item { Text("Message History (${visibleMessages.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }

            if (visibleMessages.isEmpty()) {
                item { EmptyStateCard("No Messages", "Announcements and direct messages will appear here.") }
            } else {
                items(visibleMessages, key = { it.id }) { msg ->
                    CampusCard(onClick = { onMarkRead(msg.id) }) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            StatusPill(
                                text = msg.targetClass ?: msg.audienceType,
                                color = PrimaryPurple
                            )
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (!msg.isRead) {
                                    StatusPill("Unread", campus.warning)
                                } else {
                                    Icon(Icons.Filled.MarkEmailRead, contentDescription = "Read", tint = campus.success, modifier = Modifier.size(16.dp))
                                }
                                Text(SimpleDateFormat("MMM d, HH:mm", Locale.US).format(Date(msg.timestamp)), style = MaterialTheme.typography.labelSmall, color = campus.textSecondary)
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(msg.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(msg.body, style = MaterialTheme.typography.bodyMedium, color = campus.textSecondary)
                        Spacer(Modifier.height(4.dp))
                        Text("From: ${msg.senderName} (${msg.senderRole})", style = MaterialTheme.typography.labelSmall, color = PrimaryPurple)
                        msg.attachmentLabel?.let { att ->
                            Spacer(Modifier.height(4.dp))
                            StatusPill(att, campus.electricBlue)
                        }
                    }
                }
            }
        }
    }
}
