package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DriverRaceTrace
import com.example.data.model.RaceChartData
import com.example.data.model.TireCompound
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RacingRed
import com.example.ui.theme.StatusSafetyCar
import com.example.ui.theme.SurfaceCarbon
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TelemetryTextStyle
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.theme.TireHard
import com.example.ui.theme.TireInter
import com.example.ui.theme.TireMedium
import com.example.ui.theme.TireSoft
import com.example.ui.theme.TireWet
import com.example.ui.theme.resolveTeamColor
import java.util.Locale
import kotlin.math.roundToInt

private enum class ChartMode(val label: String) {
    POSITION("位置走势"),
    GAP("圈速差距"),
    PIT_STRATEGY("进站策略"),
}

@Composable
fun RaceChartsPanel(
    chartData: RaceChartData,
    onDriverClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var mode by remember { mutableStateOf(ChartMode.POSITION) }
    var selectedDriverIds by remember(chartData) {
        mutableStateOf(chartData.traces.take(6).map { it.driverId }.toSet())
    }
    var scrubbedLap by remember(chartData) {
        mutableIntStateOf(chartData.currentLap.coerceAtLeast(1))
    }

    // Smooth left-to-right telemetry sweep replayed on chart mode change
    val sweepAnim = remember { Animatable(0f) }
    LaunchedEffect(mode, chartData.currentLap) {
        sweepAnim.snapTo(0f)
        sweepAnim.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 820, easing = FastOutSlowInEasing),
        )
    }
    val sweepProgress = sweepAnim.value

    val activeTraces = remember(chartData, selectedDriverIds) {
        chartData.traces.filter { it.driverId in selectedDriverIds }.ifEmpty {
            chartData.traces.take(1)
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Sub-mode switcher: Position / Gap / Pit Strategy
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            ChartMode.entries.forEach { item ->
                val selected = mode == item
                val icon = when (item) {
                    ChartMode.POSITION -> Icons.Rounded.ShowChart
                    ChartMode.GAP -> Icons.Rounded.Timeline
                    ChartMode.PIT_STRATEGY -> Icons.Rounded.LocalGasStation
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) RacingRed.copy(alpha = 0.22f) else SurfaceCarbon,
                    border = BorderStroke(1.dp, if (selected) RacingRed else BorderHairline),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clickable { mode = item }
                        .testTag("chart_mode_${item.name.lowercase()}"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 6.dp),
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (selected) RacingRed else TextSecondary,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = if (selected) TextPrimary else TextSecondary,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            ),
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }
        }

        // Interactive Driver Filter Chips (only for Position & Gap line charts)
        if (mode != ChartMode.PIT_STRATEGY) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp),
            ) {
                items(chartData.traces, key = { "chip_${it.driverId}" }) { trace ->
                    val teamColor = resolveTeamColor(trace.constructorId)
                    val selected = trace.driverId in selectedDriverIds
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (selected) teamColor.copy(alpha = 0.22f) else SurfaceCarbon,
                        border = BorderStroke(1.dp, if (selected) teamColor else BorderHairline),
                        modifier = Modifier
                            .height(48.dp)
                            .clickable {
                                selectedDriverIds = if (selected) {
                                    if (selectedDriverIds.size > 1) selectedDriverIds - trace.driverId else selectedDriverIds
                                } else {
                                    selectedDriverIds + trace.driverId
                                }
                            }
                            .testTag("chart_driver_chip_${trace.driverCode.lowercase()}"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) teamColor else TextTertiary),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = trace.driverCode,
                                style = TelemetryTextStyle.copy(
                                    color = if (selected) TextPrimary else TextSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "P${trace.currentPosition}",
                                style = TelemetryTextStyle.copy(
                                    color = if (selected) teamColor else TextTertiary,
                                    fontSize = 10.sp,
                                ),
                            )
                        }
                    }
                }
            }
        }

        when (mode) {
            ChartMode.POSITION -> {
                PositionTraceChartCard(
                    chartData = chartData,
                    traces = activeTraces,
                    progress = sweepProgress,
                    scrubbedLap = scrubbedLap,
                    onScrubLap = { scrubbedLap = it },
                    onDriverClick = onDriverClick,
                )
            }
            ChartMode.GAP -> {
                GapToLeaderChartCard(
                    chartData = chartData,
                    traces = activeTraces,
                    progress = sweepProgress,
                    scrubbedLap = scrubbedLap,
                    onScrubLap = { scrubbedLap = it },
                    onDriverClick = onDriverClick,
                )
            }
            ChartMode.PIT_STRATEGY -> {
                PitStrategyGanttCard(
                    chartData = chartData,
                    progress = sweepProgress,
                    onDriverClick = onDriverClick,
                )
            }
        }
    }
}

