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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.RaceResultDetail
import com.example.data.model.RaceResultRow
import com.example.data.model.UiState
import com.example.ui.components.LoadingPitwallState
import com.example.ui.components.LocalArtworkBackdrop
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PodiumBronze
import com.example.ui.theme.PodiumSilver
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

@Composable
fun RaceResultDetailScreen(
    state: UiState<RaceResultDetail>,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onDriverClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    when (state) {
        UiState.Loading -> LoadingPitwallState("正在拉取本站完整完赛成绩…")
        is UiState.Error -> {
            Box(
                contentAlignment = Alignment.Center,
                modifier = modifier
                    .fillMaxSize()
                    .background(ObsidianBg),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "返回", tint = TextPrimary)
                    }
                    Text(state.message, color = TextSecondary, textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 24.dp))
                    Spacer(modifier = Modifier.height(10.dp))
                    TextButton(onClick = onRetry) {
                        Text("重新加载", color = RacingRed)
                    }
                }
            }
        }
        is UiState.Success -> {
            val detail = state.data
            val winner = detail.results.firstOrNull()

            LazyColumn(
                modifier = modifier
                    .fillMaxSize()
                    .background(ObsidianBg),
                contentPadding = PaddingValues(bottom = 32.dp),
            ) {
                item(key = "hero") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(225.dp),
                    ) {
                        LocalArtworkBackdrop(
                            resId = R.drawable.img_hero_pitwall,
                            contentDescription = "Grand Prix result backdrop",
                            modifier = Modifier.fillMaxSize(),
                        )

                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(8.dp)
                                .testTag("race_result_back_button"),
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = ObsidianBg.copy(alpha = 0.65f),
                                border = BorderStroke(1.dp, BorderHairline),
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(36.dp)) {
                                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "返回积分榜", tint = TextPrimary, modifier = Modifier.size(20.dp))
                                }
                            }
                        }

                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(horizontal = 20.dp, vertical = 18.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = RacingRed,
                            ) {
                                Text(
                                    text = "${detail.season} · ROUND ${detail.round} · ${detail.dateLabel}",
                                    style = TelemetryTextStyle.copy(
                                        color = TextPrimary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = detail.raceName,
                                style = MaterialTheme.typography.displayMedium.copy(color = TextPrimary, fontSize = 28.sp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${detail.circuitName} · ${detail.countryName}",
                                style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                if (winner != null) {
                    item(key = "winner") {
                        val teamColor = resolveTeamColor(winner.constructorId)
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = SurfaceCarbon,
                            border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                                .clickable { onDriverClick(winner.driverId) },
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(Brush.horizontalGradient(listOf(ChampionshipGold.copy(alpha = 0.14f), SurfaceCarbon)))
                                    .padding(14.dp),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = ChampionshipGold, modifier = Modifier.size(28.dp))
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("本站分站冠军", style = MaterialTheme.typography.labelSmall.copy(color = ChampionshipGold))
                                        Text(
                                            text = winner.chineseName,
                                            style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary),
                                        )
                                        Text(
                                            text = "${winner.teamChineseName} · ${winner.laps} 圈 · ${winner.timeOrStatus}",
                                            style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary),
                                            maxLines = 1,
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .width(4.dp)
                                            .height(40.dp)
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(teamColor),
                                    )
                                }
                            }
                        }
                    }
                }

                item(key = "table_header") {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 4.dp),
                    ) {
                        Text("名次", style = MaterialTheme.typography.labelSmall.copy(color = TextTertiary), modifier = Modifier.width(34.dp))
                        Text("车手 / 车队", style = MaterialTheme.typography.labelSmall.copy(color = TextTertiary), modifier = Modifier.weight(1f))
                        Text("发车", style = MaterialTheme.typography.labelSmall.copy(color = TextTertiary), textAlign = TextAlign.Center, modifier = Modifier.width(42.dp))
                        Text("成绩 / 积分", style = MaterialTheme.typography.labelSmall.copy(color = TextTertiary), textAlign = TextAlign.End, modifier = Modifier.width(86.dp))
                    }
                }

                items(detail.results, key = { "res_${it.driverId}_${it.positionText}" }) { row ->
                    ResultRowCard(
                        row = row,
                        onClick = { onDriverClick(row.driverId) },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    )
                }

                item(key = "footer") {
                    Text(
                        text = "数据源：${detail.source.label} · 共 ${detail.results.size} 位参赛车手 · 点击车手查看生涯档案",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextTertiary),
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ResultRowCard(
    row: RaceResultRow,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val teamColor = resolveTeamColor(row.constructorId)
    val delta = if (row.grid > 0 && row.position in 1..40) row.grid - row.position else 0

    Surface(
        shape = RoundedCornerShape(13.dp),
        color = SurfaceCarbon,
        border = BorderStroke(
            width = 1.dp,
            color = if (row.isFastestLap) SectorPurple.copy(alpha = 0.5f) else BorderHairline.copy(alpha = 0.65f),
        ),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("race_result_row_${row.driverId}"),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            Text(
                text = row.positionText,
                style = TelemetryTextStyle.copy(
                    color = when (row.position) {
                        1 -> ChampionshipGold
                        2 -> PodiumSilver
                        3 -> PodiumBronze
                        else -> TextSecondary
                    },
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.width(28.dp),
            )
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
                        text = row.chineseName,
                        style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary, fontSize = 14.sp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (row.isFastestLap) {
                        Spacer(modifier = Modifier.width(5.dp))
                        Icon(Icons.Rounded.Timer, contentDescription = "最快单圈", tint = SectorPurple, modifier = Modifier.size(14.dp))
                    }
                }
                Text(
                    text = row.teamChineseName,
                    style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.width(42.dp),
            ) {
                Text(
                    text = if (row.grid > 0) "P${row.grid}" else "PL",
                    style = TelemetryTextStyle.copy(color = TextSecondary, fontSize = 11.sp),
                )
                if (delta != 0) {
                    Text(
                        text = if (delta > 0) "↑$delta" else "↓${-delta}",
                        style = TelemetryTextStyle.copy(
                            color = if (delta > 0) SectorGreen else RacingRed,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                }
            }
            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier.width(86.dp),
            ) {
                Text(
                    text = row.timeOrStatus,
                    style = TelemetryTextStyle.copy(color = TextPrimary, fontSize = 11.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (row.points > 0) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = SurfaceElevated,
                    ) {
                        Text(
                            text = "+${if (row.points % 1.0 == 0.0) row.points.toInt() else row.points}分",
                            style = TelemetryTextStyle.copy(color = ChampionshipGold, fontSize = 10.sp, fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                        )
                    }
                }
            }
        }
    }
}
