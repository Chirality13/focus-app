package com.example.focusapp.theme

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Deep obsidian spatial backdrop with slow-breathing ambient aurora light pools
 * so floating glass modules catch depth and translucency.
 */
@Composable
fun SpatialBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "spatialAurora")
    val drift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "auroraDrift"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF000000),
                        Color(0xFF05050B),
                        Color(0xFF000000)
                    )
                )
            )
    ) {
        // Ambient top-left indigo/violet depth pool
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = (-90 + drift * 30).dp, y = (-70 + drift * 20).dp)
                .size(280.dp)
                .blur(110.dp)
                .background(AuroraIndigo.copy(alpha = 0.18f), CircleShape)
        )
        // Ambient mid-right cyan depth pool
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .offset(x = (110 - drift * 25).dp, y = (-40 + drift * 35).dp)
                .size(260.dp)
                .blur(120.dp)
                .background(AuroraCyan.copy(alpha = 0.12f), CircleShape)
        )
        // Ambient bottom-left warm amber pool
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = (-80 + drift * 25).dp, y = (90 - drift * 20).dp)
                .size(240.dp)
                .blur(120.dp)
                .background(AuroraAmber.copy(alpha = 0.10f), CircleShape)
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding(),
            content = content
        )
    }
}

/**
 * FocusFlight-inspired glowing main title with horizontal Aurora Prism halo behind crisp white text.
 */
@Composable
fun AuroraTitle(
    title: String,
    eyebrow: String? = null,
    fontSize: TextUnit = 34.sp,
    glowWidth: Dp = 220.dp,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.Start) {
        if (eyebrow != null) {
            Text(
                text = eyebrow,
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal,
                color = GlassOnBackground.copy(alpha = 0.80f)
            )
            Spacer(Modifier.height(4.dp))
        }
        Box(contentAlignment = Alignment.CenterStart) {
            Box(
                modifier = Modifier
                    .width(glowWidth)
                    .height(46.dp)
                    .offset(x = (-6).dp, y = 4.dp)
                    .blur(34.dp)
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                AuroraIndigo.copy(alpha = 0.85f),
                                AuroraCyan.copy(alpha = 0.78f),
                                AuroraAmber.copy(alpha = 0.78f)
                            )
                        ),
                        shape = RoundedCornerShape(50)
                    )
            )
            Text(
                text = title,
                fontSize = fontSize,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.5).sp,
                color = GlassOnBackground
            )
        }
    }
}

/**
 * Spatial frosted-glass module with diagonal translucent sheen and specular rim highlight.
 */
@Composable
fun SpatialGlassModule(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    tintColor: Color? = null,
    borderHighlight: Color? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val shape: Shape = RoundedCornerShape(cornerRadius)
    val fillBrush = if (tintColor != null) {
        Brush.linearGradient(
            colors = listOf(
                tintColor.copy(alpha = 0.18f),
                tintColor.copy(alpha = 0.06f)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color(0x1EFFFFFF),
                Color(0x0AFFFFFF),
                Color(0x12FFFFFF)
            )
        )
    }

    val rimBrush = if (borderHighlight != null) {
        Brush.linearGradient(
            colors = listOf(
                borderHighlight.copy(alpha = 0.60f),
                borderHighlight.copy(alpha = 0.18f),
                borderHighlight.copy(alpha = 0.40f)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color(0x55FFFFFF),
                Color(0x14FFFFFF),
                Color(0x30FFFFFF)
            )
        )
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(fillBrush)
            .border(width = 1.dp, brush = rimBrush, shape = shape),
        content = content
    )
}

/**
 * Luminous crisp white pill CTA button inspired by FocusFlight's primary action.
 */
@Composable
fun SpatialPrimaryPillButton(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(58.dp),
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(
            containerColor = GlassPrimary,
            contentColor = GlassOnPrimary,
            disabledContainerColor = Color(0x1AFFFFFF),
            disabledContentColor = GlassOnBackground.copy(alpha = 0.35f)
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp
        )
    ) {
        Text(
            text = text,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.2.sp
        )
    }
}
