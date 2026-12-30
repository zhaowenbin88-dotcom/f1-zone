package com.example.ui.screens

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
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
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
import com.example.data.local.ChatLocalRepository
import com.example.data.local.ContentModerationFilter
import com.example.data.local.FanChatMessage
import com.example.data.local.ModerationResult
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RacingRed
import com.example.ui.theme.SectorGreen
import com.example.ui.theme.StatusSafetyCar
import com.example.ui.theme.SurfaceCarbon
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TelemetryTextStyle
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import kotlinx.coroutines.delay

private val chatTopics = listOf("赛况讨论", "车手车队", "技术策略", "线下观赛")
private val filterTopics = listOf("全部") + chatTopics
private val reportReasons = listOf(
    "违法违规内容",
    "广告垃圾信息 / 引流诈骗",
    "人身攻击 / 辱骂引战",
    "不实谣言信息",
    "其他不良信息",
)

@Composable
fun FanChatScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val repo = remember(context) { ChatLocalRepository(context) }

    var messages by remember { mutableStateOf(repo.loadMessages()) }
    var blockedAuthors by remember { mutableStateOf(repo.getBlockedAuthors()) }
    var acceptedGuidelines by remember { mutableStateOf(repo.hasAcceptedGuidelines()) }
    var nickname by remember { mutableStateOf(repo.getNickname()) }

    var selectedFilter by remember { mutableStateOf("全部") }
    var selectedPostTopic by remember { mutableStateOf(chatTopics.first()) }
    var draft by remember { mutableStateOf("") }
    var errorNotice by remember { mutableStateOf<String?>(null) }
    var infoBannerText by remember { mutableStateOf<String?>(null) }
    var lastPostAtMs by remember { mutableLongStateOf(0L) }
    var cooldownLeftSec by remember { mutableLongStateOf(0L) }

    var showGuidelinesDialog by remember { mutableStateOf(false) }
    var showNicknameDialog by remember { mutableStateOf(false) }
    var reportingMessage by remember { mutableStateOf<FanChatMessage?>(null) }

    LaunchedEffect(lastPostAtMs) {
        if (lastPostAtMs == 0L) return@LaunchedEffect
        while (true) {
            val remainingMs = (lastPostAtMs + ContentModerationFilter.POST_COOLDOWN_MS) - System.currentTimeMillis()
            if (remainingMs <= 0L) {
                cooldownLeftSec = 0L
                break
            }
            cooldownLeftSec = ((remainingMs + 999L) / 1000L)
            delay(250L)
        }
    }

    val visibleMessages = remember(messages, blockedAuthors, selectedFilter) {
        messages
            .filter { !it.isReported && it.author !in blockedAuthors }
            .filter { selectedFilter == "全部" || it.topicTag == selectedFilter }
    }

    fun trySendMessage() {
        errorNotice = null
        if (!acceptedGuidelines) {
            showGuidelinesDialog = true
            return
        }
        if (nickname.isBlank()) {
            showNicknameDialog = true
            return
        }
        val now = System.currentTimeMillis()
        if (now - lastPostAtMs < ContentModerationFilter.POST_COOLDOWN_MS) {
            errorNotice = ContentModerationFilter.errorMessage(ModerationResult.FLOODING)
            return
        }
        val result = ContentModerationFilter.validateMessage(draft)
        if (result != ModerationResult.ALLOWED) {
            errorNotice = ContentModerationFilter.errorMessage(result)
            return
        }
        repo.addMessage(author = nickname, content = draft, topicTag = selectedPostTopic)
        messages = repo.loadMessages()
        draft = ""
        lastPostAtMs = now
        infoBannerText = "留言已通过合规初筛并发布（当前仅保存在本机）"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .imePadding(),
    ) {
        // Top Header Bar
        Surface(
            color = SurfaceCarbon,
            border = BorderStroke(0.5.dp, BorderHairline.copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("chat_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "返回",
                        tint = TextPrimary,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "车迷聊天室",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                    Text(
                        text = "F1地带 · 文明观赛交流区",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary),
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = SurfaceElevated,
                    border = BorderStroke(1.dp, BorderHairline),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(999.dp))
                        .clickable { showNicknameDialog = true }
                        .testTag("chat_nickname_button"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "设置昵称",
                            tint = RacingRed,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = nickname.ifBlank { "设昵称" },
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                IconButton(
                    onClick = { showGuidelinesDialog = true },
                    modifier = Modifier.testTag("chat_guidelines_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Shield,
                        contentDescription = "查看社区公约",
                        tint = SectorGreen,
                        modifier = Modifier.size(21.dp),
                    )
                }
            }
        }

        // Scrollable Feed
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Transparent Local Mode Notice Banner
            item(key = "local_mode_notice") {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = StatusSafetyCar.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, StatusSafetyCar.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = StatusSafetyCar,
                            modifier = Modifier.size(17.dp),
                        )
                        Text(
                            text = "当前为本机留言体验模式：因未启用云端服务（Firebase），留言仅保存在本机，暂不会同步给其他用户。如需跨设备实时群聊，请启用 Firebase 云端同步。",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = TextPrimary.copy(alpha = 0.9f),
                                lineHeight = 18.sp,
                                fontSize = 11.5.sp,
                            ),
                        )
                    }
                }
            }

            // Official Pinned Compliance Card
            item(key = "official_rules_card") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceCarbon,
                    border = BorderStroke(1.dp, SectorGreen.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(14.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = SectorGreen,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "F1地带官方 · 置顶公约",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = SectorGreen,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            Text(
                                text = "查看全文",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = RacingRed,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable { showGuidelinesDialog = true },
                            )
                        }
                        Text(
                            text = "欢迎来到F1地带车迷聊天室！所有留言须遵守《中华人民共和国网络安全法》《网络信息内容生态治理规定》及《互联网跟帖评论服务管理规定》，严禁发布违法违规、谣言、色情暴力、赌博诈骗、人身攻击及广告引流内容。系统已启用敏感词初筛、发言频次限制与举报屏蔽机制。",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = TextSecondary,
                                lineHeight = 18.sp,
                            ),
                        )
                    }
                }
            }

            // Filter Pills
            item(key = "topic_filters") {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                ) {
                    filterTopics.forEach { topic ->
                        val selected = selectedFilter == topic
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (selected) RacingRed.copy(alpha = 0.2f) else SurfaceCarbon,
                            border = BorderStroke(
                                1.dp,
                                if (selected) RacingRed.copy(alpha = 0.65f) else BorderHairline,
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { selectedFilter = topic }
                                .testTag("chat_filter_$topic"),
                        ) {
                            Text(
                                text = topic,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (selected) RacingRed else TextSecondary,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                ),
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                            )
                        }
                    }
                }
            }

            if (visibleMessages.isEmpty()) {
                item(key = "empty_state") {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 44.dp, horizontal = 24.dp),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = SurfaceCarbon,
                            border = BorderStroke(1.dp, BorderHairline),
                            modifier = Modifier.size(62.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Forum,
                                    contentDescription = null,
                                    tint = RacingRed,
                                    modifier = Modifier.size(28.dp),
                                )
                            }
                        }
                        Text(
                            text = "暂无该话题留言",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                        Text(
                            text = "写下你对本赛季比赛策略、车手表现或F1中国大奖赛的看法吧",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
                        )
                    }
                }
            } else {
                items(visibleMessages, key = { it.id }) { msg ->
                    ChatMessageCard(
                        message = msg,
                        onDelete = {
                            messages = repo.deleteMessage(msg.id)
                            infoBannerText = "已删除该留言"
                        },
                        onReport = { reportingMessage = msg },
                        onBlock = {
                            repo.blockAuthor(msg.author)
                            blockedAuthors = repo.getBlockedAuthors()
                            infoBannerText = "已屏蔽用户“${msg.author}”"
                        },
                    )
                }
            }
        }

        // Bottom Composer Dock
        Surface(
            color = SurfaceCarbon,
            border = BorderStroke(0.5.dp, BorderHairline),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                // Status / Moderation feedback
                errorNotice?.let { err ->
                    Text(
                        text = err,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = RacingRed,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        modifier = Modifier.testTag("chat_moderation_error"),
                    )
                } ?: infoBannerText?.let { ok ->
                    Text(
                        text = ok,
                        style = MaterialTheme.typography.labelSmall.copy(color = SectorGreen),
                    )
                }

                // Post Topic Selector Row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                ) {
                    Text(
                        text = "话题:",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextTertiary),
                    )
                    chatTopics.forEach { topic ->
                        val active = selectedPostTopic == topic
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (active) RacingRed.copy(alpha = 0.22f) else SurfaceElevated,
                            border = BorderStroke(
                                1.dp,
                                if (active) RacingRed.copy(alpha = 0.6f) else BorderHairline,
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { selectedPostTopic = topic },
                        ) {
                            Text(
                                text = "#$topic",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (active) RacingRed else TextSecondary,
                                    fontSize = 10.sp,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                ),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { input ->
                            if (input.length <= ContentModerationFilter.MAX_MESSAGE_LENGTH) {
                                draft = input
                                errorNotice = null
                            }
                        },
                        placeholder = {
                            Text(
                                text = if (acceptedGuidelines) "文明发言，聊聊F1…" else "请先阅读并同意社区公约",
                                color = TextTertiary,
                                fontSize = 13.sp,
                            )
                        },
                        supportingText = {
                            Text(
                                text = "${draft.length}/${ContentModerationFilter.MAX_MESSAGE_LENGTH}" +
                                    if (cooldownLeftSec > 0) " · ${cooldownLeftSec}s 后可再发" else "",
                                style = TelemetryTextStyle.copy(color = TextTertiary, fontSize = 10.sp),
                            )
                        },
                        maxLines = 3,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RacingRed,
                            unfocusedBorderColor = BorderHairline,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedContainerColor = ObsidianBg,
                            unfocusedContainerColor = ObsidianBg,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chat_input_field"),
                    )

                    Surface(
                        shape = CircleShape,
                        color = if (draft.isNotBlank() && cooldownLeftSec == 0L) RacingRed else SurfaceElevated,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable(enabled = cooldownLeftSec == 0L, onClick = ::trySendMessage)
                            .testTag("chat_send_button"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = "发送留言",
                                tint = if (draft.isNotBlank() && cooldownLeftSec == 0L) Color.White else TextTertiary,
                                modifier = Modifier.size(21.dp),
                            )
                        }
                    }
                }
            }
        }
    }

    if (showGuidelinesDialog) {
        GuidelinesConsentDialog(
            alreadyAccepted = acceptedGuidelines,
            onDismiss = { showGuidelinesDialog = false },
            onAccept = {
                repo.setAcceptedGuidelines(true)
                acceptedGuidelines = true
                showGuidelinesDialog = false
                if (nickname.isBlank()) showNicknameDialog = true
            },
        )
    }

    if (showNicknameDialog) {
        NicknameDialog(
            initialNickname = nickname,
            onDismiss = { showNicknameDialog = false },
            onConfirm = { newName ->
                repo.saveNickname(newName)
                nickname = newName
                showNicknameDialog = false
                infoBannerText = "昵称已更新为“$newName”"
            },
        )
    }

    reportingMessage?.let { target ->
        ReportMessageDialog(
            message = target,
            onDismiss = { reportingMessage = null },
            onSubmit = { reason ->
                messages = repo.reportMessage(target.id, reason)
                reportingMessage = null
                infoBannerText = "已收到举报（$reason），该留言已从本机视图隐藏"
            },
        )
    }
}

