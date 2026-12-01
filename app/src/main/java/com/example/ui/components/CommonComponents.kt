package com.example.ui.components

import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.NotificationEntity
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkBackgroundAlt
import com.example.ui.theme.LightBackground
import com.example.ui.theme.LightBackgroundAlt
import com.example.ui.theme.LocalCampusColors
import com.example.ui.theme.MintGlow
import com.example.ui.theme.PrimaryPurple
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SecondaryBlue
import com.example.ui.theme.SkyGlow
import com.example.utils.PdfAndExportUtils
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Full-screen atmospheric luxury backdrop with layered aurora spheres so 3D glass cards
 * reflect luminous sapphire, violet, cyan, and champagne highlights across light & dark modes.
 */
@Composable
fun CampusLuminousBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val campus = LocalCampusColors.current
    val baseColors = if (campus.isDark) {
        listOf(DarkBackground, DarkBackgroundAlt, Color(0xFF09122B))
    } else {
        listOf(LightBackground, Color(0xFFF3EEFF), LightBackgroundAlt)
    }
    val orbViolet = RoyalPurple.copy(alpha = if (campus.isDark) 0.34f else 0.16f)
    val orbCyan = SkyGlow.copy(alpha = if (campus.isDark) 0.24f else 0.16f)
    val orbIndigo = PrimaryPurple.copy(alpha = if (campus.isDark) 0.26f else 0.12f)
    val orbGold = ChampagneGold.copy(alpha = if (campus.isDark) 0.14f else 0.10f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(baseColors))
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(orbViolet, Color.Transparent),
                        center = Offset(size.width * 0.12f, size.height * 0.08f),
                        radius = size.width * 0.78f
                    ),
                    center = Offset(size.width * 0.12f, size.height * 0.08f),
                    radius = size.width * 0.78f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(orbCyan, Color.Transparent),
                        center = Offset(size.width * 0.90f, size.height * 0.30f),
                        radius = size.width * 0.72f
                    ),
                    center = Offset(size.width * 0.90f, size.height * 0.30f),
                    radius = size.width * 0.72f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(orbIndigo, Color.Transparent),
                        center = Offset(size.width * 0.20f, size.height * 0.68f),
                        radius = size.width * 0.68f
                    ),
                    center = Offset(size.width * 0.20f, size.height * 0.68f),
                    radius = size.width * 0.68f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(orbGold, Color.Transparent),
                        center = Offset(size.width * 0.84f, size.height * 0.88f),
                        radius = size.width * 0.56f
                    ),
                    center = Offset(size.width * 0.84f, size.height * 0.88f),
                    radius = size.width * 0.56f
                )
            },
        content = content
    )
}

/**
 * 3D Shining Glass Container:
 * - Physical 3D extruded glass bottom edge + multi-layered luminous drop shadow
 * - Frosted multi-stop translucent glass body gradient
 * - Crisp diagonal crystal shine beam, top inner specular bevel & lens glint
 * - Double specular glass rim border
 */
