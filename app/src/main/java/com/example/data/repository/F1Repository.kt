package com.example.data.repository

import com.example.data.local.F1DriverArchive
import com.example.data.local.F1TeamArchive
import com.example.data.local.RaceChartBuilder
import com.example.data.model.ConstructorStanding
import com.example.data.model.DataSourceKind
import com.example.data.model.DriverProfile
import com.example.data.model.DriverStanding
import com.example.data.model.DriverTrackPosition
import com.example.data.model.LiveSessionSnapshot
import com.example.data.model.RaceControlEntry
import com.example.data.model.SectorSplit
import com.example.data.model.SectorState
import com.example.data.model.StandingsSnapshot
import com.example.data.model.TeamProfile
import com.example.data.model.TimingEntry
import com.example.data.model.TireCompound
import com.example.data.model.TrackFlagStatus
import com.example.data.model.TrackMapData
import com.example.data.model.TrackPoint
import com.example.data.remote.OpenF1IntervalDtoAdapter
import com.example.data.remote.JolpicaApiService
import com.example.data.remote.OpenF1ApiService
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

class F1Repository {
    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .header("User-Agent", "SpeedF1Android/1.0")
                .build()
            chain.proceed(request)
        }
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        })
        .build()

    private val moshi: Moshi = Moshi.Builder()
        .add(OpenF1IntervalDtoAdapter())
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val jolpicaApi: JolpicaApiService = Retrofit.Builder()
        .baseUrl("https://api.jolpi.ca/ergast/f1/")
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(JolpicaApiService::class.java)

    private val openF1Api: OpenF1ApiService = Retrofit.Builder()
        .baseUrl("https://api.openf1.org/v1/")
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(OpenF1ApiService::class.java)

    @Volatile
    private var cachedStandings: StandingsSnapshot? = null

    suspend fun fetchLiveSession(): LiveSessionSnapshot = withContext(Dispatchers.IO) {
        // Attempt OpenF1 latest session telemetry first
        runCatching { fetchOpenF1LatestSession() }.getOrNull()?.let { return@withContext it }

        // Secondary real API fallback: Jolpica latest race results
        runCatching { fetchJolpicaLatestRaceAsSnapshot() }.getOrNull()?.let { return@withContext it }

        // Clean clearly labeled archive fallback if device/container is offline
        buildArchiveFallbackSession()
    }

    suspend fun fetchStandings(): StandingsSnapshot = withContext(Dispatchers.IO) {
        val result = runCatching {
            coroutineScope {
                val driversDeferred = async {
                    val cur = jolpicaApi.getCurrentDriverStandings()
                    if (cur.mrData?.standingsTable?.standingsLists?.firstOrNull()?.driverStandings.isNullOrEmpty()) {
                        jolpicaApi.getSeasonDriverStandings("2024")
                    } else {
                        cur
                    }
                }
                val constructorsDeferred = async {
                    val cur = jolpicaApi.getCurrentConstructorStandings()
                    if (cur.mrData?.standingsTable?.standingsLists?.firstOrNull()?.constructorStandings.isNullOrEmpty()) {
                        jolpicaApi.getSeasonConstructorStandings("2024")
                    } else {
                        cur
                    }
                }

                val driversList = driversDeferred.await().mrData?.standingsTable?.standingsLists?.firstOrNull()
                val constructorsList = constructorsDeferred.await().mrData?.standingsTable?.standingsLists?.firstOrNull()

                val drivers = driversList?.driverStandings.orEmpty().mapNotNull { dto ->
                    val d = dto.driver ?: return@mapNotNull null
                    val c = dto.constructors.firstOrNull()
                    val fullName = "${d.givenName} ${d.familyName}".trim()
                    val normId = F1DriverArchive.normalizeDriverId(d.driverId, d.code, fullName)
                    val teamId = F1TeamArchive.normalizeConstructorId(c?.constructorId, c?.name)
                    DriverStanding(
                        position = dto.position?.toIntOrNull() ?: 0,
                        points = dto.points?.toDoubleOrNull() ?: 0.0,
                        wins = dto.wins?.toIntOrNull() ?: 0,
                        driverId = normId,
                        driverNumber = d.permanentNumber ?: F1DriverArchive.findDriver(normId).number,
                        code = d.code ?: d.familyName.take(3).uppercase(),
                        fullName = fullName,
                        chineseName = F1DriverArchive.driverChineseName(normId, d.code, fullName),
                        nationality = translateNationality(d.nationality),
                        constructorId = teamId,
                        constructorName = c?.name ?: F1TeamArchive.findTeam(teamId).name,
                        constructorChineseName = F1TeamArchive.teamChineseName(teamId),
                    )
                }.sortedBy { it.position }

                val constructors = constructorsList?.constructorStandings.orEmpty().mapNotNull { dto ->
                    val c = dto.constructor ?: return@mapNotNull null
                    val teamId = F1TeamArchive.normalizeConstructorId(c.constructorId, c.name)
                    val team = F1TeamArchive.findTeam(teamId)
                    ConstructorStanding(
                        position = dto.position?.toIntOrNull() ?: 0,
                        points = dto.points?.toDoubleOrNull() ?: 0.0,
                        wins = dto.wins?.toIntOrNull() ?: 0,
                        constructorId = teamId,
                        name = c.name,
                        chineseName = team.chineseName,
                        nationality = translateNationality(c.nationality),
                        base = team.baseLocation,
                    )
                }.sortedBy { it.position }

                if (drivers.isEmpty()) error("Empty standings")

                StandingsSnapshot(
                    season = driversList?.season ?: "2024",
                    round = driversList?.round ?: "24",
                    source = DataSourceKind.JOLPICA_API,
                    lastUpdatedLabel = currentClockLabel(),
                    drivers = drivers,
                    constructors = constructors,
                )
            }
        }.getOrNull()

        val finalSnapshot = result ?: buildArchiveFallbackStandings()
        cachedStandings = finalSnapshot
        finalSnapshot
    }

    fun getAllTeams(): List<TeamProfile> {
        val standings = cachedStandings
        return F1TeamArchive.allTeams.map { team ->
            val st = standings?.constructors?.firstOrNull { it.constructorId == team.constructorId }
            team.copy(
                seasonPosition = st?.position,
                seasonPoints = st?.points,
                seasonWins = st?.wins,
            )
        }.sortedBy { it.seasonPosition ?: 99 }
    }

    fun getDriverProfile(driverId: String): DriverProfile {
        val standings = cachedStandings
        val st = standings?.drivers?.firstOrNull {
            it.driverId == driverId || F1DriverArchive.normalizeDriverId(it.driverId, it.code, it.fullName) == driverId
        }
        val base = F1DriverArchive.findDriver(
            driverId = driverId,
            code = st?.code,
            fullName = st?.fullName,
            fallbackConstructorId = st?.constructorId,
            fallbackNumber = st?.driverNumber,
        )
        return base.copy(
            constructorId = st?.constructorId ?: base.constructorId,
            constructorName = st?.constructorName ?: base.constructorName,
            constructorChineseName = st?.constructorChineseName ?: base.constructorChineseName,
            seasonPosition = st?.position,
            seasonPoints = st?.points,
            seasonWins = st?.wins,
        )
    }

    fun getTeamProfile(constructorId: String): TeamProfile {
        val normalized = F1TeamArchive.normalizeConstructorId(constructorId)
        val base = F1TeamArchive.findTeam(normalized)
        val st = cachedStandings?.constructors?.firstOrNull { it.constructorId == normalized }
        return base.copy(
            seasonPosition = st?.position,
            seasonPoints = st?.points,
            seasonWins = st?.wins,
        )
    }

    fun getDriversForTeam(constructorId: String): List<DriverProfile> {
        val normalized = F1TeamArchive.normalizeConstructorId(constructorId)
        val fromStandings = cachedStandings?.drivers
            ?.filter { it.constructorId == normalized }
            ?.map { getDriverProfile(it.driverId) }
            .orEmpty()
        if (fromStandings.isNotEmpty()) return fromStandings
        val team = F1TeamArchive.findTeam(normalized)
        return team.currentDriverIds.map { getDriverProfile(it) }
    }

    private suspend fun fetchOpenF1LatestSession(): LiveSessionSnapshot? = coroutineScope {
        val sessions = openF1Api.getSessions(sessionKey = "latest")
        val latest = sessions.firstOrNull() ?: return@coroutineScope null
        val key = latest.sessionKey
        if (key <= 0) return@coroutineScope null

        val driversDef = async { runCatching { openF1Api.getDrivers(key) }.getOrDefault(emptyList()) }
        val positionsDef = async { runCatching { openF1Api.getPositions(key) }.getOrDefault(emptyList()) }
        val intervalsDef = async { runCatching { openF1Api.getIntervals(key) }.getOrDefault(emptyList()) }
        val lapsDef = async { runCatching { openF1Api.getLaps(key) }.getOrDefault(emptyList()) }
        val stintsDef = async { runCatching { openF1Api.getStints(key) }.getOrDefault(emptyList()) }
        val rcDef = async { runCatching { openF1Api.getRaceControl(key) }.getOrDefault(emptyList()) }
        val weatherDef = async { runCatching { openF1Api.getWeather(key) }.getOrDefault(emptyList()) }

        val drivers = driversDef.await()
        if (drivers.isEmpty()) return@coroutineScope null

        val latestPosByNum = positionsDef.await()
            .groupBy { it.driverNumber }
            .mapValues { (_, list) -> list.maxByOrNull { it.date.orEmpty() }?.position ?: 99 }

        val latestIntervalByNum = intervalsDef.await()
            .groupBy { it.driverNumber }
            .mapValues { (_, list) -> list.maxByOrNull { it.date.orEmpty() } }

        val lapsByNum = lapsDef.await().groupBy { it.driverNumber }
        val stintsByNum = stintsDef.await().groupBy { it.driverNumber }

        val overallBestLap = lapsByNum.values.flatten().mapNotNull { it.lapDuration }.minOrNull()
        val overallBestS1 = lapsByNum.values.flatten().mapNotNull { it.durationSector1 }.minOrNull()
        val overallBestS2 = lapsByNum.values.flatten().mapNotNull { it.durationSector2 }.minOrNull()
        val overallBestS3 = lapsByNum.values.flatten().mapNotNull { it.durationSector3 }.minOrNull()

        val maxLap = lapsByNum.values.flatten().maxOfOrNull { it.lapNumber } ?: 0

        val timings = drivers.map { d ->
            val driverLaps = lapsByNum[d.driverNumber].orEmpty().sortedBy { it.lapNumber }
            val lastLap = driverLaps.lastOrNull()
            val bestLap = driverLaps.mapNotNull { it.lapDuration }.minOrNull()
            val pbS1 = driverLaps.mapNotNull { it.durationSector1 }.minOrNull()
            val pbS2 = driverLaps.mapNotNull { it.durationSector2 }.minOrNull()
            val pbS3 = driverLaps.mapNotNull { it.durationSector3 }.minOrNull()

            val driverStints = stintsByNum[d.driverNumber].orEmpty().sortedBy { it.stintNumber }
            val activeStint = driverStints.lastOrNull()
            val tireAge = if (activeStint != null) {
                val startAge = activeStint.tyreAgeAtStart ?: 0
                val lapEnd = activeStint.lapEnd ?: maxLap
                val lapStart = activeStint.lapStart ?: 1
                (startAge + (lapEnd - lapStart).coerceAtLeast(0)).coerceAtLeast(1)
            } else {
                0
            }

            val normDriverId = F1DriverArchive.normalizeDriverId(null, d.nameAcronym, d.fullName)
            val teamId = F1TeamArchive.normalizeConstructorId(null, d.teamName)
            val intervalDto = latestIntervalByNum[d.driverNumber]
            val pos = latestPosByNum[d.driverNumber] ?: 99

            TimingEntry(
                position = pos,
                driverNumber = d.driverNumber.toString(),
                driverId = normDriverId,
                driverCode = d.nameAcronym ?: d.fullName?.take(3)?.uppercase() ?: "DRV",
                driverName = d.fullName ?: d.broadcastName ?: "#${d.driverNumber}",
                chineseName = F1DriverArchive.driverChineseName(normDriverId, d.nameAcronym, d.fullName),
                constructorId = teamId,
                teamName = d.teamName ?: F1TeamArchive.findTeam(teamId).name,
                teamChineseName = F1TeamArchive.teamChineseName(teamId),
                gapToLeader = if (pos == 1) "领跑" else (intervalDto?.gapToLeader ?: "--"),
                interval = if (pos == 1) "LEADER" else (intervalDto?.interval ?: "--"),
                lastLap = formatSeconds(lastLap?.lapDuration),
                bestLap = formatSeconds(bestLap),
                isFastestLap = bestLap != null && overallBestLap != null && kotlin.math.abs(bestLap - overallBestLap) < 0.002,
                sector1 = buildSector(lastLap?.durationSector1, pbS1, overallBestS1),
                sector2 = buildSector(lastLap?.durationSector2, pbS2, overallBestS2),
                sector3 = buildSector(lastLap?.durationSector3, pbS3, overallBestS3),
                tire = TireCompound.fromRaw(activeStint?.compound),
                tireAgeLaps = tireAge,
                pitStops = (driverStints.size - 1).coerceAtLeast(0),
                speedTrapKmh = driverLaps.lastOrNull { it.stSpeed != null }?.stSpeed,
                inPit = lastLap?.isPitOutLap == true,
            )
        }.sortedBy { it.position }

        val raceControlRaw = rcDef.await()
        val rcList = raceControlRaw
            .sortedByDescending { it.date.orEmpty() }
            .take(25)
            .mapIndexed { idx, rc ->
                RaceControlEntry(
                    id = "rc_${key}_$idx",
                    timestampLabel = rc.date?.substringAfter("T")?.take(8) ?: "--:--",
                    lap = rc.lapNumber,
                    category = rc.category ?: "RACE CONTROL",
                    flag = rc.flag,
                    message = rc.message ?: "",
                )
            }

        val raceChart = RaceChartBuilder.fromOpenF1(
            drivers = drivers,
            timings = timings,
            lapsByDriverNumber = lapsByNum,
            stintsByDriverNumber = stintsByNum,
            raceControl = raceControlRaw,
            maxLap = maxLap,
        ) ?: RaceChartBuilder.buildArchiveRaceChart(timings, maxLap.coerceAtLeast(10), maxLap.coerceAtLeast(10))

        val weather = weatherDef.await().lastOrNull()
        val nowMillis = System.currentTimeMillis()
        val endMillis = parseIsoMillis(latest.dateEnd)
        val isLive = endMillis != null && nowMillis < endMillis + 10 * 60 * 1000L

        val flag = when {
            rcList.firstOrNull()?.flag?.contains("CHEQUERED", ignoreCase = true) == true -> TrackFlagStatus.CHEQUERED
            rcList.firstOrNull()?.flag?.contains("RED", ignoreCase = true) == true -> TrackFlagStatus.RED
            rcList.firstOrNull()?.message?.contains("SAFETY CAR", ignoreCase = true) == true &&
                rcList.firstOrNull()?.message?.contains("VIRTUAL", ignoreCase = true) == true -> TrackFlagStatus.VIRTUAL_SC
            rcList.firstOrNull()?.message?.contains("SAFETY CAR", ignoreCase = true) == true -> TrackFlagStatus.SAFETY_CAR
            rcList.firstOrNull()?.flag?.contains("YELLOW", ignoreCase = true) == true -> TrackFlagStatus.YELLOW
            isLive -> TrackFlagStatus.GREEN
            else -> TrackFlagStatus.CHEQUERED
        }

        val refMillis = latestIntervalByNum.values
            .mapNotNull { parseIsoMillis(it?.date) }
            .maxOrNull()
            ?: raceControlRaw.mapNotNull { parseIsoMillis(it.date) }.maxOrNull()
            ?: endMillis

        val leaderNum = timings.firstOrNull()?.driverNumber?.toIntOrNull()
        val trackMap = if (refMillis != null && leaderNum != null) {
            runCatching { fetchOpenF1TrackMap(key, leaderNum, refMillis) }.getOrNull()
        } else {
            null
        }

        LiveSessionSnapshot(
            season = latest.year,
            round = null,
            raceName = "${latest.countryName ?: latest.location ?: "F1"}大奖赛",
            circuitName = latest.circuitShortName ?: latest.location ?: "F1 Circuit",
            countryName = latest.countryName ?: "",
            sessionName = translateSessionName(latest.sessionName),
            currentLap = maxLap,
            totalLaps = maxLap.coerceAtLeast(1),
            flagStatus = flag,
            isLiveNow = isLive,
            source = if (isLive) DataSourceKind.LIVE_API else DataSourceKind.REPLAY_API,
            lastUpdatedLabel = currentClockLabel(),
            weatherTempC = weather?.airTemperature?.let { "${it.toInt()}°C" },
            trackTempC = weather?.trackTemperature?.let { "${it.toInt()}°C" },
            timings = timings,
            raceControlFeed = rcList,
            raceChart = raceChart,
            trackMap = trackMap,
        )
    }

    private suspend fun fetchJolpicaLatestRaceAsSnapshot(): LiveSessionSnapshot? {
        val current = jolpicaApi.getLatestRaceResults()
        val race = current.mrData?.raceTable?.races?.firstOrNull()
            ?: jolpicaApi.getSeasonLatestRaceResults("2024").mrData?.raceTable?.races?.firstOrNull()
            ?: return null

        val timings = race.results.map { r ->
            val d = r.driver
            val c = r.constructor
            val fullName = "${d?.givenName.orEmpty()} ${d?.familyName.orEmpty()}".trim()
            val normId = F1DriverArchive.normalizeDriverId(d?.driverId, d?.code, fullName)
            val teamId = F1TeamArchive.normalizeConstructorId(c?.constructorId, c?.name)
            val pos = r.position?.toIntOrNull() ?: 99
            val isFastest = r.fastestLap?.rank == "1"
            TimingEntry(
                position = pos,
                driverNumber = r.number ?: d?.permanentNumber ?: "0",
                driverId = normId,
                driverCode = d?.code ?: d?.familyName?.take(3)?.uppercase() ?: "DRV",
                driverName = fullName,
                chineseName = F1DriverArchive.driverChineseName(normId, d?.code, fullName),
                constructorId = teamId,
                teamName = c?.name ?: F1TeamArchive.findTeam(teamId).name,
                teamChineseName = F1TeamArchive.teamChineseName(teamId),
                gapToLeader = if (pos == 1) "领跑" else (r.time?.time ?: r.status ?: "--"),
                interval = if (pos == 1) "WIN" else (r.time?.time ?: r.status ?: "--"),
                lastLap = r.fastestLap?.time?.time ?: "--",
                bestLap = r.fastestLap?.time?.time ?: "--",
                isFastestLap = isFastest,
                sector1 = SectorSplit("--", SectorState.NORMAL),
                sector2 = SectorSplit("--", SectorState.NORMAL),
                sector3 = SectorSplit("--", SectorState.NORMAL),
                tire = TireCompound.UNKNOWN,
                tireAgeLaps = 0,
                pitStops = 0,
                speedTrapKmh = null,
            )
        }

        val totalLaps = race.results.firstOrNull()?.laps?.toIntOrNull() ?: 58
        return LiveSessionSnapshot(
            season = race.season?.toIntOrNull() ?: 2024,
            round = race.round?.toIntOrNull(),
            raceName = race.raceName ?: "F1 大奖赛",
            circuitName = race.circuit?.circuitName ?: "F1 赛道",
            countryName = race.circuit?.location?.country.orEmpty(),
            sessionName = "正赛成绩",
            currentLap = totalLaps,
            totalLaps = totalLaps,
            flagStatus = TrackFlagStatus.CHEQUERED,
            isLiveNow = false,
            source = DataSourceKind.JOLPICA_API,
            lastUpdatedLabel = currentClockLabel(),
            weatherTempC = null,
            trackTempC = null,
            timings = timings,
            raceControlFeed = listOf(
                RaceControlEntry(
                    id = "jolpica_finish",
                    timestampLabel = race.date ?: "--",
                    lap = totalLaps,
                    category = "SESSION",
                    flag = "CHEQUERED",
                    message = "比赛已完赛 · 数据来自 Jolpica 官方历史接口",
                ),
            ),
            raceChart = RaceChartBuilder.buildArchiveRaceChart(timings, totalLaps, totalLaps),
        )
    }

    private fun buildArchiveFallbackSession(): LiveSessionSnapshot {
        val sampleTimings = listOf(
            TimingEntry(1, "4", "norris", "NOR", "Lando Norris", "兰多·诺里斯", "mclaren", "McLaren", "迈凯伦车队", "领跑", "LEADER", "1:27.419", "1:26.803", false, SectorSplit("28.104", SectorState.PERSONAL_BEST), SectorSplit("35.912", SectorState.OVERALL_BEST), SectorSplit("23.403", SectorState.PERSONAL_BEST), TireCompound.HARD, 28, 1, 326),
            TimingEntry(2, "55", "sainz", "SAI", "Carlos Sainz", "卡洛斯·塞恩斯", "ferrari", "Ferrari", "法拉利车队", "+5.832", "+5.832", "1:27.604", "1:26.912", false, SectorSplit("28.211", SectorState.NORMAL), SectorSplit("36.040", SectorState.NORMAL), SectorSplit("23.353", SectorState.OVERALL_BEST), TireCompound.HARD, 31, 1, 329),
            TimingEntry(3, "16", "leclerc", "LEC", "Charles Leclerc", "夏尔·勒克莱尔", "ferrari", "Ferrari", "法拉利车队", "+31.928", "+26.096", "1:27.288", "1:26.645", false, SectorSplit("28.055", SectorState.PERSONAL_BEST), SectorSplit("35.891", SectorState.PERSONAL_BEST), SectorSplit("23.342", SectorState.NORMAL), TireCompound.HARD, 36, 1, 331),
            TimingEntry(4, "44", "hamilton", "HAM", "Lewis Hamilton", "刘易斯·汉密尔顿", "mercedes", "Mercedes-AMG", "梅赛德斯车队", "+36.483", "+4.555", "1:26.902", "1:26.410", false, SectorSplit("27.988", SectorState.PERSONAL_BEST), SectorSplit("35.720", SectorState.PERSONAL_BEST), SectorSplit("23.194", SectorState.PERSONAL_BEST), TireCompound.MEDIUM, 18, 1, 334),
            TimingEntry(5, "63", "russell", "RUS", "George Russell", "乔治·拉塞尔", "mercedes", "Mercedes-AMG", "梅赛德斯车队", "+37.538", "+1.055", "1:27.515", "1:27.018", false, SectorSplit("28.190", SectorState.NORMAL), SectorSplit("35.980", SectorState.NORMAL), SectorSplit("23.345", SectorState.NORMAL), TireCompound.HARD, 29, 1, 328),
            TimingEntry(6, "1", "max_verstappen", "VER", "Max Verstappen", "马克斯·维斯塔潘", "red_bull", "Red Bull Racing", "红牛车队", "+49.847", "+12.309", "1:27.190", "1:26.382", false, SectorSplit("28.012", SectorState.NORMAL), SectorSplit("35.844", SectorState.PERSONAL_BEST), SectorSplit("23.334", SectorState.NORMAL), TireCompound.HARD, 26, 1, 327),
            TimingEntry(7, "10", "gasly", "GAS", "Pierre Gasly", "皮埃尔·加斯利", "alpine", "Alpine", "阿尔卑斯车队", "+72.560", "+22.713", "1:28.144", "1:27.441", false, SectorSplit("28.401", SectorState.NORMAL), SectorSplit("36.280", SectorState.NORMAL), SectorSplit("23.463", SectorState.NORMAL), TireCompound.HARD, 38, 1, 324),
            TimingEntry(8, "27", "hulkenberg", "HUL", "Nico Hülkenberg", "尼科·霍肯伯格", "haas", "Haas F1 Team", "哈斯车队", "+75.554", "+2.994", "1:28.209", "1:27.519", false, SectorSplit("28.415", SectorState.NORMAL), SectorSplit("36.310", SectorState.NORMAL), SectorSplit("23.484", SectorState.NORMAL), TireCompound.HARD, 40, 1, 323),
            TimingEntry(9, "14", "alonso", "ALO", "Fernando Alonso", "费尔南多·阿隆索", "aston_martin", "Aston Martin", "阿斯顿马丁车队", "+82.373", "+6.819", "1:28.033", "1:27.320", false, SectorSplit("28.310", SectorState.NORMAL), SectorSplit("36.215", SectorState.NORMAL), SectorSplit("23.508", SectorState.NORMAL), TireCompound.HARD, 19, 2, 325),
            TimingEntry(10, "81", "piastri", "PIA", "Oscar Piastri", "奥斯卡·皮亚斯特里", "mclaren", "McLaren", "迈凯伦车队", "+83.821", "+1.448", "1:26.101", "1:25.637", true, SectorSplit("27.840", SectorState.OVERALL_BEST), SectorSplit("35.612", SectorState.OVERALL_BEST), SectorSplit("22.999", SectorState.OVERALL_BEST), TireCompound.HARD, 22, 2, 336),
            TimingEntry(11, "23", "albon", "ALB", "Alexander Albon", "亚历山大·阿尔本", "williams", "Williams", "威廉姆斯车队", "+1 LAP", "+1 LAP", "1:28.601", "1:27.910", false, SectorSplit("28.510", SectorState.NORMAL), SectorSplit("36.490", SectorState.NORMAL), SectorSplit("23.601", SectorState.NORMAL), TireCompound.HARD, 35, 1, 328),
            TimingEntry(12, "22", "tsunoda", "TSU", "Yuki Tsunoda", "角田裕毅", "rb", "Racing Bulls", "小红牛车队", "+1 LAP", "+2.104", "1:28.754", "1:28.012", false, SectorSplit("28.544", SectorState.NORMAL), SectorSplit("36.533", SectorState.NORMAL), SectorSplit("23.677", SectorState.NORMAL), TireCompound.HARD, 33, 1, 322),
        )
        return LiveSessionSnapshot(
            season = 2024,
            round = 24,
            raceName = "阿布扎比大奖赛",
            circuitName = "亚斯码头赛道",
            countryName = "阿联酋",
            sessionName = "正赛回放档案",
            currentLap = 58,
            totalLaps = 58,
            flagStatus = TrackFlagStatus.CHEQUERED,
            isLiveNow = false,
            source = DataSourceKind.ARCHIVE_FALLBACK,
            lastUpdatedLabel = currentClockLabel(),
            weatherTempC = "27°C",
            trackTempC = "31°C",
            timings = sampleTimings,
            raceControlFeed = listOf(
                RaceControlEntry("fb1", "18:32:10", 58, "FLAG", "CHEQUERED", "格子旗挥动！迈凯伦车队锁死2024年度车队总冠军。"),
                RaceControlEntry("fb2", "18:24:05", 54, "DRS", null, "4号车 NOR 与 55号车 SAI 差距拉大至 4.8 秒。"),
                RaceControlEntry("fb3", "18:18:40", 51, "OTHER", null, "81号车 PIA 刷出全场最快单圈 1:25.637。"),
                RaceControlEntry("fb4", "17:42:15", 34, "FLAG", "GREEN", "第二赛段清理完毕，赛道恢复绿旗。"),
                RaceControlEntry("fb5", "17:39:02", 32, "FLAG", "YELLOW", "第9弯短暂黄旗警告，慢车驶离赛车线。"),
            ),
            raceChart = RaceChartBuilder.buildArchiveRaceChart(sampleTimings, 58, 58),
        )
    }

    private fun buildArchiveFallbackStandings(): StandingsSnapshot {
        val drivers = listOf(
            DriverStanding(1, 437.0, 9, "max_verstappen", "1", "VER", "Max Verstappen", "马克斯·维斯塔潘", "荷兰", "red_bull", "Red Bull Racing", "红牛车队"),
            DriverStanding(2, 374.0, 4, "norris", "4", "NOR", "Lando Norris", "兰多·诺里斯", "英国", "mclaren", "McLaren", "迈凯伦车队"),
            DriverStanding(3, 356.0, 3, "leclerc", "16", "LEC", "Charles Leclerc", "夏尔·勒克莱尔", "摩纳哥", "ferrari", "Ferrari", "法拉利车队"),
            DriverStanding(4, 292.0, 2, "piastri", "81", "PIA", "Oscar Piastri", "奥斯卡·皮亚斯特里", "澳大利亚", "mclaren", "McLaren", "迈凯伦车队"),
            DriverStanding(5, 290.0, 2, "sainz", "55", "SAI", "Carlos Sainz", "卡洛斯·塞恩斯", "西班牙", "ferrari", "Ferrari", "法拉利车队"),
            DriverStanding(6, 245.0, 2, "russell", "63", "RUS", "George Russell", "乔治·拉塞尔", "英国", "mercedes", "Mercedes-AMG", "梅赛德斯车队"),
            DriverStanding(7, 223.0, 2, "hamilton", "44", "HAM", "Lewis Hamilton", "刘易斯·汉密尔顿", "英国", "mercedes", "Mercedes-AMG", "梅赛德斯车队"),
            DriverStanding(8, 152.0, 0, "perez", "11", "PER", "Sergio Pérez", "塞尔吉奥·佩雷兹", "墨西哥", "red_bull", "Red Bull Racing", "红牛车队"),
            DriverStanding(9, 70.0, 0, "alonso", "14", "ALO", "Fernando Alonso", "费尔南多·阿隆索", "西班牙", "aston_martin", "Aston Martin", "阿斯顿马丁车队"),
            DriverStanding(10, 42.0, 0, "gasly", "10", "GAS", "Pierre Gasly", "皮埃尔·加斯利", "法国", "alpine", "Alpine", "阿尔卑斯车队"),
            DriverStanding(11, 41.0, 0, "hulkenberg", "27", "HUL", "Nico Hülkenberg", "尼科·霍肯伯格", "德国", "haas", "Haas F1 Team", "哈斯车队"),
            DriverStanding(12, 30.0, 0, "tsunoda", "22", "TSU", "Yuki Tsunoda", "角田裕毅", "日本", "rb", "Racing Bulls", "小红牛车队"),
            DriverStanding(13, 24.0, 0, "stroll", "18", "STR", "Lance Stroll", "兰斯·斯托尔", "加拿大", "aston_martin", "Aston Martin", "阿斯顿马丁车队"),
            DriverStanding(14, 23.0, 0, "ocon", "31", "OCO", "Esteban Ocon", "埃斯特班·奥康", "法国", "alpine", "Alpine", "阿尔卑斯车队"),
            DriverStanding(15, 12.0, 0, "albon", "23", "ALB", "Alexander Albon", "亚历山大·阿尔本", "泰国", "williams", "Williams", "威廉姆斯车队"),
            DriverStanding(16, 7.0, 0, "bearman", "87", "BEA", "Oliver Bearman", "奥利弗·贝尔曼", "英国", "haas", "Haas F1 Team", "哈斯车队"),
            DriverStanding(17, 4.0, 0, "lawson", "30", "LAW", "Liam Lawson", "利亚姆·劳森", "新西兰", "rb", "Racing Bulls", "小红牛车队"),
        )
        val constructors = listOf(
            ConstructorStanding(1, 666.0, 6, "mclaren", "McLaren", "迈凯伦车队", "英国", "英国 · 沃金"),
            ConstructorStanding(2, 652.0, 5, "ferrari", "Ferrari", "法拉利车队", "意大利", "意大利 · 马拉内罗"),
            ConstructorStanding(3, 589.0, 9, "red_bull", "Red Bull Racing", "红牛车队", "奥地利", "英国 · 米尔顿凯恩斯"),
            ConstructorStanding(4, 468.0, 4, "mercedes", "Mercedes-AMG", "梅赛德斯车队", "德国", "英国 · 布莱克利"),
            ConstructorStanding(5, 94.0, 0, "aston_martin", "Aston Martin", "阿斯顿马丁车队", "英国", "英国 · 银石"),
            ConstructorStanding(6, 65.0, 0, "alpine", "Alpine", "阿尔卑斯车队", "法国", "英国 · 恩斯通"),
            ConstructorStanding(7, 58.0, 0, "haas", "Haas F1 Team", "哈斯车队", "美国", "美国 · 坎纳波利斯"),
            ConstructorStanding(8, 46.0, 0, "rb", "Racing Bulls", "小红牛车队", "意大利", "意大利 · 法恩莎"),
            ConstructorStanding(9, 17.0, 0, "williams", "Williams", "威廉姆斯车队", "英国", "英国 · 格罗夫"),
            ConstructorStanding(10, 4.0, 0, "sauber", "Kick Sauber", "索伯车队", "瑞士", "瑞士 · 欣维尔"),
        )
        return StandingsSnapshot(
            season = "2024",
            round = "24",
            source = DataSourceKind.ARCHIVE_FALLBACK,
            lastUpdatedLabel = currentClockLabel(),
            drivers = drivers,
            constructors = constructors,
        )
    }

    private fun buildSector(value: Double?, personalBest: Double?, overallBest: Double?): SectorSplit {
        if (value == null) return SectorSplit("--", SectorState.NORMAL)
        val state = when {
            overallBest != null && kotlin.math.abs(value - overallBest) < 0.002 -> SectorState.OVERALL_BEST
            personalBest != null && kotlin.math.abs(value - personalBest) < 0.002 -> SectorState.PERSONAL_BEST
            else -> SectorState.NORMAL
        }
        return SectorSplit(String.format(Locale.US, "%.2f", value), state)
    }

    private fun formatSeconds(seconds: Double?): String {
        if (seconds == null || seconds <= 0.0) return "--"
        val mins = (seconds / 60).toInt()
        val rem = seconds - mins * 60
        return if (mins > 0) {
            String.format(Locale.US, "%d:%06.3f", mins, rem)
        } else {
            String.format(Locale.US, "%.3f", rem)
        }
    }

    private fun translateSessionName(name: String): String = when {
        name.contains("Race", ignoreCase = true) -> "正赛"
        name.contains("Sprint Qualifying", ignoreCase = true) -> "冲刺排位"
        name.contains("Sprint", ignoreCase = true) -> "冲刺赛"
        name.contains("Qualifying", ignoreCase = true) -> "排位赛"
        name.contains("Practice 1", ignoreCase = true) -> "一练 FP1"
        name.contains("Practice 2", ignoreCase = true) -> "二练 FP2"
        name.contains("Practice 3", ignoreCase = true) -> "三练 FP3"
        else -> name
    }

    private fun translateNationality(nat: String?): String = when (nat?.lowercase()) {
        "dutch" -> "荷兰"
        "british" -> "英国"
        "monegasque" -> "摩纳哥"
        "australian" -> "澳大利亚"
        "spanish" -> "西班牙"
        "mexican" -> "墨西哥"
        "french" -> "法国"
        "german" -> "德国"
        "canadian" -> "加拿大"
        "japanese" -> "日本"
        "thai" -> "泰国"
        "danish" -> "丹麦"
        "finnish" -> "芬兰"
        "chinese" -> "中国"
        "italian" -> "意大利"
        "brazilian" -> "巴西"
        "new zealander" -> "新西兰"
        "argentine" -> "阿根廷"
        "austrian" -> "奥地利"
        "swiss" -> "瑞士"
        "american" -> "美国"
        else -> nat ?: "国际"
    }

    private suspend fun fetchOpenF1TrackMap(
        sessionKey: Int,
        leaderNumber: Int,
        refMillis: Long,
    ): TrackMapData? = coroutineScope {
        val outlineStart = formatIsoUtc(refMillis - 115_000L)
        val carsStart = formatIsoUtc(refMillis - 12_000L)
        val endIso = formatIsoUtc(refMillis)

        val outlineDef = async {
            runCatching {
                openF1Api.getLocation(
                    sessionKey = sessionKey,
                    driverNumber = leaderNumber,
                    dateGte = outlineStart,
                    dateLte = endIso,
                )
            }.getOrDefault(emptyList())
        }
        val carsDef = async {
            runCatching {
                openF1Api.getLocation(
                    sessionKey = sessionKey,
                    dateGte = carsStart,
                    dateLte = endIso,
                )
            }.getOrDefault(emptyList())
        }

        val rawOutline = outlineDef.await().filter { it.x != 0.0 || it.y != 0.0 }
        val rawCars = carsDef.await().filter { it.x != 0.0 || it.y != 0.0 }
        if (rawOutline.size < 20) return@coroutineScope null

        val allX = rawOutline.map { it.x } + rawCars.map { it.x }
        val allY = rawOutline.map { it.y } + rawCars.map { it.y }
        val minX = allX.minOrNull() ?: return@coroutineScope null
        val maxX = allX.maxOrNull() ?: return@coroutineScope null
        val minY = allY.minOrNull() ?: return@coroutineScope null
        val maxY = allY.maxOrNull() ?: return@coroutineScope null
        val span = maxOf(maxX - minX, maxY - minY, 1.0)
        val xOffset = (span - (maxX - minX)) / 2.0
        val yOffset = (span - (maxY - minY)) / 2.0

        val step = (rawOutline.size / 180).coerceAtLeast(1)
        val normalizedOutline = rawOutline.filterIndexed { i, _ -> i % step == 0 }.map { pt ->
            TrackPoint(
                x = ((pt.x - minX + xOffset) / span).toFloat().coerceIn(0f, 1f),
                y = (1.0 - (pt.y - minY + yOffset) / span).toFloat().coerceIn(0f, 1f),
            )
        }

        val latestByDriver = rawCars
            .groupBy { it.driverNumber }
            .mapValues { (num, list) ->
                val latest = list.maxByOrNull { it.date.orEmpty() }!!
                DriverTrackPosition(
                    driverNumber = num.toString(),
                    x = ((latest.x - minX + xOffset) / span).toFloat().coerceIn(0f, 1f),
                    y = (1.0 - (latest.y - minY + yOffset) / span).toFloat().coerceIn(0f, 1f),
                )
            }
            .mapKeys { it.key.toString() }

        TrackMapData(
            outline = normalizedOutline,
            driverPositions = latestByDriver,
            isRealGps = latestByDriver.isNotEmpty(),
        )
    }

    private fun parseIsoMillis(iso: String?): Long? {
        if (iso.isNullOrBlank()) return null
        val cleaned = iso.substringBefore("+").substringBefore("Z")
        return runCatching {
            val fmt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
            fmt.timeZone = TimeZone.getTimeZone("UTC")
            fmt.parse(cleaned)?.time
        }.getOrNull()
    }

    private fun formatIsoUtc(millis: Long): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
        fmt.timeZone = TimeZone.getTimeZone("UTC")
        return fmt.format(Date(millis))
    }

    private fun currentClockLabel(): String =
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
}
