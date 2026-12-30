package com.example.ui.viewmodel

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.RadioPlaybackStatus
import com.example.data.model.RadioPlayerState
import com.example.data.model.RadioSessionOption
import com.example.data.model.TeamRadioClip
import com.example.data.model.UiState
import com.example.data.remote.TeamRadioRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class TeamRadioViewModel : ViewModel() {
    val availableYears: List<Int> = TeamRadioRepository.availableYears

    private val _selectedYear = MutableStateFlow(2025)
    val selectedYear: StateFlow<Int> = _selectedYear.asStateFlow()

    private val _sessionsState = MutableStateFlow<UiState<List<RadioSessionOption>>>(UiState.Loading)
    val sessionsState: StateFlow<UiState<List<RadioSessionOption>>> = _sessionsState.asStateFlow()

    private val _selectedSession = MutableStateFlow<RadioSessionOption?>(null)
    val selectedSession: StateFlow<RadioSessionOption?> = _selectedSession.asStateFlow()

    private val _clipsState = MutableStateFlow<UiState<List<TeamRadioClip>>>(UiState.Loading)
    val clipsState: StateFlow<UiState<List<TeamRadioClip>>> = _clipsState.asStateFlow()

    private val _selectedDriverNumber = MutableStateFlow<Int?>(null)
    val selectedDriverNumber: StateFlow<Int?> = _selectedDriverNumber.asStateFlow()

    private val _playerState = MutableStateFlow(RadioPlayerState())
    val playerState: StateFlow<RadioPlayerState> = _playerState.asStateFlow()

    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null

    init {
        loadSessionsForYear(_selectedYear.value)
    }

    fun selectYear(year: Int) {
        if (_selectedYear.value == year && _sessionsState.value is UiState.Success) return
        stopPlayback()
        _selectedYear.value = year
        _selectedSession.value = null
        _selectedDriverNumber.value = null
        loadSessionsForYear(year)
    }

    fun loadSessionsForYear(year: Int = _selectedYear.value) {
        viewModelScope.launch {
            _sessionsState.value = UiState.Loading
            _clipsState.value = UiState.Loading
            runCatching { TeamRadioRepository.fetchSessions(year) }
                .onSuccess { list ->
                    _sessionsState.value = UiState.Success(list)
                    val firstRace = list.firstOrNull { it.sessionName == "正赛" } ?: list.firstOrNull()
                    if (firstRace != null) {
                        selectSession(firstRace)
                    } else if (year == 2026) {
                        // Fall back automatically to 2025 if 2026 sessions aren't published on OpenF1 yet
                        _selectedYear.value = 2025
                        loadSessionsForYear(2025)
                    } else {
                        _clipsState.value = UiState.Success(emptyList())
                    }
                }
                .onFailure { err ->
                    _sessionsState.value = UiState.Error(err.message ?: "无法读取 OpenF1 场次列表，请重试或切换「经典名言」。")
                    _clipsState.value = UiState.Error("请检查网络连接后重试。")
                }
        }
    }

    fun selectSession(session: RadioSessionOption) {
        stopPlayback()
        _selectedSession.value = session
        _selectedDriverNumber.value = null
        loadClipsForSession(session.sessionKey)
    }

    fun selectDriver(driverNumber: Int?) {
        _selectedDriverNumber.value = driverNumber
    }

    fun refreshClips() {
        val current = _selectedSession.value
        if (current != null) {
            loadClipsForSession(current.sessionKey)
        } else {
            loadSessionsForYear(_selectedYear.value)
        }
    }

    private fun loadClipsForSession(sessionKey: Int) {
        viewModelScope.launch {
            _clipsState.value = UiState.Loading
            runCatching { TeamRadioRepository.fetchTeamRadioForSession(sessionKey) }
                .onSuccess { clips ->
                    _clipsState.value = UiState.Success(clips)
                }
                .onFailure { err ->
                    _clipsState.value = UiState.Error(err.message ?: "加载 Team Radio 音频失败。")
                }
        }
    }

    fun togglePlayClip(clip: TeamRadioClip) {
        val current = _playerState.value
        if (current.activeClipId == clip.id) {
            when (current.status) {
                RadioPlaybackStatus.PLAYING -> {
                    runCatching { mediaPlayer?.pause() }
                    stopProgressPolling()
                    _playerState.update { it.copy(status = RadioPlaybackStatus.PAUSED) }
                    return
                }
                RadioPlaybackStatus.PAUSED -> {
                    runCatching { mediaPlayer?.start() }
                    _playerState.update { it.copy(status = RadioPlaybackStatus.PLAYING) }
                    startProgressPolling()
                    return
                }
                RadioPlaybackStatus.BUFFERING -> return
                else -> Unit
            }
        }

        val safeUrl = TeamRadioRepository.resolveSafeAudioUrl(clip.recordingUrl)
        if (safeUrl == null) {
            _playerState.value = RadioPlayerState(
                activeClipId = clip.id,
                status = RadioPlaybackStatus.ERROR,
                errorMessage = "无效或不受信任的音频链接",
            )
            return
        }

        stopPlayback()
        _playerState.value = RadioPlayerState(
            activeClipId = clip.id,
            status = RadioPlaybackStatus.BUFFERING,
            positionMs = 0,
            durationMs = 0,
        )

        val mp = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build(),
            )
            setOnPreparedListener { player ->
                val dur = player.duration.coerceAtLeast(0)
                player.start()
                _playerState.update {
                    it.copy(
                        status = RadioPlaybackStatus.PLAYING,
                        durationMs = dur,
                        positionMs = 0,
                        errorMessage = null,
                    )
                }
                startProgressPolling()
            }
            setOnCompletionListener {
                stopProgressPolling()
                _playerState.update {
                    it.copy(
                        status = RadioPlaybackStatus.PAUSED,
                        positionMs = it.durationMs,
                    )
                }
            }
            setOnErrorListener { _, _, _ ->
                stopProgressPolling()
                _playerState.update {
                    it.copy(
                        status = RadioPlaybackStatus.ERROR,
                        errorMessage = "音频播放失败，可尝试点击右侧按钮用浏览器打开。",
                    )
                }
                true
            }
        }

        mediaPlayer = mp
        runCatching {
            mp.setDataSource(safeUrl)
            mp.prepareAsync()
        }.onFailure { err ->
            stopPlayback()
            _playerState.value = RadioPlayerState(
                activeClipId = clip.id,
                status = RadioPlaybackStatus.ERROR,
                errorMessage = err.message ?: "无法初始化音频播放器",
            )
        }
    }

    fun seekTo(positionMs: Int) {
        val player = mediaPlayer ?: return
        runCatching {
            val safePos = positionMs.coerceIn(0, _playerState.value.durationMs.coerceAtLeast(0))
            player.seekTo(safePos)
            _playerState.update { it.copy(positionMs = safePos) }
        }
    }

    fun openAudioInBrowser(context: Context, url: String) {
        val safeUrl = TeamRadioRepository.resolveSafeAudioUrl(url) ?: return
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    private fun startProgressPolling() {
        stopProgressPolling()
        progressJob = viewModelScope.launch {
            while (isActive) {
                val player = mediaPlayer
                if (player != null && runCatching { player.isPlaying }.getOrDefault(false)) {
                    val pos = runCatching { player.currentPosition }.getOrDefault(0).coerceAtLeast(0)
                    val dur = runCatching { player.duration }.getOrDefault(0).coerceAtLeast(0)
                    _playerState.update { it.copy(positionMs = pos, durationMs = dur) }
                }
                delay(200)
            }
        }
    }

    private fun stopProgressPolling() {
        progressJob?.cancel()
        progressJob = null
    }

    fun stopPlayback() {
        stopProgressPolling()
        val old = mediaPlayer
        mediaPlayer = null
        if (old != null) {
            runCatching {
                if (old.isPlaying) old.stop()
                old.reset()
                old.release()
            }
        }
        _playerState.value = RadioPlayerState()
    }

    override fun onCleared() {
        stopPlayback()
        super.onCleared()
    }
}
