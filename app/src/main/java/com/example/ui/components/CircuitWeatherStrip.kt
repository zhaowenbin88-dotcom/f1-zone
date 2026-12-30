package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbCloudy
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UiState
import com.example.data.remote.CircuitWeatherInfo
import com.example.data.remote.WeatherIconKind
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RacingRed
import com.example.ui.theme.SectorGreen
import com.example.ui.theme.SectorPurple
import com.example.ui.theme.StatusDrsCyan
import com.example.ui.theme.SurfaceCarbon
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TelemetryTextStyle
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary

@Composable
fun CircuitWeatherBottomBar(
    state: UiState<List<CircuitWeatherInfo>>,
    onRefresh: () -> Unit,
    onOpenCircuit: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var selectedWeather by remember { mutableStateOf<CircuitWeatherInfo?>(null) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(SurfaceCarbon)
            .testTag("circuit_weather_bottom_bar"),
    ) {
        HorizontalDivider(color = BorderHairline.copy(alpha = 0.7f), thickness = 1.dp)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp)
                .padding(start = 8.dp, end = 2.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(end = 5.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(if (state is UiState.Success) SectorGreen else StatusDrsCyan),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "天气",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = TextSecondary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                    ),
                    maxLines = 1,
                )
            }

            Box(modifier = Modifier.weight(1f)) {
                when (state) {
                    UiState.Loading -> {
                        Text(
                            text = "同步各赛道天气…",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TextTertiary,
                                fontSize = 10.sp,
                            ),
                            maxLines = 1,
                        )
                    }
                    is UiState.Error -> {
                        Text(
                            text = "天气暂不可用 · 点右侧重试",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TextSecondary,
                                fontSize = 10.sp,
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.clickable(onClick = onRefresh),
                        )
                    }
                    is UiState.Success -> {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                        ) {
                            state.data.forEach { info ->
                                val (icon, tint) = weatherIconAndColor(info.iconKind)
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = SurfaceElevated.copy(alpha = 0.85f),
                                    border = BorderStroke(
                                        width = 0.75.dp,
                                        color = if (info.isRaining) {
                                            StatusDrsCyan.copy(alpha = 0.65f)
                                        } else {
                                            BorderHairline.copy(alpha = 0.55f)
                                        },
                                    ),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable { selectedWeather = info }
                                        .testTag("weather_bar_chip_${info.circuitId}"),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                    ) {
                                        Text(
                                            text = info.shortName,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = TextPrimary,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 10.sp,
                                            ),
                                            maxLines = 1,
                                        )
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = info.conditionLabel,
                                            tint = tint,
                                            modifier = Modifier.size(11.dp),
                                        )
                                        Text(
                                            text = info.tempDisplay,
                                            style = TelemetryTextStyle.copy(
                                                color = TextPrimary,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                            ),
                                            maxLines = 1,
                                        )
                                        Text(
                                            text = String.format(java.util.Locale.US, "%.0fkm/h", info.windSpeedKmh),
                                            style = TelemetryTextStyle.copy(
                                                color = TextTertiary,
                                                fontSize = 8.5.sp,
                                            ),
                                            maxLines = 1,
                                        )
                                        if (info.isRaining) {
                                            Text(
                                                text = String.format(java.util.Locale.US, "%.1fmm", info.precipitationMm),
                                                style = TelemetryTextStyle.copy(
                                                    color = StatusDrsCyan,
                                                    fontSize = 8.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                ),
                                                maxLines = 1,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            IconButton(
                onClick = onRefresh,
                modifier = Modifier.testTag("refresh_weather_bar_button"),
            ) {
                if (state is UiState.Loading) {
                    CircularProgressIndicator(
                        color = StatusDrsCyan,
                        strokeWidth = 1.5.dp,
                        modifier = Modifier.size(12.dp),
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "刷新各赛道天气",
                        tint = TextSecondary,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }
    }

    selectedWeather?.let { info ->
        CircuitWeatherDetailDialog(
            info = info,
            onDismiss = { selectedWeather = null },
            onOpenCircuit = {
                selectedWeather = null
                onOpenCircuit(info.roundNumber)
            },
        )
    }
}

@Composable
fun CircuitWeatherStrip(
    state: UiState<List<CircuitWeatherInfo>>,
    onRefresh: () -> Unit,
    onOpenCircuit: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var selectedWeather by remember { mutableStateOf<CircuitWeatherInfo?>(null) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(ObsidianBg)
            .padding(top = 6.dp, bottom = 8.dp),
    ) {
        // Header row
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(if (state is UiState.Success) SectorGreen else StatusDrsCyan),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "各赛道实时天气",
                style = MaterialTheme.typography.labelMedium.copy(
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                ),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "气温 · 风速 · 降雨",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = TextTertiary,
                    fontSize = 10.sp,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            IconButton(
                onClick = onRefresh,
                modifier = Modifier.testTag("refresh_circuit_weather_button"),
            ) {
                if (state is UiState.Loading) {
                    CircularProgressIndicator(
                        color = StatusDrsCyan,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(16.dp),
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "刷新各赛道天气",
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }

        when (state) {
            UiState.Loading -> {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                ) {
                    repeat(4) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SurfaceCarbon,
                            border = BorderStroke(1.dp, BorderHairline.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .width(126.dp)
                                .height(72.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "同步天气中…",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = TextTertiary,
                                        fontSize = 10.sp,
                                    ),
                                )
                            }
                        }
                    }
                }
            }

            is UiState.Error -> {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceCarbon,
                    border = BorderStroke(1.dp, BorderHairline.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onRefresh)
                        .testTag("circuit_weather_retry_card"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    ) {
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "重试",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = RacingRed,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                    }
                }
            }

            is UiState.Success -> {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp)
                        .testTag("circuit_weather_strip_row"),
                ) {
                    state.data.forEach { info ->
                        CircuitWeatherChipCard(
                            info = info,
                            onClick = { selectedWeather = info },
                        )
                    }
                }
            }
        }
    }

    selectedWeather?.let { info ->
        CircuitWeatherDetailDialog(
            info = info,
            onDismiss = { selectedWeather = null },
            onOpenCircuit = {
                selectedWeather = null
                onOpenCircuit(info.roundNumber)
            },
        )
    }
}

