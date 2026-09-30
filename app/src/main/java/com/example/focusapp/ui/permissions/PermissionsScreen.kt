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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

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
        label = "progress"
    )

    val permissions = listOf(
        PermissionItem(
            title = "Accessibility Service",
            description = "Core engine — detects which app is in the foreground so Focus can block it instantly.",
            isGranted = permissionsState.accessibilityEnabled,
            isRequired = true,
            onGrant = {
                context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        ),
        PermissionItem(
            title = "Display Over Other Apps",
            description = "Allows Focus to overlay a blocker screen when you open a blocked app.",
            isGranted = permissionsState.overlayEnabled,
            isRequired = true,
            onGrant = {
                context.startActivity(
                    Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:${context.packageName}"))
                )
            }
        ),
        PermissionItem(
            title = "Usage Access",
            description = "Secondary fallback to verify which app is in the foreground via UsageStatsManager.",
            isGranted = permissionsState.usageAccessEnabled,
            isRequired = false,
            onGrant = {
                context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
            }
        ),
        PermissionItem(
            title = "Do Not Disturb Access",
            description = "Automatically enables DND while a Focus Session is active to silence notifications.",
            isGranted = permissionsState.dndAccessEnabled,
            isRequired = false,
            onGrant = {
                context.startActivity(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
            }
        ),
        PermissionItem(
            title = "Ignore Battery Optimization",
            description = "Prevents Android from killing the timer service when the screen turns off.",
            isGranted = permissionsState.batteryOptIgnored,
            isRequired = false,
            onGrant = {
                context.startActivity(
                    Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                        Uri.parse("package:${context.packageName}"))
                )
            }
        ),
        PermissionItem(
            title = "Post Notifications",
            description = "Shows the persistent countdown notification in your status bar.",
            isGranted = permissionsState.notificationsEnabled,
            isRequired = false,
            onGrant = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    context.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                        putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                    })
                }
            }
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(FocusBackground, Color(0xFF0A0A24))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(400)) + slideInVertically(tween(400)) { -40 }
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    // Header
                    Text(
                        text = "🔐",
                        fontSize = 48.sp
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Setup Permissions",
                        style = MaterialTheme.typography.headlineLarge,
                        color = FocusOnBackground,
                        fontWeight = FontWeight.Black
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Grant these permissions to enable bulletproof app blocking",
                        style = MaterialTheme.typography.bodyMedium,
                        color = FocusOnSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    Spacer(Modifier.height(24.dp))

                    // Progress bar
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = FocusSurfaceVariant)
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Permissions",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = FocusOnSurface
                                )
                                Text(
                                    text = "$grantedCount / 6",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = FocusPrimaryVariant,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = FocusPrimary,
                                trackColor = FocusSurface
                            )
                        }
                    }

                    Spacer(Modifier.height(20.dp))
                }
            }

            // Permission cards
            permissions.forEachIndexed { index, perm ->
                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn(tween(400, delayMillis = index * 80)) +
                            slideInVertically(tween(400, delayMillis = index * 80)) { 60 }
                ) {
                    PermissionCard(item = perm)
                }
                Spacer(Modifier.height(12.dp))
            }

            Spacer(Modifier.height(16.dp))

            // CTA Button
            Button(
                onClick = onPermissionsComplete,
                enabled = permissionsState.canStartSession,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = FocusPrimary,
                    disabledContainerColor = FocusSurfaceVariant
                )
            ) {
                Text(
                    text = if (permissionsState.canStartSession) "Continue to Focus App →" else "Grant Required Permissions First",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            if (!permissionsState.canStartSession) {
                Spacer(Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = FocusTertiary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Accessibility & Overlay are required",
                        style = MaterialTheme.typography.bodyMedium,
                        color = FocusTertiary
                    )
                }
            }
        }
    }
}

@Composable
fun PermissionCard(item: PermissionItem) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (item.isGranted) 1.dp else 0.dp,
                color = if (item.isGranted) FocusPrimary.copy(alpha = 0.4f) else Color.Transparent,
                shape = RoundedCornerShape(16.dp)
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (item.isGranted) FocusSurface else FocusSurfaceVariant
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Status icon
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        if (item.isGranted) FocusPrimary.copy(alpha = 0.2f)
                        else Color(0xFF2A2A45)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (item.isGranted) Icons.Default.CheckCircle else Icons.Default.Warning,
                    contentDescription = null,
                    tint = if (item.isGranted) FocusPrimary else FocusTertiary,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = FocusOnBackground,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (item.isRequired) {
                        Spacer(Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = FocusError.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "REQUIRED",
                                style = MaterialTheme.typography.labelMedium,
                                color = FocusError,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = FocusOnSurface
                )
            }

            Spacer(Modifier.width(10.dp))

            if (!item.isGranted) {
                FilledTonalButton(
                    onClick = item.onGrant,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = FocusPrimary.copy(alpha = 0.2f),
                        contentColor = FocusPrimaryVariant
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text("Grant", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
