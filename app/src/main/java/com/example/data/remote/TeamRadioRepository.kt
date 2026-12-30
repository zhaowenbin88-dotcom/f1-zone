package com.example.data.remote

import android.net.Uri
import com.example.data.local.F1DriverArchive
import com.example.data.local.F1TeamArchive
import com.example.data.model.RadioSessionOption
import com.example.data.model.TeamRadioClip
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.Locale
import java.util.concurrent.TimeUnit

object TeamRadioRepository {
    val availableYears: List<Int> = listOf(2026, 2025, 2024, 2023)

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                chain.proceed(
                    chain.request().newBuilder()
                        .header("User-Agent", "F1ZoneAndroid/1.0")
                        .build(),
                )
            }
            .build()
    }

    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .add(OpenF1IntervalDtoAdapter())
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    private val openF1Api: OpenF1ApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.openf1.org/v1/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(OpenF1ApiService::class.java)
    }

    suspend fun fetchSessions(year: Int): List<RadioSessionOption> = withContext(Dispatchers.IO) {
        val raw = openF1Api.getSessions(year = year)
        raw
            .filter { session ->
                val name = session.sessionName.lowercase(Locale.US)
                name == "race" || name == "qualifying" || name == "sprint"
            }
            .sortedByDescending { it.dateStart.orEmpty() }
            .map { dto ->
                RadioSessionOption(
                    sessionKey = dto.sessionKey,
                    year = dto.year,
                    countryName = dto.countryName.orEmpty(),
                    circuitShortName = dto.circuitShortName.orEmpty(),
                    sessionName = translateSessionName(dto.sessionName),
                    dateStart = dto.dateStart.orEmpty().take(10),
                )
            }
            .take(40)
    }

    suspend fun fetchTeamRadioForSession(sessionKey: Int): List<TeamRadioClip> = withContext(Dispatchers.IO) {
        coroutineScope {
            val driversDeferred = async {
                runCatching { openF1Api.getDrivers(sessionKey) }.getOrDefault(emptyList())
            }
            val radioDeferred = async {
                openF1Api.getTeamRadio(sessionKey)
            }

            val driversByNumber = driversDeferred.await().associateBy { it.driverNumber }
            val radios = radioDeferred.await()

            radios
                .mapNotNull { dto ->
                    val safeUrl = resolveSafeAudioUrl(dto.recordingUrl) ?: return@mapNotNull null
                    val driverDto = driversByNumber[dto.driverNumber]
                    val fullName = driverDto?.fullName?.trim().orEmpty()
                    val code = driverDto?.nameAcronym?.uppercase(Locale.US)
                        ?: fullName.take(3).uppercase(Locale.US).ifBlank { "#${dto.driverNumber}" }
                    val normDriverId = F1DriverArchive.normalizeDriverId(null, code, fullName)
                    val chineseName = F1DriverArchive.driverChineseName(normDriverId, code, fullName)
                        .ifBlank { "#${dto.driverNumber}" }
                    val teamId = F1TeamArchive.normalizeConstructorId(null, driverDto?.teamName)
                    val teamChineseName = F1TeamArchive.teamChineseName(teamId)
                        .ifBlank { driverDto?.teamName.orEmpty() }

                    TeamRadioClip(
                        id = "${dto.sessionKey}_${dto.driverNumber}_${dto.date.orEmpty()}_${safeUrl.hashCode()}",
                        sessionKey = dto.sessionKey,
                        driverNumber = dto.driverNumber,
                        driverCode = code,
                        driverName = fullName.ifBlank { code },
                        driverChineseName = chineseName,
                        constructorId = teamId,
                        teamChineseName = teamChineseName,
                        timestampLabel = formatRadioTimestamp(dto.date),
                        recordingUrl = safeUrl,
                    )
                }
                .sortedByDescending { it.timestampLabel }
                .take(120)
        }
    }

    /**
     * Strictly allows HTTPS audio URLs from official F1 / OpenF1 hosts.
     */
    fun resolveSafeAudioUrl(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        val uri = runCatching { Uri.parse(raw.trim()) }.getOrNull() ?: return null
        if (uri.scheme?.lowercase(Locale.US) != "https") return null
        val host = uri.host?.lowercase(Locale.US).orEmpty()
        val allowed = host == "livetiming.formula1.com" ||
            host.endsWith(".formula1.com") ||
            host == "api.openf1.org"
        return if (allowed) raw.trim() else null
    }

    private fun translateSessionName(raw: String): String = when (raw.lowercase(Locale.US)) {
        "race" -> "正赛"
        "qualifying" -> "排位赛"
        "sprint" -> "冲刺赛"
        "sprint qualifying", "sprint shootout" -> "冲刺排位"
        else -> raw
    }

    private fun formatRadioTimestamp(isoDate: String?): String {
        if (isoDate.isNullOrBlank()) return "--:--:--"
        // Extract HH:mm:ss cleanly without risking timezone parsing exceptions across API levels
        val timePart = isoDate.substringAfter('T', "")
            .substringBefore('.')
            .substringBefore('+')
            .substringBefore('Z')
        return timePart.ifBlank { isoDate.take(19) }
    }
}
