package com.example.focusapp.ui.standby

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.focusapp.theme.*
import com.example.focusapp.viewmodel.FocusUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun StandByScreen(
    uiState: FocusUiState,
    onGiveUp: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // OLED burn-in protection: shift position every 60 seconds
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        var tick = 0
        while (true) {
            delay(60_000L)
            tick++
            offsetX = (8f * kotlin.math.sin(tick * 0.7)).toFloat()
            offsetY = (6f * kotlin.math.cos(tick * 1.1)).toFloat()
        }
    }

    // Real-time clock
    var currentTime by remember { mutableStateOf(getCurrentTime()) }
    var currentDate by remember { mutableStateOf(getCurrentDate()) }
    LaunchedEffect(Unit) {
        while (true) {
            currentTime = getCurrentTime()
            currentDate = getCurrentDate()
            delay(1000L)
        }
    }

    // Battery level
    var batteryLevel by remember { mutableIntStateOf(0) }
    var isCharging by remember { mutableStateOf(false) }
    DisposableEffect(Unit) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context, intent: Intent) {
                batteryLevel = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, 0)
                val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
                isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                        status == BatteryManager.BATTERY_STATUS_FULL
            }
        }
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        val intent = context.registerReceiver(receiver, filter)
        intent?.let {
            batteryLevel = it.getIntExtra(BatteryManager.EXTRA_LEVEL, 0)
            val status = it.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
            isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                    status == BatteryManager.BATTERY_STATUS_FULL
        }
        onDispose { context.unregisterReceiver(receiver) }
    }

    // Emergency exit long-press state (5 seconds)
    var holdProgress by remember { mutableFloatStateOf(0f) }
    var isHolding by remember { mutableStateOf(false) }
    var holdJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }

    // Session progress
    val sessionProgress = if (uiState.totalDurationMs > 0) {
        1f - (uiState.remainingMs.toFloat() / uiState.totalDurationMs.toFloat())
    } else 0f

    val animatedProgress by animateFloatAsState(
        targetValue = sessionProgress,
        animationSpec = tween(500),
        label = "sessionProg"
    )

    // Subtle pulse on timer digits
    val pulseAnim = rememberInfiniteTransition(label = "timerPulse")
    val timerAlpha by pulseAnim.animateFloat(
        initialValue = 1f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(tween(1000, easing = EaseInOut), RepeatMode.Reverse),
        label = "timerAlpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OledBlack),
        contentAlignment = Alignment.Center
    ) {
        // Subtle ambient glow in background
        Box(
            modifier = Modifier
                .size(400.dp)
                .offset(offsetX.dp, offsetY.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(FocusPrimary.copy(alpha = 0.08f), Color.Transparent)
                    )
                )
        )

        // Main content with burn-in protection offset
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 8.dp, horizontal = 24.dp)
                .offset(offsetX.dp, offsetY.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            // ── LEFT: Focus Countdown ─────────────────────────────────────
            Column(
                modifier = Modifier.weight(2f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "FOCUS MODE",
                    style = MaterialTheme.typography.labelLarge,
                    color = FocusPrimary.copy(alpha = 0.7f),
                    letterSpacing = 6.sp
                )

                Spacer(Modifier.height(8.dp))

                val formattedTime = formatTime(uiState.remainingMs)
                Text(
                    text = formattedTime,
                    fontSize = if (uiState.remainingMs >= 3600_000) 56.sp else 72.sp,
                    fontWeight = FontWeight.Black,
                    color = OledWhite,
                    modifier = Modifier.alpha(timerAlpha),
                    letterSpacing = (-2).sp
                )

                Spacer(Modifier.height(10.dp))

                // Progress bar
                Box(
                    modifier = Modifier
                        .width(280.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color(0xFF1A1A30))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(animatedProgress)
                            .clip(RoundedCornerShape(2.dp))
                            .background(
                                Brush.horizontalGradient(listOf(FocusPrimary, FocusSecondary))
                            )
                    )
                }

                Spacer(Modifier.height(8.dp))

                Text(
                    text = "${(animatedProgress * 100).toInt()}% complete",
                    style = MaterialTheme.typography.labelMedium,
                    color = FocusPrimary.copy(alpha = 0.5f),
                    letterSpacing = 2.sp
                )

                Spacer(Modifier.height(20.dp))

                // Emergency exit button — requires 5-second hold
                val holdAlpha by animateFloatAsState(
                    targetValue = if (isHolding) 1f else 0.5f,
                    animationSpec = tween(200),
                    label = "holdAlpha"
                )

                Box(contentAlignment = Alignment.Center) {
                    if (holdProgress > 0f) {
                        Canvas(modifier = Modifier.size(72.dp)) {
                            drawArc(
                                color = FocusError,
                                startAngle = -90f,
                                sweepAngle = 360f * holdProgress,
                                useCenter = false,
                                style = Stroke(
                                    width = 4.dp.toPx(),
                                    cap = StrokeCap.Round
                                ),
                                topLeft = Offset(4.dp.toPx(), 4.dp.toPx()),
                                size = Size(
                                    size.width - 8.dp.toPx(),
                                    size.height - 8.dp.toPx()
                                )
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(FocusError.copy(alpha = holdProgress * 0.4f + 0.1f))
                            .alpha(holdAlpha)
                            .pointerInput(Unit) {
                                detectTapGestures(
                                    onPress = {
                                        isHolding = true
                                        holdJob = scope.launch {
                                            val steps = 50
                                            repeat(steps) { i ->
                                                delay(100L)
                                                holdProgress = (i + 1) / steps.toFloat()
                                                if (holdProgress >= 1f) {
                                                    isHolding = false
                                                    onGiveUp()
                                                    return@launch
                                                }
                                            }
                                        }
                                        tryAwaitRelease()
                                        if (holdProgress < 1f) {
                                            holdJob?.cancel()
                                            isHolding = false
                                            holdProgress = 0f
                                        }
                                    }
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Give Up",
                            tint = FocusError,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (isHolding) "Release to cancel..." else "Hold 5s to give up",
                    style = MaterialTheme.typography.labelMedium,
                    color = FocusError.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center
                )
            }

            // Vertical divider
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(240.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, OledSubtle, Color.Transparent)
                        )
                    )
            )

            // ── RIGHT: Secondary Info Panel ───────────────────────────────
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = currentTime,
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Light,
                    color = OledWhite,
                    letterSpacing = 2.sp
                )
                Text(
                    text = currentDate,
                    style = MaterialTheme.typography.bodyMedium,
                    color = OledWhite.copy(alpha = 0.4f),
                    letterSpacing = 1.sp
                )

                Spacer(Modifier.height(28.dp))

                // Circular session progress ring
                CircularSessionRing(progress = animatedProgress)

                Spacer(Modifier.height(28.dp))

                // Battery indicator
                BatteryWidget(level = batteryLevel, isCharging = isCharging)

                Spacer(Modifier.height(20.dp))

                // Motivational phrase
                MotivationalText(
                    remainingMs = uiState.remainingMs,
                    totalMs = uiState.totalDurationMs
                )
            }
        }
    }
}

