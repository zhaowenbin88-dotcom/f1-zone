package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Path

interface JolpicaApiService {
    @GET("current/driverStandings.json")
    suspend fun getCurrentDriverStandings(): JolpicaResponse

    @GET("{season}/driverStandings.json")
    suspend fun getSeasonDriverStandings(@Path("season") season: String): JolpicaResponse

    @GET("current/constructorStandings.json")
    suspend fun getCurrentConstructorStandings(): JolpicaResponse

    @GET("{season}/constructorStandings.json")
    suspend fun getSeasonConstructorStandings(@Path("season") season: String): JolpicaResponse

    @GET("current/last/results.json")
    suspend fun getLatestRaceResults(): JolpicaResponse

    @GET("{season}/last/results.json")
    suspend fun getSeasonLatestRaceResults(@Path("season") season: String): JolpicaResponse

    @GET("{season}.json")
    suspend fun getSeasonSchedule(@Path("season") season: String): JolpicaResponse

    @GET("{season}/{round}/results.json")
    suspend fun getRoundResults(
        @Path("season") season: String,
        @Path("round") round: Int,
    ): JolpicaResponse
}

@JsonClass(generateAdapter = true)
data class JolpicaResponse(
    @Json(name = "MRData") val mrData: MrDataDto? = null,
)

@JsonClass(generateAdapter = true)
data class MrDataDto(
    @Json(name = "StandingsTable") val standingsTable: StandingsTableDto? = null,
    @Json(name = "RaceTable") val raceTable: RaceTableDto? = null,
)

@JsonClass(generateAdapter = true)
data class StandingsTableDto(
    @Json(name = "season") val season: String? = null,
    @Json(name = "round") val round: String? = null,
    @Json(name = "StandingsLists") val standingsLists: List<StandingsListDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class StandingsListDto(
    @Json(name = "season") val season: String? = null,
    @Json(name = "round") val round: String? = null,
    @Json(name = "DriverStandings") val driverStandings: List<DriverStandingDto> = emptyList(),
    @Json(name = "ConstructorStandings") val constructorStandings: List<ConstructorStandingDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class DriverStandingDto(
    @Json(name = "position") val position: String? = null,
    @Json(name = "positionText") val positionText: String? = null,
    @Json(name = "points") val points: String? = null,
    @Json(name = "wins") val wins: String? = null,
    @Json(name = "Driver") val driver: JolpicaDriverDto? = null,
    @Json(name = "Constructors") val constructors: List<JolpicaConstructorDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class ConstructorStandingDto(
    @Json(name = "position") val position: String? = null,
    @Json(name = "points") val points: String? = null,
    @Json(name = "wins") val wins: String? = null,
    @Json(name = "Constructor") val constructor: JolpicaConstructorDto? = null,
)

@JsonClass(generateAdapter = true)
data class JolpicaDriverDto(
    @Json(name = "driverId") val driverId: String = "",
    @Json(name = "permanentNumber") val permanentNumber: String? = null,
    @Json(name = "code") val code: String? = null,
    @Json(name = "givenName") val givenName: String = "",
    @Json(name = "familyName") val familyName: String = "",
    @Json(name = "dateOfBirth") val dateOfBirth: String? = null,
    @Json(name = "nationality") val nationality: String? = null,
)

@JsonClass(generateAdapter = true)
data class JolpicaConstructorDto(
    @Json(name = "constructorId") val constructorId: String = "",
    @Json(name = "name") val name: String = "",
    @Json(name = "nationality") val nationality: String? = null,
)

@JsonClass(generateAdapter = true)
data class RaceTableDto(
    @Json(name = "season") val season: String? = null,
    @Json(name = "round") val round: String? = null,
    @Json(name = "Races") val races: List<RaceDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class RaceDto(
    @Json(name = "season") val season: String? = null,
    @Json(name = "round") val round: String? = null,
    @Json(name = "raceName") val raceName: String? = null,
    @Json(name = "Circuit") val circuit: CircuitDto? = null,
    @Json(name = "date") val date: String? = null,
    @Json(name = "Results") val results: List<RaceResultDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class CircuitDto(
    @Json(name = "circuitId") val circuitId: String? = null,
    @Json(name = "circuitName") val circuitName: String? = null,
    @Json(name = "Location") val location: LocationDto? = null,
)

@JsonClass(generateAdapter = true)
data class LocationDto(
    @Json(name = "locality") val locality: String? = null,
    @Json(name = "country") val country: String? = null,
)

@JsonClass(generateAdapter = true)
data class RaceResultDto(
    @Json(name = "number") val number: String? = null,
    @Json(name = "position") val position: String? = null,
    @Json(name = "positionText") val positionText: String? = null,
    @Json(name = "points") val points: String? = null,
    @Json(name = "Driver") val driver: JolpicaDriverDto? = null,
    @Json(name = "Constructor") val constructor: JolpicaConstructorDto? = null,
    @Json(name = "grid") val grid: String? = null,
    @Json(name = "laps") val laps: String? = null,
    @Json(name = "status") val status: String? = null,
    @Json(name = "Time") val time: ResultTimeDto? = null,
    @Json(name = "FastestLap") val fastestLap: FastestLapDto? = null,
)

@JsonClass(generateAdapter = true)
data class ResultTimeDto(
    @Json(name = "time") val time: String? = null,
)

@JsonClass(generateAdapter = true)
data class FastestLapDto(
    @Json(name = "rank") val rank: String? = null,
    @Json(name = "lap") val lap: String? = null,
    @Json(name = "Time") val time: ResultTimeDto? = null,
)
