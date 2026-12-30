package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CalendarRound
import com.example.data.model.CircuitProfile
import com.example.ui.components.LocalArtworkBackdrop
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatTile
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RacingRed
import com.example.ui.theme.StatusDrsCyan
import com.example.ui.theme.StatusSafetyCar
import com.example.ui.theme.SurfaceCarbon
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TelemetryTextStyle
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CircuitDetailScreen(
    round: CalendarRound,
    circuit: CircuitProfile,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = if (round.isSprintWeekend) StatusSafetyCar else RacingRed

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(bottom = 36.dp),
    ) {
        item(key = "hero") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(270.dp),
            ) {
                LocalArtworkBackdrop(
                    resId = R.drawable.img_hero_pitwall,
                    contentDescription = "Circuit header backdrop",
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(accent.copy(alpha = 0.24f), ObsidianBg.copy(alpha = 0.12f)),
                            ),
                        ),
                )

                Text(
                    text = "R${round.round.toString().padStart(2, '0')}",
                    style = TelemetryTextStyle.copy(
                        fontSize = 110.sp,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                    ),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 10.dp, bottom = 10.dp)
                        .alpha(0.2f),
                )

                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .testTag("circuit_detail_back_button"),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = ObsidianBg.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, BorderHairline),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(36.dp),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "返回赛程",
                                tint = TextPrimary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = accent,
                        ) {
                            Text(
                                text = "2027 · ROUND ${round.round}",
                                style = TelemetryTextStyle.copy(
                                    color = ObsidianBg,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                        if (round.isSprintWeekend) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = StatusSafetyCar.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, StatusSafetyCar.copy(alpha = 0.55f)),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                ) {
                                    Icon(Icons.Rounded.Bolt, contentDescription = null, tint = StatusSafetyCar, modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = "冲刺赛周末",
                                        style = MaterialTheme.typography.labelSmall.copy(color = StatusSafetyCar, fontWeight = FontWeight.Bold),
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = round.raceNameChinese,
                        style = MaterialTheme.typography.displayMedium.copy(color = TextPrimary, fontSize = 30.sp),
                    )
                    Text(
                        text = "${circuit.chineseName} · ${circuit.locationChinese}",
                        style = MaterialTheme.typography.bodyLarge.copy(color = TextSecondary),
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${round.dateRangeLabel} · ${circuit.circuitType}",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextTertiary),
                    )
                }
            }
        }

        // Complete Weekend Timetable (Beijing Time)
        item(key = "timetable") {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                SectionHeader(
                    title = "周末时间表",
                    icon = Icons.Rounded.Schedule,
                    trailingText = "北京时间 UTC+8",
                )
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceCarbon,
                    border = BorderStroke(1.dp, BorderHairline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        round.sessions.forEachIndexed { idx, session ->
                            val rowAccent = when {
                                session.isRace -> RacingRed
                                session.isSprint -> StatusSafetyCar
                                else -> TextPrimary
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (session.isRace || session.isSprint) rowAccent.copy(alpha = 0.16f) else SurfaceElevated,
                                ) {
                                    Text(
                                        text = session.dateLabel,
                                        style = TelemetryTextStyle.copy(
                                            color = if (session.isRace || session.isSprint) rowAccent else TextSecondary,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                        ),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = session.name,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = rowAccent,
                                        fontWeight = if (session.isRace) FontWeight.Bold else FontWeight.SemiBold,
                                    ),
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = session.beijingTime,
                                    style = TelemetryTextStyle.copy(
                                        color = if (session.isRace) RacingRed else TextPrimary,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                )
                            }
                            if (idx < round.sessions.lastIndex) {
                                HorizontalDivider(color = BorderHairline.copy(alpha = 0.45f))
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "* 标记代表该时段为次日凌晨北京时间（赛程时间以FIA最终公布为准）。",
                            style = MaterialTheme.typography.labelSmall.copy(color = TextTertiary),
                        )
                    }
                }
            }
        }

        // Circuit Technical Specs 2x3 Grid
        item(key = "specs") {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                SectionHeader(title = "赛道技术参数", icon = Icons.Rounded.Map)
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile("单圈长度", "${circuit.lengthKm} km", StatusDrsCyan, "LAP LENGTH", Modifier.weight(1f))
                    StatTile("正赛圈数", "${circuit.laps}", TextPrimary, "RACE LAPS", Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile("弯角数量", "${circuit.corners}", TextPrimary, "CORNERS", Modifier.weight(1f))
                    StatTile("总比赛里程", "${circuit.raceDistanceKm} km", TextSecondary, "DISTANCE", Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ChampionshipGold.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    ) {
                        Icon(Icons.Rounded.Timer, contentDescription = null, tint = ChampionshipGold, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("官方正赛单圈纪录", style = MaterialTheme.typography.labelSmall.copy(color = TextTertiary))
                            Text(
                                text = circuit.lapRecordHolder,
                                style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
                            )
                        }
                        Text(
                            text = circuit.lapRecord,
                            style = TelemetryTextStyle.copy(
                                color = ChampionshipGold,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                    }
                }
            }
        }

        // Circuit Introduction & Tags
        item(key = "intro") {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                SectionHeader(title = "赛道介绍与特性", icon = Icons.Rounded.MenuBook, trailingText = "首办 ${circuit.firstGpYear}")
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceCarbon,
                    border = BorderStroke(1.dp, BorderHairline.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            circuit.tags.forEach { tag ->
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = accent.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
                                ) {
                                    Text(
                                        text = tag,
                                        style = MaterialTheme.typography.labelSmall.copy(color = TextPrimary, fontWeight = FontWeight.SemiBold),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = circuit.introChinese,
                            style = MaterialTheme.typography.bodyLarge.copy(color = TextSecondary, lineHeight = 24.sp),
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "历史沿革",
                            style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary),
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = circuit.historyChinese,
                            style = MaterialTheme.typography.bodyLarge.copy(color = TextSecondary, lineHeight = 24.sp),
                        )
                    }
                }
            }
        }

        if (circuit.milestones.isNotEmpty()) {
            item(key = "milestones") {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                    SectionHeader(title = "赛道历史传奇时刻", icon = Icons.Rounded.History)
                    Spacer(modifier = Modifier.height(10.dp))
                    TimelineCard(milestones = circuit.milestones, accent = accent)
                }
            }
        }
    }
}