@Composable
private fun ChatMessageCard(
    message: FanChatMessage,
    onDelete: () -> Unit,
    onReport: () -> Unit,
    onBlock: () -> Unit,
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SurfaceCarbon,
        border = BorderStroke(
            1.dp,
            if (message.isMine) RacingRed.copy(alpha = 0.28f) else BorderHairline.copy(alpha = 0.75f),
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("chat_message_${message.id}"),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = if (message.isMine) RacingRed.copy(alpha = 0.22f) else SurfaceElevated,
                    modifier = Modifier.size(32.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = message.author.take(1).uppercase(),
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = if (message.isMine) RacingRed else TextPrimary,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = message.author,
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = SurfaceElevated,
                        ) {
                            Text(
                                text = message.topicTag,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = ChampionshipGold,
                                    fontSize = 9.sp,
                                ),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                    Text(
                        text = message.timeLabel + if (message.isMine) " · 我" else "",
                        style = TelemetryTextStyle.copy(color = TextTertiary, fontSize = 10.sp),
                    )
                }

                Box {
                    IconButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier.testTag("chat_msg_menu_${message.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = "留言操作",
                            tint = TextSecondary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        containerColor = SurfaceElevated,
                    ) {
                        DropdownMenuItem(
                            text = { Text("举报该留言", color = TextPrimary) },
                            leadingIcon = { Icon(Icons.Rounded.Flag, contentDescription = null, tint = StatusSafetyCar) },
                            onClick = {
                                menuExpanded = false
                                onReport()
                            },
                        )
                        if (message.isMine) {
                            DropdownMenuItem(
                                text = { Text("删除留言", color = RacingRed) },
                                leadingIcon = { Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = RacingRed) },
                                onClick = {
                                    menuExpanded = false
                                    onDelete()
                                },
                            )
                        } else {
                            DropdownMenuItem(
                                text = { Text("屏蔽该用户", color = TextSecondary) },
                                leadingIcon = { Icon(Icons.Rounded.Block, contentDescription = null, tint = TextSecondary) },
                                onClick = {
                                    menuExpanded = false
                                    onBlock()
                                },
                            )
                        }
                    }
                }
            }

            Text(
                text = message.content,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = TextPrimary.copy(alpha = 0.94f),
                    lineHeight = 22.sp,
                ),
                modifier = Modifier.padding(end = 8.dp),
            )
        }
    }
}

