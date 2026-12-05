package com.example.focusapp.ui.permissions

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.focusapp.theme.*
import com.example.focusapp.viewmodel.PermissionsState

data class PermissionItem(
    val title: String,
    val description: String,
    val isGranted: Boolean,
    val isRequired: Boolean,
    val onGrant: () -> Unit
)

@Composable
fun PermissionsScreen(
    permissionsState: PermissionsState,
    onPermissionsComplete: () -> Unit
) {
    val context = LocalContext.current

    val grantedCount = listOf(
        permissionsState.accessibilityEnabled,
        permissionsState.overlayEnabled,
        permissionsState.usageAccessEnabled,
        permissionsState.dndAccessEnabled,
        permissionsState.batteryOptIgnored,
        permissionsState.notificationsEnabled
    ).count { it }

    val progress by animateFloatAsState(
        targetValue = grantedCount / 6f,
        animationSpec = tween(600),
        label = "permProgress"
    )

    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    val permissions = listOf(
        PermissionItem(
            title = "Accessibility Service",
            description = "Detects when a blocked app opens and redirects you back to Focus",
            isGranted = permissionsState.accessibilityEnabled,
            isRequired = true,
            onGrant = {
                context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        ),
        PermissionItem(
            title = "Display Over Other Apps",
            description = "Shows the Focus lock screen immediately over blocked apps",
            isGranted = permissionsState.overlayEnabled,
            isRequired = true,
            onGrant = {
                context.startActivity(
                    Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:${context.packageName}")
                    )
                )
            }
        ),
        PermissionItem(
            title = "Usage Access",
            description = "Accurate foreground app detection across all Android versions",
            isGranted = permissionsState.usageAccessEnabled,
            isRequired = false,
            onGrant = {
                context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
            }
        ),
        PermissionItem(
            title = "Do Not Disturb Access",
            description = "Silences distracting notifications during your Focus session",
            isGranted = permissionsState.dndAccessEnabled,
            isRequired = false,
            onGrant = {
                context.startActivity(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
            }
        ),
        PermissionItem(
            title = "Battery Optimization",
            description = "Prevents Android from killing the Focus timer in the background",
            isGranted = permissionsState.batteryOptIgnored,
            isRequired = false,
            onGrant = {
                context.startActivity(
                    Intent(
                        Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                        Uri.parse("package:${context.packageName}")
                    )
                )
            }
        ),
        PermissionItem(
            title = "Notifications",
            description = "Displays persistent timer countdown in your notification shade",
            isGranted = permissionsState.notificationsEnabled,
            isRequired = false,
            onGrant = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startActivity(
                        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                        }
                    )
                }
            }
        )
    )

    SpatialBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.Start
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(400)) + slideInVertically(tween(400)) { -30 }
            ) {
                Column(horizontalAlignment = Alignment.Start) {
                    AuroraTitle(
                        eyebrow = "Before we begin",
                        title = "Setup Permissions",
                        fontSize = 30.sp,
                        glowWidth = 220.dp
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Grant these permissions to enable reliable app blocking.",
                        fontSize = 14.sp,
                        color = GlassOnBackground.copy(alpha = 0.65f)
                    )

                    Spacer(Modifier.height(20.dp))

                    // Spatial Glass Progress Module
                    SpatialGlassModule(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 20.dp
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Setup Progress",
                                    fontSize = 13.sp,
                                    color = GlassOnBackground.copy(alpha = 0.75f),
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "$grantedCount / 6",
                                    fontSize = 13.sp,
                                    color = AuroraCyan,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = AuroraCyan,
                                trackColor = Color(0x1FFFFFFF)
                            )
                        }
                    }

                    Spacer(Modifier.height(18.dp))
                }
            }

            permissions.forEachIndexed { index, perm ->
                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn(tween(350, delayMillis = index * 60)) +
                            slideInVertically(tween(350, delayMillis = index * 60)) { 40 }
                ) {
                    PermissionCard(item = perm)
                }
                Spacer(Modifier.height(10.dp))
            }

            Spacer(Modifier.height(20.dp))

            SpatialPrimaryPillButton(
                text = if (permissionsState.canStartSession) "Let's get started!" else "Grant Required Permissions",
                onClick = onPermissionsComplete,
                enabled = permissionsState.canStartSession
            )

            if (!permissionsState.canStartSession) {
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = GlassTertiary,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Accessibility & Overlay are required",
                        fontSize = 13.sp,
                        color = GlassTertiary
                    )
                }
            }
        }
    }
}

@Composable
fun PermissionCard(item: PermissionItem) {
    SpatialGlassModule(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 20.dp,
        tintColor = if (item.isGranted) AuroraEmerald else null,
        borderHighlight = if (item.isGranted) AuroraEmerald else null
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        if (item.isGranted) AuroraEmerald.copy(alpha = 0.18f)
                        else Color(0x1AFFFFFF)
                    )
                    .border(
                        1.dp,
                        if (item.isGranted) AuroraEmerald.copy(alpha = 0.4f) else Color(0x28FFFFFF),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (item.isGranted) Icons.Default.CheckCircle else Icons.Default.Warning,
                    contentDescription = null,
                    tint = if (item.isGranted) AuroraEmerald else GlassTertiary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = item.title,
                        fontSize = 15.sp,
                        color = GlassOnBackground,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (item.isRequired) {
                        Spacer(Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = GlassError.copy(alpha = 0.18f)
                        ) {
                            Text(
                                text = "REQUIRED",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = GlassError,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = item.description,
                    fontSize = 13.sp,
                    color = GlassOnBackground.copy(alpha = 0.65f)
                )
            }

            Spacer(Modifier.width(10.dp))

            if (!item.isGranted) {
                Button(
                    onClick = item.onGrant,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GlassPrimary,
                        contentColor = GlassOnPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text("Grant", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
