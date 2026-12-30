package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.LiveSessionSnapshot
import com.example.data.model.RaceControlEntry
import com.example.data.model.SectorSplit
import com.example.data.model.SectorState
import com.example.data.model.TimingEntry
import com.example.data.model.UiState
import com.example.ui.components.LiveTrackMapCard
import com.example.ui.components.LoadingPitwallState
import com.example.ui.components.PulsingLiveBadge
import com.example.ui.components.TireCompoundBadge
import com.example.ui.components.TrackFlagAlertOverlay
import com.example.ui.components.TrackFlagChip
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
import kotlinx.coroutines.delay

private enum class TimingFilter(val label: String) {
    ALL("全部"),
    TOP_TEN("积分区"),
    IN_PIT("进站中"),
}

private enum class TimingSort(val label: String) {
    POSITION("名次"),
    BEST_LAP("最快圈"),
    SPEED("尾速"),
}

private val refreshIntervalsSec = listOf(0, 5, 15, 30)

private fun parseLapTimeForSort(raw: String): Double {
    if (raw.isBlank() || raw == "--") return Double.MAX_VALUE
    val parts = raw.split(":")
    return if (parts.size == 2) {
        (parts[0].toDoubleOrNull() ?: 99.0) * 60.0 + (parts[1].toDoubleOrNull() ?: 99.0)
    } else {
        raw.toDoubleOrNull() ?: Double.MAX_VALUE
    }
}

@Composable
fun LiveTimingScreen(
    state: UiState<LiveSessionSnapshot>,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onBack: () -> Unit,
    onDriverClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg),
    ) {
        when (state) {
            UiState.Loading -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("live_timing_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "返回", tint = TextPrimary)
                    }
                    Text(
                        text = "LIVE TIMING",
                        style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary, fontWeight = FontWeight.Bold),
                    )
                }
                LoadingPitwallState("正在连接 Live Timing 遥测信号…")
            }

            is UiState.Error -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("live_timing_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "返回", tint = TextPrimary)
                    }
                    Text(
                        text = "LIVE TIMING",
                        style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary, fontWeight = FontWeight.Bold),
                    )
                }
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(state.message, color = TextSecondary)
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = RacingRed,
                            modifier = Modifier.clickable(onClick = onRefresh),
                        ) {
                            Text(
                                text = "重新连接",
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                            )
                        }
                    }
                }
            }

            is UiState.Success -> {
                Box(modifier = Modifier.fillMaxSize()) {
                    LiveTimingContent(
                        snapshot = state.data,
                        isRefreshing = isRefreshing,
                        onRefresh = onRefresh,
                        onBack = onBack,
                        onDriverClick = onDriverClick,
                    )
                    TrackFlagAlertOverlay(flagStatus = state.data.flagStatus)
                }
            }
        }
    }
}

