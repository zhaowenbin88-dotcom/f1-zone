package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.LiveSessionSnapshot
import com.example.data.model.RaceControlEntry
import com.example.data.model.TimingEntry
import com.example.data.model.UiState
import com.example.ui.components.F1ZoneWordmark
import com.example.ui.components.LoadingPitwallState
import com.example.ui.components.LocalArtworkBackdrop
import com.example.ui.components.PulsingLiveBadge
import com.example.ui.components.RaceChartsPanel
import com.example.ui.components.SectorChip
import com.example.ui.components.SegmentedPillToggle
import com.example.ui.components.TireCompoundBadge
import com.example.ui.components.TrackFlagAlertOverlay
import com.example.ui.components.TrackFlagChip
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RacingRed
import com.example.ui.theme.SectorGreen
import com.example.ui.theme.SectorPurple
import com.example.ui.theme.SectorYellow
import com.example.ui.theme.StatusDrsCyan
import com.example.ui.theme.StatusSafetyCar
import com.example.ui.theme.SurfaceCarbon
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TelemetryTextStyle
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.theme.resolveTeamColor

@Composable
fun LiveRaceScreen(
    state: UiState<LiveSessionSnapshot>,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onDriverClick: (String) -> Unit,
    onAboutClick: () -> Unit = {},
    onOpenLiveTiming: () -> Unit = {},
    onOpenUpgrades: () -> Unit = {},
    onOpenFiaNotices: () -> Unit = {},
    onOpenTeamRadio: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    when (state) {
        UiState.Loading -> LoadingPitwallState("正在同步F1实时遥测数据…")
        is UiState.Error -> {
            Box(
                contentAlignment = Alignment.Center,
                modifier = modifier
                    .fillMaxSize()
                    .background(ObsidianBg),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(state.message, color = TextSecondary)
                    Spacer(modifier = Modifier.height(12.dp))
                    TextButton(onClick = onRefresh) {
                        Text("重新加载", color = RacingRed)
                    }
                }
            }
        }
        is UiState.Success -> {
            LiveRaceContent(
                snapshot = state.data,
                isRefreshing = isRefreshing,
                onRefresh = onRefresh,
                onDriverClick = onDriverClick,
                onAboutClick = onAboutClick,
                onOpenLiveTiming = onOpenLiveTiming,
                onOpenUpgrades = onOpenUpgrades,
                onOpenFiaNotices = onOpenFiaNotices,
                onOpenTeamRadio = onOpenTeamRadio,
                modifier = modifier,
            )
        }
    }
}

