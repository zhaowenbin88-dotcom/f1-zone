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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Schedule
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.F1Calendar2027Archive
import com.example.data.local.F1CircuitArchive
import com.example.data.model.CalendarRound
import com.example.ui.components.F1ZoneWordmark
import com.example.ui.components.SegmentedPillToggle
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RacingRed
import com.example.ui.theme.SectorGreen
import com.example.ui.theme.StatusDrsCyan
import com.example.ui.theme.StatusSafetyCar
import com.example.ui.theme.SurfaceCarbon
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TelemetryTextStyle
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary

@Composable
fun ScheduleScreen(
    onRoundClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var filterIndex by remember { mutableIntStateOf(0) }
    val allRounds = F1Calendar2027Archive.rounds
    val displayedRounds = remember(filterIndex) {
        when (filterIndex) {
            1 -> allRounds.filter { it.isSprintWeekend }
            2 -> allRounds.filter { it.highlightTag != null }
            else -> allRounds
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(key = "header") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                F1ZoneWordmark(compact = true)
                Column {
                    Text(
                        text = "${F1Calendar2027Archive.SEASON_YEAR} FIA WORLD CHAMPIONSHIP",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = RacingRed,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "2027 赛季赛程与时间表",
                        style = MaterialTheme.typography.displayMedium.copy(color = TextPrimary),
                    )
                }
            }
        }

        item(key = "season_summary") {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SurfaceCarbon,
                border = BorderStroke(1.dp, BorderHairline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            Brush.horizontalGradient(
                                listOf(RacingRed.copy(alpha = 0.16f), SurfaceCarbon),
                            ),
                        )
                        .padding(14.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            CalendarSummaryStat("大奖赛", "24 站", TextPrimary)
                            CalendarSummaryStat("冲刺周末", "10 站", StatusSafetyCar)
                            CalendarSummaryStat("重磅回归", "葡萄牙 · 土耳其", SectorGreen)
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SurfaceElevated.copy(alpha = 0.85f),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                            ) {
                                Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = StatusDrsCyan, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = F1Calendar2027Archive.PRE_SEASON_TESTING,
                                    style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }

        item(key = "filter") {
            SegmentedPillToggle(
                options = listOf("全部 24 站", "冲刺周末 (10)", "焦点与回归"),
                selectedIndex = filterIndex,
                onSelect = { filterIndex = it },
                modifier = Modifier.testTag("schedule_filter_toggle"),
            )
        }

        items(displayedRounds, key = { "round_${it.round}" }) { round ->
            ScheduleRoundCard(
                round = round,
                onClick = { onRoundClick(round.round) },
            )
        }

        item(key = "footnote") {
            Text(
                text = "注：所有时间均为北京时间 (UTC+8)，标注 * 号为次日凌晨开跑。点击任意分站查看完整周末时间表及赛道历史档案。",
                style = MaterialTheme.typography.labelSmall.copy(color = TextTertiary),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
            )
        }
    }
}

@Composable
private fun CalendarSummaryStat(label: String, value: String, color: Color) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall.copy(color = TextTertiary))
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                color = color,
                fontWeight = FontWeight.Bold,
            ),
        )
    }
}

@Composable
private fun ScheduleRoundCard(
    round: CalendarRound,
    onClick: () -> Unit,
) {
    val circuit = remember(round.circuitId) { F1CircuitArchive.findCircuit(round.circuitId) }
    val accent = when {
        round.highlightTag == "重磅回归" -> SectorGreen
        round.highlightTag == "主场站" -> RacingRed
        round.isSprintWeekend -> StatusSafetyCar
        else -> StatusDrsCyan
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SurfaceCarbon,
        border = BorderStroke(
            width = 1.dp,
            color = if (round.highlightTag == "主场站") RacingRed.copy(alpha = 0.55f) else BorderHairline.copy(alpha = 0.75f),
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("schedule_round_${round.round}"),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 13.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .width(46.dp)
                    .height(52.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.14f)),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "R${round.round.toString().padStart(2, '0')}",
                        style = TelemetryTextStyle.copy(
                            color = accent,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                    Text(
                        text = round.dateRangeLabel.substringBefore("日").take(4),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextSecondary,
                            fontSize = 9.sp,
                        ),
                        maxLines = 1,
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = round.raceNameChinese,
                        style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (round.isSprintWeekend) {
                        RoundBadgePill(label = "SPRINT", color = StatusSafetyCar, showBolt = true)
                    }
                    round.highlightTag?.let { tag ->
                        val tagColor = when (tag) {
                            "主场站" -> RacingRed
                            "重磅回归" -> SectorGreen
                            "马德里站" -> StatusDrsCyan
                            else -> ChampionshipGold
                        }
                        RoundBadgePill(label = tag, color = tagColor)
                    }
                }
                Spacer(modifier = Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = TextTertiary, modifier = Modifier.size(13.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "${circuit.chineseName} · ${round.dateRangeLabel}",
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary, fontSize = 12.sp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.height(5.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Schedule, contentDescription = null, tint = RacingRed, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "正赛 ${round.raceBeijingTime}",
                            style = TelemetryTextStyle.copy(color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold),
                        )
                    }
                    Text(
                        text = "${circuit.lengthKm}km · ${circuit.laps}圈",
                        style = TelemetryTextStyle.copy(color = TextTertiary, fontSize = 11.sp),
                    )
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = "查看赛道详情与时间表",
                tint = TextTertiary,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun RoundBadgePill(
    label: String,
    color: Color,
    showBolt: Boolean = false,
) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = color.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.45f)),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
        ) {
            if (showBolt) {
                Icon(Icons.Rounded.Bolt, contentDescription = null, tint = color, modifier = Modifier.size(10.dp))
                Spacer(modifier = Modifier.width(1.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = color,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}
