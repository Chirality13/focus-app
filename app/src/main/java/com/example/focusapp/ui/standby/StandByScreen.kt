package com.example.focusapp.ui.standby

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.focusapp.theme.*
import com.example.focusapp.viewmodel.FocusUiState
import kotlinx.coroutines.delay

val ROAST_TEMPLATES = listOf(
    "Couldn't even last %s before checking %s? Weak.",
    "Muscle memory betrayed you for %s after %s. Focus up.",
    "Is %s really that important? You only made it %s.",
    "Imagine abandoning your goals just to check %s after %s.",
    "Your attention span is fried. %s broke you in just %s.",
    "That was embarrassing. You ruined your flow for %s at %s."
)

@Composable
fun StandByScreen(
    uiState: FocusUiState,
    onGiveUp: () -> Unit,
    onDismissRoast: () -> Unit
) {
    LaunchedEffect(uiState.showRoast) {
        if (uiState.showRoast) {
            delay(6000L)
            onDismissRoast()
        }
    }

    val sessionProgress = if (uiState.totalDurationMs > 0) {
        1f - (uiState.remainingMs.toFloat() / uiState.totalDurationMs.toFloat())
    } else 0f

    val animatedProgress by animateFloatAsState(
        targetValue = sessionProgress,
        animationSpec = tween(500, easing = LinearEasing),
        label = "sessionProg"
    )

    var showEmergencyQuitDialog by remember { mutableStateOf(false) }

    SpatialBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // ── Top Header: Receding context + Glowing Aurora Title ──────────
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = "Stay present.",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = GlassOnBackground.copy(alpha = 0.28f),
                    modifier = Modifier.blur(2.5.dp)
                )
                Spacer(Modifier.height(10.dp))
                AuroraTitle(
                    title = "In Focus",
                    fontSize = 30.sp,
                    glowWidth = 170.dp
                )
                if (uiState.relapseCount > 0) {
                    Spacer(Modifier.height(14.dp))
                    SpatialGlassModule(
                        cornerRadius = 50.dp,
                        tintColor = GlassError,
                        borderHighlight = GlassError
                    ) {
                        Text(
                            text = "Interruptions: ${uiState.relapseCount}",
                            color = GlassError,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // ── Spatial Glass Central Timer Module ───────────────────────────
            Box(contentAlignment = Alignment.Center) {
                // Soft diffused Aurora glow behind the glass orb
                Box(
                    modifier = Modifier
                        .width(260.dp)
                        .height(120.dp)
                        .blur(64.dp)
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    AuroraIndigo.copy(alpha = 0.60f),
                                    AuroraCyan.copy(alpha = 0.50f),
                                    AuroraAmber.copy(alpha = 0.45f)
                                )
                            ),
                            shape = CircleShape
                        )
                )

                // Floating Spatial Glass Orb
                Box(
                    modifier = Modifier
                        .size(292.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(0x1CFFFFFF),
                                    Color(0x08FFFFFF),
                                    Color(0x14FFFFFF)
                                )
                            )
                        )
                        .border(
                            width = 1.dp,
                            brush = Brush.linearGradient(
                                listOf(
                                    Color(0x52FFFFFF),
                                    Color(0x14FFFFFF),
                                    Color(0x30FFFFFF)
                                )
                            ),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(264.dp)) {
                        drawArc(
                            color = Color(0x1FFFFFFF),
                            startAngle = 135f,
                            sweepAngle = 270f,
                            useCenter = false,
                            style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
                        )
                        drawArc(
                            brush = Brush.sweepGradient(
                                listOf(AuroraIndigo, AuroraCyan, AuroraAmber, AuroraIndigo)
                            ),
                            startAngle = 135f,
                            sweepAngle = 270f * animatedProgress,
                            useCenter = false,
                            style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "REMAINING",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = GlassOnBackground.copy(alpha = 0.55f),
                            letterSpacing = 3.sp
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = formatTimer(uiState.remainingMs),
                            fontSize = 64.sp,
                            fontWeight = FontWeight.Light,
                            color = GlassOnBackground,
                            letterSpacing = (-2).sp,
                            style = androidx.compose.ui.text.TextStyle(fontFeatureSettings = "tnum")
                        )
                    }
                }
            }

            // ── Spatial Glass Emergency Quit Pill ────────────────────────────
            SpatialGlassModule(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clickable { showEmergencyQuitDialog = true },
                cornerRadius = 50.dp,
                tintColor = GlassError,
                borderHighlight = GlassError
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Emergency Quit",
                        tint = GlassError,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Emergency Quit",
                        color = GlassError,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.2.sp
                    )
                }
            }
        }

        if (showEmergencyQuitDialog) {
            AlertDialog(
                onDismissRequest = { showEmergencyQuitDialog = false },
                containerColor = Color(0xFF121218),
                titleContentColor = GlassOnBackground,
                textContentColor = GlassOnSurface,
                title = {
                    Text("Emergency Quit?", fontWeight = FontWeight.SemiBold)
                },
                text = {
                    Text("This will end your active focus session early and unblock your apps.")
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showEmergencyQuitDialog = false
                            onGiveUp()
                        },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GlassError,
                            contentColor = GlassOnError
                        )
                    ) {
                        Text("Quit Session", fontWeight = FontWeight.SemiBold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showEmergencyQuitDialog = false }) {
                        Text("Keep Focusing", color = GlassOnBackground)
                    }
                }
            )
        }

        // Overlays
        AnimatedVisibility(visible = uiState.showRoast, enter = fadeIn(), exit = fadeOut()) {
            RoastOverlay(
                appName = uiState.blockedAppName,
                elapsedMs = uiState.totalDurationMs - uiState.remainingMs,
                onDismiss = onDismissRoast
            )
        }

        AnimatedVisibility(visible = uiState.isStintComplete, enter = fadeIn(), exit = fadeOut()) {
            SessionCompleteOverlay(uiState = uiState)
        }
    }
}