@Composable
fun CampusCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    containerColor: Color = LocalCampusColors.current.cardBackground,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val campus = LocalCampusColors.current
    val shape = RoundedCornerShape(24.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && onClick != null) 0.975f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow),
        label = "glassCardScale"
    )

    val topTint = if (campus.isDark) {
        lerp(containerColor, Color(0xFF3E59A8), 0.34f)
    } else {
        lerp(containerColor, Color.White, 0.72f)
    }
    val midTint = if (campus.isDark) {
        lerp(containerColor, Color(0xFF1A2954), 0.35f)
    } else {
        lerp(containerColor, Color(0xFFF6F9FF), 0.45f)
    }
    val bottomTint = if (campus.isDark) {
        lerp(containerColor, Color(0xFF0A1128), 0.45f)
    } else {
        lerp(containerColor, Color(0xFFDEE9FF), 0.42f)
    }
    val extrudedLipColor = if (campus.isDark) {
        Color(0xFF040814)
    } else {
        Color(0xFF9EB3E8).copy(alpha = 0.72f)
    }
    val rimBorder = Brush.linearGradient(
        colors = if (campus.isDark) {
            listOf(
                Color.White.copy(alpha = 0.44f),
                SkyGlow.copy(alpha = 0.40f),
                campus.cardBorder.copy(alpha = 0.72f),
                PrimaryPurple.copy(alpha = 0.35f)
            )
        } else {
            listOf(
                Color.White,
                Color.White.copy(alpha = 0.90f),
                SkyGlow.copy(alpha = 0.45f),
                Color.White.copy(alpha = 0.85f)
            )
        }
    )
    val outerGlow = if (campus.isDark) {
        PrimaryPurple.copy(alpha = 0.36f)
    } else {
        campus.clayShadow.copy(alpha = 0.48f)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .drawBehind {
                // 3D extruded glass base lip underneath the card
                val lipDepth = 4.dp.toPx()
                val corner = 24.dp.toPx()
                drawRoundRect(
                    color = extrudedLipColor,
                    topLeft = Offset(1.dp.toPx(), lipDepth),
                    size = Size(size.width - 2.dp.toPx(), size.height - lipDepth),
                    cornerRadius = CornerRadius(corner, corner)
                )
            }
            .padding(bottom = 4.dp)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = if (campus.isDark) 16.dp else 14.dp,
                    shape = shape,
                    ambientColor = outerGlow,
                    spotColor = outerGlow
                )
                .clip(shape)
                .then(
                    if (onClick != null) {
                        Modifier.clickable(
                            interactionSource = interactionSource,
                            indication = androidx.compose.material3.ripple(),
                            onClick = onClick
                        )
                    } else {
                        Modifier
                    }
                ),
            shape = shape,
            color = Color.Transparent,
            border = BorderStroke(1.35.dp, rimBorder),
            shadowElevation = 0.dp
        ) {
            Box(
                modifier = Modifier
                    .background(Brush.linearGradient(listOf(topTint, midTint, bottomTint)))
                    .drawBehind {
                        // Crisp diagonal crystal glass shine beam
                        val shinePath = androidx.compose.ui.graphics.Path().apply {
                            moveTo(0f, 0f)
                            lineTo(size.width * 0.62f, 0f)
                            lineTo(size.width * 0.24f, size.height * 0.72f)
                            lineTo(0f, size.height * 0.42f)
                            close()
                        }
                        drawPath(
                            path = shinePath,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = if (campus.isDark) 0.16f else 0.56f),
                                    Color.White.copy(alpha = if (campus.isDark) 0.04f else 0.14f),
                                    Color.Transparent
                                ),
                                start = Offset.Zero,
                                end = Offset(size.width * 0.55f, size.height * 0.65f)
                            )
                        )
                        // Secondary narrow specular glass streak
                        val streakPath = androidx.compose.ui.graphics.Path().apply {
                            moveTo(size.width * 0.68f, 0f)
                            lineTo(size.width * 0.80f, 0f)
                            lineTo(size.width * 0.42f, size.height * 0.62f)
                            lineTo(size.width * 0.34f, size.height * 0.62f)
                            close()
                        }
                        drawPath(
                            path = streakPath,
                            brush = Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = if (campus.isDark) 0.09f else 0.30f),
                                    Color.Transparent
                                )
                            )
                        )
                        // Top-left specular lens glint
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(
                                    Color.White.copy(alpha = if (campus.isDark) 0.20f else 0.55f),
                                    Color.Transparent
                                )
                            ),
                            radius = 52.dp.toPx(),
                            center = Offset(size.width * 0.14f, 6.dp.toPx())
                        )
                        // Sharp bright top inner glass bevel line
                        drawRoundRect(
                            brush = Brush.horizontalGradient(
                                listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = if (campus.isDark) 0.42f else 0.92f),
                                    SkyGlow.copy(alpha = if (campus.isDark) 0.35f else 0.28f),
                                    Color.Transparent
                                )
                            ),
                            topLeft = Offset(14.dp.toPx(), 1.2.dp.toPx()),
                            size = Size((size.width - 28.dp.toPx()).coerceAtLeast(0f), 1.6.dp.toPx()),
                            cornerRadius = CornerRadius(4f, 4f)
                        )
                        // Subtle bottom inner refraction glow
                        drawRoundRect(
                            color = if (campus.isDark) SkyGlow.copy(alpha = 0.08f) else Color(0xFF7B97DB).copy(alpha = 0.14f),
                            topLeft = Offset(4.dp.toPx(), size.height - 3.dp.toPx()),
                            size = Size((size.width - 8.dp.toPx()).coerceAtLeast(0f), 2.5.dp.toPx()),
                            cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx())
                        )
                    }
            ) {
                Column(modifier = Modifier.padding(contentPadding), content = content)
            }
        }
    }
}

/**
 * Glossy 3D extruded glass pill button with top specular reflection & luminous colored drop shadow.
 */