@Composable
private fun CircularSessionRing(progress: Float) {
    Box(
        modifier = Modifier.size(100.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = Color(0xFF111122),
                radius = size.minDimension / 2,
                style = Stroke(width = 8.dp.toPx())
            )
            drawArc(
                brush = Brush.sweepGradient(listOf(OledAccent, FocusSecondary, OledAccent)),
                startAngle = -90f,
                sweepAngle = 360f * progress,
                useCenter = false,
                style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${(progress * 100).toInt()}%",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = OledWhite
            )
            Text(
                text = "done",
                fontSize = 11.sp,
                color = OledWhite.copy(alpha = 0.4f)
            )
        }
    }
}

@Composable
private fun BatteryWidget(level: Int, isCharging: Boolean) {
    val batteryColor = when {
        isCharging -> FocusSecondary
        level <= 20 -> FocusError
        level <= 50 -> FocusTertiary
        else -> Color(0xFF4CAF50)
    }
    val batteryIcon = when {
        isCharging -> "⚡"
        level >= 60 -> "🔋"
        level >= 20 -> "🪫"
        else -> "🔴"
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(text = batteryIcon, fontSize = 18.sp)
        Spacer(Modifier.width(6.dp))
        Text(
            text = "$level%${if (isCharging) " ⚡" else ""}",
            style = MaterialTheme.typography.bodyMedium,
            color = batteryColor,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun MotivationalText(remainingMs: Long, totalMs: Long) {
    val progress = if (totalMs > 0) 1f - (remainingMs.toFloat() / totalMs) else 0f
    val message = when {
        progress < 0.1f -> "Deep work begins now"
        progress < 0.25f -> "Flow state loading..."
        progress < 0.5f -> "You're in the zone!"
        progress < 0.75f -> "Halfway there — keep going!"
        progress < 0.9f -> "Almost done, don't stop!"
        else -> "Final stretch — finish strong! 💪"
    }
    Text(
        text = message,
        style = MaterialTheme.typography.bodyMedium,
        color = OledWhite.copy(alpha = 0.3f),
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(horizontal = 8.dp)
    )
}

private fun formatTime(ms: Long): String {
    val totalSecs = (ms / 1000).coerceAtLeast(0)
    val hours = totalSecs / 3600
    val minutes = (totalSecs % 3600) / 60
    val seconds = totalSecs % 60
    return if (hours > 0) {
        "%d:%02d:%02d".format(hours, minutes, seconds)
    } else {
        "%02d:%02d".format(minutes, seconds)
    }
}

private fun getCurrentTime(): String =
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

private fun getCurrentDate(): String =
    SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date())
