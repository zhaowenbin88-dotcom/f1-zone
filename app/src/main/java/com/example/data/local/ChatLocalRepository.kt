package com.example.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.Immutable
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

@Immutable
data class FanChatMessage(
    val id: String,
    val author: String,
    val content: String,
    val timestampMs: Long,
    val topicTag: String,
    val isMine: Boolean,
    val isReported: Boolean = false,
) {
    val timeLabel: String
        get() = SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()).format(Date(timestampMs))
}

@Immutable
data class ChatReportRecord(
    val messageId: String,
    val reason: String,
    val reportedAtMs: Long,
)

/**
 * Local device-only persistence for the F1地带 fan message board.
 * Used when cloud backend (Firebase) is not enabled. Messages stay on this device only.
 */
class ChatLocalRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun hasAcceptedGuidelines(): Boolean = prefs.getBoolean(KEY_ACCEPTED_GUIDELINES, false)

    fun setAcceptedGuidelines(accepted: Boolean) {
        prefs.edit().putBoolean(KEY_ACCEPTED_GUIDELINES, accepted).apply()
    }

    fun getNickname(): String = prefs.getString(KEY_NICKNAME, "") ?: ""

    fun saveNickname(nickname: String) {
        prefs.edit().putString(KEY_NICKNAME, nickname.trim()).apply()
    }

    fun getBlockedAuthors(): Set<String> =
        prefs.getStringSet(KEY_BLOCKED_AUTHORS, emptySet())?.toSet() ?: emptySet()

    fun blockAuthor(author: String) {
        val next = getBlockedAuthors().toMutableSet().apply { add(author) }
        prefs.edit().putStringSet(KEY_BLOCKED_AUTHORS, next).apply()
    }

    fun loadMessages(): List<FanChatMessage> {
        val raw = prefs.getString(KEY_MESSAGES, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    add(
                        FanChatMessage(
                            id = obj.optString("id"),
                            author = obj.optString("author"),
                            content = obj.optString("content"),
                            timestampMs = obj.optLong("timestampMs"),
                            topicTag = obj.optString("topicTag", "综合"),
                            isMine = obj.optBoolean("isMine", true),
                            isReported = obj.optBoolean("isReported", false),
                        ),
                    )
                }
            }.sortedByDescending { it.timestampMs }
        }.getOrDefault(emptyList())
    }

    fun addMessage(author: String, content: String, topicTag: String): FanChatMessage {
        val msg = FanChatMessage(
            id = UUID.randomUUID().toString(),
            author = author.trim(),
            content = content.trim(),
            timestampMs = System.currentTimeMillis(),
            topicTag = topicTag,
            isMine = true,
        )
        val updated = (listOf(msg) + loadMessages()).take(MAX_SAVED_MESSAGES)
        saveMessages(updated)
        return msg
    }

    fun deleteMessage(messageId: String): List<FanChatMessage> {
        val updated = loadMessages().filterNot { it.id == messageId }
        saveMessages(updated)
        return updated
    }

    fun reportMessage(messageId: String, reason: String): List<FanChatMessage> {
        val reports = loadReports().toMutableList().apply {
            add(ChatReportRecord(messageId = messageId, reason = reason, reportedAtMs = System.currentTimeMillis()))
        }
        saveReports(reports)
        val updated = loadMessages().map { msg ->
            if (msg.id == messageId) msg.copy(isReported = true) else msg
        }
        saveMessages(updated)
        return updated
    }

    private fun saveMessages(list: List<FanChatMessage>) {
        val arr = JSONArray()
        list.forEach { msg ->
            arr.put(
                JSONObject().apply {
                    put("id", msg.id)
                    put("author", msg.author)
                    put("content", msg.content)
                    put("timestampMs", msg.timestampMs)
                    put("topicTag", msg.topicTag)
                    put("isMine", msg.isMine)
                    put("isReported", msg.isReported)
                },
            )
        }
        prefs.edit().putString(KEY_MESSAGES, arr.toString()).apply()
    }

    private fun loadReports(): List<ChatReportRecord> {
        val raw = prefs.getString(KEY_REPORTS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    add(
                        ChatReportRecord(
                            messageId = obj.optString("messageId"),
                            reason = obj.optString("reason"),
                            reportedAtMs = obj.optLong("reportedAtMs"),
                        ),
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun saveReports(list: List<ChatReportRecord>) {
        val arr = JSONArray()
        list.takeLast(100).forEach { r ->
            arr.put(
                JSONObject().apply {
                    put("messageId", r.messageId)
                    put("reason", r.reason)
                    put("reportedAtMs", r.reportedAtMs)
                },
            )
        }
        prefs.edit().putString(KEY_REPORTS, arr.toString()).apply()
    }

    companion object {
        private const val PREFS_NAME = "f1zone_fan_chat_prefs"
        private const val KEY_ACCEPTED_GUIDELINES = "accepted_guidelines"
        private const val KEY_NICKNAME = "nickname"
        private const val KEY_MESSAGES = "messages_json"
        private const val KEY_REPORTS = "reports_json"
        private const val KEY_BLOCKED_AUTHORS = "blocked_authors"
        private const val MAX_SAVED_MESSAGES = 200
    }
}