@Composable
fun ClayPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    gradientColors: List<Color> = listOf(PrimaryPurple, RoyalPurple),
    icon: ImageVector? = null,
    enabled: Boolean = true,
    isLoading: Boolean = false
) {
    val haptic = LocalHapticFeedback.current
    val shape = RoundedCornerShape(18.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium),
        label = "glassButtonScale"
    )
    val baseColor = gradientColors.first()
    val endColor = gradientColors.last()
    val richColors = if (enabled) {
        listOf(lerp(baseColor, Color.White, 0.26f), baseColor, endColor)
    } else {
        listOf(Color.Gray.copy(alpha = 0.4f), Color.Gray.copy(alpha = 0.5f))
    }
    val lipColor = if (enabled) lerp(endColor, Color.Black, 0.36f) else Color.Gray.copy(alpha = 0.6f)

    Box(
        modifier = modifier
            .height(54.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .drawBehind {
                val lip = 3.5.dp.toPx()
                val corner = 18.dp.toPx()
                drawRoundRect(
                    color = lipColor,
                    topLeft = Offset(1.dp.toPx(), lip),
                    size = Size(size.width - 2.dp.toPx(), size.height - lip),
                    cornerRadius = CornerRadius(corner, corner)
                )
            }
            .padding(bottom = 3.5.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .shadow(
                    elevation = if (enabled) 14.dp else 0.dp,
                    shape = shape,
                    ambientColor = baseColor.copy(alpha = 0.55f),
                    spotColor = baseColor.copy(alpha = 0.72f)
                )
                .clip(shape)
                .background(Brush.linearGradient(richColors))
                .border(
                    1.3.dp,
                    Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.80f), Color.White.copy(alpha = 0.16f))
                    ),
                    shape
                )
                .clickable(
                    enabled = enabled && !isLoading,
                    interactionSource = interactionSource,
                    indication = androidx.compose.material3.ripple(color = Color.White)
                ) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
                .drawBehind {
                    // Top glossy crystal pill highlight
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            listOf(Color.White.copy(alpha = 0.44f), Color.Transparent)
                        ),
                        topLeft = Offset(5.dp.toPx(), 2.dp.toPx()),
                        size = Size((size.width - 10.dp.toPx()).coerceAtLeast(0f), size.height * 0.48f),
                        cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx())
                    )
                    // Diagonal shine glint
                    val beam = androidx.compose.ui.graphics.Path().apply {
                        moveTo(size.width * 0.12f, 0f)
                        lineTo(size.width * 0.34f, 0f)
                        lineTo(size.width * 0.20f, size.height)
                        lineTo(0f, size.height)
                        close()
                    }
                    drawPath(
                        path = beam,
                        brush = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.22f), Color.Transparent))
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = Color.White,
                    strokeWidth = 2.4.dp
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 18.dp)
                ) {
                    if (icon != null) {
                        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(
                        text = text,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun OnlineOfflinePill(
    isOnline: Boolean,
    isSyncing: Boolean,
    pendingCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val campus = LocalCampusColors.current
    val fgColor = when {
        isSyncing -> SkyGlow
        isOnline -> campus.success
        else -> campus.warning
    }
    val bgColor by animateColorAsState(
        targetValue = fgColor.copy(alpha = if (campus.isDark) 0.24f else 0.15f),
        label = "syncPillBg"
    )
    val label = when {
        isSyncing -> "Syncing..."
        !isOnline && pendingCount > 0 -> "Offline • $pendingCount"
        !isOnline -> "Offline"
        pendingCount > 0 -> "Online • $pendingCount"
        else -> "Online"
    }

    Surface(
        modifier = modifier
            .shadow(6.dp, RoundedCornerShape(50), ambientColor = fgColor.copy(alpha = 0.30f), spotColor = fgColor.copy(alpha = 0.42f))
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .testTag("online_offline_pill"),
        color = bgColor,
        border = BorderStroke(
            1.1.dp,
            Brush.linearGradient(listOf(Color.White.copy(alpha = if (campus.isDark) 0.40f else 0.85f), fgColor.copy(alpha = 0.55f)))
        ),
        shape = RoundedCornerShape(50)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (isSyncing) {
                CircularProgressIndicator(modifier = Modifier.size(13.dp), strokeWidth = 2.dp, color = fgColor)
            } else {
                Icon(
                    imageVector = if (isOnline) Icons.Filled.CloudDone else Icons.Filled.CloudOff,
                    contentDescription = label,
                    tint = fgColor,
                    modifier = Modifier.size(14.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (campus.isDark) lerp(fgColor, Color.White, 0.30f) else fgColor,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

@Composable
fun AvatarView(
    name: String,
    photoUri: String?,
    size: Dp = 46.dp,
    accentColor: Color = MaterialTheme.colorScheme.primary
) {
    val initials = name.trim()
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifBlank { "CP" }

    Box(
        modifier = Modifier
            .size(size)
            .shadow(10.dp, CircleShape, ambientColor = accentColor.copy(alpha = 0.50f), spotColor = accentColor.copy(alpha = 0.65f))
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    listOf(lerp(accentColor, Color.White, 0.32f), accentColor, lerp(accentColor, Color.Black, 0.24f))
                )
            )
            .border(
                1.8.dp,
                Brush.linearGradient(listOf(Color.White.copy(alpha = 0.92f), SkyGlow.copy(alpha = 0.45f))),
                CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        if (!photoUri.isNullOrBlank()) {
            AsyncImage(
                model = Uri.parse(photoUri),
                contentDescription = "$name photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = initials,
                style = MaterialTheme.typography.titleSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/**
 * 3D Shining Crystal Glass KPI Card:
 * - Physical 3D extruded colored base slab + 18.dp ambient jewel glow
 * - Multi-stop jewel gradient with high-contrast upper curved crystal reflection
 * - Top specular rim + glowing frosted glass icon capsule
 */
@Composable
fun StatKpiCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    gradientColors: List<Color>,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val shape = RoundedCornerShape(24.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium),
        label = "kpiGlassScale"
    )
    val primaryGlow = gradientColors.first()
    val tailColor = gradientColors.last()
    val richStops = listOf(
        lerp(primaryGlow, Color.White, 0.24f),
        primaryGlow,
        tailColor,
        lerp(tailColor, Color.Black, 0.22f)
    )
    val extrudedBase = lerp(tailColor, Color.Black, 0.38f)

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .drawBehind {
                val lip = 4.5.dp.toPx()
                val corner = 24.dp.toPx()
                drawRoundRect(
                    color = extrudedBase,
                    topLeft = Offset(1.dp.toPx(), lip),
                    size = Size(size.width - 2.dp.toPx(), size.height - lip),
                    cornerRadius = CornerRadius(corner, corner)
                )
            }
            .padding(bottom = 4.5.dp)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 16.dp,
                    shape = shape,
                    ambientColor = primaryGlow.copy(alpha = 0.55f),
                    spotColor = primaryGlow.copy(alpha = 0.75f)
                )
                .clip(shape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = androidx.compose.material3.ripple(color = Color.White)
                ) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                },
            shape = shape,
            color = Color.Transparent,
            border = BorderStroke(
                1.4.dp,
                Brush.linearGradient(
                    listOf(Color.White.copy(alpha = 0.85f), Color.White.copy(alpha = 0.22f), SkyGlow.copy(alpha = 0.32f))
                )
            ),
            shadowElevation = 0.dp
        ) {
            Box(
                modifier = Modifier
                    .background(Brush.linearGradient(richStops))
                    .drawBehind {
                        // Crisp curved/angled crystal glass sheen over upper half
                        val glossPath = androidx.compose.ui.graphics.Path().apply {
                            moveTo(0f, 0f)
                            lineTo(size.width * 0.85f, 0f)
                            lineTo(size.width * 0.38f, size.height * 0.62f)
                            lineTo(0f, size.height * 0.45f)
                            close()
                        }
                        drawPath(
                            path = glossPath,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.38f),
                                    Color.White.copy(alpha = 0.12f),
                                    Color.Transparent
                                ),
                                start = Offset.Zero,
                                end = Offset(size.width * 0.72f, size.height * 0.55f)
                            )
                        )
                        // Sharp top-edge glass bevel gleam
                        drawRoundRect(
                            brush = Brush.horizontalGradient(
                                listOf(Color.Transparent, Color.White.copy(alpha = 0.82f), Color.Transparent)
                            ),
                            topLeft = Offset(12.dp.toPx(), 1.2.dp.toPx()),
                            size = Size((size.width - 24.dp.toPx()).coerceAtLeast(0f), 1.6.dp.toPx()),
                            cornerRadius = CornerRadius(4f, 4f)
                        )
                        // Luminous specular orbs
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(Color.White.copy(alpha = 0.32f), Color.Transparent)
                            ),
                            radius = 48.dp.toPx(),
                            center = Offset(size.width - 8.dp.toPx(), 10.dp.toPx())
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.12f),
                            radius = 24.dp.toPx(),
                            center = Offset(size.width - 12.dp.toPx(), size.height - 4.dp.toPx())
                        )
                    }
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // 3D Frosted Glass Icon Capsule
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .shadow(6.dp, RoundedCornerShape(14.dp), ambientColor = Color.Black.copy(alpha = 0.25f))
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(Color.White.copy(alpha = 0.46f), Color.White.copy(alpha = 0.16f))
                                )
                            )
                            .border(
                                1.2.dp,
                                Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.85f), Color.White.copy(alpha = 0.22f))),
                                RoundedCornerShape(14.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(icon, contentDescription = title, tint = Color.White, modifier = Modifier.size(23.dp))
                    }
                    Text(
                        text = value,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White.copy(alpha = 0.98f),
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.86f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

/**
 * 3D Shining Frosted Glass Quick Action tile featuring an extruded 3D jewel icon badge
 * with top-left specular lens glint and crisp diagonal glass sheen.
 */
@Composable
fun QuickActionSquareTile(
    label: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val campus = LocalCampusColors.current
    val haptic = LocalHapticFeedback.current
    val shape = RoundedCornerShape(22.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.58f, stiffness = Spring.StiffnessMedium),
        label = "quickGlassTileScale"
    )

    val tileTop = if (campus.isDark) lerp(campus.cardBackground, Color(0xFF334B8D), 0.34f) else Color(0xFCFFFFFF)
    val tileBottom = if (campus.isDark) lerp(campus.cardBackground, Color(0xFF0A1229), 0.45f) else Color(0xE8E2ECFF)
    val tileLip = if (campus.isDark) Color(0xFF030611) else Color(0xFF9FB4E8).copy(alpha = 0.65f)
    val tileBorder = Brush.linearGradient(
        if (campus.isDark) {
            listOf(Color.White.copy(alpha = 0.38f), SkyGlow.copy(alpha = 0.28f), accentColor.copy(alpha = 0.38f))
        } else {
            listOf(Color.White, Color.White.copy(alpha = 0.92f), accentColor.copy(alpha = 0.28f))
        }
    )
    val badgeShape = RoundedCornerShape(16.dp)
    val badgeGradient = listOf(
        lerp(accentColor, Color.White, 0.36f),
        accentColor,
        lerp(accentColor, Color.Black, 0.26f)
    )
    val badgeLip = lerp(accentColor, Color.Black, 0.42f)

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .drawBehind {
                val lip = 3.5.dp.toPx()
                val corner = 22.dp.toPx()
                drawRoundRect(
                    color = tileLip,
                    topLeft = Offset(1.dp.toPx(), lip),
                    size = Size(size.width - 2.dp.toPx(), size.height - lip),
                    cornerRadius = CornerRadius(corner, corner)
                )
            }
            .padding(bottom = 3.5.dp)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .shadow(
                    elevation = if (campus.isDark) 12.dp else 10.dp,
                    shape = shape,
                    ambientColor = if (campus.isDark) accentColor.copy(alpha = 0.28f) else campus.clayShadow.copy(alpha = 0.44f),
                    spotColor = if (campus.isDark) accentColor.copy(alpha = 0.32f) else accentColor.copy(alpha = 0.28f)
                )
                .clip(shape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = androidx.compose.material3.ripple()
                ) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                },
            shape = shape,
            color = Color.Transparent,
            border = BorderStroke(1.25.dp, tileBorder),
            shadowElevation = 0.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.linearGradient(listOf(tileTop, tileBottom)))
                    .drawBehind {
                        // Diagonal crystal shine
                        val shine = androidx.compose.ui.graphics.Path().apply {
                            moveTo(0f, 0f)
                            lineTo(size.width * 0.70f, 0f)
                            lineTo(size.width * 0.24f, size.height * 0.58f)
                            lineTo(0f, size.height * 0.36f)
                            close()
                        }
                        drawPath(
                            path = shine,
                            brush = Brush.linearGradient(
                                listOf(
                                    Color.White.copy(alpha = if (campus.isDark) 0.14f else 0.62f),
                                    Color.Transparent
                                )
                            )
                        )
                        // Sharp top specular rim
                        drawRoundRect(
                            brush = Brush.horizontalGradient(
                                listOf(Color.Transparent, Color.White.copy(alpha = if (campus.isDark) 0.38f else 0.90f), Color.Transparent)
                            ),
                            topLeft = Offset(8.dp.toPx(), 1.dp.toPx()),
                            size = Size((size.width - 16.dp.toPx()).coerceAtLeast(0f), 1.3.dp.toPx()),
                            cornerRadius = CornerRadius(3f, 3f)
                        )
                    }
                    .padding(vertical = 14.dp, horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                // 3D Shining Jewel Icon Badge
                Box(
                    modifier = Modifier
                        .size(49.dp)
                        .drawBehind {
                            drawRoundRect(
                                color = badgeLip,
                                topLeft = Offset(0f, 2.5.dp.toPx()),
                                size = Size(size.width, size.height - 2.dp.toPx()),
                                cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx())
                            )
                        }
                        .padding(bottom = 2.5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .shadow(
                                elevation = 9.dp,
                                shape = badgeShape,
                                ambientColor = accentColor.copy(alpha = 0.58f),
                                spotColor = accentColor.copy(alpha = 0.78f)
                            )
                            .clip(badgeShape)
                            .background(Brush.linearGradient(badgeGradient))
                            .border(
                                1.2.dp,
                                Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.88f), Color.White.copy(alpha = 0.16f))),
                                badgeShape
                            )
                            .drawBehind {
                                drawRoundRect(
                                    brush = Brush.verticalGradient(
                                        listOf(Color.White.copy(alpha = 0.48f), Color.Transparent)
                                    ),
                                    topLeft = Offset(3.dp.toPx(), 2.dp.toPx()),
                                    size = Size((size.width - 6.dp.toPx()).coerceAtLeast(0f), size.height * 0.46f),
                                    cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
                                )
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.55f),
                                    radius = 3.2.dp.toPx(),
                                    center = Offset(10.dp.toPx(), 8.dp.toPx())
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(23.dp))
                    }
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = campus.textPrimary,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = LocalCampusColors.current.textPrimary,
            fontWeight = FontWeight.Bold
        )
        if (actionLabel != null && onActionClick != null) {
            TextButton(onClick = onActionClick) {
                Text(actionLabel, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun StatusPill(
    text: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    val campus = LocalCampusColors.current
    Surface(
        modifier = modifier.shadow(3.dp, RoundedCornerShape(50), ambientColor = color.copy(alpha = 0.22f), spotColor = color.copy(alpha = 0.30f)),
        color = color.copy(alpha = if (campus.isDark) 0.24f else 0.15f),
        border = BorderStroke(
            1.dp,
            Brush.linearGradient(listOf(Color.White.copy(alpha = if (campus.isDark) 0.30f else 0.80f), color.copy(alpha = 0.45f)))
        ),
        shape = RoundedCornerShape(50)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = if (campus.isDark) lerp(color, Color.White, 0.35f) else color,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            maxLines = 1
        )
    }
}

@Composable
fun CampusPageHeader(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    trailing: @Composable () -> Unit = {}
) {
    val headerGradient = Brush.horizontalGradient(
        listOf(Color(0xFF0A2264), Color(0xFF12338C), PrimaryPurple.copy(alpha = 0.92f))
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 10.dp,
                ambientColor = Color(0xFF0A2264).copy(alpha = 0.45f),
                spotColor = PrimaryPurple.copy(alpha = 0.45f)
            )
            .background(headerGradient)
            .drawBehind {
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.12f), Color.Transparent)
                    ),
                    size = Size(size.width, size.height * 0.5f)
                )
            }
            .padding(
                start = if (onBack != null) 8.dp else 18.dp,
                end = 14.dp,
                top = 12.dp,
                bottom = 13.dp
            )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onBack != null) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("back_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.16f))
                            .border(1.dp, Color.White.copy(alpha = 0.34f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
                Spacer(Modifier.width(4.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            trailing()
        }
    }
}

@Composable
fun SubScreenHeader(
    title: String,
    subtitle: String? = null,
    onBack: () -> Unit,
    trailing: @Composable () -> Unit = {}
) {
    CampusPageHeader(
        title = title,
        subtitle = subtitle,
        onBack = onBack,
        trailing = trailing
    )
}

@Composable
fun EmptyStateCard(
    title: String,
    message: String,
    icon: ImageVector = Icons.Outlined.Inbox,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    val campus = LocalCampusColors.current
    CampusCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .shadow(10.dp, CircleShape, ambientColor = PrimaryPurple.copy(alpha = 0.45f), spotColor = PrimaryPurple.copy(alpha = 0.55f))
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(lerp(PrimaryPurple, Color.White, 0.30f), PrimaryPurple, RoyalPurple)))
                    .border(1.6.dp, Color.White.copy(alpha = 0.80f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
            }
            Text(title, style = MaterialTheme.typography.titleMedium, color = campus.textPrimary, fontWeight = FontWeight.Bold)
            Text(
                message,
                style = MaterialTheme.typography.bodyMedium,
                color = campus.textSecondary,
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(4.dp))
                ClayPillButton(text = actionLabel, onClick = onAction)
            }
        }
    }
}

