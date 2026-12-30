package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TrackFlagStatus
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RacingRed
import com.example.ui.theme.SectorYellow
import com.example.ui.theme.TelemetryTextStyle

/**
 * Full-screen non-blocking flashing alert overlay for Yellow Flag and Red Flag track states.
 * Uses smooth infinite pulsing vignette edges and a high-contrast top flag banner.
 */
@Composable
fun TrackFlagAlertOverlay(
    flagStatus: TrackFlagStatus,
    modifier: Modifier = Modifier,
) {
    val isRed = flagStatus == TrackFlagStatus.RED
    val isYellow = flagStatus == TrackFlagStatus.YELLOW
    if (!isRed && !isYellow) return

    val alertColor = if (isRed) RacingRed else SectorYellow
    val bannerTextColor = if (isRed) Color.White else ObsidianBg
    val label = if (isRed) "RED FLAG · 红旗暂停 — 比赛中断" else "YELLOW FLAG · 黄旗警告 — 减速禁超"
    val durationMs = if (isRed) 680 else 820
    val maxAlpha = if (isRed) 0.42f else 0.36f
    val testTagName = if (isRed) "flag_alert_banner_red" else "flag_alert_banner_yellow"

    val infiniteTransition = rememberInfiniteTransition(label = "track_flag_pulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.08f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMs, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "flag_alpha",
    )

    val edgeAlpha = maxAlpha * pulse
    val washAlpha = 0.09f * pulse
    val bannerAlpha = 0.72f + (0.28f * pulse)

    Box(modifier = modifier.fillMaxSize()) {
        // Non-blocking pulsing screen wash + glowing four-edge frame
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val edgeThickX = (w * 0.14f).coerceAtLeast(36f)
            val edgeThickY = (h * 0.10f).coerceAtLeast(48f)

            // Subtle whole-screen tint wash
            drawRect(color = alertColor.copy(alpha = washAlpha))

            // Top glowing edge
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(alertColor.copy(alpha = edgeAlpha), Color.Transparent),
                    startY = 0f,
                    endY = edgeThickY,
                ),
            )
            // Bottom glowing edge
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Transparent, alertColor.copy(alpha = edgeAlpha)),
                    startY = h - edgeThickY,
                    endY = h,
                ),
            )
            // Left glowing edge
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(alertColor.copy(alpha = edgeAlpha * 0.88f), Color.Transparent),
                    startX = 0f,
                    endX = edgeThickX,
                ),
            )
            // Right glowing edge
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color.Transparent, alertColor.copy(alpha = edgeAlpha * 0.88f)),
                    startX = w - edgeThickX,
                    endX = w,
                ),
            )
        }

        // High-visibility pulsing top status banner
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = alertColor.copy(alpha = bannerAlpha),
            shadowElevation = 6.dp,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 10.dp, start = 20.dp, end = 20.dp)
                .testTag(testTagName),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Warning,
                    contentDescription = if (isRed) "红旗警告" else "黄旗警告",
                    tint = bannerTextColor,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = label,
                    style = TelemetryTextStyle.copy(
                        color = bannerTextColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.4.sp,
                    ),
                    maxLines = 1,
                )
            }
        }
    }
}