@Composable
private fun RoastOverlay(appName: String, elapsedMs: Long, onDismiss: () -> Unit) {
    val randomRoast = remember { ROAST_TEMPLATES.random() }
    val timeStr = formatTimer(elapsedMs)
    val text = String.format(randomRoast, timeStr, appName)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xEB000000))
            .clickable { onDismiss() },
        contentAlignment = Alignment.Center
    ) {
        SpatialGlassModule(
            modifier = Modifier
                .padding(28.dp)
                .fillMaxWidth(),
            cornerRadius = 28.dp,
            tintColor = GlassError,
            borderHighlight = GlassError
        ) {
            Column(
                horizontalAlignment = Alignment.Start,
                modifier = Modifier.padding(28.dp)
            ) {
                Text(
                    "INTERRUPTED",
                    color = GlassError,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 2.sp
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    text,
                    color = GlassOnBackground,
                    fontSize = 22.sp,
                    textAlign = TextAlign.Start,
                    fontWeight = FontWeight.Normal,
                    lineHeight = 30.sp
                )
                Spacer(Modifier.height(28.dp))
                Text(
                    "Tap anywhere to return to focus",
                    color = GlassOnBackground.copy(alpha = 0.55f),
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
private fun SessionCompleteOverlay(uiState: FocusUiState) {
    SpatialBackdrop {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            SpatialGlassModule(
                modifier = Modifier
                    .padding(28.dp)
                    .fillMaxWidth(),
                cornerRadius = 28.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AuroraTitle(
                        title = "Session Complete",
                        fontSize = 28.sp,
                        glowWidth = 220.dp
                    )
                    Spacer(Modifier.height(24.dp))
                    Text(
                        "Total Focus: ${formatTimer(uiState.totalDurationMs)}",
                        color = GlassOnBackground,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Interruptions: ${uiState.relapseCount}",
                        color = if (uiState.relapseCount == 0) AuroraEmerald else GlassError,
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}

private fun formatTimer(ms: Long): String {
    val totalSecs = (ms / 1000).coerceAtLeast(0)
    val hours = totalSecs / 3600
    val minutes = (totalSecs % 3600) / 60
    val seconds = totalSecs % 60
    return if (hours > 0) "%d:%02d:%02d".format(hours, minutes, seconds)
    else "%02d:%02d".format(minutes, seconds)
}
