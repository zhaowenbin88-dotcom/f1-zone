package com.example.data.model

import androidx.compose.runtime.Immutable

enum class DataSourceKind(val label: String) {
    LIVE_API("实时遥测"),
    REPLAY_API("OpenF1 回放"),
    JOLPICA_API("Jolpica 赛况"),
    ARCHIVE_FALLBACK("离线档案"),
}

enum class TireCompound(val shortCode: String, val chineseName: String) {
    SOFT("S", "软胎"),
    MEDIUM("M", "中性胎"),
    HARD("H", "硬胎"),
    INTERMEDIATE("I", "半雨胎"),
    WET("W", "全雨胎"),
    UNKNOWN("?", "未知"),
    ;

    companion object {
        fun fromRaw(raw: String?): TireCompound = when (raw?.uppercase()?.trim()) {
            "SOFT", "S" -> SOFT
            "MEDIUM", "M" -> MEDIUM
            "HARD", "H" -> HARD
            "INTERMEDIATE", "INTER", "I" -> INTERMEDIATE
            "WET", "FULL_WET", "W" -> WET
            else -> UNKNOWN
        }
    }
}

enum class TrackFlagStatus(val label: String) {
    GREEN("赛道绿旗"),
    YELLOW("黄旗警告"),
    SAFETY_CAR("安全车出动"),
    VIRTUAL_SC("虚拟安全车"),
    RED("红旗暂停"),
    CHEQUERED("格子旗完赛"),
}

enum class SectorState {
    OVERALL_BEST,
    PERSONAL_BEST,
    NORMAL,
}

@Immutable
data class SectorSplit(
    val value: String,
    val state: SectorState = SectorState.NORMAL,
)

@Immutable
data class TimingEntry(
    val position: Int,
    val driverNumber: String,
    val driverId: String,
    val driverCode: String,
    val driverName: String,
    val chineseName: String,
    val constructorId: String,
    val teamName: String,
    val teamChineseName: String,
    val gapToLeader: String,
    val interval: String,
    val lastLap: String,
    val bestLap: String,
    val isFastestLap: Boolean,
    val sector1: SectorSplit,
    val sector2: SectorSplit,
    val sector3: SectorSplit,
    val tire: TireCompound,
    val tireAgeLaps: Int,
    val pitStops: Int,
    val speedTrapKmh: Int?,
    val inPit: Boolean = false,
)

@Immutable
data class RaceControlEntry(
    val id: String,
    val timestampLabel: String,
    val lap: Int?,
    val category: String,
    val flag: String?,
    val message: String,
)

@Immutable
data class LapPoint(
    val lap: Int,
    val position: Int,
    val gapToLeaderSec: Double,
    val lapDurationSec: Double? = null,
    val isPitLap: Boolean = false,
)

@Immutable
data class TireStintBar(
    val stintNumber: Int,
    val compound: TireCompound,
    val lapStart: Int,
    val lapEnd: Int,
) {
    val length: Int get() = (lapEnd - lapStart + 1).coerceAtLeast(1)
}

@Immutable
data class DriverRaceTrace(
    val driverId: String,
    val driverNumber: String,
    val driverCode: String,
    val chineseName: String,
    val constructorId: String,
    val currentPosition: Int,
    val lapPoints: List<LapPoint>,
    val stints: List<TireStintBar>,
)

@Immutable
data class SafetyCarWindow(
    val lapStart: Int,
    val lapEnd: Int,
    val label: String,
)

@Immutable
data class RaceChartData(
    val totalLaps: Int,
    val currentLap: Int,
    val maxPosition: Int,
    val traces: List<DriverRaceTrace>,
    val safetyCarWindows: List<SafetyCarWindow> = emptyList(),
)

@Immutable
data class TrackPoint(
    val x: Float,
    val y: Float,
)

@Immutable
data class DriverTrackPosition(
    val driverNumber: String,
    val x: Float,
    val y: Float,
)

@Immutable
data class TrackMapData(
    val outline: List<TrackPoint>,
    val driverPositions: Map<String, DriverTrackPosition>,
    val isRealGps: Boolean,
)

@Immutable
data class LiveSessionSnapshot(
    val season: Int,
    val round: Int?,
    val raceName: String,
    val circuitName: String,
    val countryName: String,
    val sessionName: String,
    val currentLap: Int,
    val totalLaps: Int,
    val flagStatus: TrackFlagStatus,
    val isLiveNow: Boolean,
    val source: DataSourceKind,
    val lastUpdatedLabel: String,
    val weatherTempC: String?,
    val trackTempC: String?,
    val timings: List<TimingEntry>,
    val raceControlFeed: List<RaceControlEntry>,
    val raceChart: RaceChartData? = null,
    val trackMap: TrackMapData? = null,
)

@Immutable
data class DriverStanding(
    val position: Int,
    val points: Double,
    val wins: Int,
    val driverId: String,
    val driverNumber: String,
    val code: String,
    val fullName: String,
    val chineseName: String,
    val nationality: String,
    val constructorId: String,
    val constructorName: String,
    val constructorChineseName: String,
)

