package com.example.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TimingEntry
import com.example.data.model.TrackFlagStatus
import com.example.data.model.TrackMapData
import com.example.data.model.TrackPoint
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RacingRed
import com.example.ui.theme.SectorGreen
import com.example.ui.theme.SectorPurple
import com.example.ui.theme.SectorYellow
import com.example.ui.theme.StatusSafetyCar
import com.example.ui.theme.SurfaceCarbon
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TelemetryTextStyle
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.theme.resolveTeamColor
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

// Stylized GP circuit control points (clockwise closed loop normalized 0..1)
// Used cleanly when OpenF1 GPS location payload is unavailable for the session
private val defaultCircuitControlPoints = listOf(
    TrackPoint(0.14f, 0.72f),
    TrackPoint(0.32f, 0.78f),
    TrackPoint(0.62f, 0.80f),
    TrackPoint(0.84f, 0.72f),
    TrackPoint(0.90f, 0.56f),
    TrackPoint(0.79f, 0.44f),
    TrackPoint(0.66f, 0.48f),
    TrackPoint(0.60f, 0.34f),
    TrackPoint(0.75f, 0.22f),
    TrackPoint(0.62f, 0.14f),
    TrackPoint(0.42f, 0.20f),
    TrackPoint(0.36f, 0.38f),
    TrackPoint(0.22f, 0.28f),
    TrackPoint(0.10f, 0.40f),
    TrackPoint(0.10f, 0.58f),
)

private fun buildClosedSpline(points: List<TrackPoint>, samplesPerSegment: Int = 18): List<TrackPoint> {
    if (points.size < 4) return points
    val out = ArrayList<TrackPoint>(points.size * samplesPerSegment)
    val n = points.size
    for (i in 0 until n) {
        val p0 = points[(i - 1 + n) % n]
        val p1 = points[i]
        val p2 = points[(i + 1) % n]
        val p3 = points[(i + 2) % n]
        for (s in 0 until samplesPerSegment) {
            val t = s.toFloat() / samplesPerSegment
            val t2 = t * t
            val t3 = t2 * t
            val x = 0.5f * ((2f * p1.x) + (-p0.x + p2.x) * t +
                (2f * p0.x - 5f * p1.x + 4f * p2.x - p3.x) * t2 +
                (-p0.x + 3f * p1.x - 3f * p2.x + p3.x) * t3)
            val y = 0.5f * ((2f * p1.y) + (-p0.y + p2.y) * t +
                (2f * p0.y - 5f * p1.y + 4f * p2.y - p3.y) * t2 +
                (-p0.y + 3f * p1.y - 3f * p2.y + p3.y) * t3)
            out.add(TrackPoint(x.coerceIn(0.03f, 0.97f), y.coerceIn(0.03f, 0.97f)))
        }
    }
    return out
}

private fun parseGapSeconds(gap: String, position: Int): Float {
    if (position <= 1 || gap.contains("领跑") || gap.contains("LEADER", ignoreCase = true)) return 0f
    val lapMatch = Regex("(\\d+)\\s*L", RegexOption.IGNORE_CASE).find(gap)
    if (lapMatch != null) {
        return (lapMatch.groupValues[1].toFloatOrNull() ?: 1f) * 82f
    }
    val numeric = Regex("([0-9]+\\.?[0-9]*)").find(gap)?.groupValues?.get(1)?.toFloatOrNull()
    return numeric ?: (position - 1) * 2.4f
}

