package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.DriverProfile
import com.example.data.model.LiveSessionSnapshot
import com.example.data.model.RaceResultDetail
import com.example.data.model.SeasonRaceSummary
import com.example.data.model.StandingsSnapshot
import com.example.data.model.TeamProfile
import com.example.data.model.UiState
import com.example.data.remote.CircuitWeatherInfo
import com.example.data.remote.CircuitWeatherRepository
import com.example.data.repository.F1Repository
import com.example.data.repository.HistoricalResultsRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class F1ViewModel(
    private val repository: F1Repository = F1Repository(),
    private val historyRepository: HistoricalResultsRepository = HistoricalResultsRepository(),
) : ViewModel() {

    val availableSeasons: List<String> = (2026 downTo 1950).map { it.toString() }

    private val _selectedSeason = MutableStateFlow("2026")
    val selectedSeason: StateFlow<String> = _selectedSeason.asStateFlow()

    private val _liveState = MutableStateFlow<UiState<LiveSessionSnapshot>>(UiState.Loading)
    val liveState: StateFlow<UiState<LiveSessionSnapshot>> = _liveState.asStateFlow()

    private val _standingsState = MutableStateFlow<UiState<StandingsSnapshot>>(UiState.Loading)
    val standingsState: StateFlow<UiState<StandingsSnapshot>> = _standingsState.asStateFlow()

    private val _seasonRacesState = MutableStateFlow<UiState<List<SeasonRaceSummary>>>(UiState.Loading)
    val seasonRacesState: StateFlow<UiState<List<SeasonRaceSummary>>> = _seasonRacesState.asStateFlow()

    private val _raceDetailState = MutableStateFlow<UiState<RaceResultDetail>>(UiState.Loading)
    val raceDetailState: StateFlow<UiState<RaceResultDetail>> = _raceDetailState.asStateFlow()

    private val _teams = MutableStateFlow<List<TeamProfile>>(repository.getAllTeams())
    val teams: StateFlow<List<TeamProfile>> = _teams.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _circuitWeatherState = MutableStateFlow<UiState<List<CircuitWeatherInfo>>>(UiState.Loading)
    val circuitWeatherState: StateFlow<UiState<List<CircuitWeatherInfo>>> = _circuitWeatherState.asStateFlow()

    init {
        refreshAll()
        startAutoPollLoop()
    }

    fun refreshAll() {
        viewModelScope.launch {
            _isRefreshing.value = true
            val liveJob = launch {
                val snapshot = repository.fetchLiveSession()
                _liveState.value = UiState.Success(snapshot)
            }
            val season = _selectedSeason.value
            val standingsJob = launch {
                val snapshot = historyRepository.fetchStandingsForSeason(season)
                if (snapshot.drivers.size <= 1) {
                    val liveStandings = repository.fetchStandings()
                    _standingsState.value = UiState.Success(liveStandings)
                } else {
                    _standingsState.value = UiState.Success(snapshot)
                }
                _teams.value = repository.getAllTeams()
            }
            val racesJob = launch {
                val races = historyRepository.fetchSeasonRaces(season)
                _seasonRacesState.value = UiState.Success(races)
            }
            val weatherJob = launch {
                fetchCircuitWeatherInternal()
            }
            liveJob.join()
            standingsJob.join()
            racesJob.join()
            weatherJob.join()
            _isRefreshing.value = false
        }
    }

    fun selectSeason(season: String) {
        if (_selectedSeason.value == season && _standingsState.value is UiState.Success) return
        _selectedSeason.value = season
        viewModelScope.launch {
            _standingsState.value = UiState.Loading
            _seasonRacesState.value = UiState.Loading
            val stJob = launch {
                val snapshot = historyRepository.fetchStandingsForSeason(season)
                _standingsState.value = UiState.Success(snapshot)
            }
            val racesJob = launch {
                val races = historyRepository.fetchSeasonRaces(season)
                _seasonRacesState.value = UiState.Success(races)
            }
            stJob.join()
            racesJob.join()
        }
    }

    fun loadRaceDetail(season: String, round: Int) {
        viewModelScope.launch {
            _raceDetailState.value = UiState.Loading
            val detail = historyRepository.fetchRaceResultDetail(season, round)
            _raceDetailState.value = if (detail != null) {
                UiState.Success(detail)
            } else {
                UiState.Error("暂时无法获取 ${season} 第 ${round} 站成绩，请检查网络后重试")
            }
        }
    }

    fun refreshLive() {
        viewModelScope.launch {
            _isRefreshing.value = true
            val liveJob = launch {
                val snapshot = repository.fetchLiveSession()
                _liveState.value = UiState.Success(snapshot)
            }
            val weatherJob = launch {
                fetchCircuitWeatherInternal()
            }
            liveJob.join()
            weatherJob.join()
            _isRefreshing.value = false
        }
    }

    fun refreshWeather() {
        viewModelScope.launch {
            fetchCircuitWeatherInternal()
        }
    }

    private suspend fun fetchCircuitWeatherInternal() {
        if (_circuitWeatherState.value !is UiState.Success) {
            _circuitWeatherState.value = UiState.Loading
        }
        runCatching { CircuitWeatherRepository.fetchAllCircuitWeather() }
            .onSuccess { list ->
                if (list.isNotEmpty()) {
                    _circuitWeatherState.value = UiState.Success(list)
                } else if (_circuitWeatherState.value !is UiState.Success) {
                    _circuitWeatherState.value = UiState.Error("暂未获取到赛道天气数据")
                }
            }
            .onFailure {
                if (_circuitWeatherState.value !is UiState.Success) {
                    _circuitWeatherState.value = UiState.Error("无法同步赛道天气，请检查网络后重试")
                }
            }
    }

    fun getDriverProfile(driverId: String): DriverProfile = repository.getDriverProfile(driverId)

    fun getTeamProfile(constructorId: String): TeamProfile = repository.getTeamProfile(constructorId)

    fun getDriversForTeam(constructorId: String): List<DriverProfile> =
        repository.getDriversForTeam(constructorId)

    private fun startAutoPollLoop() {
        viewModelScope.launch {
            while (isActive) {
                delay(15_000L)
                val current = _liveState.value
                if (current is UiState.Success && current.data.isLiveNow) {
                    val snapshot = repository.fetchLiveSession()
                    _liveState.value = UiState.Success(snapshot)
                }
            }
        }
    }
}
