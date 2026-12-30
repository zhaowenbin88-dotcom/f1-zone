package com.example.data.remote

import com.squareup.moshi.FromJson
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.JsonQualifier
import com.squareup.moshi.JsonReader
import com.squareup.moshi.JsonWriter
import com.squareup.moshi.ToJson
import retrofit2.http.GET
import retrofit2.http.Query

class OpenF1IntervalDtoAdapter {
    @FromJson
    fun fromJson(reader: JsonReader): OpenF1IntervalDto {
        var driverNumber = 0
        var gapToLeader: String? = null
        var interval: String? = null
        var date: String? = null
        reader.beginObject()
        while (reader.hasNext()) {
            when (reader.nextName()) {
                "driver_number" -> driverNumber = when (reader.peek()) {
                    JsonReader.Token.NUMBER -> reader.nextInt()
                    else -> {
                        reader.skipValue()
                        0
                    }
                }
                "gap_to_leader" -> gapToLeader = readFlexibleString(reader)
                "interval" -> interval = readFlexibleString(reader)
                "date" -> date = readFlexibleString(reader)
                else -> reader.skipValue()
            }
        }
        reader.endObject()
        return OpenF1IntervalDto(
            driverNumber = driverNumber,
            gapToLeader = gapToLeader,
            interval = interval,
            date = date,
        )
    }

    @ToJson
    fun toJson(writer: JsonWriter, value: OpenF1IntervalDto) {
        writer.beginObject()
        writer.name("driver_number").value(value.driverNumber)
        writer.name("gap_to_leader").value(value.gapToLeader)
        writer.name("interval").value(value.interval)
        writer.name("date").value(value.date)
        writer.endObject()
    }

    private fun readFlexibleString(reader: JsonReader): String? = when (reader.peek()) {
        JsonReader.Token.STRING -> reader.nextString()
        JsonReader.Token.NUMBER -> {
            val number = reader.nextDouble()
            if (number == 0.0) "0.000" else String.format(java.util.Locale.US, "+%.3f", number)
        }
        JsonReader.Token.NULL -> {
            reader.nextNull<Unit>()
            null
        }
        else -> {
            reader.skipValue()
            null
        }
    }
}

interface OpenF1ApiService {
    @GET("sessions")
    suspend fun getSessions(
        @Query("session_key") sessionKey: String? = null,
        @Query("year") year: Int? = null,
        @Query("session_name") sessionName: String? = null,
    ): List<OpenF1SessionDto>

    @GET("drivers")
    suspend fun getDrivers(
        @Query("session_key") sessionKey: Int,
    ): List<OpenF1DriverDto>

    @GET("position")
    suspend fun getPositions(
        @Query("session_key") sessionKey: Int,
    ): List<OpenF1PositionDto>

    @GET("intervals")
    suspend fun getIntervals(
        @Query("session_key") sessionKey: Int,
    ): List<OpenF1IntervalDto>

    @GET("laps")
    suspend fun getLaps(
        @Query("session_key") sessionKey: Int,
    ): List<OpenF1LapDto>

    @GET("stints")
    suspend fun getStints(
        @Query("session_key") sessionKey: Int,
    ): List<OpenF1StintDto>

    @GET("race_control")
    suspend fun getRaceControl(
        @Query("session_key") sessionKey: Int,
    ): List<OpenF1RaceControlDto>

    @GET("weather")
    suspend fun getWeather(
        @Query("session_key") sessionKey: Int,
    ): List<OpenF1WeatherDto>

    @GET("location")
    suspend fun getLocation(
        @Query("session_key") sessionKey: Int,
        @Query("driver_number") driverNumber: Int? = null,
        @Query("date>=") dateGte: String? = null,
        @Query("date<=") dateLte: String? = null,
    ): List<OpenF1LocationDto>

    @GET("team_radio")
    suspend fun getTeamRadio(
        @Query("session_key") sessionKey: Int,
        @Query("driver_number") driverNumber: Int? = null,
    ): List<OpenF1TeamRadioDto>
}

