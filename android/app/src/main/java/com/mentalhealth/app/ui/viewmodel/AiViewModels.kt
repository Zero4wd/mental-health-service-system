package com.mentalhealth.app.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mentalhealth.app.data.repository.AiChatRepository
import com.mentalhealth.app.data.repository.AiPlanRepository
import com.mentalhealth.app.model.*
import com.mentalhealth.app.network.ApiResult
import com.mentalhealth.app.ui.common.currentDateTime
import kotlinx.coroutines.launch

// ===== AI 心理助手 =====

class AiSessionListViewModel : ViewModel() {
    private val repo = AiChatRepository()

    private val _sessions = MutableLiveData<List<AiSession>>(emptyList())
    val sessions: LiveData<List<AiSession>> = _sessions

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    private val _message = MutableLiveData<String?>(null)
    val message: LiveData<String?> = _message

    fun loadSessions() {
        viewModelScope.launch {
            _loading.value = true
            when (val r = repo.sessions()) {
                is ApiResult.Success -> _sessions.value = r.data.sortedByDescending { it.updatedAt }
                is ApiResult.Failure -> _message.value = r.message
            }
            _loading.value = false
        }
    }

    fun createSession(title: String = "新对话", onCreated: (Long) -> Unit) {
        viewModelScope.launch {
            when (val r = repo.createSession(title)) {
                is ApiResult.Success -> {
                    loadSessions()
                    onCreated(r.data.id)
                }
                is ApiResult.Failure -> _message.value = r.message
            }
        }
    }

    fun deleteSession(sessionId: Long) {
        viewModelScope.launch {
            when (val r = repo.deleteSession(sessionId)) {
                is ApiResult.Success -> loadSessions()
                is ApiResult.Failure -> _message.value = r.message
            }
        }
    }
}

class AiChatViewModel : ViewModel() {
    private val repo = AiChatRepository()

    private val _messages = MutableLiveData<List<AiMessage>>(emptyList())
    val messages: LiveData<List<AiMessage>> = _messages

    private val _sending = MutableLiveData(false)
    val sending: LiveData<Boolean> = _sending

    private val _message = MutableLiveData<String?>(null)
    val message: LiveData<String?> = _message

    /** AI 模型是否已配置；false 时后端返回的是预设建议话术，需提示用户 */
    private val _modelReady = MutableLiveData(true)
    val modelReady: LiveData<Boolean> = _modelReady

    private var currentSessionId: Long = 0

    fun init(sessionId: Long) {
        currentSessionId = sessionId
        loadMessages()
        checkModelReady()
    }

    /** 查询 AI 模型配置状态，用于提示「模型未配置」 */
    fun checkModelReady() {
        viewModelScope.launch {
            when (val r = repo.quota()) {
                is ApiResult.Success -> _modelReady.value = r.data.modelReady
                is ApiResult.Failure -> {}
            }
        }
    }

    fun loadMessages() {
        viewModelScope.launch {
            when (val r = repo.messages(currentSessionId)) {
                is ApiResult.Success -> _messages.value = r.data
                is ApiResult.Failure -> _message.value = r.message
            }
        }
    }

    fun send(content: String) {
        if (content.isBlank()) return
        viewModelScope.launch {
            _sending.value = true
            // 乐观添加用户消息气泡（本地构造，即时显示）
            val userMsg = AiMessage(
                role = "user",
                content = content,
                createdAt = currentDateTime()
            )
            val prev = _messages.value.orEmpty()
            _messages.value = prev + userMsg
            when (val r = repo.chat(currentSessionId, content)) {
                is ApiResult.Success -> {
                    _messages.value = _messages.value.orEmpty() + r.data
                }
                is ApiResult.Failure -> {
                    // 发送失败：移除乐观添加的用户消息，提示用户
                    _messages.value = prev
                    _message.value = r.message
                }
            }
            _sending.value = false
        }
    }
}

// ===== AI 成长计划 =====

class AiPlanViewModel : ViewModel() {
    private val repo = AiPlanRepository()

    private val _plan = MutableLiveData<AiPlan?>(null)
    val plan: LiveData<AiPlan?> = _plan

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    private val _generating = MutableLiveData(false)
    val generating: LiveData<Boolean> = _generating

    private val _message = MutableLiveData<String?>(null)
    val message: LiveData<String?> = _message

    fun load() {
        viewModelScope.launch {
            _loading.value = true
            when (val r = repo.myPlan()) {
                is ApiResult.Success -> _plan.value = r.data
                is ApiResult.Failure -> _message.value = r.message
            }
            _loading.value = false
        }
    }

    fun regenerate(cycleDays: Int = 14) {
        viewModelScope.launch {
            _generating.value = true
            when (val r = repo.regenerate(cycleDays)) {
                is ApiResult.Success -> {
                    _plan.value = r.data
                    _message.value = "新计划已生成"
                }
                is ApiResult.Failure -> _message.value = r.message
            }
            _generating.value = false
        }
    }

    fun completeItem(itemId: Long) {
        viewModelScope.launch {
            when (val r = repo.completeItem(itemId)) {
                is ApiResult.Success -> load()  // 重新拉取刷新状态
                is ApiResult.Failure -> _message.value = r.message
            }
        }
    }
}