@Composable
fun LiveTrackMapCard(
    circuitName: String,
    flagStatus: TrackFlagStatus,
    timings: List<TimingEntry>,
    trackMap: TrackMapData?,
    selectedDriverId: String?,
    onSelectDriver: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showLabels by remember { mutableStateOf(true) }
    var onlyTopTen by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(true) }
    var phase by remember { mutableFloatStateOf(0.18f) }

    val hasRealGps = trackMap?.isRealGps == true && trackMap.driverPositions.isNotEmpty()
    val outline = remember(trackMap) {
        if (trackMap != null && trackMap.outline.size >= 20) {
            trackMap.outline
        } else {
            buildClosedSpline(defaultCircuitControlPoints, samplesPerSegment = 18)
        }
    }

    // Smooth continuous track loop when animating from live timing gaps
    LaunchedEffect(isPlaying, hasRealGps, flagStatus) {
        if (!isPlaying || hasRealGps) return@LaunchedEffect
        val lapsPerSec = when (flagStatus) {
            TrackFlagStatus.RED -> 0f
            TrackFlagStatus.SAFETY_CAR, TrackFlagStatus.VIRTUAL_SC -> 0.011f
            TrackFlagStatus.CHEQUERED -> 0.016f
            else -> 0.024f
        }
        var lastNanos = 0L
        while (true) {
            withFrameNanos { nanos ->
                if (lastNanos != 0L && lapsPerSec > 0f) {
                    val dt = ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    phase = (phase + dt * lapsPerSec) % 1f
                }
                lastNanos = nanos
            }
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "track_dot_pulse")
    val pulseRadius by pulseTransition.animateFloat(
        initialValue = 10f,
        targetValue = 19f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "pulse_ring",
    )
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "pulse_alpha",
    )

    val visibleDrivers = remember(timings, onlyTopTen) {
        if (onlyTopTen) timings.take(10) else timings
    }
    val selectedEntry = remember(selectedDriverId, timings) {
        timings.firstOrNull { it.driverId == selectedDriverId }
    }

    val labelPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 25f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
    }
    val pillPaint = remember { Paint(Paint.ANTI_ALIAS_FLAG) }

    // Cache last drawn screen positions for accurate tap hit-testing
    var lastScreenPoints by remember { mutableStateOf<List<Pair<TimingEntry, Offset>>>(emptyList()) }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SurfaceCarbon,
        border = BorderStroke(1.dp, BorderHairline.copy(alpha = 0.9f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("live_track_map_card"),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Top bar inside map card
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "实时赛道位置",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (hasRealGps) SectorGreen.copy(alpha = 0.16f) else RacingRed.copy(alpha = 0.16f),
                            border = BorderStroke(
                                1.dp,
                                if (hasRealGps) SectorGreen.copy(alpha = 0.5f) else RacingRed.copy(alpha = 0.45f),
                            ),
                        ) {
                            Text(
                                text = if (hasRealGps) "GPS 实时定位" else "遥测间距推演",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (hasRealGps) SectorGreen else RacingRed,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            )
                        }
                    }
                    Text(
                        text = circuitName,
                        style = MaterialTheme.typography.labelSmall.copy(color = TextTertiary),
                        maxLines = 1,
                    )
                }

                // Compact control chips
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (!hasRealGps) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SurfaceElevated,
                            border = BorderStroke(1.dp, BorderHairline),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { isPlaying = !isPlaying }
                                .testTag("track_map_play_toggle"),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.size(34.dp),
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (isPlaying) "暂停动画" else "播放动画",
                                    tint = TextPrimary,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                    MapMiniToggle(
                        label = if (onlyTopTen) "TOP10" else "全部",
                        active = onlyTopTen,
                        onClick = { onlyTopTen = !onlyTopTen },
                        tag = "track_map_filter_toggle",
                    )
                    MapMiniToggle(
                        label = "标签",
                        active = showLabels,
                        onClick = { showLabels = !showLabels },
                        tag = "track_map_label_toggle",
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Track Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(216.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(ObsidianBg)
                    .pointerInput(visibleDrivers, selectedDriverId) {
                        detectTapGestures { tap ->
                            val hit = lastScreenPoints.minByOrNull { (_, pos) ->
                                hypot(pos.x - tap.x, pos.y - tap.y)
                            }
                            if (hit != null && hypot(hit.second.x - tap.x, hit.second.y - tap.y) <= 44f) {
                                val tappedId = hit.first.driverId
                                onSelectDriver(if (selectedDriverId == tappedId) null else tappedId)
                            } else if (selectedDriverId != null) {
                                onSelectDriver(null)
                            }
                        }
                    },
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val padX = 28.dp.toPx()
                    val padY = 24.dp.toPx()
                    val drawW = (size.width - padX * 2f).coerceAtLeast(10f)
                    val drawH = (size.height - padY * 2f).coerceAtLeast(10f)
                    val boxSize = minOf(drawW, drawH)
                    val offsetX = (size.width - boxSize) / 2f
                    val offsetY = (size.height - boxSize) / 2f

                    fun mapPt(pt: TrackPoint): Offset =
                        Offset(offsetX + pt.x * boxSize, offsetY + pt.y * boxSize)

                    val mappedOutline = outline.map { mapPt(it) }
                    if (mappedOutline.size >= 2) {
                        val fullPath = Path().apply {
                            moveTo(mappedOutline.first().x, mappedOutline.first().y)
                            for (i in 1 until mappedOutline.size) {
                                lineTo(mappedOutline[i].x, mappedOutline[i].y)
                            }
                            close()
                        }

                        // Subtle grid lines for pitwall monitor feel
                        val gridStep = 40.dp.toPx()
                        var gx = gridStep
                        while (gx < size.width) {
                            drawLine(
                                color = BorderHairline.copy(alpha = 0.14f),
                                start = Offset(gx, 0f),
                                end = Offset(gx, size.height),
                                strokeWidth = 1f,
                            )
                            gx += gridStep
                        }
                        var gy = gridStep
                        while (gy < size.height) {
                            drawLine(
                                color = BorderHairline.copy(alpha = 0.14f),
                                start = Offset(0f, gy),
                                end = Offset(size.width, gy),
                                strokeWidth = 1f,
                            )
                            gy += gridStep
                        }

                        // Outer track curb / glow
                        val flagGlow = when (flagStatus) {
                            TrackFlagStatus.SAFETY_CAR, TrackFlagStatus.VIRTUAL_SC -> StatusSafetyCar.copy(alpha = 0.35f)
                            TrackFlagStatus.RED -> RacingRed.copy(alpha = 0.45f)
                            TrackFlagStatus.YELLOW -> SectorYellow.copy(alpha = 0.30f)
                            else -> Color.White.copy(alpha = 0.08f)
                        }
                        drawPath(
                            path = fullPath,
                            color = flagGlow,
                            style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                        )

                        // Asphalt base
                        drawPath(
                            path = fullPath,
                            color = Color(0xFF272930),
                            style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                        )

                        // Colored sector segments (S1 purple/yellow, S2 cyan/green, S3 red)
                        val third = (mappedOutline.size / 3).coerceAtLeast(1)
                        val sColors = listOf(SectorPurple.copy(alpha = 0.65f), SectorGreen.copy(alpha = 0.55f), RacingRed.copy(alpha = 0.65f))
                        for (sec in 0..2) {
                            val startIdx = sec * third
                            val endIdx = if (sec == 2) mappedOutline.lastIndex else ((sec + 1) * third).coerceAtMost(mappedOutline.lastIndex)
                            if (endIdx > startIdx) {
                                val secPath = Path().apply {
                                    moveTo(mappedOutline[startIdx].x, mappedOutline[startIdx].y)
                                    for (k in startIdx + 1..endIdx) {
                                        lineTo(mappedOutline[k].x, mappedOutline[k].y)
                                    }
                                    if (sec == 2) close()
                                }
                                drawPath(
                                    path = secPath,
                                    color = sColors[sec],
                                    style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                                )
                            }
                        }

                        // Start / Finish line perpendicular tick
                        val sf0 = mappedOutline[0]
                        val sf1 = mappedOutline[1]
                        val dx = sf1.x - sf0.x
                        val dy = sf1.y - sf0.y
                        val len = hypot(dx, dy).coerceAtLeast(0.001f)
                        val nx = -dy / len * 8.dp.toPx()
                        val ny = dx / len * 8.dp.toPx()
                        drawLine(
                            color = Color.White,
                            start = Offset(sf0.x - nx, sf0.y - ny),
                            end = Offset(sf0.x + nx, sf0.y + ny),
                            strokeWidth = 3.dp.toPx(),
                        )
                    }

                    // Compute screen position of every visible driver
                    val screenList = ArrayList<Pair<TimingEntry, Offset>>(visibleDrivers.size)
                    val totalPts = mappedOutline.size.coerceAtLeast(1)
                    // Draw non-selected first so selected driver stays on top
                    val ordered = visibleDrivers.sortedBy { if (it.driverId == selectedDriverId) 1 else 0 }

                    ordered.forEach { entry ->
                        val screenPos: Offset = if (hasRealGps) {
                            val gps = trackMap?.driverPositions?.get(entry.driverNumber)
                            if (gps != null) {
                                mapPt(TrackPoint(gps.x, gps.y))
                            } else {
                                val approxIdx = (((phase - entry.position * 0.03f) % 1f + 1f) % 1f * totalPts).toInt() % totalPts
                                mappedOutline[approxIdx]
                            }
                        } else {
                            val gapSec = parseGapSeconds(entry.gapToLeader, entry.position)
                            val lapFraction = ((phase - (gapSec / 90f) - (entry.position - 1) * 0.004f) % 1f + 1f) % 1f
                            val exact = lapFraction * totalPts
                            val i0 = exact.toInt() % totalPts
                            val i1 = (i0 + 1) % totalPts
                            val frac = exact - exact.toInt()
                            val p0 = mappedOutline[i0]
                            val p1 = mappedOutline[i1]
                            Offset(
                                x = p0.x + (p1.x - p0.x) * frac,
                                y = p0.y + (p1.y - p0.y) * frac,
                            )
                        }
                        screenList.add(entry to screenPos)

                        val teamColor = resolveTeamColor(entry.constructorId)
                        val isSelected = entry.driverId == selectedDriverId
                        val isLeader = entry.position == 1
                        val dimmed = selectedDriverId != null && !isSelected

                        if (isSelected || isLeader) {
                            drawCircle(
                                color = (if (isSelected) teamColor else Color.White).copy(alpha = pulseAlpha),
                                radius = pulseRadius.dp.toPx() * if (isSelected) 1.0f else 0.72f,
                                center = screenPos,
                            )
                        }

                        // Dot border & core
                        val radius = when {
                            isSelected -> 8.dp.toPx()
                            isLeader -> 6.8.dp.toPx()
                            else -> 5.4.dp.toPx()
                        }
                        drawCircle(
                            color = ObsidianBg,
                            radius = radius + 1.8.dp.toPx(),
                            center = screenPos,
                        )
                        drawCircle(
                            color = if (dimmed) teamColor.copy(alpha = 0.4f) else teamColor,
                            radius = radius,
                            center = screenPos,
                        )
                        if (isSelected) {
                            drawCircle(
                                color = Color.White,
                                radius = radius + 1.8.dp.toPx(),
                                center = screenPos,
                                style = Stroke(width = 1.6.dp.toPx()),
                            )
                        }

                        // Label pill
                        val shouldDrawLabel = isSelected || (showLabels && (!dimmed) && (entry.position <= 10 || onlyTopTen || visibleDrivers.size <= 12))
                        if (shouldDrawLabel) {
                            val labelText = entry.driverCode
                            labelPaint.textSize = if (isSelected) 11.sp.toPx() else 8.8.sp.toPx()
                            val tw = labelPaint.measureText(labelText)
                            val pillW = tw + 10.dp.toPx()
                            val pillH = if (isSelected) 16.dp.toPx() else 13.dp.toPx()
                            val pillLeft = (screenPos.x - pillW / 2f).coerceIn(2f, size.width - pillW - 2f)
                            val pillTop = (screenPos.y - radius - pillH - 3.dp.toPx()).coerceAtLeast(2f)

                            pillPaint.color = if (isSelected) teamColor.toArgb() else Color(0xD914161B).toArgb()
                            drawContext.canvas.nativeCanvas.drawRoundRect(
                                pillLeft,
                                pillTop,
                                pillLeft + pillW,
                                pillTop + pillH,
                                pillH / 2f,
                                pillH / 2f,
                                pillPaint,
                            )
                            labelPaint.color = if (isSelected) Color.Black.toArgb() else Color.White.toArgb()
                            val textY = pillTop + pillH * 0.72f
                            drawContext.canvas.nativeCanvas.drawText(
                                labelText,
                                pillLeft + pillW / 2f,
                                textY,
                                labelPaint,
                            )
                        }
                    }
                    lastScreenPoints = screenList
                }

                // Sector Legend bottom-left
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    SectorDotLegend(SectorPurple, "S1")
                    SectorDotLegend(SectorGreen, "S2")
                    SectorDotLegend(RacingRed, "S3")
                }

                // Selected driver quick hint bottom-right
                selectedEntry?.let { sel ->
                    val tc = resolveTeamColor(sel.constructorId)
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = SurfaceElevated.copy(alpha = 0.94f),
                        border = BorderStroke(1.dp, tc.copy(alpha = 0.75f)),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(8.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(tc),
                            )
                            Text(
                                text = "P${sel.position} ${sel.chineseName} · ${sel.gapToLeader}",
                                style = TelemetryTextStyle.copy(
                                    color = TextPrimary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MapMiniToggle(
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    tag: String,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (active) RacingRed.copy(alpha = 0.2f) else SurfaceElevated,
        border = BorderStroke(1.dp, if (active) RacingRed.copy(alpha = 0.65f) else BorderHairline),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag(tag),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .height(34.dp)
                .padding(horizontal = 10.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = if (active) RacingRed else TextSecondary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                ),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun SectorDotLegend(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(color),
        )
        Text(
            text = label,
            style = TelemetryTextStyle.copy(color = TextTertiary, fontSize = 9.sp, fontWeight = FontWeight.Bold),
        )
    }
}