@Immutable
data class ConstructorStanding(
    val position: Int,
    val points: Double,
    val wins: Int,
    val constructorId: String,
    val name: String,
    val chineseName: String,
    val nationality: String,
    val base: String,
)

@Immutable
data class StandingsSnapshot(
    val season: String,
    val round: String,
    val source: DataSourceKind,
    val lastUpdatedLabel: String,
    val drivers: List<DriverStanding>,
    val constructors: List<ConstructorStanding>,
)

@Immutable
data class TimelineMilestone(
    val year: String,
    val title: String,
    val detail: String,
)

@Immutable
data class DriverProfile(
    val driverId: String,
    val code: String,
    val number: String,
    val fullName: String,
    val chineseName: String,
    val constructorId: String,
    val constructorName: String,
    val constructorChineseName: String,
    val nationality: String,
    val birthInfo: String,
    val debutYear: String,
    val worldChampionships: Int,
    val championshipYears: List<String>,
    val grandsPrixEntered: Int,
    val raceWins: Int,
    val podiums: Int,
    val polePositions: Int,
    val fastestLaps: Int,
    val careerPoints: Double,
    val bioChinese: String,
    val styleTags: List<String>,
    val milestones: List<TimelineMilestone>,
    val seasonPosition: Int? = null,
    val seasonPoints: Double? = null,
    val seasonWins: Int? = null,
)

@Immutable
data class TeamProfile(
    val constructorId: String,
    val name: String,
    val chineseName: String,
    val fullLegalName: String,
    val nationality: String,
    val baseLocation: String,
    val foundedYear: Int,
    val debutYear: Int,
    val teamPrincipal: String,
    val chassis: String,
    val powerUnit: String,
    val constructorChampionships: Int,
    val constructorChampYears: List<String>,
    val driverChampionships: Int,
    val totalWins: Int,
    val totalPoles: Int,
    val totalPodiums: Int,
    val iconicCars: List<String>,
    val historyChinese: String,
    val milestones: List<TimelineMilestone>,
    val currentDriverIds: List<String>,
    val seasonPosition: Int? = null,
    val seasonPoints: Double? = null,
    val seasonWins: Int? = null,
)

@Immutable
data class SessionScheduleItem(
    val name: String,
    val dateLabel: String,
    val beijingTime: String,
    val isSprint: Boolean = false,
    val isRace: Boolean = false,
)

@Immutable
data class CircuitProfile(
    val circuitId: String,
    val name: String,
    val chineseName: String,
    val locationChinese: String,
    val lengthKm: String,
    val laps: Int,
    val corners: Int,
    val raceDistanceKm: String,
    val lapRecord: String,
    val lapRecordHolder: String,
    val firstGpYear: Int,
    val circuitType: String,
    val tags: List<String>,
    val introChinese: String,
    val historyChinese: String,
    val milestones: List<TimelineMilestone>,
)

@Immutable
data class CalendarRound(
    val round: Int,
    val raceNameChinese: String,
    val raceNameEnglish: String,
    val dateRangeLabel: String,
    val isSprintWeekend: Boolean,
    val highlightTag: String? = null,
    val circuitId: String,
    val raceBeijingTime: String,
    val sessions: List<SessionScheduleItem>,
)

@Immutable
data class F1ChampionRecord(
    val year: Int,
    val championId: String,
    val driverChineseName: String,
    val driverEnglishName: String,
    val nationality: String,
    val teamChineseName: String,
    val constructorId: String,
    val chassis: String,
    val wins: Int,
    val points: String,
    val titleNumber: Int,
    val seasonNote: String,
)

@Immutable
data class ChampionLegendBio(
    val championId: String,
    val chineseName: String,
    val englishName: String,
    val nationality: String,
    val totalTitles: Int,
    val titleYears: List<Int>,
    val eraLabel: String,
    val signatureTrait: String,
    val careerWins: Int,
    val careerPoles: Int,
    val careerPodiums: Int,
    val bioChinese: String,
)

@Immutable
data class SeasonRaceSummary(
    val season: String,
    val round: Int,
    val raceName: String,
    val circuitName: String,
    val countryName: String,
    val dateLabel: String,
)

@Immutable
data class RaceResultRow(
    val position: Int,
    val positionText: String,
    val driverId: String,
    val driverNumber: String,
    val code: String,
    val fullName: String,
    val chineseName: String,
    val constructorId: String,
    val teamName: String,
    val teamChineseName: String,
    val grid: Int,
    val laps: String,
    val timeOrStatus: String,
    val points: Double,
    val isFastestLap: Boolean,
    val fastestLapTime: String?,
)

@Immutable
data class RaceResultDetail(
    val season: String,
    val round: Int,
    val raceName: String,
    val circuitName: String,
    val countryName: String,
    val dateLabel: String,
    val source: DataSourceKind,
    val results: List<RaceResultRow>,
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
