package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.SectorSplit
import com.example.data.model.SectorState
import com.example.data.model.TireCompound
import com.example.data.model.TrackFlagStatus
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RacingRed
import com.example.ui.theme.SectorGreen
import com.example.ui.theme.SectorPurple
import com.example.ui.theme.SectorYellow
import com.example.ui.theme.StatusLiveRed
import com.example.ui.theme.StatusSafetyCar
import com.example.ui.theme.SurfaceCarbon
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TelemetryTextStyle
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.theme.TireHard
import com.example.ui.theme.TireInter
import com.example.ui.theme.TireMedium
import com.example.ui.theme.TireSoft
import com.example.ui.theme.TireWet

@Composable
fun LocalArtworkBackdrop(
    @DrawableRes resId: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    scrimColor: Color = ObsidianBg,
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(resId) else null
    Box(modifier = modifier) {
        AsyncImage(
            model = resId,
            contentDescription = contentDescription,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            scrimColor.copy(alpha = 0.25f),
                            scrimColor.copy(alpha = 0.68f),
                            scrimColor.copy(alpha = 0.96f),
                        ),
                    ),
                ),
        )
    }
}

@Composable
fun PulsingLiveBadge(
    label: String,
    isLive: Boolean,
    modifier: Modifier = Modifier,
) {
    val color = if (isLive) StatusLiveRed else TextSecondary
    val transition = rememberInfiniteTransition(label = "live_pulse")
    val alpha by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0.28f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 750),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse_alpha",
    )

    Surface(
        shape = RoundedCornerShape(999.dp),
        color = if (isLive) color.copy(alpha = 0.18f) else SurfaceElevated.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, color.copy(alpha = if (isLive) 0.65f else 0.35f)),
        modifier = modifier,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .alpha(if (isLive) alpha else 1f)
                    .clip(CircleShape)
                    .background(color),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = if (isLive) Color(0xFFFF7A75) else TextPrimary,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

@Composable
fun TrackFlagChip(
    status: TrackFlagStatus,
    modifier: Modifier = Modifier,
) {
    val (bg, fg) = when (status) {
        TrackFlagStatus.GREEN -> SectorGreen.copy(alpha = 0.16f) to SectorGreen
        TrackFlagStatus.YELLOW -> SectorYellow.copy(alpha = 0.18f) to SectorYellow
        TrackFlagStatus.SAFETY_CAR, TrackFlagStatus.VIRTUAL_SC -> StatusSafetyCar.copy(alpha = 0.22f) to StatusSafetyCar
        TrackFlagStatus.RED -> RacingRed.copy(alpha = 0.25f) to Color(0xFFFF6961)
        TrackFlagStatus.CHEQUERED -> SurfaceElevated.copy(alpha = 0.9f) to TextPrimary
    }
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.45f)),
        modifier = modifier,
    ) {
        Text(
            text = status.label,
            style = MaterialTheme.typography.labelSmall.copy(color = fg, fontWeight = FontWeight.SemiBold),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Composable
fun TireCompoundBadge(
    compound: TireCompound,
    ageLaps: Int,
    modifier: Modifier = Modifier,
) {
    val ringColor = when (compound) {
        TireCompound.SOFT -> TireSoft
        TireCompound.MEDIUM -> TireMedium
        TireCompound.HARD -> TireHard
        TireCompound.INTERMEDIATE -> TireInter
        TireCompound.WET -> TireWet
        TireCompound.UNKNOWN -> TextTertiary
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier,
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(ObsidianBg)
                .border(2.2.dp, ringColor, CircleShape),
        ) {
            Text(
                text = compound.shortCode,
                style = TelemetryTextStyle.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = ringColor,
                ),
            )
        }
        if (ageLaps > 0) {
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "${ageLaps}L",
                style = TelemetryTextStyle.copy(fontSize = 11.sp, color = TextSecondary),
            )
        }
    }
}

@Composable
fun SectorChip(
    label: String,
    split: SectorSplit,
    modifier: Modifier = Modifier,
) {
    val (bg, text) = when (split.state) {
        SectorState.OVERALL_BEST -> SectorPurple.copy(alpha = 0.2f) to SectorPurple
        SectorState.PERSONAL_BEST -> SectorGreen.copy(alpha = 0.16f) to SectorGreen
        SectorState.NORMAL -> SurfaceElevated to TextSecondary
    }
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = bg,
        modifier = modifier,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(color = TextTertiary, fontSize = 9.sp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = split.value,
                style = TelemetryTextStyle.copy(
                    color = text,
                    fontSize = 11.sp,
                    fontWeight = if (split.state == SectorState.NORMAL) FontWeight.Normal else FontWeight.Bold,
                ),
            )
        }
    }
}

@Composable
fun StatTile(
    label: String,
    value: String,
    accent: Color = TextPrimary,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SurfaceCarbon,
        border = BorderStroke(1.dp, BorderHairline.copy(alpha = 0.7f)),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(color = TextTertiary),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = TelemetryTextStyle.copy(
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = accent,
                ),
                maxLines = 1,
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary, fontSize = 10.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun SegmentedPillToggle(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SurfaceCarbon,
        border = BorderStroke(1.dp, BorderHairline),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            options.forEachIndexed { index, title ->
                val selected = index == selectedIndex
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) RacingRed else Color.Transparent)
                        .clickable { onSelect(index) },
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = if (selected) TextPrimary else TextSecondary,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        ),
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    icon: ImageVector? = null,
    trailingText: String? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth(),
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = RacingRed,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.weight(1f))
        if (!trailingText.isNullOrBlank()) {
            Text(
                text = trailingText,
                style = MaterialTheme.typography.labelSmall.copy(color = TextTertiary),
                maxLines = 1,
            )
        }
    }
}

@Composable
fun LoadingPitwallState(message: String) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = RacingRed, strokeWidth = 3.dp)
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
            )
        }
    }
}

@Composable
fun ChampionshipStarsBadge(
    count: Int,
    label: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = ChampionshipGold.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.45f)),
        modifier = modifier,
    ) {
        Text(
            text = "★ $count $label",
            style = MaterialTheme.typography.labelSmall.copy(
                color = ChampionshipGold,
                fontWeight = FontWeight.Bold,
            ),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Composable
fun F1ZoneWordmark(
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val tireSize = if (compact) 20.dp else 24.dp
    val fontSize = if (compact) 16.sp else 19.sp
    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_f1zone_tire) else null

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.padding(vertical = 2.dp),
    ) {
        Text(
            text = "F1-Z",
            style = MaterialTheme.typography.titleMedium.copy(
                color = Color.White,
                fontSize = fontSize,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
            ),
            maxLines = 1,
            softWrap = false,
        )
        AsyncImage(
            model = R.drawable.img_f1zone_tire,
            contentDescription = "F1-Zone.net transparent tire logo",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .padding(horizontal = 1.dp)
                .size(tireSize),
        )
        Text(
            text = "NE.NET",
            style = MaterialTheme.typography.titleMedium.copy(
                color = Color.White,
                fontSize = fontSize,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
            ),
            maxLines = 1,
            softWrap = false,
        )
    }
}