@Composable
private fun GuidelinesConsentDialog(
    alreadyAccepted: Boolean,
    onDismiss: () -> Unit,
    onAccept: () -> Unit,
) {
    var checked by remember { mutableStateOf(alreadyAccepted) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceCarbon,
        title = {
            Text(
                text = "F1地带社区文明发言公约",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                ),
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "在F1地带聊天室发表任何留言，均须严格遵守《中华人民共和国网络安全法》《网络信息内容生态治理规定》《互联网跟帖评论服务管理规定》等相关法律法规：",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary, lineHeight = 19.sp),
                )
                Text(
                    text = "1. 严禁发布危害国家安全、破坏社会稳定、违法违规或违背公序良俗的内容。\n" +
                        "2. 严禁发布谣言、色情淫秽、暴力恐怖、赌博诈骗、涉毒违禁信息。\n" +
                        "3. 严禁人身攻击、恶意引战、侵犯他人隐私（如手机号、微信号、住址等）。\n" +
                        "4. 严禁刷屏灌水、商业广告引流及可疑外部链接。\n" +
                        "5. 如遇不当内容请点击留言右上角菜单进行举报；违规内容将被拦截或隐藏。",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary, lineHeight = 19.sp),
                )
                HorizontalDivider(color = BorderHairline)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { checked = !checked },
                ) {
                    Checkbox(
                        checked = checked,
                        onCheckedChange = { checked = it },
                        colors = CheckboxDefaults.colors(checkedColor = RacingRed),
                        modifier = Modifier.testTag("chat_guidelines_checkbox"),
                    )
                    Text(
                        text = "我已阅读并承诺遵守以上法规与社区公约",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary),
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onAccept,
                enabled = checked,
                colors = ButtonDefaults.buttonColors(containerColor = RacingRed),
                modifier = Modifier.testTag("chat_guidelines_accept_button"),
            ) {
                Text("同意并继续", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消", color = TextSecondary)
            }
        },
    )
}

