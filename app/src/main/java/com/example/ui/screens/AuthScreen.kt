package com.example.ui.screens

import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.BrandingEntity
import com.example.data.model.UserRole
import com.example.ui.components.CampusCard
import com.example.ui.components.CampusLuminousBackdrop
import com.example.ui.components.ClayPillButton
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.LocalCampusColors
import com.example.ui.theme.MintGlow
import com.example.ui.theme.PrimaryPurple
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SecondaryBlue
import com.example.ui.theme.SkyGlow

@Composable
fun AuthScreen(
    branding: BrandingEntity,
    rememberedIdentifier: String,
    initialRememberMe: Boolean,
    isLoading: Boolean,
    errorMessage: String?,
    successMessage: String?,
    onLogin: (identifier: String, password: String, rememberMe: Boolean) -> Unit,
    onQuickDemoLogin: (UserRole) -> Unit,
    onResetPassword: (identifier: String, newPassword: String) -> Unit,
    onClearMessages: () -> Unit
) {
    val campus = LocalCampusColors.current
    var identifier by remember(rememberedIdentifier) { mutableStateOf(rememberedIdentifier.ifBlank { "admin@campuspulse.edu" }) }
    var password by remember { mutableStateOf("admin123") }
    var showPassword by remember { mutableStateOf(false) }
    var rememberMe by remember(initialRememberMe) { mutableStateOf(initialRememberMe) }
    var showResetDialog by remember { mutableStateOf(false) }

    CampusLuminousBackdrop {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Curved Luminous Hero Header
                val heroShape = RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(256.dp)
                        .shadow(18.dp, heroShape, ambientColor = PrimaryPurple.copy(alpha = 0.45f), spotColor = PrimaryPurple.copy(alpha = 0.55f))
                        .clip(heroShape)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_campus_hero),
                        contentDescription = "Campus banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        DeepNavy.copy(alpha = 0.40f),
                                        PrimaryPurple.copy(alpha = 0.56f),
                                        DeepNavy.copy(alpha = 0.92f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 24.dp)
                            .padding(bottom = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Frosted 3D Glass Crest Ring
                        Box(
                            modifier = Modifier
                                .size(92.dp)
                                .shadow(18.dp, CircleShape, ambientColor = SkyGlow, spotColor = PrimaryPurple)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color.White.copy(alpha = 0.56f), SkyGlow.copy(alpha = 0.22f), Color.White.copy(alpha = 0.16f))
                                    )
                                )
                                .border(
                                    1.6.dp,
                                    Brush.linearGradient(listOf(Color.White, SkyGlow.copy(alpha = 0.65f))),
                                    CircleShape
                                )
                                .padding(6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                if (!branding.logoUri.isNullOrBlank()) {
                                    AsyncImage(
                                        model = Uri.parse(branding.logoUri),
                                        contentDescription = "School logo",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize().clip(CircleShape)
                                    )
                                } else {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_school_crest),
                                        contentDescription = "School logo",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize().clip(CircleShape)
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = branding.schoolName,
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f))
                        ) {
                            Text(
                                text = "Academic Session ${branding.academicSession}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // Overlapping Frosted Clay Login Card & Quick Portal Access
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(y = (-26).dp)
                        .padding(horizontal = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    CampusCard {
                        Text(
                            text = "Welcome Back",
                            style = MaterialTheme.typography.headlineMedium,
                            color = campus.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Sign in to your luminous school workspace",
                            style = MaterialTheme.typography.bodyMedium,
                            color = campus.textSecondary
                        )
                        Spacer(Modifier.height(16.dp))

                        AnimatedVisibility(visible = !errorMessage.isNullOrBlank()) {
                            Surface(
                                color = campus.danger.copy(alpha = 0.15f),
                                border = BorderStroke(1.dp, campus.danger.copy(alpha = 0.35f)),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Filled.ErrorOutline, contentDescription = null, tint = campus.danger)
                                    Text(errorMessage ?: "", style = MaterialTheme.typography.bodySmall, color = campus.danger)
                                }
                            }
                        }

                        AnimatedVisibility(visible = !successMessage.isNullOrBlank()) {
                            Surface(
                                color = campus.success.copy(alpha = 0.15f),
                                border = BorderStroke(1.dp, campus.success.copy(alpha = 0.35f)),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = campus.success)
                                    Text(successMessage ?: "", style = MaterialTheme.typography.bodySmall, color = campus.success)
                                }
                            }
                        }

                        OutlinedTextField(
                            value = identifier,
                            onValueChange = { identifier = it; onClearMessages() },
                            label = { Text("Email or Phone Number") },
                            leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth().testTag("login_identifier_input")
                        )

                        Spacer(Modifier.height(12.dp))

                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it; onClearMessages() },
                            label = { Text("Password") },
                            leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                            trailingIcon = {
                                IconButton(onClick = { showPassword = !showPassword }) {
                                    Icon(
                                        imageVector = if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                        contentDescription = if (showPassword) "Hide password" else "Show password"
                                    )
                                }
                            },
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            singleLine = true,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth().testTag("login_password_input")
                        )

                        Spacer(Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = rememberMe,
                                    onCheckedChange = { rememberMe = it }
                                )
                                Text("Remember me", style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
                            }
                            TextButton(onClick = { showResetDialog = true }) {
                                Text("Forgot password?", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        ClayPillButton(
                            text = "Sign In",
                            onClick = { onLogin(identifier, password, rememberMe) },
                            enabled = !isLoading,
                            isLoading = isLoading,
                            gradientColors = listOf(PrimaryPurple, RoyalPurple),
                            modifier = Modifier.fillMaxWidth().testTag("login_button")
                        )
                    }

                    // Glossy 3D Clay Role Portal Cards
                    CampusCard {
                        Text(
                            text = "Quick Portal Access",
                            style = MaterialTheme.typography.titleSmall,
                            color = campus.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Launch directly into a role workspace",
                            style = MaterialTheme.typography.bodySmall,
                            color = campus.textSecondary
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ClayRolePortalTile(
                                title = "Admin",
                                icon = Icons.Filled.AdminPanelSettings,
                                accentColor = PrimaryPurple,
                                onClick = { onQuickDemoLogin(UserRole.ADMIN) },
                                modifier = Modifier.weight(1f).testTag("demo_admin_button")
                            )
                            ClayRolePortalTile(
                                title = "Teacher",
                                icon = Icons.Filled.Person,
                                accentColor = SecondaryBlue,
                                onClick = { onQuickDemoLogin(UserRole.TEACHER) },
                                modifier = Modifier.weight(1f).testTag("demo_teacher_button")
                            )
                            ClayRolePortalTile(
                                title = "Student",
                                icon = Icons.Filled.School,
                                accentColor = campus.success,
                                onClick = { onQuickDemoLogin(UserRole.STUDENT) },
                                modifier = Modifier.weight(1f).testTag("demo_student_button")
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }

    if (showResetDialog) {
        var resetEmail by remember { mutableStateOf(identifier) }
        var newPass by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset Password", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Enter your registered email or phone and set a new password.", style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(
                        value = resetEmail,
                        onValueChange = { resetEmail = it },
                        label = { Text("Email or Phone") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newPass,
                        onValueChange = { newPass = it },
                        label = { Text("New Password (min 6 chars)") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onResetPassword(resetEmail, newPass)
                    showResetDialog = false
                }) { Text("Update Password") }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ClayRolePortalTile(
    title: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val campus = LocalCampusColors.current
    val shape = RoundedCornerShape(18.dp)
    val badgeShape = RoundedCornerShape(14.dp)
    Surface(
        modifier = modifier
            .shadow(
                elevation = 10.dp,
                shape = shape,
                ambientColor = accentColor.copy(alpha = 0.34f),
                spotColor = accentColor.copy(alpha = 0.46f)
            )
            .clip(shape)
            .clickable(onClick = onClick),
        shape = shape,
        color = accentColor.copy(alpha = if (campus.isDark) 0.18f else 0.10f),
        border = BorderStroke(
            1.25.dp,
            Brush.linearGradient(listOf(Color.White.copy(alpha = if (campus.isDark) 0.36f else 0.96f), accentColor.copy(alpha = 0.48f)))
        )
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .shadow(8.dp, badgeShape, ambientColor = accentColor, spotColor = accentColor)
                    .clip(badgeShape)
                    .background(Brush.linearGradient(listOf(lerp(accentColor, Color.White, 0.34f), accentColor, lerp(accentColor, Color.Black, 0.22f))))
                    .border(1.1.dp, Color.White.copy(alpha = 0.80f), badgeShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = Color.White, modifier = Modifier.size(20.dp))
            }
            Text(title, style = MaterialTheme.typography.labelMedium, color = campus.textPrimary, fontWeight = FontWeight.Bold)
        }
    }
}
