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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ChampionLegendBio
import com.example.data.model.F1ChampionRecord
import com.example.ui.components.ChampionshipStarsBadge
import com.example.ui.components.LocalArtworkBackdrop
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatTile
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SurfaceCarbon
import com.example.ui.theme.TelemetryTextStyle
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.theme.resolveTeamColor

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChampionDetailScreen(
    bio: ChampionLegendBio,
    seasons: List<F1ChampionRecord>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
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
                    resId = R.drawable.img_driver_dossier_bg,
                    contentDescription = "Champion legend header background",
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(ChampionshipGold.copy(alpha = 0.22f), ObsidianBg.copy(alpha = 0.1f)),
                            ),
                        ),
                )

                Text(
                    text = "${bio.totalTitles}×",
                    style = TelemetryTextStyle.copy(
                        fontSize = 136.sp,
                        fontWeight = FontWeight.Bold,
                        color = ChampionshipGold,
                    ),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 12.dp, bottom = 6.dp)
                        .alpha(0.22f),
                )

                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .testTag("champion_detail_back_button"),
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
                                contentDescription = "返回历史殿堂",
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
                        ChampionshipStarsBadge(count = bio.totalTitles, label = "届F1世界冠军")
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = SurfaceCarbon.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, BorderHairline),
                        ) {
                            Text(
                                text = bio.eraLabel,
                                style = MaterialTheme.typography.labelSmall.copy(color = TextPrimary),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = bio.chineseName,
                        style = MaterialTheme.typography.displayMedium.copy(color = TextPrimary, fontSize = 31.sp),
                    )
                    Text(
                        text = bio.englishName,
                        style = MaterialTheme.typography.bodyLarge.copy(color = TextSecondary),
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${bio.nationality} · ${bio.signatureTrait}",
                        style = MaterialTheme.typography.labelSmall.copy(color = ChampionshipGold),
                    )
                }
            }
        }

        item(key = "stats") {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                SectionHeader(title = "生涯核心荣耀", icon = Icons.Rounded.Speed)
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile("世界冠军", "${bio.totalTitles}", ChampionshipGold, "WORLD TITLES", Modifier.weight(1f))
                    StatTile("分站冠军", "${bio.careerWins}", TextPrimary, "RACE WINS", Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile("杆位次数", "${bio.careerPoles}", TextPrimary, "POLE POSITIONS", Modifier.weight(1f))
                    StatTile("登上领奖台", "${bio.careerPodiums}", TextSecondary, "PODIUMS", Modifier.weight(1f))
                }
            }
        }

        item(key = "years") {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ChampionshipGold.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = ChampionshipGold, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "加冕年份一览",
                            style = MaterialTheme.typography.titleMedium.copy(color = ChampionshipGold),
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        bio.titleYears.forEach { year ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = ChampionshipGold.copy(alpha = 0.16f),
                            ) {
                                Text(
                                    text = year.toString(),
                                    style = TelemetryTextStyle.copy(
                                        color = ChampionshipGold,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        item(key = "bio") {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                SectionHeader(title = "冠军人物志", icon = Icons.Rounded.Person)
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceCarbon,
                    border = BorderStroke(1.dp, BorderHairline.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = bio.bioChinese,
                        style = MaterialTheme.typography.bodyLarge.copy(color = TextSecondary, lineHeight = 25.sp),
                        modifier = Modifier.padding(16.dp),
                    )
                }
            }
        }

        if (seasons.isNotEmpty()) {
            item(key = "season_list") {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                    SectionHeader(title = "全部夺冠赛季明细", icon = Icons.Rounded.History)
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        seasons.forEach { s ->
                            val teamColor = resolveTeamColor(s.constructorId)
                            Surface(
                                shape = RoundedCornerShape(15.dp),
                                color = SurfaceCarbon,
                                border = BorderStroke(1.dp, BorderHairline.copy(alpha = 0.7f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    modifier = Modifier.padding(14.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(4.dp)
                                            .height(48.dp)
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(teamColor),
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Text(
                                                text = "${s.year} · ${s.teamChineseName} ${s.chassis}",
                                                style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary),
                                            )
                                            Text(
                                                text = "${s.wins}胜 / ${s.points}分",
                                                style = TelemetryTextStyle.copy(
                                                    color = ChampionshipGold,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                ),
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = s.seasonNote,
                                            style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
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
}
