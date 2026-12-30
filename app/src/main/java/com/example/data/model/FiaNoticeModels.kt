package com.example.data.model

import androidx.compose.runtime.Immutable

enum class FiaNoticeCategory(val label: String) {
    ALL("全部"),
    STEWARDS_DECISION("干事裁决"),
    TECHNICAL_DIRECTIVE("技术指令"),
    EVENT_NOTES("赛事通知"),
    REGULATION("规则与指南"),
    SCRUTINEERING("车检与排位"),
}

enum class FiaDownloadStatus {
    IDLE,
    DOWNLOADING,
    COMPLETED,
    FAILED,
}

@Immutable
data class FiaDocumentItem(
    val id: String,
    val docNumber: String?,
    val title: String,
    val summary: String,
    val category: FiaNoticeCategory,
    val publishedDate: String,
    val eventName: String,
    val url: String,
    val isDirectPdf: Boolean,
    val isLiveSynced: Boolean = false,
)

@Immutable
data class FiaNoticesSnapshot(
    val documents: List<FiaDocumentItem>,
    val isLiveSynced: Boolean,
    val livePdfCount: Int,
    val lastUpdatedLabel: String,
)
