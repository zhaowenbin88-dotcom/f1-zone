package com.example.ui.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.FiaDocumentItem
import com.example.data.model.FiaDownloadStatus
import com.example.data.model.FiaNoticesSnapshot
import com.example.data.model.UiState
import com.example.data.remote.FiaDocumentDownloader
import com.example.data.remote.FiaDocumentsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class FiaNoticesViewModel : ViewModel() {
    private val _state = MutableStateFlow<UiState<FiaNoticesSnapshot>>(UiState.Loading)
    val state: StateFlow<UiState<FiaNoticesSnapshot>> = _state.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _downloadStates = MutableStateFlow<Map<String, FiaDownloadStatus>>(emptyMap())
    val downloadStates: StateFlow<Map<String, FiaDownloadStatus>> = _downloadStates.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            if (_state.value is UiState.Success) {
                _isRefreshing.value = true
            } else {
                _state.value = UiState.Loading
            }
            val result = runCatching { FiaDocumentsRepository.fetchNotices() }
            result.onSuccess { snapshot ->
                _state.value = UiState.Success(snapshot)
            }.onFailure { err ->
                if (_state.value !is UiState.Success) {
                    _state.value = UiState.Error(err.message ?: "无法连接 FIA 官方文件中心，请重试。")
                } else {
                    _statusMessage.value = "同步失败，已保留当前列表：${err.message ?: "网络异常"}"
                }
            }
            _isRefreshing.value = false
        }
    }

    fun downloadWithSystemManager(context: Context, item: FiaDocumentItem) {
        if (!item.isDirectPdf) {
            openOfficialUrl(context, item.url)
            return
        }
        _downloadStates.update { it + (item.id to FiaDownloadStatus.DOWNLOADING) }
        val result = FiaDocumentDownloader.enqueuePdfDownload(context, item)
        result.onSuccess {
            _downloadStates.update { it + (item.id to FiaDownloadStatus.COMPLETED) }
            _statusMessage.value = "已开始下载「${item.title.take(24)}…」，请在通知栏或“查看下载”中打开"
        }.onFailure { err ->
            _downloadStates.update { it + (item.id to FiaDownloadStatus.FAILED) }
            _statusMessage.value = "系统下载启动失败（${err.message ?: "未知错误"}），正在改用浏览器打开"
            FiaDocumentDownloader.openOfficialUrl(context, item.url)
        }
    }

    fun savePdfToUserUri(context: Context, item: FiaDocumentItem, uri: Uri) {
        viewModelScope.launch {
            _downloadStates.update { it + (item.id to FiaDownloadStatus.DOWNLOADING) }
            val result = FiaDocumentDownloader.savePdfToUri(context, item, uri)
            result.onSuccess {
                _downloadStates.update { it + (item.id to FiaDownloadStatus.COMPLETED) }
                _statusMessage.value = "已保存「${item.title.take(24)}…」至所选位置"
            }.onFailure { err ->
                _downloadStates.update { it + (item.id to FiaDownloadStatus.FAILED) }
                _statusMessage.value = "保存失败：${err.message ?: "请检查网络或改用官网打开"}"
            }
        }
    }

    fun openOfficialUrl(context: Context, url: String) {
        val opened = FiaDocumentDownloader.openOfficialUrl(context, url)
        if (!opened) {
            _statusMessage.value = "无法打开官方链接，请确认设备已安装浏览器。"
        }
    }

    fun consumeStatusMessage() {
        _statusMessage.value = null
    }
}
