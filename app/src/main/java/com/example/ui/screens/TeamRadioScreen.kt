package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.F1ClassicRadioArchive
import com.example.data.model.ClassicRadioQuote
import com.example.data.model.RadioPlaybackStatus
import com.example.data.model.RadioPlayerState
import com.example.data.model.RadioSessionOption
import com.example.data.model.TeamRadioClip
import com.example.data.model.TeamRadioDriverFilter
import com.example.data.model.UiState
import com.example.ui.components.LoadingPitwallState
import com.example.ui.components.SegmentedPillToggle
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RacingRed
import com.example.ui.theme.SectorGreen
import com.example.ui.theme.SectorPurple
import com.example.ui.theme.SurfaceCarbon
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TelemetryTextStyle
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.theme.resolveTeamColor
import com.example.ui.viewmodel.TeamRadioViewModel
import java.util.Locale

@Composable
fun TeamRadioScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TeamRadioViewModel = viewModel(),
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }

    val selectedYear by viewModel.selectedYear.collectAsStateWithLifecycle()
    val sessionsState by viewModel.sessionsState.collectAsStateWithLifecycle()
    val selectedSession by viewModel.selectedSession.collectAsStateWithLifecycle()
    val clipsState by viewModel.clipsState.collectAsStateWithLifecycle()
    val selectedDriver by viewModel.selectedDriverNumber.collectAsStateWithLifecycle()
    val playerState by viewModel.playerState.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg),
    ) {
        // Top Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
        ) {
            IconButton(
                onClick = {
                    viewModel.stopPlayback()
                    onBack()
                },
                modifier = Modifier.testTag("radio_back_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "返回",
                    tint = TextPrimary,
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Team Radio 历史电台",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "OpenF1 原始音频回放 · 经典车手金句档案",
                    style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (playerState.activeClipId != null &&
                (playerState.status == RadioPlaybackStatus.PLAYING || playerState.status == RadioPlaybackStatus.BUFFERING)
            ) {
                IconButton(
                    onClick = { viewModel.stopPlayback() },
                    modifier = Modifier.testTag("radio_stop_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Stop,
                        contentDescription = "停止播放",
                        tint = RacingRed,
                    )
                }
            }
            IconButton(
                onClick = { viewModel.refreshClips() },
                modifier = Modifier.testTag("radio_refresh_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "刷新电台录音",
                    tint = TextPrimary,
                )
            }
        }

        // Toggle Tab
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
            SegmentedPillToggle(
                options = listOf("历史原声 (MP3)", "经典名言录"),
                selectedIndex = selectedTab,
                onSelect = { selectedTab = it },
                modifier = Modifier.testTag("radio_tab_toggle"),
            )
        }

        if (selectedTab == 0) {
            LiveRadioArchiveTab(
                availableYears = viewModel.availableYears,
                selectedYear = selectedYear,
                sessionsState = sessionsState,
                selectedSession = selectedSession,
                clipsState = clipsState,
                selectedDriver = selectedDriver,
                playerState = playerState,
                onSelectYear = { viewModel.selectYear(it) },
                onSelectSession = { viewModel.selectSession(it) },
                onSelectDriver = { viewModel.selectDriver(it) },
                onRetry = { viewModel.loadSessionsForYear(selectedYear) },
                onTogglePlay = { viewModel.togglePlayClip(it) },
                onSeek = { viewModel.seekTo(it) },
                onOpenBrowser = { viewModel.openAudioInBrowser(context, it) },
            )
        } else {
            ClassicRadioQuotesTab()
        }
    }
}

