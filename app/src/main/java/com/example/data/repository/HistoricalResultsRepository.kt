package com.example.data.repository

import com.example.data.local.F1ChampionsArchive
import com.example.data.local.F1DriverArchive
import com.example.data.local.F1TeamArchive
import com.example.data.model.ConstructorStanding
import com.example.data.model.DataSourceKind
import com.example.data.model.DriverStanding
import com.example.data.model.RaceResultDetail
import com.example.data.model.RaceResultRow
import com.example.data.model.SeasonRaceSummary
import com.example.data.model.StandingsSnapshot
import com.example.data.remote.JolpicaApiService
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

/**
 * Fetches and caches real historical F1 standings, round schedules, and
 * full Grand Prix finishing classifications from 1950 to 2026 via Jolpica/Ergast.
 */
class HistoricalResultsRepository {
    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .header("User-Agent", "F1ZoneNetAndroid/1.0")
                .build()
            chain.proceed(request)
        }
        .build()

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val api: JolpicaApiService = Retrofit.Builder()
        .baseUrl("https://api.jolpi.ca/ergast/f1/")
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(JolpicaApiService::class.java)

    private val standingsCache = ConcurrentHashMap<String, StandingsSnapshot>()
    private val racesCache = ConcurrentHashMap<String, List<SeasonRaceSummary>>()
    private val raceDetailCache = ConcurrentHashMap<String, RaceResultDetail>()

    suspend fun fetchStandingsForSeason(season: String): StandingsSnapshot = withContext(Dispatchers.IO) {
        standingsCache[season]?.let { return@withContext it }

        val loaded = runCatching {
            coroutineScope {
                val driversDef = async { runCatching { api.getSeasonDriverStandings(season) }.getOrNull() }
                val constructorsDef = async {
                    if ((season.toIntOrNull() ?: 2026) >= 1958) {
                        runCatching { api.getSeasonConstructorStandings(season) }.getOrNull()
                    } else {
                        null
                    }
                }

                val driversList = driversDef.await()?.mrData?.standingsTable?.standingsLists?.firstOrNull()
                val constructorsList = constructorsDef.await()?.mrData?.standingsTable?.standingsLists?.firstOrNull()

                val drivers = driversList?.driverStandings.orEmpty().mapNotNull { dto ->
                    val d = dto.driver ?: return@mapNotNull null
                    val c = dto.constructors.firstOrNull()
                    val fullName = "${d.givenName} ${d.familyName}".trim()
                    val normId = F1DriverArchive.normalizeDriverId(d.driverId, d.code, fullName)
                    val teamId = F1TeamArchive.normalizeConstructorId(c?.constructorId, c?.name)
                    DriverStanding(
                        position = dto.position?.toIntOrNull() ?: dto.positionText?.toIntOrNull() ?: 0,
                        points = dto.points?.toDoubleOrNull() ?: 0.0,
                        wins = dto.wins?.toIntOrNull() ?: 0,
                        driverId = normId,
                        driverNumber = d.permanentNumber ?: F1DriverArchive.findDriver(normId).number,
                        code = d.code ?: d.familyName.take(3).uppercase(),
                        fullName = fullName,
                        chineseName = F1DriverArchive.driverChineseName(normId, d.code, fullName),
                        nationality = d.nationality ?: "国际",
                        constructorId = teamId,
                        constructorName = c?.name ?: "F1 Team",
                        constructorChineseName = c?.name ?: F1TeamArchive.teamChineseName(teamId),
                    )
                }.sortedBy { if (it.position == 0) 999 else it.position }

                val constructors = constructorsList?.constructorStandings.orEmpty().mapNotNull { dto ->
                    val c = dto.constructor ?: return@mapNotNull null
                    val teamId = F1TeamArchive.normalizeConstructorId(c.constructorId, c.name)
                    ConstructorStanding(
                        position = dto.position?.toIntOrNull() ?: 0,
                        points = dto.points?.toDoubleOrNull() ?: 0.0,
                        wins = dto.wins?.toIntOrNull() ?: 0,
                        constructorId = teamId,
                        name = c.name,
                        chineseName = F1TeamArchive.findTeam(teamId).takeIf { it.name.equals(c.name, ignoreCase = true) || teamId == c.constructorId }?.chineseName ?: c.name,
                        nationality = c.nationality ?: "国际",
                        base = F1TeamArchive.findTeam(teamId).baseLocation,
                    )
                }.sortedBy { it.position }

                if (drivers.isEmpty()) error("Empty standings for $season")

                StandingsSnapshot(
                    season = driversList?.season ?: season,
                    round = driversList?.round ?: "-",
                    source = DataSourceKind.JOLPICA_API,
                    lastUpdatedLabel = currentClock(),
                    drivers = drivers,
                    constructors = constructors,
                )
            }
        }.getOrNull()

        val result = loaded ?: buildSeasonStandingsFallback(season)
        standingsCache[season] = result
        result
    }

    suspend fun fetchSeasonRaces(season: String): List<SeasonRaceSummary> = withContext(Dispatchers.IO) {
        racesCache[season]?.let { return@withContext it }

        val loaded = runCatching {
            val response = api.getSeasonSchedule(season)
            val races = response.mrData?.raceTable?.races.orEmpty()
            races.mapNotNull { r ->
                val roundNum = r.round?.toIntOrNull() ?: return@mapNotNull null
                SeasonRaceSummary(
                    season = r.season ?: season,
                    round = roundNum,
                    raceName = r.raceName ?: "Round $roundNum",
                    circuitName = r.circuit?.circuitName ?: "F1 Circuit",
                    countryName = r.circuit?.location?.country.orEmpty(),
                    dateLabel = r.date ?: "",
                )
            }.sortedBy { it.round }
        }.getOrNull()

        if (!loaded.isNullOrEmpty()) {
            racesCache[season] = loaded
            return@withContext loaded
        }

        // Clean fallback if upstream API is unreachable or season not yet published
        emptyList()
    }

    suspend fun fetchRaceResultDetail(season: String, round: Int): RaceResultDetail? = withContext(Dispatchers.IO) {
        val cacheKey = "${season}_$round"
        raceDetailCache[cacheKey]?.let { return@withContext it }

        val loaded = runCatching {
            val response = api.getRoundResults(season, round)
            val race = response.mrData?.raceTable?.races?.firstOrNull() ?: return@runCatching null
            val rows = race.results.map { r ->
                val d = r.driver
                val c = r.constructor
                val fullName = "${d?.givenName.orEmpty()} ${d?.familyName.orEmpty()}".trim()
                val normId = F1DriverArchive.normalizeDriverId(d?.driverId, d?.code, fullName)
                val teamId = F1TeamArchive.normalizeConstructorId(c?.constructorId, c?.name)
                RaceResultRow(
                    position = r.position?.toIntOrNull() ?: 99,
                    positionText = r.positionText ?: r.position ?: "-",
                    driverId = normId,
                    driverNumber = r.number ?: d?.permanentNumber ?: "-",
                    code = d?.code ?: d?.familyName?.take(3)?.uppercase() ?: "DRV",
                    fullName = fullName,
                    chineseName = F1DriverArchive.driverChineseName(normId, d?.code, fullName),
                    constructorId = teamId,
                    teamName = c?.name ?: "F1 Team",
                    teamChineseName = c?.name ?: F1TeamArchive.teamChineseName(teamId),
                    grid = r.grid?.toIntOrNull() ?: 0,
                    laps = r.laps ?: "-",
                    timeOrStatus = r.time?.time ?: r.status ?: "-",
                    points = r.points?.toDoubleOrNull() ?: 0.0,
                    isFastestLap = r.fastestLap?.rank == "1",
                    fastestLapTime = r.fastestLap?.time?.time,
                )
            }
            RaceResultDetail(
                season = race.season ?: season,
                round = race.round?.toIntOrNull() ?: round,
                raceName = race.raceName ?: "Round $round",
                circuitName = race.circuit?.circuitName ?: "F1 Circuit",
                countryName = race.circuit?.location?.country.orEmpty(),
                dateLabel = race.date ?: "",
                source = DataSourceKind.JOLPICA_API,
                results = rows,
            )
        }.getOrNull()

        if (loaded != null) {
            raceDetailCache[cacheKey] = loaded
        }
        loaded
    }

    private fun buildSeasonStandingsFallback(season: String): StandingsSnapshot {
        val yr = season.toIntOrNull() ?: 2024
        val champ = F1ChampionsArchive.allSeasons.firstOrNull { it.year == yr }
        val drivers = if (champ != null) {
            listOf(
                DriverStanding(
                    position = 1,
                    points = champ.points.toDoubleOrNull() ?: 0.0,
                    wins = champ.wins,
                    driverId = champ.championId,
                    driverNumber = "-",
                    code = champ.driverEnglishName.substringAfterLast(" ").take(3).uppercase(),
                    fullName = champ.driverEnglishName,
                    chineseName = champ.driverChineseName,
                    nationality = champ.nationality,
                    constructorId = champ.constructorId,
                    constructorName = champ.teamChineseName,
                    constructorChineseName = champ.teamChineseName,
                ),
            )
        } else {
            emptyList()
        }
        return StandingsSnapshot(
            season = season,
            round = "终局",
            source = DataSourceKind.ARCHIVE_FALLBACK,
            lastUpdatedLabel = currentClock(),
            drivers = drivers,
            constructors = emptyList(),
        )
    }

    private fun currentClock(): String =
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
}