@Composable
fun FinanceBarChartCard(
    title: String,
    labels: List<String>,
    incomeValues: List<Float>,
    expenseValues: List<Float>,
    modifier: Modifier = Modifier
) {
    val campus = LocalCampusColors.current
    CampusCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = campus.textPrimary, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                LegendDot("Fees", PrimaryPurple)
                LegendDot("Expenses", ChampagneGold)
            }
        }
        Spacer(Modifier.height(14.dp))
        val maxVal = (incomeValues + expenseValues).maxOrNull()?.coerceAtLeast(100f) ?: 100f
        val primaryColor = PrimaryPurple
        val primaryLight = lerp(SkyGlow, Color.White, 0.20f)
        val expenseColor = ChampagneGold
        val expenseLight = lerp(ChampagneGold, Color.White, 0.42f)
        val gridColor = campus.cardBorder.copy(alpha = 0.55f)

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
        ) {
            val count = labels.size.coerceAtLeast(1)
            val groupWidth = size.width / count
            val barWidth = (groupWidth * 0.28f).coerceIn(14f, 36f)
            val gap = 8f
            val chartBottom = size.height - 8f
            val chartHeight = chartBottom - 8f

            listOf(0.25f, 0.5f, 0.75f, 1f).forEach { frac ->
                val y = chartBottom - chartHeight * frac
                drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.2f)
            }

            for (i in 0 until count) {
                val centerX = i * groupWidth + groupWidth / 2f
                val incH = ((incomeValues.getOrElse(i) { 0f }) / maxVal) * chartHeight
                val expH = ((expenseValues.getOrElse(i) { 0f }) / maxVal) * chartHeight
                val incTop = chartBottom - incH.coerceAtLeast(6f)
                val expTop = chartBottom - expH.coerceAtLeast(6f)
                val incLeft = centerX - barWidth - gap / 2f
                val expLeft = centerX + gap / 2f

                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(primaryLight, primaryColor, RoyalPurple)),
                    topLeft = Offset(incLeft, incTop),
                    size = Size(barWidth, incH.coerceAtLeast(6f)),
                    cornerRadius = CornerRadius(12f, 12f)
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.34f),
                    topLeft = Offset(incLeft + 3f, incTop + 3f),
                    size = Size((barWidth * 0.28f).coerceAtLeast(2f), (incH.coerceAtLeast(6f) - 6f).coerceAtLeast(2f)),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(expenseLight, expenseColor, Color(0xFFD97706))),
                    topLeft = Offset(expLeft, expTop),
                    size = Size(barWidth, expH.coerceAtLeast(6f)),
                    cornerRadius = CornerRadius(12f, 12f)
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.34f),
                    topLeft = Offset(expLeft + 3f, expTop + 3f),
                    size = Size((barWidth * 0.28f).coerceAtLeast(2f), (expH.coerceAtLeast(6f) - 6f).coerceAtLeast(2f)),
                    cornerRadius = CornerRadius(6f, 6f)
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
            labels.forEach { lbl ->
                Text(lbl, style = MaterialTheme.typography.labelSmall, color = campus.textSecondary, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .shadow(4.dp, CircleShape, ambientColor = color, spotColor = color)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(lerp(color, Color.White, 0.38f), color)))
        )
        Text(label, style = MaterialTheme.typography.labelSmall, color = LocalCampusColors.current.textSecondary, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun AttendanceDonutCard(
    presentCount: Int,
    lateCount: Int,
    absentCount: Int,
    leaveCount: Int
) {
    val campus = LocalCampusColors.current
    val total = (presentCount + lateCount + absentCount + leaveCount).coerceAtLeast(1)
    val pct = ((presentCount + lateCount) * 100f / total).toInt()
    CampusCard {
        Text("Student Attendance Overview", style = MaterialTheme.typography.titleMedium, color = campus.textPrimary, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(18.dp)) {
            Box(modifier = Modifier.size(114.dp), contentAlignment = Alignment.Center) {
                val trackColor = campus.cardBorder.copy(alpha = 0.45f)
                val successColor = MintGlow
                val warningColor = ChampagneGold
                val dangerColor = campus.danger
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
                    drawArc(trackColor, 0f, 360f, false, style = stroke)
                    val pSweep = 360f * presentCount / total
                    val lSweep = 360f * lateCount / total
                    val aSweep = 360f * absentCount / total
                    drawArc(successColor, -90f, pSweep, false, style = stroke)
                    drawArc(warningColor, -90f + pSweep, lSweep, false, style = stroke)
                    drawArc(dangerColor, -90f + pSweep + lSweep, aSweep, false, style = stroke)
                }
                Surface(
                    shape = CircleShape,
                    color = Color.Transparent,
                    border = BorderStroke(
                        1.2.dp,
                        Brush.linearGradient(listOf(Color.White.copy(alpha = if (campus.isDark) 0.36f else 0.95f), SkyGlow.copy(alpha = 0.28f)))
                    ),
                    shadowElevation = 6.dp,
                    modifier = Modifier.size(70.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    if (campus.isDark) {
                                        listOf(Color(0xFF24366B), Color(0xFF0E1836))
                                    } else {
                                        listOf(Color.White, Color(0xFFE9F0FF))
                                    }
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("$pct%", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = campus.textPrimary)
                            Text("Present", style = MaterialTheme.typography.labelSmall, color = campus.textSecondary)
                        }
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(7.dp), modifier = Modifier.weight(1f)) {
                AttendanceBreakdownRow("Present", presentCount, MintGlow)
                AttendanceBreakdownRow("Late", lateCount, ChampagneGold)
                AttendanceBreakdownRow("Absent", absentCount, campus.danger)
                AttendanceBreakdownRow("Leave / Holiday", leaveCount, SkyGlow)
            }
        }
    }
}

@Composable
private fun AttendanceBreakdownRow(label: String, count: Int, color: Color) {
    val campus = LocalCampusColors.current
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .size(11.dp)
                    .shadow(4.dp, CircleShape, ambientColor = color, spotColor = color)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(lerp(color, Color.White, 0.38f), color)))
            )
            Text(label, style = MaterialTheme.typography.bodyMedium, color = campus.textSecondary)
        }
        Text(count.toString(), style = MaterialTheme.typography.titleSmall, color = campus.textPrimary, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun NotificationBellButton(
    unreadCount: Int,
    onClick: () -> Unit
) {
    val campus = LocalCampusColors.current
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("notification_bell")
    ) {
        BadgedBox(
            badge = {
                if (unreadCount > 0) {
                    Badge(containerColor = campus.danger, contentColor = Color.White) {
                        Text(unreadCount.coerceAtMost(99).toString())
                    }
                }
            }
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(
                        if (campus.isDark) Color.White.copy(alpha = 0.08f) else PrimaryPurple.copy(alpha = 0.10f)
                    )
                    .border(
                        1.dp,
                        if (campus.isDark) Color.White.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.8f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.Notifications,
                    contentDescription = "Notifications",
                    tint = campus.textPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsBottomSheet(
    notifications: List<NotificationEntity>,
    onMarkRead: (String) -> Unit,
    onMarkAllRead: () -> Unit,
    onDismiss: () -> Unit
) {
    val campus = LocalCampusColors.current
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Notifications", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                TextButton(onClick = onMarkAllRead) { Text("Mark all read") }
            }
            Spacer(Modifier.height(8.dp))
            if (notifications.isEmpty()) {
                EmptyStateCard("All Caught Up", "No notifications right now.")
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().height(360.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(notifications, key = { it.id }) { item ->
                        CampusCard(
                            onClick = { onMarkRead(item.id) },
                            containerColor = if (item.isRead) campus.cardBackground else MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusPill(item.category, MaterialTheme.colorScheme.primary)
                                Text(
                                    SimpleDateFormat("MMM d, HH:mm", Locale.US).format(Date(item.timestamp)),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = campus.textSecondary
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(item.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = campus.textPrimary)
                            Text(item.body, style = MaterialTheme.typography.bodySmall, color = campus.textSecondary)
                        }
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
fun PdfReadyDialog(
    title: String,
    file: File,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val campus = LocalCampusColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .shadow(8.dp, CircleShape, ambientColor = campus.success, spotColor = campus.success)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(lerp(campus.success, Color.White, 0.25f), campus.success)))
                    .border(1.5.dp, Color.White.copy(alpha = 0.7f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
            }
        },
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Generated PDF document ready:", style = MaterialTheme.typography.bodyMedium)
                Text(file.name, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { PdfAndExportUtils.printPdfFile(context, file, title) }) {
                    Icon(Icons.Filled.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Print")
                }
                Button(onClick = { PdfAndExportUtils.viewPdf(context, file) }) {
                    Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Open")
                }
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = { PdfAndExportUtils.shareFile(context, file, "application/pdf", "Share $title") }) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Share")
                }
                TextButton(onClick = onDismiss) { Text("Close") }
            }
        }
    )
}

/**
 * Rounded-square pastel-tinted avatar matching the Students, Teachers & Transactions design.
 */
@Composable
fun CampusSquareAvatar(
    name: String,
    photoUri: String?,
    size: Dp = 48.dp,
    tintColor: Color = Color(0xFF143B96),
    cornerRadius: Dp = 14.dp
) {
    val campus = LocalCampusColors.current
    val initials = name.trim()
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifBlank { "CP" }
    val shape = RoundedCornerShape(cornerRadius)
    val bgTop = if (campus.isDark) tintColor.copy(alpha = 0.28f) else lerp(tintColor, Color.White, 0.87f)
    val bgBottom = if (campus.isDark) tintColor.copy(alpha = 0.16f) else lerp(tintColor, Color.White, 0.80f)

    Box(
        modifier = Modifier
            .size(size)
            .clip(shape)
            .background(Brush.linearGradient(listOf(bgTop, bgBottom)))
            .border(
                1.dp,
                if (campus.isDark) Color.White.copy(alpha = 0.18f) else Color.White,
                shape
            ),
        contentAlignment = Alignment.Center
    ) {
        if (!photoUri.isNullOrBlank()) {
            AsyncImage(
                model = Uri.parse(photoUri),
                contentDescription = "$name photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = initials,
                style = MaterialTheme.typography.titleMedium,
                color = if (campus.isDark) lerp(tintColor, Color.White, 0.55f) else tintColor,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/**
 * Frosted glass pill search field matching the Students & Alumni screens.
 */
@Composable
fun CampusSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    val campus = LocalCampusColors.current
    val shape = RoundedCornerShape(16.dp)
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text(placeholder, color = campus.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = campus.textSecondary) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Filled.Close, contentDescription = "Clear search", tint = campus.textSecondary, modifier = Modifier.size(18.dp))
                }
            }
        },
        singleLine = true,
        shape = shape,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = if (campus.isDark) Color(0xCC162247) else Color(0xF7FFFFFF),
            unfocusedContainerColor = if (campus.isDark) Color(0xB3121C3B) else Color(0xEBFFFFFF),
            focusedBorderColor = PrimaryPurple,
            unfocusedBorderColor = campus.cardBorder.copy(alpha = 0.85f)
        ),
        modifier = modifier
    )
}

