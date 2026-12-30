package com.example.data.local

enum class ModerationResult {
    ALLOWED,
    EMPTY,
    TOO_LONG,
    SENSITIVE_CONTENT,
    SPAM_OR_CONTACT,
    FLOODING,
}

/**
 * Local pre-submission content moderation filter aligned with PRC internet governance rules
 * (网络安全法 / 网络信息内容生态治理规定 / 互联网跟帖评论服务管理规定).
 *
 * NOTE: Client-side filtering is a first line of defense only. Production multi-user chat
 * must also enforce server-side review, audit logging, and real-name/account verification.
 */
object ContentModerationFilter {
    const val MAX_MESSAGE_LENGTH = 200
    const val MAX_NICKNAME_LENGTH = 16
    const val MIN_NICKNAME_LENGTH = 2
    const val POST_COOLDOWN_MS = 3_000L

    private val blockedKeywords = listOf(
        // Illegal gambling, fraud, drugs, contraband
        "赌博", "博彩", "外围赌球", "地下赌场", "六合彩", "时时彩", "网络赌",
        "诈骗", "刷单", "裸聊", "网贷黑户", "洗钱", "跑分", "假证", "代开发票",
        "冰毒", "海洛因", "大麻", "摇头丸", "毒品", "枪支", "弹药", "炸药",
        // Violence, self-harm, hate & extremism
        "恐怖袭击", "自杀方法", "杀了他", "砍死你", "炸死", "灭门", "邪教",
        // Explicit / pornography
        "色情", "黄色网站", "淫秽", "嫖娼", "招嫖", "援交", "约炮",
        // Severe profanity / personal abuse
        "操你妈", "草泥马", "傻逼", "煞笔", "妈逼", "去死", "脑残", "垃圾滚",
        "fuck", "bitch", "asshole", "shithead", "porn", "casino", "gambling",
        // High-risk political / unlawful mobilization placeholders (keep neutral & focused on motorsport)
        "颠覆政权", "分裂国家", "暴乱", "翻墙软件", "vpn出售", "科学上网卖",
    )

    private val spamPatterns = listOf(
        Regex("(加微信|加v|加V|微信号|vx:|VX:|wx:|WX:|加扣扣|qq群|QQ群)\\s*[a-zA-Z0-9_\\-]{4,}"),
        Regex("https?://\\S+\\.(xyz|top|cc|pw|club|vip|bet)(/\\S*)?", RegexOption.IGNORE_CASE),
        Regex("\\b1[3-9]\\d{9}\\b"), // Mainland phone numbers to prevent spam/doxxing
        Regex("(.)\\1{9,}"), // Repeated single character flooding (10+ identical chars)
    )

    fun validateMessage(raw: String): ModerationResult {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return ModerationResult.EMPTY
        if (trimmed.length > MAX_MESSAGE_LENGTH) return ModerationResult.TOO_LONG
        val normalized = normalize(trimmed)
        if (blockedKeywords.any { normalized.contains(normalize(it)) }) {
            return ModerationResult.SENSITIVE_CONTENT
        }
        if (spamPatterns.any { it.containsMatchIn(trimmed) }) {
            return ModerationResult.SPAM_OR_CONTACT
        }
        return ModerationResult.ALLOWED
    }

    fun validateNickname(raw: String): String? {
        val trimmed = raw.trim()
        if (trimmed.length < MIN_NICKNAME_LENGTH) return "昵称至少需要 $MIN_NICKNAME_LENGTH 个字符"
        if (trimmed.length > MAX_NICKNAME_LENGTH) return "昵称不能超过 $MAX_NICKNAME_LENGTH 个字符"
        if (trimmed.contains("官方") || trimmed.contains("管理员") || trimmed.contains("版主")) {
            return "昵称不得包含“官方 / 管理员 / 版主”等易混淆字样"
        }
        val normalized = normalize(trimmed)
        if (blockedKeywords.any { normalized.contains(normalize(it)) }) {
            return "昵称包含不合规词汇，请更换后再试"
        }
        if (spamPatterns.any { it.containsMatchIn(trimmed) }) {
            return "昵称不得包含联系方式、外链或刷屏字符"
        }
        return null
    }

    fun errorMessage(result: ModerationResult): String = when (result) {
        ModerationResult.ALLOWED -> ""
        ModerationResult.EMPTY -> "请输入留言内容"
        ModerationResult.TOO_LONG -> "留言不能超过 $MAX_MESSAGE_LENGTH 个字符"
        ModerationResult.SENSITIVE_CONTENT -> "留言包含不符合《网络安全法》及社区规范的内容，已拦截，请修改后重试"
        ModerationResult.SPAM_OR_CONTACT -> "为防范广告引流与隐私泄露，请勿发布手机号、微信号、可疑链接或刷屏内容"
        ModerationResult.FLOODING -> "发言过于频繁，请 3 秒后再试"
    }

    private fun normalize(input: String): String = input
        .lowercase()
        .replace(Regex("[\\s\\u200B-\\u200D\\uFEFF*._\\-|/\\\\~`!@#\$%^&()+=,，。！？!?:：;；]"), "")
}
