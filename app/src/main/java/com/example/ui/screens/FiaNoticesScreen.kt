package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SaveAlt
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.FiaDocumentItem
import com.example.data.model.FiaDownloadStatus
import com.example.data.model.FiaNoticeCategory
import com.example.data.model.UiState
import com.example.data.remote.FiaDocumentDownloader
import com.example.ui.components.LoadingPitwallState
import com.example.ui.components.PulsingLiveBadge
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
import com.example.ui.viewmodel.FiaNoticesViewModel

@Composable
fun FiaNoticesScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FiaNoticesViewModel = viewModel(),
) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val downloadStates by viewModel.downloadStates.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()

    var selectedCategory by remember { mutableStateOf(FiaNoticeCategory.ALL) }
    var pendingSaveItem by remember { mutableStateOf<FiaDocumentItem?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    val saveAsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf"),
    ) { targetUri ->
        val item = pendingSaveItem
        pendingSaveItem = null
        if (targetUri != null && item != null) {
            viewModel.savePdfToUserUri(context, item, targetUri)
        }
    }

    LaunchedEffect(statusMessage) {
        val msg = statusMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.consumeStatusMessage()
    }

    Scaffold(
        containerColor = ObsidianBg,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = modifier.fillMaxSize(),
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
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
                    modifier = Modifier.testTag("fia_back_button"),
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
                        text = "FIA 重要通知与裁决",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "干事裁决 · 技术指令 · 规则与 PDF 下载",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(
                    onClick = { FiaDocumentDownloader.openSystemDownloads(context) },
                    modifier = Modifier.testTag("fia_open_downloads_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FolderOpen,
                        contentDescription = "打开系统下载文件夹",
                        tint = ChampionshipGold,
                        modifier = Modifier.size(21.dp),
                    )
                }
                IconButton(
                    onClick = { viewModel.refresh() },
                    modifier = Modifier.testTag("fia_refresh_button"),
                ) {
                    if (isRefreshing) {
                        CircularProgressIndicator(
                            color = RacingRed,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp),
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "同步 FIA 最新裁决文件",
                            tint = TextPrimary,
                            modifier = Modifier.size(21.dp),
                        )
                    }
                }
            }

            when (val current = state) {
                UiState.Loading -> LoadingPitwallState("正在同步 FIA 官方裁决与通知…")
                is UiState.Error -> {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(current.message, color = TextSecondary)
                            Spacer(modifier = Modifier.height(10.dp))
                            TextButton(onClick = { viewModel.refresh() }) {
                                Text("重试", color = RacingRed)
                            }
                        }
                    }
                }
                is UiState.Success -> {
                    val snapshot = current.data
                    val filtered = remember(snapshot.documents, selectedCategory) {
                        if (selectedCategory == FiaNoticeCategory.ALL) {
                            snapshot.documents
                        } else {
                            snapshot.documents.filter { it.category == selectedCategory }
                        }
                    }

                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        // Sync Status Card
                        item(key = "sync_banner") {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = SurfaceCarbon,
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (snapshot.isLiveSynced) {
                                        SectorGreen.copy(alpha = 0.5f)
                                    } else {
                                        ChampionshipGold.copy(alpha = 0.45f)
                                    },
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 4.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(14.dp),
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (snapshot.isLiveSynced) {
                                            SectorGreen.copy(alpha = 0.16f)
                                        } else {
                                            ChampionshipGold.copy(alpha = 0.16f)
                                        },
                                        modifier = Modifier.size(38.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = if (snapshot.isLiveSynced) Icons.Rounded.CloudSync else Icons.Rounded.Gavel,
                                                contentDescription = null,
                                                tint = if (snapshot.isLiveSynced) SectorGreen else ChampionshipGold,
                                                modifier = Modifier.size(20.dp),
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Text(
                                                text = if (snapshot.isLiveSynced) {
                                                    "已实时同步 ${snapshot.livePdfCount} 份官方 PDF"
                                                } else {
                                                    "FIA 2026 官方规则与重要通知"
                                                },
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    color = TextPrimary,
                                                    fontWeight = FontWeight.Bold,
                                                ),
                                            )
                                            if (snapshot.isLiveSynced) {
                                                PulsingLiveBadge(label = "直连", isLive = true)
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = if (snapshot.isLiveSynced) {
                                                "上次同步 ${snapshot.lastUpdatedLabel} · 仅信任 fia.com HTTPS 官方源"
                                            } else {
                                                "点击刷新可再次尝试直连 fia.com 拉取最新 PDF 裁决文件；也可直达官网下载"
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary),
                                        )
                                    }
                                }
                            }
                        }

                        // Category Filters
                        item(key = "cat_chips") {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = 16.dp),
                            ) {
                                FiaNoticeCategory.entries.forEach { cat ->
                                    val selected = selectedCategory == cat
                                    val accent = categoryAccent(cat)
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = if (selected) accent.copy(alpha = 0.22f) else SurfaceCarbon,
                                        border = BorderStroke(
                                            width = 1.dp,
                                            color = if (selected) accent else BorderHairline,
                                        ),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(999.dp))
                                            .clickable { selectedCategory = cat }
                                            .testTag("fia_filter_${cat.name.lowercase()}"),
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
                                        ) {
                                            Text(
                                                text = cat.label,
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

                        if (filtered.isEmpty()) {
                            item(key = "empty") {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = SurfaceCarbon,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 16.dp),
                                ) {
                                    Text(
                                        text = "该分类下暂无通知文件",
                                        color = TextSecondary,
                                        modifier = Modifier.padding(24.dp),
                                    )
                                }
                            }
                        } else {
                            items(filtered, key = { it.id }) { doc ->
                                FiaDocumentCard(
                                    item = doc,
                                    downloadStatus = downloadStates[doc.id] ?: FiaDownloadStatus.IDLE,
                                    onDownloadPdf = { viewModel.downloadWithSystemManager(context, doc) },
                                    onSaveAs = {
                                        pendingSaveItem = doc
                                        saveAsLauncher.launch(FiaDocumentDownloader.buildSafeFileName(doc))
                                    },
                                    onOpenOfficial = { viewModel.openOfficialUrl(context, doc.url) },
                                    onShare = { FiaDocumentDownloader.shareNoticeSummary(context, doc) },
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                )
                            }
                        }

                        item(key = "disclaimer") {
                            Text(
                                text = "文件来源：Fédération Internationale de l'Automobile (https://www.fia.com)。下载使用系统安全下载通道，无需授予广泛存储权限。",
                                style = MaterialTheme.typography.labelSmall.copy(color = TextTertiary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 12.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FiaDocumentCard(
    item: FiaDocumentItem,
    downloadStatus: FiaDownloadStatus,
    onDownloadPdf: () -> Unit,
    onSaveAs: () -> Unit,
    onOpenOfficial: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = categoryAccent(item.category)
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SurfaceCarbon,
        border = BorderStroke(
            width = 1.dp,
            color = if (item.isDirectPdf) accent.copy(alpha = 0.45f) else BorderHairline.copy(alpha = 0.78f),
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("fia_doc_card_${item.id}"),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = accent.copy(alpha = 0.16f),
                ) {
                    Text(
                        text = item.category.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = accent,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                    )
                }
                if (item.docNumber != null) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = SurfaceElevated,
                    ) {
                        Text(
                            text = item.docNumber,
                            style = TelemetryTextStyle.copy(
                                color = TextSecondary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                        )
                    }
                }
                if (item.isDirectPdf) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = RacingRed.copy(alpha = 0.18f),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PictureAsPdf,
                                contentDescription = null,
                                tint = RacingRed,
                                modifier = Modifier.size(11.dp),
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "PDF",
                                style = TelemetryTextStyle.copy(
                                    color = RacingRed,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = item.publishedDate,
                    style = TelemetryTextStyle.copy(color = TextTertiary, fontSize = 10.sp),
                    maxLines = 1,
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 22.sp,
                    ),
                )
                Text(
                    text = item.eventName,
                    style = MaterialTheme.typography.labelSmall.copy(color = StatusDrsCyan),
                    maxLines = 1,
                )
                Text(
                    text = item.summary,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = TextSecondary,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                    ),
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (item.isDirectPdf) {
                    val isBusy = downloadStatus == FiaDownloadStatus.DOWNLOADING
                    val isDone = downloadStatus == FiaDownloadStatus.COMPLETED
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isDone) SectorGreen.copy(alpha = 0.2f) else RacingRed,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(enabled = !isBusy, onClick = onDownloadPdf)
                            .testTag("fia_download_pdf_${item.id}"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 10.dp),
                        ) {
                            when {
                                isBusy -> CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(16.dp),
                                )
                                isDone -> Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = SectorGreen,
                                    modifier = Modifier.size(16.dp),
                                )
                                else -> Icon(
                                    imageVector = Icons.Rounded.Download,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = when {
                                    isBusy -> "下载中…"
                                    isDone -> "已加入下载"
                                    else -> "下载 PDF"
                                },
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = if (isDone) SectorGreen else Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SurfaceElevated,
                        border = BorderStroke(1.dp, BorderHairline),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onSaveAs)
                            .testTag("fia_save_as_${item.id}"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 12.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SaveAlt,
                                contentDescription = "另存 PDF 到指定文件夹",
                                tint = TextPrimary,
                                modifier = Modifier.size(17.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "另存",
                                style = MaterialTheme.typography.labelMedium.copy(color = TextPrimary),
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ChampionshipGold.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onOpenOfficial)
                            .testTag("fia_open_portal_${item.id}"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = null,
                                tint = ChampionshipGold,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "前往官网下载 PDF",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = ChampionshipGold,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onOpenOfficial,
                    modifier = Modifier.testTag("fia_preview_${item.id}"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = "在浏览器打开官方文件",
                        tint = TextSecondary,
                        modifier = Modifier.size(19.dp),
                    )
                }

                IconButton(
                    onClick = onShare,
                    modifier = Modifier.testTag("fia_share_${item.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = "分享通知摘要",
                        tint = TextSecondary,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }
        }
    }
}

private fun categoryAccent(category: FiaNoticeCategory): Color = when (category) {
    FiaNoticeCategory.ALL -> RacingRed
    FiaNoticeCategory.STEWARDS_DECISION -> RacingRed
    FiaNoticeCategory.TECHNICAL_DIRECTIVE -> StatusDrsCyan
    FiaNoticeCategory.EVENT_NOTES -> StatusSafetyCar
    FiaNoticeCategory.REGULATION -> SectorPurple
    FiaNoticeCategory.SCRUTINEERING -> ChampionshipGold
}