/**
 * Compact 48.dp rounded-square icon button (tinted or solid primary navy/indigo).
 */
@Composable
fun CampusSquareIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isPrimary: Boolean = false,
    tint: Color = if (isPrimary) Color.White else Color(0xFF143B96),
    containerColor: Color = if (isPrimary) Color(0xFF0E2F82) else Color(0xFFEDF2FC)
) {
    val campus = LocalCampusColors.current
    val shape = RoundedCornerShape(14.dp)
    val bg = when {
        isPrimary -> Brush.linearGradient(listOf(Color(0xFF1740A6), Color(0xFF0A2468)))
        campus.isDark -> Brush.linearGradient(listOf(Color(0xFF1F2F5E), Color(0xFF152247)))
        else -> Brush.linearGradient(listOf(Color.White, containerColor))
    }
    Box(
        modifier = modifier
            .size(48.dp)
            .shadow(
                elevation = if (isPrimary) 8.dp else 4.dp,
                shape = shape,
                ambientColor = if (isPrimary) PrimaryPurple.copy(alpha = 0.45f) else campus.clayShadow.copy(alpha = 0.25f)
            )
            .clip(shape)
            .background(bg)
            .border(
                1.dp,
                if (isPrimary) Color.White.copy(alpha = 0.35f) else campus.cardBorder,
                shape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (isPrimary) Color.White else if (campus.isDark) Color.White else tint,
            modifier = Modifier.size(21.dp)
        )
    }
}

