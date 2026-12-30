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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.F1ZoneWordmark
import com.example.ui.components.LocalArtworkBackdrop
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RacingRed
import com.example.ui.theme.SurfaceCarbon
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TelemetryTextStyle
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary

@Composable
fun AboutScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val aboutTitle = stringResource(R.string.about_title)
    val aboutBody = stringResource(R.string.about_body)
    val sinceBadge = stringResource(R.string.about_since_badge)
    val tagline = stringResource(R.string.about_tagline)
    val websiteLabel = stringResource(R.string.about_website_label)
    val websiteUrl = stringResource(R.string.about_website_url)
    val uriHandler = LocalUriHandler.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg),
    ) {
        // Top navigation bar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("about_back_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.back),
                    tint = TextPrimary,
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = aboutTitle,
                style = MaterialTheme.typography.titleLarge.copy(
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                ),
            )
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            // Hero brand card
            item(key = "hero") {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = SurfaceCarbon,
                    border = BorderStroke(1.dp, BorderHairline.copy(alpha = 0.85f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp),
                    ) {
                        LocalArtworkBackdrop(
                            resId = R.drawable.img_hero_pitwall,
                            contentDescription = "F1地带品牌横幅背景",
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            ObsidianBg.copy(alpha = 0.30f),
                                            ObsidianBg.copy(alpha = 0.82f),
                                        ),
                                    ),
                                ),
                        )
                        Column(
                            verticalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(20.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                F1ZoneWordmark(compact = true)
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = RacingRed.copy(alpha = 0.2f),
                                    border = BorderStroke(1.dp, RacingRed.copy(alpha = 0.6f)),
                                ) {
                                    Text(
                                        text = sinceBadge,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = RacingRed,
                                            fontWeight = FontWeight.Bold,
                                        ),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = stringResource(R.string.app_name),
                                    style = MaterialTheme.typography.displayMedium.copy(
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                )
                                Text(
                                    text = tagline,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = TextSecondary,
                                    ),
                                )
                            }
                        }
                    }
                }
            }

            // Key milestones strip
            item(key = "stats") {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    AboutStatTile(
                        value = "2006",
                        label = "创立年份",
                        accent = RacingRed,
                        modifier = Modifier.weight(1f),
                    )
                    AboutStatTile(
                        value = "20 年",
                        label = "深耕历程",
                        accent = ChampionshipGold,
                        modifier = Modifier.weight(1f),
                    )
                    AboutStatTile(
                        value = "全球",
                        label = "赛事足迹",
                        accent = TextPrimary,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Official brand introduction card (exact user copy)
            item(key = "story") {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SurfaceCarbon,
                    border = BorderStroke(1.dp, BorderHairline.copy(alpha = 0.85f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("about_story_card"),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(20.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .height(18.dp)
                                    .background(RacingRed, RoundedCornerShape(999.dp)),
                            )
                            Text(
                                text = "品牌故事",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                        }
                        Text(
                            text = aboutBody,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                color = TextPrimary.copy(alpha = 0.92f),
                                lineHeight = 27.sp,
                            ),
                            modifier = Modifier.testTag("about_body_text"),
                        )
                    }
                }
            }

            // Highlights matching the brand story
            item(key = "pillars") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AboutPillarCard(
                        icon = Icons.Rounded.Groups,
                        title = "专业创始团队",
                        subtitle = "由充满激情的赛车运动专家和汽车文化爱好者共同组建，拥有深厚的专业积淀。",
                    )
                    AboutPillarCard(
                        icon = Icons.Rounded.Flag,
                        title = "线下车迷观赛",
                        subtitle = "定期组织车迷线下观赛聚会，深度参与F1中国大奖赛及赛车文化交流。",
                    )
                    AboutPillarCard(
                        icon = Icons.Rounded.Public,
                        title = "全球赛事视野",
                        subtitle = "将观赛热情延伸至世界各地经典分站，与更多伙伴共谱中国赛车文化新篇章。",
                    )
                }
            }

            item(key = "footer") {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = 24.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = SurfaceCarbon,
                        border = BorderStroke(1.dp, RacingRed.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .clickable {
                                runCatching { uriHandler.openUri(websiteUrl) }
                            }
                            .testTag("about_website_link"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Public,
                                contentDescription = null,
                                tint = RacingRed,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = websiteLabel,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = TextPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = "在浏览器打开官网",
                                tint = TextSecondary,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                    Text(
                        text = "2006–2026 · 热爱不止于赛道",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextTertiary,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun AboutStatTile(
    value: String,
    label: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SurfaceCarbon,
        border = BorderStroke(1.dp, BorderHairline.copy(alpha = 0.75f)),
        modifier = modifier,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp),
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
        ) {
            Text(
                text = value,
                style = TelemetryTextStyle.copy(
                    color = accent,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun AboutPillarCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SurfaceCarbon,
        border = BorderStroke(1.dp, BorderHairline.copy(alpha = 0.7f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(16.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SurfaceElevated,
                modifier = Modifier.size(44.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = RacingRed,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                    ),
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = TextSecondary,
                        lineHeight = 18.sp,
                    ),
                )
            }
        }
    }
}
