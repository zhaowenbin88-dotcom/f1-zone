package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CarUpgradeItem
import com.example.data.local.F1UpgradesArchive
import com.example.data.local.UpgradeCategory
import com.example.data.local.UpgradeImpact
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RacingRed
import com.example.ui.theme.SectorGreen
import com.example.ui.theme.SectorPurple
import com.example.ui.theme.StatusDrsCyan
import com.example.ui.theme.StatusSafetyCar
import com.example.ui.theme.SurfaceCarbon
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TelemetryTextStyle
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.theme.resolveTeamColor

@Composable
fun CarUpgradesScreen(
    onBack: () -> Unit,
    onTeamClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedTeamId by remember { mutableStateOf("all") }
    var selectedCategory by remember { mutableStateOf(UpgradeCategory.ALL) }
    var expandedId by remember { mutableStateOf<String?>(F1UpgradesArchive.upgrades.firstOrNull()?.id) }
    val uriHandler = LocalUriHandler.current

    val filtered = remember(selectedTeamId, selectedCategory) {
        F1UpgradesArchive.filterUpgrades(selectedTeamId, selectedCategory)
    }
    val majorCount = remember(filtered) { filtered.count { it.isMajor } }
    val teamCount = remember(filtered) { filtered.map { it.constructorId }.distinct().size }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg),
    ) {
        // Top Bar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("upgrades_back_button"),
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
                    text = "赛车升级中心",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                    ),
                )
                Text(
                    text = "2026 主动空力与新规技术演进追踪",
                    style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(
                onClick = { runCatching { uriHandler.openUri(F1UpgradesArchive.FIA_DOCUMENTS_PORTAL) } },
                modifier = Modifier.testTag("upgrades_open_fia_portal"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = "打开 FIA 技术申报官网",
                    tint = StatusDrsCyan,
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            // Hero Summary Card
            item(key = "summary") {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = SurfaceCarbon,
                    border = BorderStroke(1.dp, BorderHairline.copy(alpha = 0.8f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                ) {
                    Box(
                        modifier = Modifier.background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    StatusDrsCyan.copy(alpha = 0.14f),
                                    SurfaceCarbon,
                                    RacingRed.copy(alpha = 0.10f),
                                ),
                            ),
                        ),
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(16.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = StatusDrsCyan.copy(alpha = 0.18f),
                                    modifier = Modifier.size(34.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Build,
                                            contentDescription = null,
                                            tint = StatusDrsCyan,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                                Column {
                                    Text(
                                        text = "2026 赛季车队升级汇总",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Bold,
                                        ),
                                    )
                                    Text(
                                        text = "涵盖底板、主动翼面（X/Z模式）、侧箱冷却与混动电控",
                                        style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary),
                                    )
                                }
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                UpgradeStatBox("${filtered.size}", "升级条目", StatusDrsCyan, Modifier.weight(1f))
                                UpgradeStatBox("$majorCount", "核心大改", RacingRed, Modifier.weight(1f))
                                UpgradeStatBox("$teamCount", "涉及车队", ChampionshipGold, Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // Team filter chips
            item(key = "team_filters") {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                ) {
                    F1UpgradesArchive.teamFilters.forEach { (id, label) ->
                        val selected = selectedTeamId == id
                        val dotColor = if (id == "all") RacingRed else resolveTeamColor(id)
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (selected) dotColor.copy(alpha = 0.22f) else SurfaceCarbon,
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (selected) dotColor else BorderHairline,
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { selectedTeamId = id }
                                .testTag("upgrade_team_filter_$id"),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
                            ) {
                                if (id != "all") {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(dotColor),
                                    )
                                }
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = if (selected) TextPrimary else TextSecondary,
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

            // Category filter chips
            item(key = "cat_filters") {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                ) {
                    UpgradeCategory.entries.forEach { cat ->
                        val selected = selectedCategory == cat
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) SurfaceElevated else Color.Transparent,
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (selected) TextPrimary.copy(alpha = 0.55f) else BorderHairline.copy(alpha = 0.6f),
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { selectedCategory = cat }
                                .testTag("upgrade_cat_filter_${cat.name.lowercase()}"),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            ) {
                                Text(
                                    text = cat.label,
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
                }
            }

            if (filtered.isEmpty()) {
                item(key = "empty") {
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
                                imageVector = Icons.Rounded.Build,
                                contentDescription = null,
                                tint = TextTertiary,
                                modifier = Modifier.size(36.dp),
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "当前筛选条件下暂无升级条目",
                                style = MaterialTheme.typography.titleSmall.copy(color = TextPrimary),
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "试试切换其他车队或部件类别",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
                            )
                        }
                    }
                }
            } else {
                items(filtered, key = { it.id }) { item ->
                    UpgradeCard(
                        item = item,
                        expanded = expandedId == item.id,
                        onToggle = {
                            expandedId = if (expandedId == item.id) null else item.id
                        },
                        onTeamClick = { onTeamClick(item.constructorId) },
                        onOpenDoc = {
                            runCatching { uriHandler.openUri(item.officialDocUrl) }
                        },
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
            }

            item(key = "footer") {
                Text(
                    text = "注：升级解读汇总自 2026 赛季公开 FIA Car Presentation 技术申报与围场技术观察；点击右上角或卡片按钮可直达 fia.com 官方文件中心。",
                    style = MaterialTheme.typography.labelSmall.copy(color = TextTertiary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                )
            }
        }
    }
}

@Composable
private fun UpgradeStatBox(
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = SurfaceElevated.copy(alpha = 0.85f),
        modifier = modifier,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 10.dp),
        ) {
            Text(
                text = value,
                style = TelemetryTextStyle.copy(
                    color = accent,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary, fontSize = 10.sp),
            )
        }
    }
}

