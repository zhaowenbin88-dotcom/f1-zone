package com.example.data.remote

import android.net.Uri
import com.example.data.model.FiaDocumentItem
import com.example.data.model.FiaNoticeCategory
import com.example.data.model.FiaNoticesSnapshot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

object FiaDocumentsRepository {
    const val FIA_DOCUMENTS_URL =
        "https://www.fia.com/documents/championships/fia-formula-one-world-championship-14"
    const val FIA_DOCUMENTS_2026_URL =
        "https://www.fia.com/documents/championships/fia-formula-one-world-championship-14/season/season-2026-2042"
    const val FIA_REGULATIONS_URL = "https://www.fia.com/regulation/category/110"

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    private val anchorRegex = Regex(
        pattern = """<a\s+[^>]*href="([^"]*\.pdf[^"]*)"[^>]*>(.*?)</a>""",
        options = setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL),
    )
    private val tagStripRegex = Regex("<[^>]+>")
    private val docNumberRegex = Regex("""(?:Doc(?:ument)?\s*(\d+))""", RegexOption.IGNORE_CASE)
    private val dateRegex = Regex("""(\d{2}\.\d{2}\.\d{2,4}|\d{4}-\d{2}-\d{2})""")

    suspend fun fetchNotices(): FiaNoticesSnapshot = withContext(Dispatchers.IO) {
        val liveDocs = mutableListOf<FiaDocumentItem>()
        val sources = listOf(
            FIA_DOCUMENTS_2026_URL to "2026 赛事文件",
            FIA_DOCUMENTS_URL to "F1 裁决与通知",
            FIA_REGULATIONS_URL to "2026 规则库",
        )

        val seenUrls = mutableSetOf<String>()
        for ((sourceUrl, fallbackEvent) in sources) {
            val fetched = runCatching { scrapePdfLinks(sourceUrl, fallbackEvent) }
                .getOrDefault(emptyList())
            for (doc in fetched) {
                if (seenUrls.add(doc.url)) {
                    liveDocs.add(doc)
                }
            }
            if (liveDocs.size >= 30) break
        }

        val curated = curatedOfficialNotices()
        val combined = buildList {
            addAll(liveDocs.take(30))
            addAll(curated)
        }

        FiaNoticesSnapshot(
            documents = combined,
            isLiveSynced = liveDocs.isNotEmpty(),
            livePdfCount = liveDocs.size,
            lastUpdatedLabel = SimpleDateFormat("HH:mm:ss", Locale.CHINA).format(Date()),
        )
    }

    private fun scrapePdfLinks(pageUrl: String, defaultEvent: String): List<FiaDocumentItem> {
        val request = Request.Builder()
            .url(pageUrl)
            .header(
                "User-Agent",
                "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0 Mobile Safari/537.36",
            )
            .header("Accept", "text/html,application/xhtml+xml")
            .build()

        val html = client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return emptyList()
            response.body?.string().orEmpty()
        }
        if (html.isBlank()) return emptyList()

        val results = mutableListOf<FiaDocumentItem>()
        for (match in anchorRegex.findAll(html)) {
            val rawHref = match.groupValues[1].trim()
            val rawText = match.groupValues[2]
                .replace(tagStripRegex, " ")
                .replace("&amp;", "&")
                .replace("&nbsp;", " ")
                .replace("&#039;", "'")
                .replace("&quot;", "\"")
                .replace(Regex("\\s+"), " ")
                .trim()

            val resolvedUrl = resolveSafeFiaUrl(rawHref) ?: continue
            val isRelevant = resolvedUrl.contains("decision-document", ignoreCase = true) ||
                resolvedUrl.contains("formula", ignoreCase = true) ||
                resolvedUrl.contains("f1", ignoreCase = true) ||
                rawText.contains("Decision", ignoreCase = true) ||
                rawText.contains("Regulation", ignoreCase = true) ||
                rawText.contains("Guideline", ignoreCase = true)
            if (!isRelevant) continue

            val fallbackTitle = resolvedUrl.substringAfterLast('/')
                .substringBefore('?')
                .removeSuffix(".pdf")
                .replace('_', ' ')
                .replace('-', ' ')
                .trim()
            val title = rawText.ifBlank { fallbackTitle }.take(120)
            if (title.length < 4) continue

            val docNum = docNumberRegex.find(title)?.groupValues?.getOrNull(1)
                ?: docNumberRegex.find(resolvedUrl)?.groupValues?.getOrNull(1)
            val dateLabel = dateRegex.find(title)?.groupValues?.getOrNull(1) ?: "FIA 官方发布"
            val category = classifyCategory(title, resolvedUrl)

            results.add(
                FiaDocumentItem(
                    id = "live_${resolvedUrl.hashCode()}",
                    docNumber = docNum?.let { "DOC $it" },
                    title = title,
                    summary = "直接同步自 FIA 官方网站的原始 PDF 文件，可点击下载保存至本地或直接预览。",
                    category = category,
                    publishedDate = dateLabel,
                    eventName = defaultEvent,
                    url = resolvedUrl,
                    isDirectPdf = true,
                    isLiveSynced = true,
                ),
            )
            if (results.size >= 20) break
        }
        return results
    }

    /**
     * Strictly accepts HTTPS URLs hosted on fia.com or www.fia.com.
     */
    fun resolveSafeFiaUrl(rawHref: String): String? {
        val candidate = when {
            rawHref.startsWith("https://", ignoreCase = true) -> rawHref
            rawHref.startsWith("http://www.fia.com", ignoreCase = true) ->
                "https://" + rawHref.removePrefix("http://")
            rawHref.startsWith("/") -> "https://www.fia.com$rawHref"
            else -> return null
        }
        val uri = runCatching { Uri.parse(candidate) }.getOrNull() ?: return null
        val host = uri.host?.lowercase(Locale.US).orEmpty()
        if (uri.scheme?.lowercase(Locale.US) != "https") return null
        if (host != "www.fia.com" && host != "fia.com") return null
        return candidate
    }

    private fun classifyCategory(title: String, url: String): FiaNoticeCategory {
        val text = "$title $url".lowercase(Locale.US)
        return when {
            text.contains("decision") || text.contains("infringement") || text.contains("penalty") ||
                text.contains("summon") || text.contains("protest") || text.contains("steward") ->
                FiaNoticeCategory.STEWARDS_DECISION
            text.contains("technical") || text.contains("directive") || text.contains("presentation") ||
                text.contains("upgrade") ->
                FiaNoticeCategory.TECHNICAL_DIRECTIVE
            text.contains("scrutineering") || text.contains("weight") || text.contains("grid") ||
                text.contains("classification") ->
                FiaNoticeCategory.SCRUTINEERING
            text.contains("regulation") || text.contains("guideline") || text.contains("sporting code") ->
                FiaNoticeCategory.REGULATION
            else -> FiaNoticeCategory.EVENT_NOTES
        }
    }

    private fun curatedOfficialNotices(): List<FiaDocumentItem> = listOf(
        FiaDocumentItem(
            id = "fia_2026_isc_review",
            docNumber = "ISC 2026",
            title = "FIA 更新《国际运动法典》：赋予赛事干事主动复审裁决权",
            summary = "自 2026 赛季起，除车队可在 96 小时内申请复审权（Right of Review）外，赛事干事若发现重大且此前未掌握的新证据，可主动重启听证并复核先前裁决。",
            category = FiaNoticeCategory.STEWARDS_DECISION,
            publishedDate = "2026 赛季生效",
            eventName = "FIA 官方治理通告",
            url = FIA_DOCUMENTS_2026_URL,
            isDirectPdf = false,
        ),
        FiaDocumentItem(
            id = "fia_2026_driving_guidelines",
            docNumber = "GUIDE 2026",
            title = "2026 F1 驾驶规范与超车判罚指南（Driving Standards Guidelines）",
            summary = "明确内/外线超越、挤出赛道及弯心控制权的统一判罚标准，供赛事干事在整赛季执行一致的罚秒及驾照扣分裁决。",
            category = FiaNoticeCategory.REGULATION,
            publishedDate = "2026 官方版本",
            eventName = "FIA 规则库",
            url = FIA_REGULATIONS_URL,
            isDirectPdf = false,
        ),
        FiaDocumentItem(
            id = "fia_2026_penalty_guidelines",
            docNumber = "PEN 2026",
            title = "2026 F1 罚则基准手册（Penalty Guidelines）",
            summary = "细化发车抢跑、维修区超速、不安全释放、赛道限制多次违规及阻挡行为对应的标准罚时、发车位后退与罚分范围。",
            category = FiaNoticeCategory.STEWARDS_DECISION,
            publishedDate = "2026 官方版本",
            eventName = "FIA 规则库",
            url = FIA_REGULATIONS_URL,
            isDirectPdf = false,
        ),
        FiaDocumentItem(
            id = "fia_2026_active_aero_td",
            docNumber = "TD / AERO",
            title = "2026 主动空气动力学（X / Z 模式）与柔性翼面载荷检测通告",
            summary = "重申前、尾翼在直道低阻模式（X-mode）与弯道高下压力模式（Z-mode）之间的切换触发区域、机械刚度上限及气动弹性测试标准。",
            category = FiaNoticeCategory.TECHNICAL_DIRECTIVE,
            publishedDate = "2026 赛季持续更新",
            eventName = "FIA 技术部门",
            url = FIA_DOCUMENTS_2026_URL,
            isDirectPdf = false,
        ),
        FiaDocumentItem(
            id = "fia_2026_pu_regulations",
            docNumber = "SEC C / PU",
            title = "2026 F1 动力单元技术规则与 50/50 混动能量管理规定",
            summary = "规范 100% 可持续燃料、内燃机与电机 50/50 功率比例、电能回收上限、手动超车（Manual Override）模式及制造商申报流程。",
            category = FiaNoticeCategory.TECHNICAL_DIRECTIVE,
            publishedDate = "2026 官方版本",
            eventName = "FIA 规则库",
            url = FIA_REGULATIONS_URL,
            isDirectPdf = false,
        ),
        FiaDocumentItem(
            id = "fia_2026_technical_regs",
            docNumber = "SEC C",
            title = "2026 F1 赛车技术规则（Technical Regulations）",
            summary = "涵盖更轻更窄底盘尺寸、底板与扩散器合法截面、安全防撞测试要求、以及各分站赛车技术升级申报（Car Presentation Submissions）规范。",
            category = FiaNoticeCategory.REGULATION,
            publishedDate = "2026 官方版本",
            eventName = "FIA 规则库",
            url = FIA_REGULATIONS_URL,
            isDirectPdf = false,
        ),
        FiaDocumentItem(
            id = "fia_2026_sporting_regs",
            docNumber = "SEC B",
            title = "2026 F1 赛事运动规则（Sporting Regulations）",
            summary = "完整规定大奖赛及冲刺赛周末赛制、轮胎配方分配、车检封场（Parc Fermé）、安全车/虚拟安全车重启程序及抗议申诉期限。",
            category = FiaNoticeCategory.EVENT_NOTES,
            publishedDate = "2026 官方版本",
            eventName = "FIA 规则库",
            url = FIA_REGULATIONS_URL,
            isDirectPdf = false,
        ),
        FiaDocumentItem(
            id = "fia_2026_scrutineering_board",
            docNumber = "DOCS BOARD",
            title = "FIA 分站官方裁决板（干事决定、车检报告、成绩单与升级申报汇总）",
            summary = "访问 FIA 官方网站按分站查阅并下载每站全部原始 PDF 文件，包括 Car Presentation 升级清单、赛后车检称重报告与干事裁决书。",
            category = FiaNoticeCategory.SCRUTINEERING,
            publishedDate = "每站实时更新",
            eventName = "fia.com 官方文件中心",
            url = FIA_DOCUMENTS_URL,
            isDirectPdf = false,
        ),
    )
}
