package com.example.data.model

import androidx.compose.runtime.Immutable

@Immutable
data class RadioSessionOption(
    val sessionKey: Int,
    val year: Int,
    val countryName: String,
    val circuitShortName: String,
    val sessionName: String,
    val dateStart: String,
) {
    val displayTitle: String
        get() = listOf(countryName, circuitShortName)
            .filter { it.isNotBlank() }
            .distinct()
            .joinToString(" · ")
            .ifBlank { "Session #$sessionKey" }
}

@Immutable
data class TeamRadioClip(
    val id: String,
    val sessionKey: Int,
    val driverNumber: Int,
    val driverCode: String,
    val driverName: String,
    val driverChineseName: String,
    val constructorId: String,
    val teamChineseName: String,
    val timestampLabel: String,
    val recordingUrl: String,
)

@Immutable
data class TeamRadioDriverFilter(
    val driverNumber: Int,
    val code: String,
    val chineseName: String,
    val constructorId: String,
)

@Immutable
data class ClassicRadioQuote(
    val id: String,
    val season: Int,
    val raceName: String,
    val driverCode: String,
    val driverChineseName: String,
    val constructorId: String,
    val teamChineseName: String,
    val englishQuote: String,
    val chineseTranslation: String,
    val contextNote: String,
    val tag: String,
)

enum class RadioPlaybackStatus {
    IDLE,
    BUFFERING,
    PLAYING,
    PAUSED,
    ERROR,
}

@Immutable
data class RadioPlayerState(
    val activeClipId: String? = null,
    val status: RadioPlaybackStatus = RadioPlaybackStatus.IDLE,
    val positionMs: Int = 0,
    val durationMs: Int = 0,
    val errorMessage: String? = null,
)