@Composable
private fun CircuitWeatherChipCard(
    info: CircuitWeatherInfo,
    onClick: () -> Unit,
) {
    val (icon, tint) = weatherIconAndColor(info.iconKind)
    val borderColor = if (info.isRaining) StatusDrsCyan.copy(alpha = 0.65f) else BorderHairline.copy(alpha = 0.7f)

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = SurfaceCarbon,
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier
            .width(136.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag("weather_card_${info.circuitId}"),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = info.shortName,
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    imageVector = icon,
                    contentDescription = info.conditionLabel,
                    tint = tint,
                    modifier = Modifier.size(16.dp),
                )
            }

            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Text(
                    text = info.tempDisplay,
                    style = TelemetryTextStyle.copy(
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                )
                Text(
                    text = info.conditionLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = if (info.isRaining) StatusDrsCyan else TextSecondary,
                        fontSize = 10.sp,
                    ),
                    maxLines = 1,
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Air,
                        contentDescription = null,
                        tint = TextTertiary,
                        modifier = Modifier.size(11.dp),
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = String.format(java.util.Locale.US, "%.0fkm/h", info.windSpeedKmh),
                        style = TelemetryTextStyle.copy(color = TextSecondary, fontSize = 9.5.sp),
                        maxLines = 1,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.WaterDrop,
                        contentDescription = null,
                        tint = if (info.isRaining) StatusDrsCyan else TextTertiary,
                        modifier = Modifier.size(10.dp),
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = String.format(java.util.Locale.US, "%.1fmm", info.precipitationMm),
                        style = TelemetryTextStyle.copy(
                            color = if (info.isRaining) StatusDrsCyan else TextSecondary,
                            fontSize = 9.5.sp,
                            fontWeight = if (info.isRaining) FontWeight.Bold else FontWeight.Normal,
                        ),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun CircuitWeatherDetailDialog(
    info: CircuitWeatherInfo,
    onDismiss: () -> Unit,
    onOpenCircuit: () -> Unit,
) {
    val (icon, tint) = weatherIconAndColor(info.iconKind)
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceCarbon,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = tint.copy(alpha = 0.18f),
                    modifier = Modifier.size(36.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = tint,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Column {
                    Text(
                        text = "${info.shortName} · ${info.conditionLabel}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                    Text(
                        text = info.fullName,
                        style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary),
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                WeatherDetailRow("当前气温", info.tempDecimalDisplay, TextPrimary)
                WeatherDetailRow("风速 / 风向", "${info.windDisplay} · ${info.windDirectionLabel}", TextPrimary)
                WeatherDetailRow(
                    "实时降雨量",
                    info.rainDisplay,
                    if (info.isRaining) StatusDrsCyan else TextPrimary,
                )
                WeatherDetailRow("相对湿度", "${info.humidityPct}%", TextPrimary)
                WeatherDetailRow("观测时间 (当地)", info.observedTime, TextSecondary)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "数据源：Open-Meteo 实时气象站网格",
                    style = MaterialTheme.typography.labelSmall.copy(color = TextTertiary, fontSize = 10.sp),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onOpenCircuit) {
                Text("查看赛道档案", color = RacingRed, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("关闭", color = TextSecondary)
            }
        },
    )
}

@Composable
private fun WeatherDetailRow(label: String, value: String, valueColor: Color) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = SurfaceElevated,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
            )
            Text(
                text = value,
                style = TelemetryTextStyle.copy(
                    color = valueColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
        }
    }
}

private fun weatherIconAndColor(kind: WeatherIconKind): Pair<ImageVector, Color> = when (kind) {
    WeatherIconKind.SUNNY -> Icons.Rounded.WbSunny to ChampionshipGold
    WeatherIconKind.PARTLY_CLOUDY -> Icons.Rounded.WbCloudy to TextPrimary
    WeatherIconKind.CLOUDY -> Icons.Rounded.Cloud to TextSecondary
    WeatherIconKind.FOG -> Icons.Rounded.Grain to TextSecondary
    WeatherIconKind.RAIN -> Icons.Rounded.WaterDrop to StatusDrsCyan
    WeatherIconKind.STORM -> Icons.Rounded.Thunderstorm to SectorPurple
}