@Composable
private fun LiveRaceContent(
    snapshot: LiveSessionSnapshot,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onDriverClick: (String) -> Unit,
    onAboutClick: () -> Unit,
    onOpenLiveTiming: () -> Unit,
    onOpenUpgrades: () -> Unit,
    onOpenFiaNotices: () -> Unit,
    onOpenTeamRadio: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var expandedDriverId by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
        ) {
        item(key = "top_logo_bar") {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ObsidianBg)
                    .padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 2.dp),
            ) {
                F1ZoneWordmark(compact = true)
                Spacer(modifier = Modifier.weight(1f))
                IconButton(
                    onClick = onAboutClick,
                    modifier = Modifier.testTag("open_about_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = "关于F1地带",
                        tint = TextPrimary,
                        modifier = Modifier.size(22.dp),
                    )
                }
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier.testTag("refresh_live_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "刷新比赛数据",
                        tint = if (isRefreshing) RacingRed else TextPrimary,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }

        item(key = "hero") {
            GrandPrixHeroBanner(
                snapshot = snapshot,
            )
        }

        item(key = "live_timing_entry") {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SurfaceCarbon,
                border = BorderStroke(1.dp, RacingRed.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 12.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onOpenLiveTiming)
                    .testTag("open_live_timing_banner"),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = RacingRed.copy(alpha = 0.18f),
                        modifier = Modifier.size(42.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Timer,
                                contentDescription = null,
                                tint = RacingRed,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "Live Timing",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.6.sp,
                                ),
                            )
                            PulsingLiveBadge(
                                label = if (snapshot.isLiveNow) "实时" else "赛道图",
                                isLive = snapshot.isLiveNow,
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "实时车手赛道位置图 · S1/S2/S3 全遥测矩阵 · 自动刷新",
                            style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "进入 Live Timing",
                        tint = RacingRed,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        }

        item(key = "paddock_quick_hub") {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 10.dp),
            ) {
                QuickFeatureCard(
                    title = "赛车升级",
                    subtitle = "空力 · 底板 · 动力",
                    badge = "2026",
                    accent = StatusDrsCyan,
                    icon = Icons.Rounded.Build,
                    testTag = "open_upgrades_card",
                    onClick = onOpenUpgrades,
                    modifier = Modifier.weight(1f),
                )
                QuickFeatureCard(
                    title = "FIA 通知",
                    subtitle = "裁决文件 · PDF 下载",
                    badge = "官方",
                    accent = ChampionshipGold,
                    icon = Icons.Rounded.Gavel,
                    testTag = "open_fia_notices_card",
                    onClick = onOpenFiaNotices,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        item(key = "team_radio_entry") {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SurfaceCarbon,
                border = BorderStroke(1.dp, SectorPurple.copy(alpha = 0.48f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 10.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onOpenTeamRadio)
                    .testTag("open_team_radio_banner"),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SectorPurple.copy(alpha = 0.18f),
                        modifier = Modifier.size(38.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.GraphicEq,
                                contentDescription = null,
                                tint = SectorPurple,
                                modifier = Modifier.size(21.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                        ) {
                            Text(
                                text = "Team Radio 历史电台",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                ),
                                maxLines = 1,
                            )
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = SectorPurple.copy(alpha = 0.22f),
                            ) {
                                Text(
                                    text = "MP3 原声",
                                    style = TelemetryTextStyle.copy(
                                        color = SectorPurple,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "回听 2023–2026 车手无线电录音 · 经典金句档案",
                            style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "进入 Team Radio 历史电台",
                        tint = SectorPurple,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }

        item(key = "tabs") {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                SegmentedPillToggle(
                    options = listOf("实时计时", "动态图表", "赛会指令"),
                    selectedIndex = selectedTab,
                    onSelect = { selectedTab = it },
                    modifier = Modifier.testTag("live_section_toggle"),
                )
            }
        }

        when (selectedTab) {
            0 -> {
                item(key = "tower_header") {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 6.dp),
                    ) {
                        Text("名次", style = MaterialTheme.typography.labelSmall.copy(color = TextTertiary), modifier = Modifier.width(34.dp))
                        Text("车手", style = MaterialTheme.typography.labelSmall.copy(color = TextTertiary), modifier = Modifier.weight(1f))
                        Text("差距 / 圈速", style = MaterialTheme.typography.labelSmall.copy(color = TextTertiary), textAlign = TextAlign.End, modifier = Modifier.width(88.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("轮胎", style = MaterialTheme.typography.labelSmall.copy(color = TextTertiary), textAlign = TextAlign.End, modifier = Modifier.width(52.dp))
                    }
                }

                items(snapshot.timings, key = { "timing_${it.driverNumber}_${it.driverId}" }) { entry ->
                    TimingRowCard(
                        entry = entry,
                        expanded = expandedDriverId == entry.driverId,
                        onToggleExpand = {
                            expandedDriverId = if (expandedDriverId == entry.driverId) null else entry.driverId
                        },
                        onOpenProfile = { onDriverClick(entry.driverId) },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    )
                }
            }
            1 -> {
                item(key = "charts_panel") {
                    snapshot.raceChart?.let { chart ->
                        RaceChartsPanel(
                            chartData = chart,
                            onDriverClick = onDriverClick,
                        )
                    }
                }
            }
            else -> {
                items(snapshot.raceControlFeed, key = { it.id }) { item ->
                    RaceControlCard(
                        entry = item,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp),
                    )
                }
            }
        }

        item(key = "source_footer") {
            Text(
                text = "数据源：${snapshot.source.label} · 最后同步 ${snapshot.lastUpdatedLabel} · 点击任意车手展开遥测或进入生涯档案",
                style = MaterialTheme.typography.labelSmall.copy(color = TextTertiary),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 18.dp),
            )
        }
        }

        TrackFlagAlertOverlay(flagStatus = snapshot.flagStatus)
    }
}

