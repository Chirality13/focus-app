package com.example.focusapp.ui.home

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.focusapp.theme.*
import com.example.focusapp.viewmodel.FocusUiState

private val DURATION_OPTIONS = listOf(
    5 * 60 * 1000L to "5 min",
    10 * 60 * 1000L to "10 min",
    15 * 60 * 1000L to "15 min",
    25 * 60 * 1000L to "25 min",
    30 * 60 * 1000L to "30 min",
    45 * 60 * 1000L to "45 min",
    60 * 60 * 1000L to "1 hour",
    90 * 60 * 1000L to "1.5 hrs",
    120 * 60 * 1000L to "2 hours"
)

@Composable
fun HomeScreen(
    uiState: FocusUiState,
    onSetDuration: (Long) -> Unit,
    onOpenWhitelist: () -> Unit,
    onStartSession: () -> Unit,
    onOpenPermissions: () -> Unit
) {
    val pulseAnim = rememberInfiniteTransition(label = "pulse")
    val pulseScale by pulseAnim.animateFloat(
        initialValue = 1f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0f to FocusBackground,
                        0.5f to Color(0xFF0F0F28),
                        1f to Color(0xFF080820)
                    )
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
            AnimatedVisibility(visible, enter = fadeIn(tween(500)) + slideInVertically(tween(500)) { -60 }) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    // Header
                    Text("🎯", fontSize = 52.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Focus Mode",
                        style = MaterialTheme.typography.headlineLarge,
                        color = FocusOnBackground,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "Block distractions. Get things done.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = FocusOnSurface
                    )
                }
            }

            Spacer(Modifier.height(28.dp))

            // Permissions warning banner
            if (!uiState.permissionsState.allGranted) {
                AnimatedVisibility(visible, enter = fadeIn(tween(400, delayMillis = 100))) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenPermissions() },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = FocusTertiary.copy(alpha = 0.12f))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Warning, null, tint = FocusTertiary, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "Some permissions not granted",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = FocusTertiary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "Tap to review — blocking may be unreliable",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = FocusTertiary.copy(alpha = 0.7f)
                                )
                            }
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = FocusTertiary, modifier = Modifier.size(18.dp))
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }

            // Duration selector
            AnimatedVisibility(visible, enter = fadeIn(tween(400, delayMillis = 150)) + slideInVertically(tween(400, delayMillis = 150)) { 60 }) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = FocusSurface)
                ) {
                    Column(Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Timer, null, tint = FocusPrimary, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "Focus Duration",
                                style = MaterialTheme.typography.titleMedium,
                                color = FocusOnBackground,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(Modifier.height(16.dp))

                        // Duration grid
                        val chunked = DURATION_OPTIONS.chunked(3)
                        chunked.forEach { row ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                row.forEach { (ms, label) ->
                                    val selected = uiState.selectedDurationMs == ms
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { onSetDuration(ms) }
                                            .border(
                                                width = if (selected) 2.dp else 0.dp,
                                                color = if (selected) FocusPrimary else Color.Transparent,
                                                shape = RoundedCornerShape(12.dp)
                                            ),
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (selected) FocusPrimary.copy(alpha = 0.2f) else FocusSurfaceVariant
                                    ) {
                                        Text(
                                            text = label,
                                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                                            textAlign = TextAlign.Center,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) FocusPrimaryVariant else FocusOnSurface,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Whitelist section
            AnimatedVisibility(visible, enter = fadeIn(tween(400, delayMillis = 200)) + slideInVertically(tween(400, delayMillis = 200)) { 60 }) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenWhitelist() },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = FocusSurface)
                ) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(FocusSecondary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Apps, null, tint = FocusSecondary, modifier = Modifier.size(22.dp))
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Allowed Apps",
                                style = MaterialTheme.typography.titleMedium,
                                color = FocusOnBackground,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                if (uiState.whitelistedApps.isEmpty()) "All apps blocked during session"
                                else "${uiState.whitelistedApps.size} app${if (uiState.whitelistedApps.size != 1) "s" else ""} allowed",
                                style = MaterialTheme.typography.bodyMedium,
                                color = FocusOnSurface
                            )
                        }
                        Icon(Icons.Default.ChevronRight, null, tint = FocusOnSurface, modifier = Modifier.size(20.dp))
                    }
                }
            }

            Spacer(Modifier.height(28.dp))

            // Start button
            AnimatedVisibility(visible, enter = fadeIn(tween(400, delayMillis = 300)) + slideInVertically(tween(400, delayMillis = 300)) { 80 }) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Glow backdrop
                    if (uiState.permissionsState.canStartSession) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(pulseScale)
                                .height(64.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(FocusPrimary.copy(alpha = 0.3f), FocusSecondary.copy(alpha = 0.2f))
                                    )
                                )
                        )
                    }
                    Button(
                        onClick = onStartSession,
                        enabled = uiState.permissionsState.canStartSession,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FocusPrimary,
                            disabledContainerColor = FocusSurfaceVariant
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
                    ) {
                        Icon(Icons.Default.PlayArrow, null, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Start Focus Session",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Stats strip
            AnimatedVisibility(visible, enter = fadeIn(tween(400, delayMillis = 400))) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val selectedLabel = DURATION_OPTIONS.find { it.first == uiState.selectedDurationMs }?.second ?: ""
                    StatChip(icon = "⏱", label = selectedLabel, modifier = Modifier.weight(1f))
                    StatChip(icon = "🚫", label = "${uiState.whitelistedApps.size} allowed", modifier = Modifier.weight(1f))
                    StatChip(
                        icon = if (uiState.permissionsState.allGranted) "✅" else "⚠️",
                        label = if (uiState.permissionsState.allGranted) "All set" else "Partial",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun StatChip(icon: String, label: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = FocusSurfaceVariant
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(icon, fontSize = 18.sp)
            Spacer(Modifier.height(2.dp))
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                color = FocusOnSurface,
                textAlign = TextAlign.Center
            )
        }
    }
}
