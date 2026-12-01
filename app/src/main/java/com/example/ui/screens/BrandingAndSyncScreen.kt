package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.BrandingEntity
import com.example.data.model.SyncStatus
import com.example.ui.components.CampusCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusPill
import com.example.ui.components.SubScreenHeader
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.LocalCampusColors
import com.example.ui.theme.PrimaryPurple
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SecondaryBlue
import com.example.ui.viewmodel.SchoolAppState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun BrandingSettingsScreen(
    state: SchoolAppState,
    onBack: () -> Unit,
    onSaveBranding: (BrandingEntity) -> Unit
) {
    val campus = LocalCampusColors.current
    val initial = state.branding
    var schoolName by remember(initial) { mutableStateOf(initial.schoolName) }
    var address by remember(initial) { mutableStateOf(initial.schoolAddress) }
    var phone by remember(initial) { mutableStateOf(initial.schoolPhone) }
    var email by remember(initial) { mutableStateOf(initial.schoolEmail) }
    var session by remember(initial) { mutableStateOf(initial.academicSession) }
    var principalName by remember(initial) { mutableStateOf(initial.principalName) }
    var principalSig by remember(initial) { mutableStateOf(initial.principalSignatureText) }
    var checkInTime by remember(initial) { mutableStateOf(initial.teacherCheckInStart) }
    var checkOutTime by remember(initial) { mutableStateOf(initial.teacherCheckOutTime) }
    var logoUri by remember(initial) { mutableStateOf(initial.logoUri) }
    var primaryHex by remember(initial) { mutableLongStateOf(initial.primaryHex) }
    var showQr by remember(initial) { mutableStateOf(initial.showQrOnMarksheet) }
    var showLogoReceipt by remember(initial) { mutableStateOf(initial.showLogoOnReceipt) }

    val logoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { logoUri = it.toString() }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenHeader(title = "School Branding & Templates", subtitle = "Customize logo, colors & PDF templates", onBack = onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Live Preview Card
            item {
                val accent = Color(primaryHex)
                CampusCard(containerColor = DeepNavy) {
                    Text("Live Template Preview (ID Card / Marksheet / Receipt)", style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.8f))
                    Spacer(Modifier.height(10.dp))
                    Surface(shape = RoundedCornerShape(16.dp), color = Color.White) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Box(modifier = Modifier.fillMaxWidth().background(accent).padding(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Surface(shape = CircleShape, color = Color.White, modifier = Modifier.size(38.dp)) {
                                        if (!logoUri.isNullOrBlank()) {
                                            AsyncImage(model = Uri.parse(logoUri), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize().clip(CircleShape))
                                        } else {
                                            Image(painter = painterResource(id = R.drawable.img_school_crest), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize().clip(CircleShape))
                                        }
                                    }
                                    Column {
                                        Text(schoolName.ifBlank { "School Name" }, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                                        Text("Session $session • $phone", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
                                    }
                                }
                            }
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(address, style = MaterialTheme.typography.bodySmall, color = DeepNavy)
                                Spacer(Modifier.height(6.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("QR Verification: ${if (showQr) "Enabled" else "Off"}", style = MaterialTheme.typography.labelSmall, color = accent)
                                    Text("Principal: $principalSig", style = MaterialTheme.typography.labelSmall, color = DeepNavy, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }

            item {
                CampusCard {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(onClick = { logoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
                            Icon(Icons.Filled.PhotoCamera, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Upload School Logo")
                        }
                        Text("Theme Color:", style = MaterialTheme.typography.labelLarge)
                        listOf(0xFF6254D9L, 0xFF2864D8L, 0xFF8051D9L, 0xFF19A873L).forEach { hex ->
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Color(hex))
                                    .clickable { primaryHex = hex }
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(value = schoolName, onValueChange = { schoolName = it }, label = { Text("School Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("School Address") }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = session, onValueChange = { session = it }, label = { Text("Session") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = principalName, onValueChange = { principalName = it }, label = { Text("Principal Name") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = principalSig, onValueChange = { principalSig = it }, label = { Text("Signature Text") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = checkInTime, onValueChange = { checkInTime = it }, label = { Text("Teacher Check-In") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = checkOutTime, onValueChange = { checkOutTime = it }, label = { Text("Teacher Check-Out") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Show QR Verification on Marksheets")
                        Switch(checked = showQr, onCheckedChange = { showQr = it })
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Show School Logo on Fee Receipts")
                        Switch(checked = showLogoReceipt, onCheckedChange = { showLogoReceipt = it })
                    }
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = {
                            onSaveBranding(
                                initial.copy(
                                    schoolName = schoolName.trim(),
                                    schoolAddress = address.trim(),
                                    schoolPhone = phone.trim(),
                                    schoolEmail = email.trim(),
                                    academicSession = session.trim(),
                                    principalName = principalName.trim(),
                                    principalSignatureText = principalSig.trim(),
                                    teacherCheckInStart = checkInTime.trim(),
                                    teacherCheckOutTime = checkOutTime.trim(),
                                    logoUri = logoUri,
                                    primaryHex = primaryHex,
                                    showQrOnMarksheet = showQr,
                                    showLogoOnReceipt = showLogoReceipt
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) { Text("Save Branding Settings", fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

@Composable
fun SyncAndSettingsScreen(
    state: SchoolAppState,
    showBack: Boolean = false,
    onBack: () -> Unit = {},
    onToggleTheme: () -> Unit,
    onToggleOfflineSim: () -> Unit,
    onSyncNow: () -> Unit,
    onClearSynced: () -> Unit,
    onLogout: () -> Unit
) {
    val campus = LocalCampusColors.current
    Column(modifier = Modifier.fillMaxSize()) {
        if (showBack) {
            SubScreenHeader(title = "Sync, Theme & Audit", subtitle = "Offline SQLite queue & preferences", onBack = onBack)
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                CampusCard {
                    Text("Appearance & Connectivity", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.DarkMode, null, tint = PrimaryPurple)
                            Text("Dark Theme")
                        }
                        Switch(checked = state.isDarkTheme, onCheckedChange = { onToggleTheme() })
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Offline Work Mode")
                            Text("Queue edits in SQLite while disconnected", style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
                        }
                        Switch(checked = state.offlineSimulation, onCheckedChange = { onToggleOfflineSim() })
                    }
                }
            }

            item {
                CampusCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("Offline Sync Queue", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                "${state.pendingSyncCount} pending • ${state.syncOperations.size} total logged",
                                style = MaterialTheme.typography.bodySmall,
                                color = campus.textSecondary
                            )
                        }
                        Button(onClick = onSyncNow, enabled = !state.isSyncing) {
                            Icon(Icons.Filled.Sync, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (state.isSyncing) "Syncing" else "Sync Now")
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "All records are persisted locally in SQLite. Remote multi-device sync uses local queue staging unless cloud backend is enabled.",
                        style = MaterialTheme.typography.bodySmall,
                        color = campus.textSecondary
                    )
                    if (state.syncOperations.any { it.status == SyncStatus.SYNCED.name }) {
                        Spacer(Modifier.height(6.dp))
                        OutlinedButton(onClick = onClearSynced) { Text("Clear Synced History") }
                    }
                }
            }

            if (state.syncOperations.isNotEmpty()) {
                items(state.syncOperations.take(10), key = { it.id }) { op ->
                    CampusCard {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${op.entityType} (${op.operation})", fontWeight = FontWeight.Bold)
                                Text(op.payloadSummary, style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
                            }
                            StatusPill(
                                op.status,
                                if (op.status == SyncStatus.SYNCED.name) campus.success else campus.warning
                            )
                        }
                    }
                }
            }

            item {
                CampusCard {
                    Text("Recent Audit Trail", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    if (state.auditLogs.isEmpty()) {
                        Text("No audit activity logged.", style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
                    } else {
                        state.auditLogs.take(8).forEach { log ->
                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${log.action} • ${log.actorName}", style = MaterialTheme.typography.labelLarge)
                                    Text(log.details, style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
                                }
                                Text(SimpleDateFormat("HH:mm", Locale.US).format(Date(log.timestamp)), style = MaterialTheme.typography.labelSmall, color = campus.textSecondary)
                            }
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = onLogout,
                    colors = ButtonDefaults.buttonColors(containerColor = campus.danger),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("logout_button")
                ) {
                    Icon(Icons.Filled.Logout, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Sign Out", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