/**
 * Pill action button (+ Add Teacher, + Create Exam, Subjects, + Add).
 */
@Composable
fun CampusPillActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    filled: Boolean = true
) {
    val campus = LocalCampusColors.current
    val shape = RoundedCornerShape(50)
    val bgBrush = if (filled) {
        Brush.linearGradient(listOf(Color(0xFF163EA1), Color(0xFF0A2468)))
    } else if (campus.isDark) {
        Brush.linearGradient(listOf(Color(0xFF213163), Color(0xFF162247)))
    } else {
        Brush.linearGradient(listOf(Color.White, Color(0xFFEAF0FC)))
    }
    val fgColor = if (filled) Color.White else if (campus.isDark) Color.White else Color(0xFF0D2A73)

    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .shadow(
                elevation = if (filled) 8.dp else 4.dp,
                shape = shape,
                ambientColor = if (filled) PrimaryPurple.copy(alpha = 0.42f) else campus.clayShadow.copy(alpha = 0.25f)
            )
            .clip(shape)
            .clickable(onClick = onClick),
        shape = shape,
        color = Color.Transparent,
        border = BorderStroke(
            1.dp,
            if (filled) Color.White.copy(alpha = 0.32f) else campus.cardBorder
        )
    ) {
        Row(
            modifier = Modifier
                .background(bgBrush)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = fgColor, modifier = Modifier.size(18.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = fgColor,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

/**
 * Pill filter chip for Class / Batch selection ("All", "Class 1", "2025-26").
 */
@Composable
fun CampusFilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val campus = LocalCampusColors.current
    val shape = RoundedCornerShape(50)
    Surface(
        modifier = modifier
            .clip(shape)
            .clickable(onClick = onClick),
        shape = shape,
        color = Color.Transparent,
        border = BorderStroke(
            1.dp,
            when {
                selected -> Color.White.copy(alpha = 0.35f)
                campus.isDark -> campus.cardBorder
                else -> Color(0xFFDCE5F7)
            }
        )
    ) {
        Box(
            modifier = Modifier
                .background(
                    when {
                        selected -> Brush.linearGradient(listOf(Color(0xFF143A99), Color(0xFF0A2264)))
                        campus.isDark -> Brush.linearGradient(listOf(Color(0xAA17244B), Color(0xAA111A38)))
                        else -> Brush.linearGradient(listOf(Color(0xF5FFFFFF), Color(0xEBEEF3FC)))
                    }
                )
                .padding(horizontal = 16.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) Color.White else campus.textSecondary,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}

/**
 * Soft pastel chip for permission badges, exam subject tags, and status tags.
 */
@Composable
fun CampusPastelChip(
    text: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    val campus = LocalCampusColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = color.copy(alpha = if (campus.isDark) 0.22f else 0.13f),
        border = BorderStroke(0.8.dp, color.copy(alpha = if (campus.isDark) 0.40f else 0.25f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = if (campus.isDark) lerp(color, Color.White, 0.38f) else lerp(color, Color.Black, 0.18f),
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

/**
 * Selectable checkmark pill matching the Edit Exam Classes / Subjects selector.
 */
@Composable
fun CampusSelectChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val campus = LocalCampusColors.current
    val shape = RoundedCornerShape(50)
    Surface(
        modifier = modifier
            .clip(shape)
            .clickable(onClick = onClick),
        shape = shape,
        color = if (selected) Color(0xFF0C2A78) else if (campus.isDark) Color(0xFF17244B) else Color(0xFFF3F6FC),
        border = BorderStroke(
            1.dp,
            if (selected) Color(0xFF0C2A78) else campus.cardBorder
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (selected) {
                Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) Color.White else campus.textPrimary,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}

/**
 * Clean labeled rounded input field matching the Add Student & Edit Exam modal sheets.
 */
@Composable
fun CampusLabeledField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "",
    modifier: Modifier = Modifier,
    leadingPrefix: String? = null,
    singleLine: Boolean = true,
    enabled: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    val campus = LocalCampusColors.current
    val shape = RoundedCornerShape(16.dp)
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = campus.textPrimary,
            fontWeight = FontWeight.SemiBold
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            singleLine = singleLine,
            placeholder = if (placeholder.isNotBlank()) {
                { Text(placeholder, color = campus.textSecondary.copy(alpha = 0.72f)) }
            } else null,
            leadingIcon = if (!leadingPrefix.isNullOrBlank()) {
                {
                    Text(
                        text = leadingPrefix,
                        style = MaterialTheme.typography.titleMedium,
                        color = campus.textSecondary,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else null,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            shape = shape,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = if (campus.isDark) Color(0xFF18254B) else Color(0xFFF2F5FC),
                unfocusedContainerColor = if (campus.isDark) Color(0xFF141E3F) else Color(0xFFF2F5FC),
                disabledContainerColor = if (campus.isDark) Color(0xFF121A36) else Color(0xFFF2F5FC),
                focusedBorderColor = PrimaryPurple,
                unfocusedBorderColor = Color.Transparent,
                disabledBorderColor = Color.Transparent
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/**
 * Full-width rounded modal sheet matching Add Student & Edit Exam screenshots:
 * Top header with title & X close button, scrollable body, sticky Cancel & Save footer.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampusFormSheet(
    title: String,
    saveLabel: String,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
    saveEnabled: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    val campus = LocalCampusColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = null,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = if (campus.isDark) Color(0xFF0E1733) else Color.White
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Sheet Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = campus.textPrimary,
                    fontWeight = FontWeight.Bold
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = campus.textSecondary)
                }
            }
            HorizontalDivider(color = campus.cardBorder.copy(alpha = 0.6f))

            // Scrollable Form Body
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                content = content
            )

            // Sticky Bottom Bar
            HorizontalDivider(color = campus.cardBorder.copy(alpha = 0.6f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, campus.cardBorder),
                    modifier = Modifier
                        .weight(0.9f)
                        .height(50.dp)
                ) {
                    Text("Cancel", fontWeight = FontWeight.Bold, color = campus.textPrimary)
                }
                Button(
                    onClick = onSave,
                    enabled = saveEnabled,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF0B2B7B),
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1.3f)
                        .height(50.dp)
                ) {
                    Text(saveLabel, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