@Composable
private fun GrandPrixHeroBanner(
    snapshot: LiveSessionSnapshot,
) {
    val progress = (snapshot.currentLap.toFloat() / snapshot.totalLaps.coerceAtLeast(1)).coerceIn(0f, 1f)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(196.dp),
    ) {
        LocalArtworkBackdrop(
            resId = R.drawable.img_hero_pitwall,
            contentDescription = "F1 night race trackside banner",
            modifier = Modifier.fillMaxSize(),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PulsingLiveBadge(
                    label = if (snapshot.isLiveNow) "LIVE 实时" else snapshot.source.label,
                    isLive = snapshot.isLiveNow,
                )
                TrackFlagChip(status = snapshot.flagStatus)
                Spacer(modifier = Modifier.weight(1f))
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = SurfaceCarbon.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, RacingRed.copy(alpha = 0.45f)),
                ) {
                    Text(
                        text = "${snapshot.season} · ${snapshot.sessionName}",
                        style = TelemetryTextStyle.copy(
                            color = TextPrimary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.3.sp,
                        ),
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    )
                }
            }

            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(
                        modifier = Modifier
                            .width(3.5.dp)
                            .height(34.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(RacingRed),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = snapshot.raceName,
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = TextPrimary,
                                fontSize = 20.sp,
                                lineHeight = 24.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.2.sp,
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = snapshot.circuitName,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = TextSecondary.copy(alpha = 0.92f),
                                fontSize = 12.sp,
                                letterSpacing = 0.1.sp,
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "圈数进度",
                                style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary),
                            )
                            Text(
                                text = "LAP ${snapshot.currentLap} / ${snapshot.totalLaps}",
                                style = TelemetryTextStyle.copy(
                                    color = TextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            color = RacingRed,
                            trackColor = SurfaceElevated.copy(alpha = 0.8f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(999.dp)),
                        )
                    }

                    if (snapshot.weatherTempC != null || snapshot.trackTempC != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SurfaceCarbon.copy(alpha = 0.82f),
                            border = BorderStroke(1.dp, BorderHairline),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Air, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(13.dp))
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(snapshot.weatherTempC ?: "--", style = TelemetryTextStyle.copy(fontSize = 11.sp, color = TextPrimary))
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Thermostat, contentDescription = null, tint = StatusSafetyCar, modifier = Modifier.size(13.dp))
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(snapshot.trackTempC ?: "--", style = TelemetryTextStyle.copy(fontSize = 11.sp, color = TextPrimary))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TimingRowCard(
    entry: TimingEntry,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val teamColor = resolveTeamColor(entry.constructorId)
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SurfaceCarbon,
        border = BorderStroke(
            width = 1.dp,
            color = if (entry.isFastestLap) SectorPurple.copy(alpha = 0.55f) else BorderHairline.copy(alpha = 0.65f),
        ),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onToggleExpand)
            .testTag("timing_row_${entry.driverCode.lowercase()}"),
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.width(28.dp),
                ) {
                    Text(
                        text = entry.position.toString(),
                        style = TelemetryTextStyle.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (entry.position <= 3) TextPrimary else TextSecondary,
                        ),
                    )
                }

                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(34.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(teamColor),
                )
                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = entry.driverCode,
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "#${entry.driverNumber}",
                            style = TelemetryTextStyle.copy(fontSize = 11.sp, color = TextTertiary),
                        )
                        if (entry.isFastestLap) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Rounded.Timer,
                                contentDescription = "全场最快单圈",
                                tint = SectorPurple,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                    Text(
                        text = "${entry.chineseName} · ${entry.teamChineseName}",
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary, fontSize = 12.sp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier.width(88.dp),
                ) {
                    Text(
                        text = entry.gapToLeader,
                        style = TelemetryTextStyle.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (entry.position == 1) SectorGreen else TextPrimary,
                        ),
                        maxLines = 1,
                    )
                    Text(
                        text = entry.lastLap,
                        style = TelemetryTextStyle.copy(
                            fontSize = 11.sp,
                            color = if (entry.isFastestLap) SectorPurple else TextTertiary,
                        ),
                        maxLines = 1,
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Box(
                    contentAlignment = Alignment.CenterEnd,
                    modifier = Modifier.width(54.dp),
                ) {
                    TireCompoundBadge(compound = entry.tire, ageLaps = entry.tireAgeLaps)
                }

                Icon(
                    imageVector = if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                    contentDescription = if (expanded) "收起遥测" else "展开遥测",
                    tint = TextTertiary,
                    modifier = Modifier.size(18.dp),
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SurfaceElevated.copy(alpha = 0.65f))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        SectorChip("S1", entry.sector1, modifier = Modifier.weight(1f))
                        SectorChip("S2", entry.sector2, modifier = Modifier.weight(1f))
                        SectorChip("S3", entry.sector3, modifier = Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = BorderHairline.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Speed, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = entry.speedTrapKmh?.let { "${it} km/h" } ?: "-- km/h",
                                style = TelemetryTextStyle.copy(color = TextPrimary, fontSize = 12.sp),
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Text(
                            text = "进站 ${entry.pitStops} 次 · 最佳 ${entry.bestLap}",
                            style = TelemetryTextStyle.copy(color = TextSecondary, fontSize = 11.sp),
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = teamColor.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, teamColor.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .height(48.dp)
                                .clickable(onClick = onOpenProfile)
                                .testTag("open_driver_profile_${entry.driverCode.lowercase()}"),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 14.dp),
                            ) {
                                Text(
                                    text = "车手档案 →",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = TextPrimary,
                                        fontSize = 12.sp,
                                    ),
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RaceControlCard(
    entry: RaceControlEntry,
    modifier: Modifier = Modifier,
) {
    val accent = when {
        entry.flag?.contains("RED", ignoreCase = true) == true -> RacingRed
        entry.flag?.contains("YELLOW", ignoreCase = true) == true -> SectorYellow
        entry.flag?.contains("GREEN", ignoreCase = true) == true -> SectorGreen
        entry.message.contains("SAFETY CAR", ignoreCase = true) -> StatusSafetyCar
        else -> TextSecondary
    }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SurfaceCarbon,
        border = BorderStroke(1.dp, BorderHairline.copy(alpha = 0.7f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            modifier = Modifier.padding(14.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.16f)),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Flag,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = entry.category,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = accent,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                    if (entry.lap != null) {
                        Text(
                            text = "LAP ${entry.lap}",
                            style = TelemetryTextStyle.copy(color = TextTertiary, fontSize = 10.sp),
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = entry.timestampLabel,
                        style = TelemetryTextStyle.copy(color = TextTertiary, fontSize = 10.sp),
                    )
                }
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = entry.message,
                    style = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
                )
            }
        }
    }
}

@Composable
private fun QuickFeatureCard(
    title: String,
    subtitle: String,
    badge: String,
    accent: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SurfaceCarbon,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.42f)),
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = accent.copy(alpha = 0.16f),
                modifier = Modifier.size(36.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = accent.copy(alpha = 0.2f),
                    ) {
                        Text(
                            text = badge,
                            style = TelemetryTextStyle.copy(
                                color = accent,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = TextSecondary,
                        fontSize = 10.sp,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
