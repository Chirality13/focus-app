package com.example.focusapp.ui.home

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.focusapp.theme.*
import com.example.focusapp.viewmodel.FocusUiState

@Composable
fun HomeScreen(
    uiState: FocusUiState,
    onSetDuration: (Long) -> Unit,
    onOpenWhitelist: () -> Unit,
    onStartSession: () -> Unit,
    onOpenPermissions: () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    SpatialBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.Start
        ) {
            // ── Receding depth-of-field editorial context ────────────────────
            AnimatedVisibility(visible = visible, enter = fadeIn(tween(500))) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .blur(3.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = "Hyperfocus.",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = GlassOnBackground.copy(alpha = 0.28f)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Build a focused environment, cut out distractions, and define your goal clearly.",
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = GlassOnBackground.copy(alpha = 0.36f)
                    )
                }
            }

            Spacer(Modifier.height(26.dp))

            // ── Glowing Aurora Hero Lockup ───────────────────────────────────
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(500, delayMillis = 80)) + slideInVertically(tween(500, delayMillis = 80)) { 24 }
            ) {
                AuroraTitle(
                    eyebrow = "Ready to enter",
                    title = "FocusMode",
                    fontSize = 36.sp,
                    glowWidth = 220.dp
                )
            }

            Spacer(Modifier.height(26.dp))

            // ── Spatial Glass Permissions Alert Module ───────────────────────
            if (!uiState.permissionsState.allGranted) {
                AnimatedVisibility(visible, enter = fadeIn(tween(400, delayMillis = 120))) {
                    SpatialGlassModule(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenPermissions() },
                        cornerRadius = 20.dp,
                        tintColor = GlassTertiary,
                        borderHighlight = GlassTertiary
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Warning,
                                contentDescription = null,
                                tint = GlassTertiary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "Permissions Required",
                                    color = GlassOnBackground,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    "Tap to complete spatial setup",
                                    color = GlassTertiary.copy(alpha = 0.9f),
                                    fontSize = 12.sp
                                )
                            }
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = GlassTertiary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }

            // ── Spatial Glass Duration Selector Module ───────────────────────
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(450, delayMillis = 160)) + slideInVertically(tween(450, delayMillis = 160)) { 36 }
            ) {
                SpatialGlassModule(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 26.dp
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "SESSION DURATION",
                                fontSize = 11.sp,
                                letterSpacing = 1.6.sp,
                                color = GlassOnBackground.copy(alpha = 0.6f),
                                fontWeight = FontWeight.Medium
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(AuroraCyan.copy(alpha = 0.14f))
                                    .border(1.dp, AuroraCyan.copy(alpha = 0.35f), RoundedCornerShape(50))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    formatQuickDuration(uiState.selectedDurationMs),
                                    fontSize = 12.sp,
                                    color = AuroraCyan,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Spacer(Modifier.height(18.dp))

                        val totalSecs = (uiState.selectedDurationMs / 1000).coerceAtLeast(0)
                        val h = (totalSecs / 3600).toInt()
                        val m = ((totalSecs % 3600) / 60).toInt()
                        val s = (totalSecs % 60).toInt()

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ScrollableTimeColumn(
                                label = "HRS",
                                value = h,
                                max = 23,
                                onValueChange = { newH ->
                                    onSetDuration((newH * 3600L + m * 60L + s) * 1000L)
                                }
                            )
                            Text(
                                ":",
                                fontSize = 28.sp,
                                color = GlassOnBackground.copy(alpha = 0.28f),
                                fontWeight = FontWeight.Light
                            )
                            ScrollableTimeColumn(
                                label = "MIN",
                                value = m,
                                max = 59,
                                onValueChange = { newM ->
                                    onSetDuration((h * 3600L + newM * 60L + s) * 1000L)
                                }
                            )
                            Text(
                                ":",
                                fontSize = 28.sp,
                                color = GlassOnBackground.copy(alpha = 0.28f),
                                fontWeight = FontWeight.Light
                            )
                            ScrollableTimeColumn(
                                label = "SEC",
                                value = s,
                                max = 59,
                                onValueChange = { newS ->
                                    onSetDuration((h * 3600L + m * 60L + newS) * 1000L)
                                }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // ── Spatial Glass Allowed Apps Module ────────────────────────────
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(450, delayMillis = 220)) + slideInVertically(tween(450, delayMillis = 220)) { 36 }
            ) {
                SpatialGlassModule(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenWhitelist() },
                    cornerRadius = 22.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0x28FFFFFF), Color(0x0DFFFFFF))
                                    )
                                )
                                .border(1.dp, Color(0x38FFFFFF), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Apps,
                                contentDescription = null,
                                tint = AuroraCyan,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Allowed Apps",
                                fontSize = 15.sp,
                                color = GlassOnBackground,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                if (uiState.whitelistedApps.isEmpty()) "All distracting apps blocked"
                                else "${uiState.whitelistedApps.size} app${if (uiState.whitelistedApps.size != 1) "s" else ""} allowed",
                                fontSize = 13.sp,
                                color = GlassOnBackground.copy(alpha = 0.6f)
                            )
                        }
                        Icon(
                            Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = GlassOnBackground.copy(alpha = 0.5f)
                        )
                    }
                }
            }

            Spacer(Modifier.weight(1f, fill = true))
            Spacer(Modifier.height(28.dp))

            // ── Luminous White Pill CTA ──────────────────────────────────────
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(450, delayMillis = 280)) + slideInVertically(tween(450, delayMillis = 280)) { 50 }
            ) {
                SpatialPrimaryPillButton(
                    text = if (uiState.permissionsState.canStartSession) "Begin Session" else "Grant Permissions First",
                    onClick = onStartSession,
                    enabled = uiState.permissionsState.canStartSession && uiState.selectedDurationMs > 0L
                )
            }
        }
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun ScrollableTimeColumn(label: String, value: Int, max: Int, onValueChange: (Int) -> Unit) {
    val items = (0..max).toList()
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = value)

    LaunchedEffect(listState) {
        snapshotFlow { listState.firstVisibleItemIndex }.collect { index ->
            if (index in items.indices && index != value) {
                onValueChange(items[index])
            }
        }
    }

    val flingBehavior = rememberSnapFlingBehavior(lazyListState = listState)

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            label,
            fontSize = 10.sp,
            color = GlassOnBackground.copy(alpha = 0.5f),
            letterSpacing = 1.6.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .height(132.dp)
                .width(74.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0x16FFFFFF), Color(0x08FFFFFF), Color(0x16FFFFFF))
                    )
                )
                .border(1.dp, Color(0x2EFFFFFF), RoundedCornerShape(18.dp)),
            contentAlignment = Alignment.Center
        ) {
            LazyColumn(
                state = listState,
                flingBehavior = flingBehavior,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 46.dp)
            ) {
                items(items.size) { index ->
                    val isSelected = listState.firstVisibleItemIndex == index
                    Text(
                        text = "%02d".format(items[index]),
                        fontSize = if (isSelected) 34.sp else 22.sp,
                        color = if (isSelected) GlassOnBackground else GlassOnBackground.copy(alpha = 0.25f),
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Light,
                        textAlign = TextAlign.Center,
                        style = androidx.compose.ui.text.TextStyle(fontFeatureSettings = "tnum"),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                    )
                }
            }
        }
    }
}

private fun formatQuickDuration(ms: Long): String {
    val totalMins = (ms / 60000).coerceAtLeast(0)
    val hrs = totalMins / 60
    val mins = totalMins % 60
    return when {
        hrs > 0 && mins > 0 -> "${hrs}h ${mins}m"
        hrs > 0 -> "${hrs}h"
        mins > 0 -> "${mins}m"
        else -> "${(ms / 1000).coerceAtLeast(0)}s"
    }
}
