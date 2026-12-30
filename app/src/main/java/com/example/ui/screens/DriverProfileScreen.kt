package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.DriverProfile
import com.example.data.model.TeamProfile
import com.example.data.model.TimelineMilestone
import com.example.ui.components.ChampionshipStarsBadge
import com.example.ui.components.LocalArtworkBackdrop
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatTile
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DriverProfileScreen(
    driver: DriverProfile,
    team: TeamProfile,
    onBack: () -> Unit,
    onOpenTeam: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val teamColor = resolveTeamColor(driver.constructorId)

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
                    .height(290.dp),
            ) {
                LocalArtworkBackdrop(
                    resId = R.drawable.img_driver_dossier_bg,
                    contentDescription = "Driver career dossier background",
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    teamColor.copy(alpha = 0.28f),
                                    ObsidianBg.copy(alpha = 0.1f),
                                ),
                            ),
                        ),
                )

                // Giant stylized racing number watermark
                Text(
                    text = driver.number,
                    style = TelemetryTextStyle.copy(
                        fontSize = 150.sp,
                        fontWeight = FontWeight.Bold,
                        color = teamColor,
                    ),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 12.dp, bottom = 4.dp)
                        .alpha(0.24f),
                )

                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .testTag("driver_profile_back_button"),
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
                                contentDescription = "返回",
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
                            color = teamColor,
                        ) {
                            Text(
                                text = "${driver.code} · #${driver.number}",
                                style = TelemetryTextStyle.copy(
                                    color = ObsidianBg,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                        if (driver.worldChampionships > 0) {
                            ChampionshipStarsBadge(
                                count = driver.worldChampionships,
                                label = "届世界冠军",
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = driver.chineseName,
                        style = MaterialTheme.typography.displayMedium.copy(
                            color = TextPrimary,
                            fontSize = 32.sp,
                        ),
                    )
                    Text(
                        text = driver.fullName,
                        style = MaterialTheme.typography.bodyLarge.copy(color = TextSecondary),
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${driver.nationality} · ${driver.birthInfo} · ${driver.debutYear} 首秀",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary),
                    )
                }
            }
        }

        // Current season snapshot bar if available from standings
        if (driver.seasonPosition != null && driver.seasonPoints != null) {
            item(key = "season_bar") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceCarbon,
                    border = BorderStroke(1.dp, teamColor.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 14.dp, horizontal = 12.dp),
                    ) {
                        SeasonSnapshotItem("本季排名", "P${driver.seasonPosition}", teamColor)
                        SeasonSnapshotItem("赛季积分", formatCareerPts(driver.seasonPoints), TextPrimary)
                        SeasonSnapshotItem("本季分站胜", "${driver.seasonWins ?: 0}", ChampionshipGold)
                    }
                }
            }
        }

        item(key = "champ_years") {
            if (driver.championshipYears.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ChampionshipGold.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = ChampionshipGold, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "世界冠军夺冠年份 (${driver.worldChampionships} 冠)",
                                style = MaterialTheme.typography.titleMedium.copy(color = ChampionshipGold),
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            driver.championshipYears.forEach { year ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = ChampionshipGold.copy(alpha = 0.16f),
                                ) {
                                    Text(
                                        text = year,
                                        style = TelemetryTextStyle.copy(
                                            color = ChampionshipGold,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                        ),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item(key = "stats_grid") {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                SectionHeader(title = "职业生涯数据", icon = Icons.Rounded.Speed, trailingText = "CAREER STATS")
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile(label = "分站冠军", value = "${driver.raceWins}", accent = ChampionshipGold, subtitle = "RACE WINS", modifier = Modifier.weight(1f))
                    StatTile(label = "登上领奖台", value = "${driver.podiums}", accent = TextPrimary, subtitle = "PODIUMS", modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile(label = "杆位次数", value = "${driver.polePositions}", accent = teamColor, subtitle = "POLE POSITIONS", modifier = Modifier.weight(1f))
                    StatTile(label = "全场最快圈", value = "${driver.fastestLaps}", accent = TextPrimary, subtitle = "FASTEST LAPS", modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile(label = "参赛场次", value = "${driver.grandsPrixEntered}", accent = TextSecondary, subtitle = "GRANDS PRIX", modifier = Modifier.weight(1f))
                    StatTile(label = "生涯总积分", value = formatCareerPts(driver.careerPoints), accent = TextPrimary, subtitle = "CAREER PTS", modifier = Modifier.weight(1f))
                }
            }
        }

        item(key = "bio") {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                SectionHeader(title = "个人简介与技术特点", icon = Icons.Rounded.Person)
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
                            driver.styleTags.forEach { tag ->
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = teamColor.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, teamColor.copy(alpha = 0.4f)),
                                ) {
                                    Text(
                                        text = tag,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = TextPrimary,
                                            fontWeight = FontWeight.SemiBold,
                                        ),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = driver.bioChinese,
                            style = MaterialTheme.typography.bodyLarge.copy(color = TextSecondary, lineHeight = 24.sp),
                        )
                    }
                }
            }
        }

        if (driver.milestones.isNotEmpty()) {
            item(key = "milestones") {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                    SectionHeader(title = "生涯高光时间线", icon = Icons.Rounded.History)
                    Spacer(modifier = Modifier.height(10.dp))
                    TimelineCard(milestones = driver.milestones, accent = teamColor)
                }
            }
        }

        item(key = "team_link") {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                SectionHeader(title = "所属车队与历史资料", icon = Icons.Rounded.AutoAwesome)
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = SurfaceCarbon,
                    border = BorderStroke(1.dp, teamColor.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenTeam(team.constructorId) }
                        .testTag("open_linked_team_${team.constructorId}"),
                ) {
                    Box(
                        modifier = Modifier.background(
                            Brush.horizontalGradient(
                                listOf(teamColor.copy(alpha = 0.2f), SurfaceCarbon),
                            ),
                        ),
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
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
                                        text = team.chineseName,
                                        style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary),
                                    )
                                    Text(
                                        text = "${team.baseLocation} · ${team.foundedYear} 年建队 · ${team.constructorChampionships} 次车队冠军",
                                        style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = "进入车队档案",
                                    tint = TextPrimary,
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = team.historyChinese,
                                style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "查看完整车队历史档案 →",
                                style = MaterialTheme.typography.labelLarge.copy(color = teamColor),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SeasonSnapshotItem(
    label: String,
    value: String,
    color: androidx.compose.ui.graphics.Color,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall.copy(color = TextTertiary))
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = TelemetryTextStyle.copy(
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = color,
            ),
        )
    }
}

@Composable
fun TimelineCard(
    milestones: List<TimelineMilestone>,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SurfaceCarbon,
        border = BorderStroke(1.dp, BorderHairline.copy(alpha = 0.7f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            milestones.forEachIndexed { idx, milestone ->
                Row(verticalAlignment = Alignment.Top) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.width(66.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = SurfaceElevated,
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                        ) {
                            Text(
                                text = milestone.year,
                                style = TelemetryTextStyle.copy(
                                    color = accent,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                maxLines = 1,
                            )
                        }
                        if (idx < milestones.lastIndex) {
                            Box(
                                modifier = Modifier
                                    .width(2.dp)
                                    .height(26.dp)
                                    .background(BorderHairline),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = milestone.title,
                            style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary),
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = milestone.detail,
                            style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
                        )
                    }
                }
            }
        }
    }
}

private fun formatCareerPts(pts: Double): String =
    if (pts % 1.0 == 0.0) pts.toInt().toString() else String.format(java.util.Locale.US, "%.1f", pts)