@JsonClass(generateAdapter = true)
data class OpenF1SessionDto(
    @Json(name = "session_key") val sessionKey: Int = 0,
    @Json(name = "session_name") val sessionName: String = "",
    @Json(name = "session_type") val sessionType: String? = null,
    @Json(name = "date_start") val dateStart: String? = null,
    @Json(name = "date_end") val dateEnd: String? = null,
    @Json(name = "country_name") val countryName: String? = null,
    @Json(name = "circuit_short_name") val circuitShortName: String? = null,
    @Json(name = "location") val location: String? = null,
    @Json(name = "year") val year: Int = 2025,
)

@JsonClass(generateAdapter = true)
data class OpenF1DriverDto(
    @Json(name = "driver_number") val driverNumber: Int = 0,
    @Json(name = "broadcast_name") val broadcastName: String? = null,
    @Json(name = "full_name") val fullName: String? = null,
    @Json(name = "name_acronym") val nameAcronym: String? = null,
    @Json(name = "team_name") val teamName: String? = null,
    @Json(name = "team_colour") val teamColour: String? = null,
)

@JsonClass(generateAdapter = true)
data class OpenF1PositionDto(
    @Json(name = "driver_number") val driverNumber: Int = 0,
    @Json(name = "position") val position: Int = 0,
    @Json(name = "date") val date: String? = null,
)

data class OpenF1IntervalDto(
    val driverNumber: Int = 0,
    val gapToLeader: String? = null,
    val interval: String? = null,
    val date: String? = null,
)

@JsonClass(generateAdapter = true)
data class OpenF1LapDto(
    @Json(name = "driver_number") val driverNumber: Int = 0,
    @Json(name = "lap_number") val lapNumber: Int = 0,
    @Json(name = "lap_duration") val lapDuration: Double? = null,
    @Json(name = "duration_sector_1") val durationSector1: Double? = null,
    @Json(name = "duration_sector_2") val durationSector2: Double? = null,
    @Json(name = "duration_sector_3") val durationSector3: Double? = null,
    @Json(name = "st_speed") val stSpeed: Int? = null,
    @Json(name = "is_pit_out_lap") val isPitOutLap: Boolean? = null,
)

@JsonClass(generateAdapter = true)
data class OpenF1StintDto(
    @Json(name = "driver_number") val driverNumber: Int = 0,
    @Json(name = "stint_number") val stintNumber: Int = 1,
    @Json(name = "compound") val compound: String? = null,
    @Json(name = "lap_start") val lapStart: Int? = null,
    @Json(name = "lap_end") val lapEnd: Int? = null,
    @Json(name = "tyre_age_at_start") val tyreAgeAtStart: Int? = null,
)

@JsonClass(generateAdapter = true)
data class OpenF1RaceControlDto(
    @Json(name = "date") val date: String? = null,
    @Json(name = "lap_number") val lapNumber: Int? = null,
    @Json(name = "category") val category: String? = null,
    @Json(name = "flag") val flag: String? = null,
    @Json(name = "message") val message: String? = null,
)

@JsonClass(generateAdapter = true)
data class OpenF1WeatherDto(
    @Json(name = "air_temperature") val airTemperature: Double? = null,
    @Json(name = "track_temperature") val trackTemperature: Double? = null,
)

@JsonClass(generateAdapter = true)
data class OpenF1LocationDto(
    @Json(name = "driver_number") val driverNumber: Int = 0,
    @Json(name = "date") val date: String? = null,
    @Json(name = "x") val x: Double = 0.0,
    @Json(name = "y") val y: Double = 0.0,
    @Json(name = "z") val z: Double = 0.0,
)

@JsonClass(generateAdapter = true)
data class OpenF1TeamRadioDto(
    @Json(name = "session_key") val sessionKey: Int = 0,
    @Json(name = "meeting_key") val meetingKey: Int? = null,
    @Json(name = "driver_number") val driverNumber: Int = 0,
    @Json(name = "date") val date: String? = null,
    @Json(name = "recording_url") val recordingUrl: String? = null,
)
