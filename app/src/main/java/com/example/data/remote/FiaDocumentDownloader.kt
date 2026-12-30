package com.example.data.remote

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import com.example.data.model.FiaDocumentItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

object FiaDocumentDownloader {
    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    fun buildSafeFileName(item: FiaDocumentItem): String {
        val raw = item.url.substringAfterLast('/').substringBefore('?')
        val base = if (raw.endsWith(".pdf", ignoreCase = true) && raw.length in 6..100) {
            raw
        } else {
            val sanitizedTitle = item.title
                .replace(Regex("""[^\w\u4e00-\u9fa5\-]+"""), "_")
                .trim('_')
                .take(48)
                .ifBlank { "fia_document" }
            "${sanitizedTitle}.pdf"
        }
        return base.replace(Regex("""[^\w.\u4e00-\u9fa5\-]"""), "_")
    }

    /**
     * Queues a system DownloadManager request for an official HTTPS FIA PDF URL.
     * Uses zero broad storage permissions on Android 10+ (scoped Downloads) and falls back
     * to app-specific external files dir on older versions if needed.
     */
    fun enqueuePdfDownload(context: Context, item: FiaDocumentItem): Result<Long> = runCatching {
        val safeUrl = FiaDocumentsRepository.resolveSafeFiaUrl(item.url)
            ?: throw SecurityException("仅支持下载来自 fia.com 的官方 HTTPS 文件。")
        val fileName = buildSafeFileName(item)
        val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager
            ?: throw IllegalStateException("当前设备不支持系统下载管理器。")

        val request = DownloadManager.Request(Uri.parse(safeUrl)).apply {
            setTitle(item.title.take(64))
            setDescription("F1地带 · FIA 官方裁决文件下载")
            setMimeType("application/pdf")
            setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            addRequestHeader("User-Agent", "Mozilla/5.0 (Linux; Android 14) F1ZoneApp")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "F1Zone/$fileName")
            } else {
                setDestinationInExternalFilesDir(context, Environment.DIRECTORY_DOWNLOADS, fileName)
            }
        }
        dm.enqueue(request)
    }

    /**
     * Streams an official HTTPS FIA PDF directly into a user-selected SAF Document Uri.
     */
    suspend fun savePdfToUri(
        context: Context,
        item: FiaDocumentItem,
        targetUri: Uri,
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val safeUrl = FiaDocumentsRepository.resolveSafeFiaUrl(item.url)
                ?: throw SecurityException("仅支持下载来自 fia.com 的官方 HTTPS 文件。")
            val request = Request.Builder()
                .url(safeUrl)
                .header("User-Agent", "Mozilla/5.0 (Linux; Android 14) F1ZoneApp")
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IllegalStateException("服务器返回 HTTP ${response.code}")
                }
                val body = response.body ?: throw IllegalStateException("文件内容为空")
                val outputStream = context.contentResolver.openOutputStream(targetUri)
                    ?: throw IllegalStateException("无法写入目标文件位置")
                outputStream.use { out ->
                    body.byteStream().use { input ->
                        input.copyTo(out)
                    }
                }
            }
            Unit
        }
    }

    fun openOfficialUrl(context: Context, url: String): Boolean {
        val safeUrl = FiaDocumentsRepository.resolveSafeFiaUrl(url) ?: return false
        return runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun openSystemDownloads(context: Context): Boolean = runCatching {
        val intent = Intent(DownloadManager.ACTION_VIEW_DOWNLOADS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        true
    }.getOrDefault(false)

    fun shareNoticeSummary(context: Context, item: FiaDocumentItem) {
        val text = buildString {
            appendLine("【FIA 官方通知】${item.title}")
            item.docNumber?.let { appendLine("文件编号：$it") }
            appendLine("类别：${item.category.label} · ${item.eventName} · ${item.publishedDate}")
            appendLine()
            appendLine(item.summary)
            appendLine()
            append("官方链接：${item.url}")
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, item.title)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        runCatching {
            context.startActivity(Intent.createChooser(intent, "分享 FIA 通知"))
        }
    }
}