@Composable
private fun LiveTimingContent(
    snapshot: LiveSessionSnapshot,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onBack: () -> Unit,
    onDriverClick: (String) -> Unit,
) {
    var showTrackMap by remember { mutableStateOf(true) }
    var selectedDriverId by remember { mutableStateOf<String?>(null) }
    var filter by remember { mutableStateOf(TimingFilter.ALL) }
    var sort by remember { mutableStateOf(TimingSort.POSITION) }
    var refreshIntervalSec by remember { mutableIntStateOf(15) }
    var countdownSec by remember { mutableIntStateOf(15) }
    var expandRaceControl by remember { mutableStateOf(false) }

    val horizontalScrollState = rememberScrollState()

    // Live auto-refresh timer
    LaunchedEffect(refreshIntervalSec) {
        if (refreshIntervalSec <= 0) {
            countdownSec = 0
            return@LaunchedEffect
        }
        countdownSec = refreshIntervalSec
        while (true) {
            delay(1_000L)
            countdownSec -= 1
            if (countdownSec <= 0) {
                onRefresh()
                countdownSec = refreshIntervalSec
            }
        }
    }

    val filteredSortedTimings = remember(snapshot.timings, filter, sort) {
        val base = when (filter) {
            TimingFilter.ALL -> snapshot.timings
            TimingFilter.TOP_TEN -> snapshot.timings.filter { it.position <= 10 }
            TimingFilter.IN_PIT -> snapshot.timings.filter { it.inPit }
        }
        when (sort) {
            TimingSort.POSITION -> base.sortedBy { it.position }
            TimingSort.BEST_LAP -> base.sortedBy { parseLapTimeForSort(it.bestLap) }
            TimingSort.SPEED -> base.sortedByDescending { it.speedTrapKmh ?: 0 }
        }
    }

    val fastestLapEntry = remember(snapshot.timings) {
        snapshot.timings.firstOrNull { it.isFastestLap }
            ?: snapshot.timings.minByOrNull { parseLapTimeForSort(it.bestLap) }
    }
    val topSpeedEntry = remember(snapshot.timings) {
        snapshot.timings.maxByOrNull { it.speedTrapKmh ?: 0 }?.takeIf { (it.speedTrapKmh ?: 0) > 0 }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Pitwall Top Bar
        Surface(
            color = SurfaceCarbon,
            border = BorderStroke(0.5.dp, BorderHairline.copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("live_timing_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "返回",
                            tint = TextPrimary,
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "LIVE TIMING",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.sp,
                                ),
                            )
                            PulsingLiveBadge(
                                label = if (snapshot.isLiveNow) "LIVE" else snapshot.source.label,
                                isLive = snapshot.isLiveNow,
                            )
                        }
                        Text(
                            text = "${snapshot.raceName} · ${snapshot.sessionName} · LAP ${snapshot.currentLap}/${snapshot.totalLaps}",
                            style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    IconButton(
                        onClick = { showTrackMap = !showTrackMap },
                        modifier = Modifier.testTag("toggle_track_map_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Map,
                            contentDescription = if (showTrackMap) "收起赛道图" else "展开赛道图",
                            tint = if (showTrackMap) RacingRed else TextSecondary,
                            modifier = Modifier.size(21.dp),
                        )
                    }
                    IconButton(
                        onClick = {
                            onRefresh()
                            if (refreshIntervalSec > 0) countdownSec = refreshIntervalSec
                        },
                        modifier = Modifier.testTag("live_timing_refresh_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "手动刷新计时",
                            tint = if (isRefreshing) RacingRed else TextPrimary,
                            modifier = Modifier.size(21.dp),
                        )
                    }
                }

                // Compact session telemetry status strip
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                ) {
                    TrackFlagChip(status = snapshot.flagStatus)
                    snapshot.weatherTempC?.let {
                        Text(
                            text = "气温 $it",
                            style = TelemetryTextStyle.copy(color = TextSecondary, fontSize = 10.sp),
                        )
                    }
                    snapshot.trackTempC?.let {
                        Text(
                            text = "赛道 $it",
                            style = TelemetryTextStyle.copy(color = TextSecondary, fontSize = 10.sp),
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = if (refreshIntervalSec > 0) "自动 ${countdownSec}s" else "已暂停自动刷新",
                        style = TelemetryTextStyle.copy(
                            color = if (refreshIntervalSec > 0) SectorGreen else TextTertiary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                }
            }
        }

        // Scrollable Body: Track Map -> Controls -> Highlights -> Timing Matrix
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 16.dp),
        ) {
            // Live Track Map with real-time driver positions
            item(key = "track_map") {
                AnimatedVisibility(
                    visible = showTrackMap,
                    enter = expandVertically(),
                    exit = shrinkVertically(),
                ) {
                    LiveTrackMapCard(
                        circuitName = "${snapshot.circuitName} · ${snapshot.countryName}".trimEnd(' ', '·'),
                        flagStatus = snapshot.flagStatus,
                        timings = snapshot.timings,
                        trackMap = snapshot.trackMap,
                        selectedDriverId = selectedDriverId,
                        onSelectDriver = { selectedDriverId = it },
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    )
                }
            }

            // Fastest Lap & Top Speed strip
            if (fastestLapEntry != null || topSpeedEntry != null) {
                item(key = "highlights") {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                    ) {
                        fastestLapEntry?.let { fl ->
                            HighlightMetricChip(
                                icon = Icons.Rounded.Timer,
                                label = "全场最快",
                                driverText = "${fl.driverCode} ${fl.bestLap}",
                                accent = SectorPurple,
                                onClick = { selectedDriverId = fl.driverId },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        topSpeedEntry?.let { spd ->
                            HighlightMetricChip(
                                icon = Icons.Rounded.Speed,
                                label = "最高尾速",
                                driverText = "${spd.driverCode} ${spd.speedTrapKmh} km/h",
                                accent = SectorGreen,
                                onClick = { selectedDriverId = spd.driverId },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            // Controls: refresh cadence, filter & sort
            item(key = "controls") {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                    ) {
                        Text(
                            text = "刷新",
                            style = MaterialTheme.typography.labelSmall.copy(color = TextTertiary),
                        )
                        refreshIntervalsSec.forEach { sec ->
                            val selected = refreshIntervalSec == sec
                            CompactControlChip(
                                label = if (sec == 0) "暂停" else "${sec}s",
                                active = selected,
                                activeColor = SectorGreen,
                                onClick = {
                                    refreshIntervalSec = sec
                                    countdownSec = sec
                                },
                                tag = "timing_refresh_${sec}s",
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "筛选",
                            style = MaterialTheme.typography.labelSmall.copy(color = TextTertiary),
                        )
                        TimingFilter.entries.forEach { f ->
                            CompactControlChip(
                                label = f.label,
                                active = filter == f,
                                activeColor = RacingRed,
                                onClick = { filter = f },
                                tag = "timing_filter_${f.name.lowercase()}",
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "排序",
                            style = MaterialTheme.typography.labelSmall.copy(color = TextTertiary),
                        )
                        TimingSort.entries.forEach { s ->
                            CompactControlChip(
                                label = s.label,
                                active = sort == s,
                                activeColor = Color.White,
                                onClick = { sort = s },
                                tag = "timing_sort_${s.name.lowercase()}",
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = "← 左滑查看更多遥测 →",
                            style = MaterialTheme.typography.labelSmall.copy(color = TextTertiary, fontSize = 9.sp),
                        )
                    }
                }
            }

            // Matrix Header (sticky-left + synced horizontal scroll)
            item(key = "matrix_header") {
                Surface(
                    color = SurfaceElevated,
                    border = BorderStroke(0.5.dp, BorderHairline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(34.dp),
                    ) {
                        Box(
                            contentAlignment = Alignment.CenterStart,
                            modifier = Modifier
                                .width(120.dp)
                                .padding(start = 12.dp, end = 6.dp),
                        ) {
                            Text(
                                text = "POS / 车手",
                                style = TelemetryTextStyle.copy(
                                    color = TextTertiary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .weight(1f)
                                .horizontalScroll(horizontalScrollState),
                        ) {
                            MatrixHeaderCell("GAP", 82.dp)
                            MatrixHeaderCell("INT", 74.dp)
                            MatrixHeaderCell("上圈", 86.dp)
                            MatrixHeaderCell("最快圈", 86.dp)
                            MatrixHeaderCell("S1", 68.dp)
                            MatrixHeaderCell("S2", 68.dp)
                            MatrixHeaderCell("S3", 68.dp)
                            MatrixHeaderCell("轮胎", 72.dp)
                            MatrixHeaderCell("进站", 48.dp)
                            MatrixHeaderCell("尾速", 66.dp)
                            MatrixHeaderCell("档案", 48.dp)
                        }
                    }
                }
            }

            if (filteredSortedTimings.isEmpty()) {
                item(key = "empty_filter") {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp),
                    ) {
                        Text(
                            text = "当前筛选条件下暂无车手（如当前无人进站）",
                            style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
                        )
                    }
                }
            } else {
                items(
                    items = filteredSortedTimings,
                    key = { "lt_${it.driverNumber}_${it.driverId}" },
                ) { entry ->
                    LiveTimingMatrixRow(
                        entry = entry,
                        isSelected = entry.driverId == selectedDriverId,
                        horizontalScrollState = horizontalScrollState,
                        onSelectRow = {
                            selectedDriverId = if (selectedDriverId == entry.driverId) null else entry.driverId
                        },
                        onOpenProfile = { onDriverClick(entry.driverId) },
                    )
                    HorizontalDivider(color = BorderHairline.copy(alpha = 0.45f), thickness = 0.5.dp)
                }
            }
        }

        // Bottom Race Control Ticker
        if (snapshot.raceControlFeed.isNotEmpty()) {
            LiveRaceControlTicker(
                entries = snapshot.raceControlFeed,
                expanded = expandRaceControl,
                onToggle = { expandRaceControl = !expandRaceControl },
            )
        }
    }
}

@Composable
private fun LiveTimingMatrixRow(
    entry: TimingEntry,
    isSelected: Boolean,
    horizontalScrollState: androidx.compose.foundation.ScrollState,
    onSelectRow: () -> Unit,
    onOpenProfile: () -> Unit,
) {
    val teamColor = resolveTeamColor(entry.constructorId)
    val rowBg = when {
        isSelected -> teamColor.copy(alpha = 0.16f)
        entry.position % 2 == 0 -> SurfaceCarbon.copy(alpha = 0.65f)
        else -> ObsidianBg
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .background(rowBg)
            .clickable(onClick = onSelectRow)
            .testTag("live_timing_row_${entry.driverId}"),
    ) {
        // Frozen Left Column: Pos + team bar + driver code + name
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .width(120.dp)
                .padding(start = 8.dp, end = 6.dp),
        ) {
            Text(
                text = "${entry.position}",
                style = TelemetryTextStyle.copy(
                    color = when (entry.position) {
                        1 -> RacingRed
                        2, 3 -> TextPrimary
                        else -> TextSecondary
                    },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.width(22.dp),
            )
            Box(
                modifier = Modifier
                    .width(3.5.dp)
                    .height(30.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(teamColor),
            )
            Spacer(modifier = Modifier.width(7.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = entry.driverCode,
                        style = TelemetryTextStyle.copy(
                            color = TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        maxLines = 1,
                    )
                    if (entry.inPit) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = StatusSafetyCar.copy(alpha = 0.25f),
                        ) {
                            Text(
                                text = "PIT",
                                style = TelemetryTextStyle.copy(
                                    color = StatusSafetyCar,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp),
                            )
                        }
                    }
                }
                Text(
                    text = "#${entry.driverNumber} ${entry.chineseName}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = TextTertiary,
                        fontSize = 10.sp,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        // Scrollable Right Telemetry Cells
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(horizontalScrollState),
        ) {
            MatrixTextCell(
                text = entry.gapToLeader,
                width = 82.dp,
                color = if (entry.position == 1) RacingRed else TextPrimary,
                bold = entry.position == 1,
            )
            MatrixTextCell(
                text = entry.interval,
                width = 74.dp,
                color = TextSecondary,
            )
            MatrixTextCell(
                text = entry.lastLap,
                width = 86.dp,
                color = TextPrimary,
            )
            MatrixTextCell(
                text = entry.bestLap,
                width = 86.dp,
                color = if (entry.isFastestLap) SectorPurple else TextSecondary,
                bold = entry.isFastestLap,
            )
            MatrixSectorCell(entry.sector1, 68.dp)
            MatrixSectorCell(entry.sector2, 68.dp)
            MatrixSectorCell(entry.sector3, 68.dp)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.width(72.dp),
            ) {
                TireCompoundBadge(compound = entry.tire, ageLaps = entry.tireAgeLaps)
            }
            MatrixTextCell(
                text = "${entry.pitStops}",
                width = 48.dp,
                color = if (entry.pitStops > 0) TextPrimary else TextTertiary,
            )
            MatrixTextCell(
                text = entry.speedTrapKmh?.toString() ?: "--",
                width = 66.dp,
                color = TextSecondary,
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .width(48.dp)
                    .height(48.dp)
                    .clickable(onClick = onOpenProfile)
                    .testTag("live_timing_profile_${entry.driverId}"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = "查看${entry.chineseName}档案",
                    tint = TextTertiary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun MatrixHeaderCell(text: String, width: Dp) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.width(width),
    ) {
        Text(
            text = text,
            style = TelemetryTextStyle.copy(
                color = TextTertiary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
            ),
            maxLines = 1,
        )
    }
}

@Composable
private fun MatrixTextCell(
    text: String,
    width: Dp,
    color: Color,
    bold: Boolean = false,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .width(width)
            .padding(horizontal = 3.dp),
    ) {
        Text(
            text = text,
            style = TelemetryTextStyle.copy(
                color = color,
                fontSize = 11.sp,
                fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun MatrixSectorCell(split: SectorSplit, width: Dp) {
    val color = when (split.state) {
        SectorState.OVERALL_BEST -> SectorPurple
        SectorState.PERSONAL_BEST -> SectorGreen
        SectorState.NORMAL -> SectorYellow
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .width(width)
            .padding(horizontal = 3.dp),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = split.value,
                style = TelemetryTextStyle.copy(
                    color = if (split.value == "--") TextTertiary else color,
                    fontSize = 10.5.sp,
                    fontWeight = if (split.state != SectorState.NORMAL) FontWeight.Bold else FontWeight.Medium,
                ),
                maxLines = 1,
            )
            Box(
                modifier = Modifier
                    .width(34.dp)
                    .height(2.5.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (split.value == "--") BorderHairline else color.copy(alpha = 0.85f)),
            )
        }
    }
}

@Composable
private fun HighlightMetricChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    driverText: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = accent.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(16.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(color = accent, fontSize = 9.sp, fontWeight = FontWeight.Bold),
                )
                Text(
                    text = driverText,
                    style = TelemetryTextStyle.copy(color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun CompactControlChip(
    label: String,
    active: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    tag: String,
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = if (active) activeColor.copy(alpha = 0.18f) else SurfaceCarbon,
        border = BorderStroke(1.dp, if (active) activeColor.copy(alpha = 0.65f) else BorderHairline),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .testTag(tag),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .height(30.dp)
                .padding(horizontal = 11.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = if (active) activeColor else TextSecondary,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 10.sp,
                ),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun LiveRaceControlTicker(
    entries: List<RaceControlEntry>,
    expanded: Boolean,
    onToggle: () -> Unit,
) {
    val latest = entries.first()
    val flagColor = when {
        latest.flag?.contains("RED", ignoreCase = true) == true -> RacingRed
        latest.flag?.contains("YELLOW", ignoreCase = true) == true -> SectorYellow
        latest.flag?.contains("GREEN", ignoreCase = true) == true -> SectorGreen
        latest.message.contains("SAFETY CAR", ignoreCase = true) -> StatusSafetyCar
        else -> TextSecondary
    }
    Surface(
        color = SurfaceCarbon,
        border = BorderStroke(0.5.dp, BorderHairline),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .testTag("live_timing_rc_ticker"),
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(flagColor),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "赛会 · ${latest.timestampLabel}",
                    style = TelemetryTextStyle.copy(color = flagColor, fontSize = 10.sp, fontWeight = FontWeight.Bold),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = latest.message,
                    style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary, fontSize = 11.sp),
                    maxLines = if (expanded) 3 else 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    imageVector = if (expanded) Icons.Rounded.KeyboardArrowDown else Icons.Rounded.KeyboardArrowUp,
                    contentDescription = if (expanded) "收起赛会指令" else "展开赛会指令",
                    tint = TextTertiary,
                    modifier = Modifier.size(18.dp),
                )
            }

            AnimatedVisibility(visible = expanded && entries.size > 1) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 8.dp),
                ) {
                    entries.drop(1).take(4).forEach { item ->
                        Row(verticalAlignment = Alignment.Top) {
                            Text(
                                text = item.timestampLabel,
                                style = TelemetryTextStyle.copy(color = TextTertiary, fontSize = 10.sp),
                                modifier = Modifier.width(56.dp),
                            )
                            Text(
                                text = item.message,
                                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary, fontSize = 11.sp),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}