@Composable
private fun UpgradeCard(
    item: CarUpgradeItem,
    expanded: Boolean,
    onToggle: () -> Unit,
    onTeamClick: () -> Unit,
    onOpenDoc: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val teamColor = resolveTeamColor(item.constructorId)
    val impactColor = when (item.impact) {
        UpgradeImpact.PERFORMANCE -> SectorGreen
        UpgradeImpact.WEIGHT_SAVING -> StatusDrsCyan
        UpgradeImpact.CIRCUIT_SPECIFIC -> ChampionshipGold
        UpgradeImpact.RELIABILITY -> StatusSafetyCar
        UpgradeImpact.REGULATION -> SectorPurple
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SurfaceCarbon,
        border = BorderStroke(
            width = 1.dp,
            color = if (item.isMajor) teamColor.copy(alpha = 0.5f) else BorderHairline.copy(alpha = 0.75f),
        ),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onToggle)
            .testTag("upgrade_card_${item.id}"),
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.Top,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
            ) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(52.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(teamColor),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = item.teamChineseName,
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = teamColor,
                                fontWeight = FontWeight.Bold,
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        Text(
                            text = "· R${item.roundNumber} ${item.roundName}",
                            style = MaterialTheme.typography.labelSmall.copy(color = TextTertiary),
                            maxLines = 1,
                        )
                        if (item.isMajor) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = RacingRed.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, RacingRed.copy(alpha = 0.55f)),
                            ) {
                                Text(
                                    text = "核心大改",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = RacingRed,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        text = item.componentName,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = SurfaceElevated,
                        ) {
                            Text(
                                text = item.category.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = TextSecondary,
                                    fontSize = 10.sp,
                                ),
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = impactColor.copy(alpha = 0.16f),
                        ) {
                            Text(
                                text = item.impact.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = impactColor,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            )
                        }
                    }
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                    contentDescription = if (expanded) "收起详情" else "展开详情",
                    tint = TextTertiary,
                    modifier = Modifier.size(20.dp),
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SurfaceElevated.copy(alpha = 0.58f))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Verified,
                            contentDescription = null,
                            tint = impactColor,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = "设计目标：${item.technicalGoal}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                            ),
                        )
                    }
                    Text(
                        text = item.description,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = TextSecondary,
                            lineHeight = 20.sp,
                        ),
                    )
                    HorizontalDivider(color = BorderHairline.copy(alpha = 0.5f))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = teamColor.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, teamColor.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onTeamClick)
                                .testTag("upgrade_open_team_${item.id}"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "车队档案 →",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = TextPrimary,
                                        fontSize = 12.sp,
                                    ),
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SurfaceCarbon,
                            border = BorderStroke(1.dp, BorderHairline),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onOpenDoc)
                                .testTag("upgrade_open_fia_${item.id}"),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                    contentDescription = null,
                                    tint = StatusDrsCyan,
                                    modifier = Modifier.size(15.dp),
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "FIA 技术申报",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = TextPrimary,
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
        }
    }
}