@Composable
private fun PositionTraceChartCard(
    chartData: RaceChartData,
    traces: List<DriverRaceTrace>,
    progress: Float,
    scrubbedLap: Int,
    onScrubLap: (Int) -> Unit,
    onDriverClick: (String) -> Unit,
) {
    val textMeasurer = rememberTextMeasurer()
    val maxLap = chartData.currentLap.coerceAtLeast(2)
    val maxPos = chartData.maxPosition.coerceAtLeast(6)

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SurfaceCarbon,
        border = BorderStroke(1.dp, BorderHairline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column {
                    Text(
                        text = "实时位置变化走势",
                        style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary),
                    )
                    Text(
                        text = "滑动或点击图表查看任意圈数排名 · 空心圆点代表进站",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextTertiary),
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = SurfaceElevated,
                    border = BorderStroke(1.dp, BorderHairline),
                ) {
                    Text(
                        text = "LAP $scrubbedLap",
                        style = TelemetryTextStyle.copy(
                            color = RacingRed,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .pointerInput(maxLap) {
                        detectTapGestures { offset ->
                            val leftPad = 34.dp.toPx()
                            val rightPad = 42.dp.toPx()
                            val plotW = (size.width - leftPad - rightPad).coerceAtLeast(1f)
                            val frac = ((offset.x - leftPad) / plotW).coerceIn(0f, 1f)
                            onScrubLap((1 + frac * (maxLap - 1)).roundToInt().coerceIn(1, maxLap))
                        }
                    }
                    .pointerInput(maxLap) {
                        detectHorizontalDragGestures { change, _ ->
                            change.consume()
                            val leftPad = 34.dp.toPx()
                            val rightPad = 42.dp.toPx()
                            val plotW = (size.width - leftPad - rightPad).coerceAtLeast(1f)
                            val frac = ((change.position.x - leftPad) / plotW).coerceIn(0f, 1f)
                            onScrubLap((1 + frac * (maxLap - 1)).roundToInt().coerceIn(1, maxLap))
                        }
                    }
                    .testTag("position_trace_canvas"),
            ) {
                val leftPad = 34.dp.toPx()
                val rightPad = 42.dp.toPx()
                val topPad = 14.dp.toPx()
                val bottomPad = 24.dp.toPx()
                val plotW = (size.width - leftPad - rightPad).coerceAtLeast(1f)
                val plotH = (size.height - topPad - bottomPad).coerceAtLeast(1f)

                fun lapToX(lap: Int): Float = leftPad + ((lap - 1).toFloat() / (maxLap - 1).coerceAtLeast(1)) * plotW
                fun posToY(pos: Int): Float = topPad + ((pos - 1).toFloat() / (maxPos - 1).coerceAtLeast(1)) * plotH

                // Safety Car / VSC shaded bands
                chartData.safetyCarWindows.forEach { win ->
                    val x1 = lapToX(win.lapStart.coerceIn(1, maxLap))
                    val x2 = lapToX(win.lapEnd.coerceIn(1, maxLap))
                    drawRect(
                        color = StatusSafetyCar.copy(alpha = 0.14f),
                        topLeft = Offset(x1, topPad),
                        size = Size((x2 - x1).coerceAtLeast(6f), plotH),
                    )
                    val labelRes = textMeasurer.measure(
                        text = win.label,
                        style = TextStyle(color = StatusSafetyCar, fontSize = 9.sp, fontWeight = FontWeight.Bold),
                    )
                    drawText(labelRes, topLeft = Offset(x1 + 2f, topPad - 12.dp.toPx()))
                }

                // Dashed horizontal gridlines & P1..Pmax axis labels
                val dashEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                val posStep = if (maxPos > 12) 3 else 2
                for (p in 1..maxPos step posStep) {
                    val y = posToY(p)
                    drawLine(
                        color = BorderHairline.copy(alpha = 0.65f),
                        start = Offset(leftPad, y),
                        end = Offset(leftPad + plotW, y),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = dashEffect,
                    )
                    val label = textMeasurer.measure(
                        text = "P$p",
                        style = TextStyle(color = TextTertiary, fontSize = 10.sp),
                    )
                    drawText(label, topLeft = Offset(0f, y - label.size.height / 2f))
                }

                // X-axis lap ticks
                val lapTicks = listOf(1, maxLap / 4, maxLap / 2, (maxLap * 3) / 4, maxLap).distinct()
                lapTicks.forEach { lap ->
                    val x = lapToX(lap)
                    val label = textMeasurer.measure(
                        text = "L$lap",
                        style = TextStyle(color = TextTertiary, fontSize = 10.sp),
                    )
                    drawText(label, topLeft = Offset(x - label.size.width / 2f, topPad + plotH + 6.dp.toPx()))
                }

                // Vertical crosshair for scrubbed lap
                val scrubX = lapToX(scrubbedLap.coerceIn(1, maxLap))
                drawLine(
                    color = TextPrimary.copy(alpha = 0.45f),
                    start = Offset(scrubX, topPad),
                    end = Offset(scrubX, topPad + plotH),
                    strokeWidth = 1.2.dp.toPx(),
                    pathEffect = dashEffect,
                )

                // Animated driver traces
                val visibleMaxLap = (1 + progress * (maxLap - 1)).coerceAtLeast(1f)
                traces.forEach { trace ->
                    val color = resolveTeamColor(trace.constructorId)
                    val pts = trace.lapPoints.filter { it.lap <= visibleMaxLap }
                    if (pts.size >= 2) {
                        val path = Path()
                        pts.forEachIndexed { idx, pt ->
                            val x = lapToX(pt.lap)
                            val y = posToY(pt.position)
                            if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        }
                        drawPath(
                            path = path,
                            color = color,
                            style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                        )

                        // Pit stop markers
                        pts.filter { it.isPitLap }.forEach { pitPt ->
                            val px = lapToX(pitPt.lap)
                            val py = posToY(pitPt.position)
                            drawCircle(color = ObsidianBg, radius = 4.5.dp.toPx(), center = Offset(px, py))
                            drawCircle(color = Color.White, radius = 4.5.dp.toPx(), center = Offset(px, py), style = Stroke(width = 1.6.dp.toPx()))
                        }

                        // Active endpoint dot + right-side driver code label
                        val endPt = pts.last()
                        val ex = lapToX(endPt.lap)
                        val ey = posToY(endPt.position)
                        drawCircle(color = color, radius = 4.dp.toPx(), center = Offset(ex, ey))
                        if (progress > 0.9f) {
                            val codeLabel = textMeasurer.measure(
                                text = trace.driverCode,
                                style = TextStyle(color = color, fontSize = 10.sp, fontWeight = FontWeight.Bold),
                            )
                            drawText(
                                textLayoutResult = codeLabel,
                                topLeft = Offset(leftPad + plotW + 6.dp.toPx(), ey - codeLabel.size.height / 2f),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = BorderHairline.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(10.dp))
            LapInspectorList(
                traces = traces,
                lap = scrubbedLap,
                showGap = false,
                onDriverClick = onDriverClick,
            )
        }
    }
}

@Composable
private fun GapToLeaderChartCard(
    chartData: RaceChartData,
    traces: List<DriverRaceTrace>,
    progress: Float,
    scrubbedLap: Int,
    onScrubLap: (Int) -> Unit,
    onDriverClick: (String) -> Unit,
) {
    val textMeasurer = rememberTextMeasurer()
    val maxLap = chartData.currentLap.coerceAtLeast(2)
    val maxGapSec = remember(traces) {
        val rawMax = traces.flatMap { it.lapPoints }.maxOfOrNull { it.gapToLeaderSec } ?: 30.0
        (rawMax * 1.12).coerceIn(15.0, 140.0)
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SurfaceCarbon,
        border = BorderStroke(1.dp, BorderHairline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column {
                    Text(
                        text = "圈速差距演变 (相对领跑车手)",
                        style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary),
                    )
                    Text(
                        text = "陡升尖峰为进站耗时 · 越贴近底部代表差距越小",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextTertiary),
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = SurfaceElevated,
                    border = BorderStroke(1.dp, BorderHairline),
                ) {
                    Text(
                        text = "LAP $scrubbedLap",
                        style = TelemetryTextStyle.copy(
                            color = RacingRed,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .pointerInput(maxLap) {
                        detectTapGestures { offset ->
                            val leftPad = 38.dp.toPx()
                            val rightPad = 42.dp.toPx()
                            val plotW = (size.width - leftPad - rightPad).coerceAtLeast(1f)
                            val frac = ((offset.x - leftPad) / plotW).coerceIn(0f, 1f)
                            onScrubLap((1 + frac * (maxLap - 1)).roundToInt().coerceIn(1, maxLap))
                        }
                    }
                    .pointerInput(maxLap) {
                        detectHorizontalDragGestures { change, _ ->
                            change.consume()
                            val leftPad = 38.dp.toPx()
                            val rightPad = 42.dp.toPx()
                            val plotW = (size.width - leftPad - rightPad).coerceAtLeast(1f)
                            val frac = ((change.position.x - leftPad) / plotW).coerceIn(0f, 1f)
                            onScrubLap((1 + frac * (maxLap - 1)).roundToInt().coerceIn(1, maxLap))
                        }
                    }
                    .testTag("lap_gap_chart_canvas"),
            ) {
                val leftPad = 38.dp.toPx()
                val rightPad = 42.dp.toPx()
                val topPad = 14.dp.toPx()
                val bottomPad = 24.dp.toPx()
                val plotW = (size.width - leftPad - rightPad).coerceAtLeast(1f)
                val plotH = (size.height - topPad - bottomPad).coerceAtLeast(1f)

                fun lapToX(lap: Int): Float = leftPad + ((lap - 1).toFloat() / (maxLap - 1).coerceAtLeast(1)) * plotW
                fun gapToY(gap: Double): Float {
                    val ratio = (gap / maxGapSec).toFloat().coerceIn(0f, 1f)
                    return topPad + plotH - ratio * plotH
                }

                // Safety car zones
                chartData.safetyCarWindows.forEach { win ->
                    val x1 = lapToX(win.lapStart.coerceIn(1, maxLap))
                    val x2 = lapToX(win.lapEnd.coerceIn(1, maxLap))
                    drawRect(
                        color = StatusSafetyCar.copy(alpha = 0.14f),
                        topLeft = Offset(x1, topPad),
                        size = Size((x2 - x1).coerceAtLeast(6f), plotH),
                    )
                    val labelRes = textMeasurer.measure(
                        text = win.label,
                        style = TextStyle(color = StatusSafetyCar, fontSize = 9.sp, fontWeight = FontWeight.Bold),
                    )
                    drawText(labelRes, topLeft = Offset(x1 + 2f, topPad - 12.dp.toPx()))
                }

                val dashEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                for (step in 0..4) {
                    val gapVal = (maxGapSec / 4.0) * step
                    val y = gapToY(gapVal)
                    drawLine(
                        color = BorderHairline.copy(alpha = 0.65f),
                        start = Offset(leftPad, y),
                        end = Offset(leftPad + plotW, y),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = dashEffect,
                    )
                    val label = textMeasurer.measure(
                        text = if (step == 0) "0s" else "+${gapVal.roundToInt()}s",
                        style = TextStyle(color = TextTertiary, fontSize = 10.sp),
                    )
                    drawText(label, topLeft = Offset(0f, y - label.size.height / 2f))
                }

                val lapTicks = listOf(1, maxLap / 4, maxLap / 2, (maxLap * 3) / 4, maxLap).distinct()
                lapTicks.forEach { lap ->
                    val x = lapToX(lap)
                    val label = textMeasurer.measure(
                        text = "L$lap",
                        style = TextStyle(color = TextTertiary, fontSize = 10.sp),
                    )
                    drawText(label, topLeft = Offset(x - label.size.width / 2f, topPad + plotH + 6.dp.toPx()))
                }

                val scrubX = lapToX(scrubbedLap.coerceIn(1, maxLap))
                drawLine(
                    color = TextPrimary.copy(alpha = 0.45f),
                    start = Offset(scrubX, topPad),
                    end = Offset(scrubX, topPad + plotH),
                    strokeWidth = 1.2.dp.toPx(),
                    pathEffect = dashEffect,
                )

                val visibleMaxLap = (1 + progress * (maxLap - 1)).coerceAtLeast(1f)
                traces.forEachIndexed { idx, trace ->
                    val color = resolveTeamColor(trace.constructorId)
                    val pts = trace.lapPoints.filter { it.lap <= visibleMaxLap }
                    if (pts.size >= 2) {
                        val path = Path()
                        pts.forEachIndexed { i, pt ->
                            val x = lapToX(pt.lap)
                            val y = gapToY(pt.gapToLeaderSec)
                            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        }

                        // Subtle gradient area under the furthest/primary non-leader trace for visual depth
                        if (idx == traces.lastIndex) {
                            val fillPath = Path().apply {
                                addPath(path)
                                lineTo(lapToX(pts.last().lap), topPad + plotH)
                                lineTo(lapToX(pts.first().lap), topPad + plotH)
                                close()
                            }
                            drawPath(
                                path = fillPath,
                                brush = Brush.verticalGradient(
                                    colors = listOf(color.copy(alpha = 0.22f), Color.Transparent),
                                    startY = topPad,
                                    endY = topPad + plotH,
                                ),
                            )
                        }

                        drawPath(
                            path = path,
                            color = color,
                            style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                        )

                        val endPt = pts.last()
                        val ex = lapToX(endPt.lap)
                        val ey = gapToY(endPt.gapToLeaderSec)
                        drawCircle(color = color, radius = 3.8.dp.toPx(), center = Offset(ex, ey))
                        if (progress > 0.9f) {
                            val codeLabel = textMeasurer.measure(
                                text = trace.driverCode,
                                style = TextStyle(color = color, fontSize = 10.sp, fontWeight = FontWeight.Bold),
                            )
                            drawText(
                                textLayoutResult = codeLabel,
                                topLeft = Offset(leftPad + plotW + 6.dp.toPx(), ey - codeLabel.size.height / 2f),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = BorderHairline.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(10.dp))
            LapInspectorList(
                traces = traces,
                lap = scrubbedLap,
                showGap = true,
                onDriverClick = onDriverClick,
            )
        }
    }
}

@Composable
private fun PitStrategyGanttCard(
    chartData: RaceChartData,
    progress: Float,
    onDriverClick: (String) -> Unit,
) {
    val totalLaps = chartData.totalLaps.coerceAtLeast(1)

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SurfaceCarbon,
        border = BorderStroke(1.dp, BorderHairline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "进站策略与轮胎配方分布",
                style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary),
            )
            Text(
                text = "按发车/当前排名展示各段轮胎配方与停留圈数 · 点击车手进入档案",
                style = MaterialTheme.typography.labelSmall.copy(color = TextTertiary),
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Pirelli Tire Legend
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                TireLegendItem(TireCompound.SOFT)
                TireLegendItem(TireCompound.MEDIUM)
                TireLegendItem(TireCompound.HARD)
                TireLegendItem(TireCompound.INTERMEDIATE)
                TireLegendItem(TireCompound.WET)
            }
            Spacer(modifier = Modifier.height(12.dp))

            // Lap axis header
            Row(modifier = Modifier.fillMaxWidth()) {
                Spacer(modifier = Modifier.width(68.dp))
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("L1", style = TelemetryTextStyle.copy(color = TextTertiary, fontSize = 10.sp))
                    Text("L${totalLaps / 2}", style = TelemetryTextStyle.copy(color = TextTertiary, fontSize = 10.sp))
                    Text("L$totalLaps", style = TelemetryTextStyle.copy(color = TextTertiary, fontSize = 10.sp))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                chartData.traces.forEach { trace ->
                    val teamColor = resolveTeamColor(trace.constructorId)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onDriverClick(trace.driverId) }
                            .padding(horizontal = 4.dp)
                            .testTag("pit_strategy_row_${trace.driverCode.lowercase()}"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.width(64.dp),
                        ) {
                            Text(
                                text = "P${trace.currentPosition}",
                                style = TelemetryTextStyle.copy(
                                    color = TextTertiary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                modifier = Modifier.width(24.dp),
                            )
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .height(22.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(teamColor),
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = trace.driverCode,
                                style = TelemetryTextStyle.copy(
                                    color = TextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                        }

                        BoxWithConstraints(
                            modifier = Modifier
                                .weight(1f)
                                .height(26.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(SurfaceElevated),
                        ) {
                            val trackWidth = maxWidth
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 1.dp),
                            ) {
                                trace.stints.forEachIndexed { idx, stint ->
                                    val fraction = (stint.length.toFloat() / totalLaps.toFloat()) * progress
                                    val blockColor = tireColor(stint.compound)
                                    val textColor = if (stint.compound == TireCompound.HARD || stint.compound == TireCompound.MEDIUM) {
                                        ObsidianBg
                                    } else {
                                        Color.White
                                    }
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .width((trackWidth * fraction).coerceAtLeast(0.dp))
                                            .fillMaxHeight()
                                            .padding(vertical = 2.dp, horizontal = if (idx == 0) 0.dp else 1.5.dp)
                                            .clip(RoundedCornerShape(5.dp))
                                            .background(blockColor),
                                    ) {
                                        if (fraction > 0.14f) {
                                            Text(
                                                text = "${stint.compound.shortCode} ${stint.length}L",
                                                style = TelemetryTextStyle.copy(
                                                    color = textColor,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                ),
                                                maxLines = 1,
                                            )
                                        } else if (fraction > 0.06f) {
                                            Text(
                                                text = stint.compound.shortCode,
                                                style = TelemetryTextStyle.copy(
                                                    color = textColor,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                ),
                                                maxLines = 1,
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${(trace.stints.size - 1).coerceAtLeast(0)}停",
                            style = TelemetryTextStyle.copy(color = TextSecondary, fontSize = 10.sp),
                            modifier = Modifier.width(24.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LapInspectorList(
    traces: List<DriverRaceTrace>,
    lap: Int,
    showGap: Boolean,
    onDriverClick: (String) -> Unit,
) {
    val sorted = remember(traces, lap) {
        traces.mapNotNull { trace ->
            val pt = trace.lapPoints.minByOrNull { kotlin.math.abs(it.lap - lap) } ?: return@mapNotNull null
            trace to pt
        }.sortedBy { it.second.position }
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        sorted.forEach { (trace, pt) ->
            val teamColor = resolveTeamColor(trace.constructorId)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(SurfaceElevated.copy(alpha = 0.55f))
                    .clickable { onDriverClick(trace.driverId) }
                    .padding(horizontal = 10.dp),
            ) {
                Text(
                    text = "P${pt.position}",
                    style = TelemetryTextStyle.copy(
                        color = TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    modifier = Modifier.width(30.dp),
                )
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(18.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(teamColor),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${trace.driverCode} · ${trace.chineseName}",
                    style = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (pt.isPitLap) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = StatusSafetyCar.copy(alpha = 0.18f),
                        modifier = Modifier.padding(end = 6.dp),
                    ) {
                        Text(
                            text = "PIT",
                            style = TelemetryTextStyle.copy(
                                color = StatusSafetyCar,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                        )
                    }
                }
                Text(
                    text = if (showGap) {
                        if (pt.gapToLeaderSec <= 0.05) "领跑" else String.format(Locale.US, "+%.2fs", pt.gapToLeaderSec)
                    } else {
                        pt.lapDurationSec?.let { formatLapTime(it) } ?: "--"
                    },
                    style = TelemetryTextStyle.copy(
                        color = if (showGap && pt.gapToLeaderSec <= 0.05) teamColor else TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = "查看车手档案",
                    tint = TextTertiary,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
private fun TireLegendItem(compound: TireCompound) {
    val color = tireColor(compound)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
                .border(1.dp, BorderHairline, CircleShape),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = compound.chineseName,
            style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary, fontSize = 10.sp),
            maxLines = 1,
        )
    }
}

private fun tireColor(compound: TireCompound): Color = when (compound) {
    TireCompound.SOFT -> TireSoft
    TireCompound.MEDIUM -> TireMedium
    TireCompound.HARD -> TireHard
    TireCompound.INTERMEDIATE -> TireInter
    TireCompound.WET -> TireWet
    TireCompound.UNKNOWN -> TextTertiary
}

private fun formatLapTime(seconds: Double): String {
    val mins = (seconds / 60).toInt()
    val rem = seconds - mins * 60
    return if (mins > 0) String.format(Locale.US, "%d:%05.2f", mins, rem)
    else String.format(Locale.US, "%.2fs", rem)
}
