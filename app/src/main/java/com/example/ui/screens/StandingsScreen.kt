package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ConstructorStanding
import com.example.data.model.DriverStanding
import com.example.data.model.SeasonRaceSummary
import com.example.data.model.StandingsSnapshot
import com.example.data.model.UiState
import com.example.ui.components.F1ZoneWordmark
import com.example.ui.components.LoadingPitwallState
import com.example.ui.components.SegmentedPillToggle
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PodiumBronze
import com.example.ui.theme.PodiumSilver
import com.example.ui.theme.RacingRed
import com.example.ui.theme.StatusDrsCyan
import com.example.ui.theme.SurfaceCarbon
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TelemetryTextStyle
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.theme.resolveTeamColor

@Composable
fun StandingsScreen(
    availableSeasons: List<String>,
    selectedSeason: String,
    state: UiState<StandingsSnapshot>,
    racesState: UiState<List<SeasonRaceSummary>>,
    isRefreshing: Boolean,
    onSelectSeason: (String) -> Unit,
    onRefresh: () -> Unit,
    onDriverClick: (String) -> Unit,
    onTeamClick: (String) -> Unit,
    onRaceClick: (String, Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showYearMenu by remember { mutableStateOf(false) }

    val quickDecadeYears = remember(availableSeasons) {
        availableSeasons.take(12) + listOf("2010", "2007", "2004", "2000", "1994", "1990", "1988", "1976", "1965", "1950")
    }.distinct()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(key = "header") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    F1ZoneWordmark(compact = true)
                    Spacer(modifier = Modifier.weight(1f))
                    Box {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = SurfaceElevated,
                            border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .height(48.dp)
                                .clickable { showYearMenu = true }
                                .testTag("season_dropdown_button"),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 14.dp),
                            ) {
                                Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = ChampionshipGold, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "$selectedSeason 赛季",
                                    style = TelemetryTextStyle.copy(
                                        color = ChampionshipGold,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                )
                            }
                        }
                        DropdownMenu(
                            expanded = showYearMenu,
                            onDismissRequest = { showYearMenu = false },
                            containerColor = SurfaceElevated,
                            modifier = Modifier.height(340.dp),
                        ) {
                            availableSeasons.forEach { year ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "$year 赛季",
                                            style = TelemetryTextStyle.copy(
                                                color = if (year == selectedSeason) ChampionshipGold else TextPrimary,
                                                fontWeight = if (year == selectedSeason) FontWeight.Bold else FontWeight.Normal,
                                            ),
                                        )
                                    },
                                    onClick = {
                                        showYearMenu = false
                                        onSelectSeason(year)
                                    },
                                )
                            }
                        }
                    }
                    IconButton(
                        onClick = onRefresh,
                        modifier = Modifier.testTag("refresh_standings_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "刷新积分榜",
                            tint = if (isRefreshing) RacingRed else TextPrimary,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }

                Column {
                    Text(
                        text = "$selectedSeason · 1950–2026 历史数据全收录",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = RacingRed,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "积分榜与各站成绩",
                        style = MaterialTheme.typography.displayMedium.copy(color = TextPrimary),
                    )
                }
            }
        }

        // Quick horizontal year chips
        item(key = "quick_years") {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp),
            ) {
                items(quickDecadeYears, key = { "yr_$it" }) { year ->
                    val selected = year == selectedSeason
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (selected) RacingRed.copy(alpha = 0.22f) else SurfaceCarbon,
                        border = BorderStroke(1.dp, if (selected) RacingRed else BorderHairline),
                        modifier = Modifier
                            .height(48.dp)
                            .clickable { onSelectSeason(year) }
                            .testTag("season_chip_$year"),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 14.dp),
                        ) {
                            Text(
                                text = year,
                                style = TelemetryTextStyle.copy(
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
        }

        item(key = "toggle") {
            SegmentedPillToggle(
                options = listOf("车手榜", "车队榜", "各站成绩"),
                selectedIndex = selectedTab,
                onSelect = { selectedTab = it },
                modifier = Modifier.testTag("standings_tab_toggle"),
            )
        }

        when (selectedTab) {
            0, 1 -> {
                when (state) {
                    UiState.Loading -> {
                        item(key = "loading_st") {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(220.dp),
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    CircularProgressIndicator(color = RacingRed, strokeWidth = 3.dp)
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text("正在拉取 $selectedSeason 赛季积分榜…", color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                    is UiState.Error -> {
                        item(key = "error_st") {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 36.dp),
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(state.message, color = TextSecondary)
                                    Spacer(modifier = Modifier.height(10.dp))
                                    TextButton(onClick = onRefresh) {
                                        Text("重试", color = RacingRed)
                                    }
                                }
                            }
                        }
                    }
                    is UiState.Success -> {
                        val snapshot = state.data
                        val leaderDriverPts = snapshot.drivers.firstOrNull()?.points?.coerceAtLeast(1.0) ?: 1.0
                        val leaderTeamPts = snapshot.constructors.firstOrNull()?.points?.coerceAtLeast(1.0) ?: 1.0

                        if (selectedTab == 0) {
                            if (snapshot.drivers.size >= 3) {
                                item(key = "podium_drivers") {
                                    DriverPodiumCard(
                                        topThree = snapshot.drivers.take(3),
                                        onDriverClick = onDriverClick,
                                    )
                                }
                            }
                            items(snapshot.drivers, key = { "driver_${selectedSeason}_${it.driverId}_${it.position}" }) { item ->
                                DriverStandingRow(
                                    standing = item,
                                    maxPoints = leaderDriverPts,
                                    onClick = { onDriverClick(item.driverId) },
                                )
                            }
                        } else {
                            if ((selectedSeason.toIntOrNull() ?: 2026) < 1958) {
                                item(key = "no_wcc_note") {
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = SurfaceCarbon,
                                        border = BorderStroke(1.dp, BorderHairline),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Text(
                                            text = "F1 世界车队总冠军奖杯自 1958 赛季正式设立，$selectedSeason 赛季暂无车队积分榜。请切换至「车手榜」或「各站成绩」查看历史数据。",
                                            style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
                                            modifier = Modifier.padding(16.dp),
                                        )
                                    }
                                }
                            } else if (snapshot.constructors.isEmpty()) {
                                item(key = "empty_wcc") {
                                    Text(
                                        text = "暂无 $selectedSeason 赛季车队积分数据。",
                                        color = TextSecondary,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 32.dp),
                                    )
                                }
                            } else {
                                items(snapshot.constructors, key = { "constructor_${selectedSeason}_${it.constructorId}_${it.position}" }) { item ->
                                    ConstructorStandingRow(
                                        standing = item,
                                        maxPoints = leaderTeamPts,
                                        onClick = { onTeamClick(item.constructorId) },
                                    )
                                }
                            }
                        }

                        item(key = "footer") {
                            Text(
                                text = "数据源：${snapshot.source.label} · 同步于 ${snapshot.lastUpdatedLabel}",
                                style = MaterialTheme.typography.labelSmall.copy(color = TextTertiary),
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp),
                            )
                        }
                    }
                }
            }
            else -> {
                // 各站成绩 (1950–2026 Round-by-Round)
                when (racesState) {
                    UiState.Loading -> {
                        item(key = "loading_races") {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(220.dp),
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    CircularProgressIndicator(color = RacingRed, strokeWidth = 3.dp)
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text("正在拉取 $selectedSeason 赛季每一站分站列表…", color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                    is UiState.Error -> {
                        item(key = "error_races") {
                            Text(
                                text = racesState.message,
                                color = TextSecondary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 32.dp),
                            )
                        }
                    }
                    is UiState.Success -> {
                        val races = racesState.data
                        if (races.isEmpty()) {
                            item(key = "empty_races") {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = SurfaceCarbon,
                                    border = BorderStroke(1.dp, BorderHairline),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.padding(20.dp),
                                    ) {
                                        Text(
                                            text = "当前网络无法读取 $selectedSeason 赛季分站接口，请点击右上角刷新重试。",
                                            style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
                                            textAlign = TextAlign.Center,
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        TextButton(onClick = onRefresh) {
                                            Text("重新拉取", color = RacingRed)
                                        }
                                    }
                                }
                            }
                        } else {
                            items(races, key = { "race_${it.season}_${it.round}" }) { race ->
                                SeasonRaceRow(
                                    race = race,
                                    onClick = { onRaceClick(race.season, race.round) },
                                )
                            }
                            item(key = "races_footer") {
                                Text(
                                    text = "共 ${races.size} 站大奖赛 · 数据源自 Jolpica 官方历史库 · 点击查看完整完赛排名",
                                    style = MaterialTheme.typography.labelSmall.copy(color = TextTertiary),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 8.dp),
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
private fun SeasonRaceRow(
    race: SeasonRaceSummary,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SurfaceCarbon,
        border = BorderStroke(1.dp, BorderHairline.copy(alpha = 0.72f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("season_race_${race.season}_${race.round}"),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .width(44.dp)
                    .height(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(StatusDrsCyan.copy(alpha = 0.14f)),
            ) {
                Text(
                    text = "R${race.round.toString().padStart(2, '0')}",
                    style = TelemetryTextStyle.copy(
                        color = StatusDrsCyan,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = race.raceName,
                    style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${race.circuitName} · ${race.dateLabel}",
                    style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = Icons.Rounded.Flag,
                contentDescription = null,
                tint = TextTertiary,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = "查看本站完整成绩",
                tint = TextTertiary,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun DriverPodiumCard(
    topThree: List<DriverStanding>,
    onDriverClick: (String) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SurfaceCarbon,
        border = BorderStroke(1.dp, BorderHairline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        listOf(
                            RacingRed.copy(alpha = 0.14f),
                            SurfaceCarbon,
                        ),
                    ),
                )
                .padding(14.dp),
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = ChampionshipGold, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "总冠军争夺前三甲",
                        style = MaterialTheme.typography.labelLarge.copy(color = TextPrimary),
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Bottom,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    PodiumSlot(standing = topThree[1], medalColor = PodiumSilver, tall = false, onClick = { onDriverClick(topThree[1].driverId) }, modifier = Modifier.weight(1f))
                    PodiumSlot(standing = topThree[0], medalColor = ChampionshipGold, tall = true, onClick = { onDriverClick(topThree[0].driverId) }, modifier = Modifier.weight(1.08f))
                    PodiumSlot(standing = topThree[2], medalColor = PodiumBronze, tall = false, onClick = { onDriverClick(topThree[2].driverId) }, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun PodiumSlot(
    standing: DriverStanding,
    medalColor: Color,
    tall: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val teamColor = resolveTeamColor(standing.constructorId)
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SurfaceElevated,
        border = BorderStroke(1.dp, if (tall) medalColor.copy(alpha = 0.55f) else BorderHairline),
        modifier = modifier
            .height(if (tall) 128.dp else 112.dp)
            .clickable(onClick = onClick)
            .testTag("podium_driver_${standing.code.lowercase()}"),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
        ) {
            Text(
                text = "P${standing.position}",
                style = TelemetryTextStyle.copy(
                    color = medalColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .width(24.dp)
                        .height(3.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(teamColor),
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = standing.code,
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                    ),
                )
                Text(
                    text = standing.chineseName.substringAfter("·").substringAfterLast(" "),
                    style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = "${formatPoints(standing.points)} 分",
                style = TelemetryTextStyle.copy(
                    color = TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
        }
    }
}

@Composable
private fun DriverStandingRow(
    standing: DriverStanding,
    maxPoints: Double,
    onClick: () -> Unit,
) {
    val teamColor = resolveTeamColor(standing.constructorId)
    val ratio = (standing.points / maxPoints).toFloat().coerceIn(0f, 1f)
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SurfaceCarbon,
        border = BorderStroke(1.dp, BorderHairline.copy(alpha = 0.65f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("driver_standing_${standing.driverId}"),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
        ) {
            Text(
                text = standing.position.toString(),
                style = TelemetryTextStyle.copy(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = when (standing.position) {
                        1 -> ChampionshipGold
                        2 -> PodiumSilver
                        3 -> PodiumBronze
                        else -> TextSecondary
                    },
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.width(28.dp),
            )
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(38.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(teamColor),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = standing.chineseName,
                        style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (standing.driverNumber != "-") {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "#${standing.driverNumber}",
                            style = TelemetryTextStyle.copy(color = TextTertiary, fontSize = 11.sp),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${standing.constructorChineseName} · ${standing.wins} 胜",
                    style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary),
                    maxLines = 1,
                )
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { ratio },
                    color = teamColor,
                    trackColor = SurfaceElevated,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .clip(RoundedCornerShape(999.dp)),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = formatPoints(standing.points),
                    style = TelemetryTextStyle.copy(
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                    ),
                )
                Text(
                    text = "PTS",
                    style = MaterialTheme.typography.labelSmall.copy(color = TextTertiary, fontSize = 9.sp),
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = "查看车手档案",
                tint = TextTertiary,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun ConstructorStandingRow(
    standing: ConstructorStanding,
    maxPoints: Double,
    onClick: () -> Unit,
) {
    val teamColor = resolveTeamColor(standing.constructorId)
    val ratio = (standing.points / maxPoints).toFloat().coerceIn(0f, 1f)
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SurfaceCarbon,
        border = BorderStroke(1.dp, BorderHairline.copy(alpha = 0.75f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("constructor_standing_${standing.constructorId}"),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
        ) {
            Text(
                text = standing.position.toString(),
                style = TelemetryTextStyle.copy(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = when (standing.position) {
                        1 -> ChampionshipGold
                        2 -> PodiumSilver
                        3 -> PodiumBronze
                        else -> TextSecondary
                    },
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.width(28.dp),
            )
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height(44.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(teamColor),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = standing.chineseName,
                    style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${standing.name} · ${standing.wins} 场分站胜利",
                    style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary, fontSize = 12.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(7.dp))
                LinearProgressIndicator(
                    progress = { ratio },
                    color = teamColor,
                    trackColor = SurfaceElevated,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(999.dp)),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = formatPoints(standing.points),
                    style = TelemetryTextStyle.copy(
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                    ),
                )
                Text(
                    text = "积分",
                    style = MaterialTheme.typography.labelSmall.copy(color = TextTertiary, fontSize = 10.sp),
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = "查看车队历史档案",
                tint = TextTertiary,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

private fun formatPoints(points: Double): String =
    if (points % 1.0 == 0.0) points.toInt().toString() else String.format(java.util.Locale.US, "%.1f", points)
