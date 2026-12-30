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
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.F1ChampionBios
import com.example.data.local.F1ChampionsArchive
import com.example.data.model.ChampionLegendBio
import com.example.data.model.F1ChampionRecord
import com.example.ui.components.ChampionshipStarsBadge
import com.example.ui.components.F1ZoneWordmark
import com.example.ui.components.SectionHeader
import com.example.ui.components.SegmentedPillToggle
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SurfaceCarbon
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TelemetryTextStyle
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.theme.resolveTeamColor

private enum class EraFilter(val label: String, val range: IntRange) {
    ALL("全部", 1950..2026),
    ERA_2020S("2020s", 2020..2026),
    ERA_2010S("2010s", 2010..2019),
    ERA_2000S("2000s", 2000..2009),
    ERA_1990S("1990s", 1990..1999),
    ERA_1980S("1980s", 1980..1989),
    ERA_1970S("1970s", 1970..1979),
    ERA_CLASSIC("1950–69", 1950..1969),
}

@Composable
fun HistoryScreen(
    onChampionClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var viewTab by remember { mutableIntStateOf(0) }
    var eraIndex by remember { mutableIntStateOf(0) }
    val selectedEra = EraFilter.entries[eraIndex]

    val filteredSeasons = remember(selectedEra) {
        F1ChampionsArchive.allSeasons.filter { it.year in selectedEra.range }
    }
    val multiTimeLegends = remember { F1ChampionBios.multiTimeChampions }
    val allLegends = remember { F1ChampionBios.allLegendsSorted }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(key = "header") {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(horizontal = 16.dp),
            ) {
                F1ZoneWordmark(compact = true)
                Column {
                    Text(
                        text = "HALL OF CHAMPIONS · 1950–2026",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = ChampionshipGold,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "F1 历届世界冠军殿堂",
                        style = MaterialTheme.typography.displayMedium.copy(color = TextPrimary),
                    )
                    Text(
                        text = "77 载荣耀历程 · 36 位世界冠军传奇故事",
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
                    )
                }
            }
        }

        // Featured multi-time champions horizontal spotlight
        item(key = "legends_carousel") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "多冠王传奇榜",
                    icon = Icons.Rounded.MilitaryTech,
                    trailingText = "点击查看人物志",
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                ) {
                    items(multiTimeLegends, key = { "legend_${it.championId}" }) { legend ->
                        LegendSpotlightCard(
                            legend = legend,
                            onClick = { onChampionClick(legend.championId) },
                        )
                    }
                }
            }
        }

        item(key = "toggle") {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                SegmentedPillToggle(
                    options = listOf("历届冠军 (77年)", "冠军人物榜 (36人)"),
                    selectedIndex = viewTab,
                    onSelect = { viewTab = it },
                    modifier = Modifier.testTag("history_view_toggle"),
                )
            }
        }

        if (viewTab == 0) {
            item(key = "era_chips") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
                ) {
                    items(EraFilter.entries.size) { idx ->
                        val era = EraFilter.entries[idx]
                        val selected = idx == eraIndex
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (selected) ChampionshipGold.copy(alpha = 0.2f) else SurfaceCarbon,
                            border = BorderStroke(1.dp, if (selected) ChampionshipGold else BorderHairline),
                            modifier = Modifier
                                .height(48.dp)
                                .clickable { eraIndex = idx }
                                .testTag("history_era_${era.name.lowercase()}"),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 14.dp),
                            ) {
                                Text(
                                    text = era.label,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = if (selected) ChampionshipGold else TextSecondary,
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

            items(filteredSeasons, key = { "season_${it.year}" }) { record ->
                SeasonChampionCard(
                    record = record,
                    onClick = { onChampionClick(record.championId) },
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        } else {
            items(allLegends, key = { "bio_row_${it.championId}" }) { legend ->
                LegendDirectoryRow(
                    legend = legend,
                    onClick = { onChampionClick(legend.championId) },
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        }
    }
}

@Composable
private fun LegendSpotlightCard(
    legend: ChampionLegendBio,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SurfaceCarbon,
        border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.4f)),
        modifier = Modifier
            .width(168.dp)
            .clickable(onClick = onClick)
            .testTag("legend_spotlight_${legend.championId}"),
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        listOf(ChampionshipGold.copy(alpha = 0.14f), SurfaceCarbon),
                    ),
                )
                .padding(12.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "${legend.totalTitles}×",
                        style = TelemetryTextStyle.copy(
                            color = ChampionshipGold,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = ChampionshipGold,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Text(
                    text = legend.chineseName,
                    style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = legend.signatureTrait,
                    style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${legend.careerWins} 胜 · ${legend.careerPoles} 杆",
                    style = TelemetryTextStyle.copy(color = TextTertiary, fontSize = 10.sp),
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun SeasonChampionCard(
    record: F1ChampionRecord,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val teamColor = resolveTeamColor(record.constructorId)
    Surface(
        shape = RoundedCornerShape(15.dp),
        color = SurfaceCarbon,
        border = BorderStroke(1.dp, BorderHairline.copy(alpha = 0.72f)),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("champion_year_${record.year}"),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .width(56.dp)
                    .height(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(ChampionshipGold.copy(alpha = 0.12f)),
            ) {
                Text(
                    text = record.year.toString(),
                    style = TelemetryTextStyle.copy(
                        color = ChampionshipGold,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(44.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(teamColor),
            )

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = record.driverChineseName,
                        style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (record.titleNumber > 1) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = ChampionshipGold.copy(alpha = 0.18f),
                        ) {
                            Text(
                                text = "第${record.titleNumber}冠",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = ChampionshipGold,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${record.teamChineseName} · ${record.chassis} · ${record.wins}胜 / ${record.points}分",
                    style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = record.seasonNote,
                    style = MaterialTheme.typography.bodyMedium.copy(color = TextTertiary, fontSize = 12.sp),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = "查看冠军详细介绍",
                tint = TextTertiary,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun LegendDirectoryRow(
    legend: ChampionLegendBio,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(15.dp),
        color = SurfaceCarbon,
        border = BorderStroke(1.dp, BorderHairline.copy(alpha = 0.72f)),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("legend_row_${legend.championId}"),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(14.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SurfaceElevated),
            ) {
                Text(
                    text = "${legend.totalTitles}×",
                    style = TelemetryTextStyle.copy(
                        color = ChampionshipGold,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = legend.chineseName,
                        style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    ChampionshipStarsBadge(count = legend.totalTitles, label = "冠")
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${legend.nationality} · ${legend.eraLabel} · ${legend.careerWins} 胜 ${legend.careerPoles} 杆",
                    style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary),
                    maxLines = 1,
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = legend.titleYears.joinToString(" · "),
                    style = TelemetryTextStyle.copy(color = TextTertiary, fontSize = 10.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = "查看冠军详情",
                tint = TextTertiary,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}