@Composable
private fun NicknameDialog(
    initialNickname: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var input by remember { mutableStateOf(initialNickname) }
    var err by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceCarbon,
        title = {
            Text("设置车迷昵称", color = TextPrimary, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "请使用文明合规昵称（2–16 个字符，不得冒充官方或管理员）。",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
                )
                OutlinedTextField(
                    value = input,
                    onValueChange = {
                        input = it
                        err = null
                    },
                    singleLine = true,
                    placeholder = { Text("例如：上赛夜猫子", color = TextTertiary) },
                    isError = err != null,
                    supportingText = err?.let { msg -> { Text(msg, color = RacingRed) } },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RacingRed,
                        unfocusedBorderColor = BorderHairline,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("chat_nickname_input"),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val error = ContentModerationFilter.validateNickname(input)
                    if (error != null) {
                        err = error
                    } else {
                        onConfirm(input.trim())
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = RacingRed),
                modifier = Modifier.testTag("chat_nickname_confirm_button"),
            ) {
                Text("保存", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消", color = TextSecondary)
            }
        },
    )
}

@Composable
private fun ReportMessageDialog(
    message: FanChatMessage,
    onDismiss: () -> Unit,
    onSubmit: (String) -> Unit,
) {
    var selectedReason by remember { mutableStateOf(reportReasons.first()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceCarbon,
        title = { Text("举报不良留言", color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "举报后该留言将在本机隐藏并记录举报原因。",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
                )
                Spacer(modifier = Modifier.height(4.dp))
                reportReasons.forEach { reason ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedReason = reason },
                    ) {
                        RadioButton(
                            selected = selectedReason == reason,
                            onClick = { selectedReason = reason },
                            colors = RadioButtonDefaults.colors(selectedColor = RacingRed),
                        )
                        Text(reason, style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary))
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(selectedReason) },
                colors = ButtonDefaults.buttonColors(containerColor = RacingRed),
                modifier = Modifier.testTag("chat_report_confirm_button"),
            ) {
                Text("提交举报", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消", color = TextSecondary)
            }
        },
    )
}