@Composable
private fun LiveRadioArchiveTab(
    availableYears: List<Int>,
    selectedYear: Int,
    sessionsState: UiState<List<RadioSessionOption>>,
    selectedSession: RadioSessionOption?,
    clipsState: UiState<List<TeamRadioClip>>,
    selectedDriver: Int?,
    playerState: RadioPlayerState,
    onSelectYear: (Int) -> Unit,
    onSelectSession: (RadioSessionOption) -> Unit,
    onSelectDriver: (Int?) -> Unit,
    onRetry: () -> Unit,
    onTogglePlay: (TeamRadioClip) -> Unit,
    onSeek: (Int) -> Unit,
    onOpenBrowser: (String) -> Unit,
) {
    val allClips = (clipsState as? UiState.Success)?.data.orEmpty()
    val driverFilters = remember(allClips) {
        allClips
            .distinctBy { it.driverNumber }
            .map {
                TeamRadioDriverFilter(
                    driverNumber = it.driverNumber,
                    code = it.driverCode,
                    chineseName = it.driverChineseName,
                    constructorId = it.constructorId,
                )
            }
            .sortedBy { it.driverNumber }
    }
    val filtered = remember(allClips, selectedDriver) {
        if (selectedDriver == null) allClips
        else allClips.filter { it.driverNumber == selectedDriver }
    }

    LazyColumn(
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        // Year Selector
        item(key = "year_chips") {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
            ) {
                availableYears.forEach { year ->
                    val selected = year == selectedYear
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (selected) SectorPurple.copy(alpha = 0.25f) else SurfaceCarbon,
                        border = BorderStroke(1.dp, if (selected) SectorPurple else BorderHairline),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { onSelectYear(year) }
                            .testTag("radio_year_$year"),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        ) {
                            Text(
                                text = "$year 赛季",
                                style = TelemetryTextStyle.copy(
                                    color = if (selected) TextPrimary else TextSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                ),
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        // Session Selector
        when (sessionsState) {
            UiState.Loading -> {
                item(key = "sessions_loading") {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp),
                    ) {
                        CircularProgressIndicator(
                            color = SectorPurple,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "正在加载 $selectedYear 赛季历史场次…",
                            style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary),
                        )
                    }
                }
            }
            is UiState.Error -> {
                item(key = "sessions_error") {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SurfaceCarbon,
                        border = BorderStroke(1.dp, RacingRed.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(20.dp),
                        ) {
                            Text(
                                text = sessionsState.message,
                                style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            TextButton(onClick = onRetry) {
                                Text("重新加载", color = RacingRed)
                            }
                        }
                    }
                }
            }
            is UiState.Success -> {
                item(key = "session_picker") {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp),
                    ) {
                        sessionsState.data.forEach { session ->
                            val selected = selectedSession?.sessionKey == session.sessionKey
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) SurfaceElevated else SurfaceCarbon,
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (selected) SectorGreen else BorderHairline.copy(alpha = 0.7f),
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onSelectSession(session) }
                                    .testTag("radio_session_${session.sessionKey}"),
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)) {
                                    Text(
                                        text = "${session.countryName.ifBlank { session.circuitShortName }} · ${session.sessionName}",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = if (selected) TextPrimary else TextSecondary,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        ),
                                        maxLines = 1,
                                    )
                                    Text(
                                        text = session.dateStart,
                                        style = TelemetryTextStyle.copy(color = TextTertiary, fontSize = 10.sp),
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Clips List
        when (clipsState) {
            UiState.Loading -> {
                item(key = "clips_loading") {
                    Box(modifier = Modifier.height(220.dp)) {
                        LoadingPitwallState("正在同步 Team Radio 原始音频…")
                    }
                }
            }
            is UiState.Error -> {
                item(key = "clips_error") {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SurfaceCarbon,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(24.dp),
                        ) {
                            Text(clipsState.message, color = TextSecondary)
                            Spacer(modifier = Modifier.height(8.dp))
                            TextButton(onClick = onRetry) {
                                Text("重试", color = RacingRed)
                            }
                        }
                    }
                }
            }
            is UiState.Success -> {
                if (driverFilters.isNotEmpty()) {
                    item(key = "driver_filters") {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp),
                        ) {
                            DriverRadioChip(
                                label = "全部 (${allClips.size})",
                                accent = SectorPurple,
                                selected = selectedDriver == null,
                                testTag = "radio_driver_all",
                                onClick = { onSelectDriver(null) },
                            )
                            driverFilters.forEach { df ->
                                DriverRadioChip(
                                    label = "${df.code} · ${df.chineseName}",
                                    accent = resolveTeamColor(df.constructorId),
                                    selected = selectedDriver == df.driverNumber,
                                    testTag = "radio_driver_${df.driverNumber}",
                                    onClick = { onSelectDriver(df.driverNumber) },
                                )
                            }
                        }
                    }
                }

                if (filtered.isEmpty()) {
                    item(key = "clips_empty") {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = SurfaceCarbon,
                            border = BorderStroke(1.dp, BorderHairline.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(28.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.GraphicEq,
                                    contentDescription = null,
                                    tint = TextTertiary,
                                    modifier = Modifier.size(34.dp),
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "该场次暂无公开 Team Radio 录音",
                                    style = MaterialTheme.typography.titleSmall.copy(color = TextPrimary),
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "试试切换其他分站，或点击上方查看「经典名言录」",
                                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
                                )
                            }
                        }
                    }
                } else {
                    items(filtered, key = { it.id }) { clip ->
                        val isActive = playerState.activeClipId == clip.id
                        TeamRadioClipCard(
                            clip = clip,
                            isActive = isActive,
                            playerState = if (isActive) playerState else null,
                            onTogglePlay = { onTogglePlay(clip) },
                            onSeek = onSeek,
                            onOpenBrowser = { onOpenBrowser(clip.recordingUrl) },
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                    }
                }

                item(key = "radio_footer") {
                    Text(
                        text = "数据源：OpenF1 (/v1/team_radio) 官方归档 MP3 音频流；仅播放 HTTPS 安全域名下的赛事录音。",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextTertiary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun DriverRadioChip(
    label: String,
    accent: Color,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = if (selected) accent.copy(alpha = 0.22f) else SurfaceCarbon,
        border = BorderStroke(1.dp, if (selected) accent else BorderHairline.copy(alpha = 0.7f)),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 9.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(accent),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = if (selected) TextPrimary else TextSecondary,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                ),
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

@Composable
private fun TeamRadioClipCard(
    clip: TeamRadioClip,
    isActive: Boolean,
    playerState: RadioPlayerState?,
    onTogglePlay: () -> Unit,
    onSeek: (Int) -> Unit,
    onOpenBrowser: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val teamColor = resolveTeamColor(clip.constructorId)
    val status = playerState?.status ?: RadioPlaybackStatus.IDLE
    val isPlaying = isActive && status == RadioPlaybackStatus.PLAYING
    val isBuffering = isActive && status == RadioPlaybackStatus.BUFFERING

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SurfaceCarbon,
        border = BorderStroke(
            width = 1.dp,
            color = if (isActive) teamColor.copy(alpha = 0.8f) else BorderHairline.copy(alpha = 0.75f),
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("radio_clip_${clip.driverCode.lowercase()}_${clip.timestampLabel}"),
    ) {
        Column(
            modifier = Modifier
                .background(
                    if (isActive) {
                        Brush.horizontalGradient(
                            colors = listOf(teamColor.copy(alpha = 0.14f), SurfaceCarbon),
                        )
                    } else {
                        Brush.horizontalGradient(colors = listOf(SurfaceCarbon, SurfaceCarbon))
                    },
                )
                .padding(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(44.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(teamColor),
                )
                Spacer(modifier = Modifier.width(10.dp))

                // Play / Pause circle button (48.dp touch target)
                IconButton(
                    onClick = onTogglePlay,
                    modifier = Modifier.testTag("radio_play_${clip.id}"),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (isPlaying) teamColor else teamColor.copy(alpha = 0.2f),
                        modifier = Modifier.size(38.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            when {
                                isBuffering -> CircularProgressIndicator(
                                    color = teamColor,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp),
                                )
                                isPlaying -> Icon(
                                    imageVector = Icons.Rounded.Pause,
                                    contentDescription = "暂停录音",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp),
                                )
                                else -> Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = "播放录音",
                                    tint = teamColor,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = clip.driverCode,
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = TextPrimary,
                                fontWeight = FontWeight.Black,
                            ),
                        )
                        Text(
                            text = "${clip.driverChineseName} · #${clip.driverNumber}",
                            style = MaterialTheme.typography.labelMedium.copy(color = TextSecondary),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = clip.teamChineseName,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = teamColor,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            maxLines = 1,
                        )
                        Text(
                            text = "UTC ${clip.timestampLabel}",
                            style = TelemetryTextStyle.copy(color = TextTertiary, fontSize = 10.sp),
                            maxLines = 1,
                        )
                    }
                }

                if (isPlaying) {
                    RadioEqualizerBars(color = teamColor)
                    Spacer(modifier = Modifier.width(4.dp))
                }

                IconButton(
                    onClick = onOpenBrowser,
                    modifier = Modifier.testTag("radio_open_browser_${clip.id}"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = "在浏览器打开 MP3",
                        tint = TextTertiary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            AnimatedVisibility(visible = isActive && playerState != null) {
                val ps = playerState ?: return@AnimatedVisibility
                Column(modifier = Modifier.padding(top = 8.dp, start = 14.dp, end = 8.dp)) {
                    if (ps.status == RadioPlaybackStatus.ERROR && ps.errorMessage != null) {
                        Text(
                            text = ps.errorMessage,
                            style = MaterialTheme.typography.labelSmall.copy(color = RacingRed),
                        )
                    } else if (ps.durationMs > 0) {
                        Slider(
                            value = ps.positionMs.toFloat().coerceIn(0f, ps.durationMs.toFloat()),
                            onValueChange = { onSeek(it.toInt()) },
                            valueRange = 0f..ps.durationMs.toFloat(),
                            colors = SliderDefaults.colors(
                                thumbColor = teamColor,
                                activeTrackColor = teamColor,
                                inactiveTrackColor = SurfaceElevated,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = formatMs(ps.positionMs),
                                style = TelemetryTextStyle.copy(color = TextSecondary, fontSize = 10.sp),
                            )
                            Text(
                                text = formatMs(ps.durationMs),
                                style = TelemetryTextStyle.copy(color = TextTertiary, fontSize = 10.sp),
                            )
                        }
                    } else if (ps.status == RadioPlaybackStatus.BUFFERING) {
                        Text(
                            text = "正在缓冲来自 formula1.com 的原始音频…",
                            style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ClassicRadioQuotesTab() {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item(key = "quotes_intro") {
            Text(
                text = "收录 2006–2026 年间最具代表性的 F1 车手与工程师经典电台原话（中文翻译 + 英文原文）。",
                style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary),
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
            )
        }
        items(F1ClassicRadioArchive.quotes, key = { it.id }) { quote ->
            ClassicQuoteCard(quote = quote)
        }
        item(key = "quotes_footer") {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ClassicQuoteCard(quote: ClassicRadioQuote) {
    val teamColor = resolveTeamColor(quote.constructorId)
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SurfaceCarbon,
        border = BorderStroke(1.dp, teamColor.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("classic_radio_${quote.id}"),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(teamColor.copy(alpha = 0.12f), SurfaceCarbon),
                    ),
                )
                .padding(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = teamColor.copy(alpha = 0.22f),
                ) {
                    Text(
                        text = "${quote.driverCode} · ${quote.driverChineseName}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                        ),
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                    )
                }
                Text(
                    text = "${quote.season} ${quote.raceName}",
                    style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = ChampionshipGold.copy(alpha = 0.16f),
                ) {
                    Text(
                        text = quote.tag,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = ChampionshipGold,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            }

            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Rounded.FormatQuote,
                    contentDescription = null,
                    tint = teamColor,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = quote.chineseTranslation,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                    Text(
                        text = quote.englishQuote,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = teamColor.copy(alpha = 0.9f),
                            fontStyle = FontStyle.Italic,
                        ),
                    )
                }
            }

            Text(
                text = quote.contextNote,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = TextSecondary,
                    lineHeight = 18.sp,
                ),
            )
        }
    }
}

@Composable
private fun RadioEqualizerBars(color: Color) {
    val infinite = rememberInfiniteTransition(label = "eq")
    val bar1 by infinite.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(340, easing = LinearEasing), RepeatMode.Reverse),
        label = "b1",
    )
    val bar2 by infinite.animateFloat(
        initialValue = 0.9f,
        targetValue = 0.2f,
        animationSpec = infiniteRepeatable(tween(260, easing = LinearEasing), RepeatMode.Reverse),
        label = "b2",
    )
    val bar3 by infinite.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(tween(410, easing = LinearEasing), RepeatMode.Reverse),
        label = "b3",
    )
    Row(
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        modifier = Modifier.height(18.dp),
    ) {
        listOf(bar1, bar2, bar3).forEach { fraction ->
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height((18f * fraction).dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(color),
            )
        }
    }
}

private fun formatMs(ms: Int): String {
    val totalSec = (ms / 1000).coerceAtLeast(0)
    val min = totalSec / 60
    val sec = totalSec % 60
    return String.format(Locale.US, "%d:%02d", min, sec)
}
