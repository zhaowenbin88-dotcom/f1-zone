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
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
fun TeamProfileScreen(
    team: TeamProfile,
    drivers: List<DriverProfile>,
    onBack: () -> Unit,
    onDriverClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val teamColor = resolveTeamColor(team.constructorId)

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
                    .height(275.dp),
            ) {
                LocalArtworkBackdrop(
                    resId = R.drawable.img_team_garage_bg,
                    contentDescription = "Team engineering garage background",
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    teamColor.copy(alpha = 0.25f),
                                    ObsidianBg.copy(alpha = 0.35f),
                                    ObsidianBg,
                                ),
                            ),
                        ),
                )

                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .testTag("team_profile_back_button"),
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
                        Box(
                            modifier = Modifier
                                .width(22.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(teamColor),
                        )
                        Text(
                            text = "EST. ${team.foundedYear} · ${team.nationality}",
                            style = TelemetryTextStyle.copy(
                                color = teamColor,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                        if (team.constructorChampionships > 0) {
                            ChampionshipStarsBadge(
                                count = team.constructorChampionships,
                                label = "次车队冠军",
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = team.chineseName,
                        style = MaterialTheme.typography.displayMedium.copy(
                            color = TextPrimary,
                            fontSize = 32.sp,
                        ),
                    )
                    Text(
                        text = team.fullLegalName,
                        style = MaterialTheme.typography.bodyLarge.copy(color = TextSecondary),
                    )
                }
            }
        }

        item(key = "stats_grid") {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile(
                        label = "车队总冠军",
                        value = "${team.constructorChampionships}",
                        accent = ChampionshipGold,
                        subtitle = "WCC TITLES",
                        modifier = Modifier.weight(1f),
                    )
                    StatTile(
                        label = "车手总冠军",
                        value = "${team.driverChampionships}",
                        accent = TextPrimary,
                        subtitle = "WDC TITLES",
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile(label = "队史分站胜", value = "${team.totalWins}", accent = teamColor, subtitle = "GRAND PRIX WINS", modifier = Modifier.weight(1f))
                    StatTile(label = "队史杆位", value = "${team.totalPoles}", accent = TextPrimary, subtitle = "POLE POSITIONS", modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile(label = "队史领奖台", value = "${team.totalPodiums}", accent = TextSecondary, subtitle = "PODIUMS", modifier = Modifier.weight(1f))
                    StatTile(label = "首秀赛季", value = "${team.debutYear}", accent = TextSecondary, subtitle = "DEBUT YEAR", modifier = Modifier.weight(1f))
                }
            }
        }

        if (team.constructorChampYears.isNotEmpty()) {
            item(key = "champ_years") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ChampionshipGold.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = ChampionshipGold, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "车队总冠军荣耀年份",
                                style = MaterialTheme.typography.titleMedium.copy(color = ChampionshipGold),
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            team.constructorChampYears.forEach { year ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = ChampionshipGold.copy(alpha = 0.16f),
                                ) {
                                    Text(
                                        text = year,
                                        style = TelemetryTextStyle.copy(
                                            color = ChampionshipGold,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                        ),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item(key = "specs") {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                SectionHeader(title = "车队技术与管理架构", icon = Icons.Rounded.Build)
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceCarbon,
                    border = BorderStroke(1.dp, BorderHairline.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        SpecRow("车队基地", team.baseLocation)
                        HorizontalDivider(color = BorderHairline.copy(alpha = 0.45f), modifier = Modifier.padding(vertical = 10.dp))
                        SpecRow("车队领队", team.teamPrincipal)
                        HorizontalDivider(color = BorderHairline.copy(alpha = 0.45f), modifier = Modifier.padding(vertical = 10.dp))
                        SpecRow("现役底盘", team.chassis)
                        HorizontalDivider(color = BorderHairline.copy(alpha = 0.45f), modifier = Modifier.padding(vertical = 10.dp))
                        SpecRow("动力单元", team.powerUnit)
                        if (team.iconicCars.isNotEmpty()) {
                            HorizontalDivider(color = BorderHairline.copy(alpha = 0.45f), modifier = Modifier.padding(vertical = 10.dp))
                            Text("传奇经典赛车", style = MaterialTheme.typography.labelSmall.copy(color = TextTertiary))
                            Spacer(modifier = Modifier.height(8.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                team.iconicCars.forEach { car ->
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = SurfaceElevated,
                                        border = BorderStroke(1.dp, teamColor.copy(alpha = 0.4f)),
                                    ) {
                                        Text(
                                            text = car,
                                            style = TelemetryTextStyle.copy(color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item(key = "history") {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                SectionHeader(title = "车队历史档案", icon = Icons.Rounded.MenuBook)
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceCarbon,
                    border = BorderStroke(1.dp, BorderHairline.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = team.historyChinese,
                        style = MaterialTheme.typography.bodyLarge.copy(color = TextSecondary, lineHeight = 24.sp),
                        modifier = Modifier.padding(16.dp),
                    )
                }
            }
        }

        if (team.milestones.isNotEmpty()) {
            item(key = "milestones") {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    SectionHeader(title = "传奇历史时间线", icon = Icons.Rounded.History)
                    Spacer(modifier = Modifier.height(10.dp))
                    TimelineCard(milestones = team.milestones, accent = teamColor)
                }
            }
        }

        if (drivers.isNotEmpty()) {
            item(key = "drivers_roster") {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    SectionHeader(title = "车队主力车手阵容", icon = Icons.Rounded.Groups)
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        drivers.forEach { d ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = SurfaceCarbon,
                                border = BorderStroke(1.dp, BorderHairline.copy(alpha = 0.8f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onDriverClick(d.driverId) }
                                    .testTag("team_roster_driver_${d.driverId}"),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(14.dp),
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = teamColor.copy(alpha = 0.18f),
                                        modifier = Modifier.size(46.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = d.number,
                                                style = TelemetryTextStyle.copy(
                                                    color = teamColor,
                                                    fontSize = 18.sp,
                                                    fontWeight = FontWeight.Bold,
                                                ),
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = d.chineseName,
                                            style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "${d.raceWins} 胜 · ${d.podiums} 台 · ${d.worldChampionships} 届世界冠军",
                                            style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary),
                                            maxLines = 1,
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                        contentDescription = "查看车手档案",
                                        tint = TextTertiary,
                                    )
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
private fun SpecRow(label: String, value: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium.copy(color = TextTertiary))
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = TextPrimary,
                fontWeight = FontWeight.SemiBold,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
