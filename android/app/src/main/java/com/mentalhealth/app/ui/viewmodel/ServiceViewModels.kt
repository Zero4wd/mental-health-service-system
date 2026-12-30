package com.mentalhealth.app.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mentalhealth.app.data.repository.AppointmentRepository
import com.mentalhealth.app.data.repository.ConsultationRepository
import com.mentalhealth.app.data.repository.HelpRepository
import com.mentalhealth.app.model.Appointment
import com.mentalhealth.app.model.AppointmentRequest
import com.mentalhealth.app.model.ConsultationDetail
import com.mentalhealth.app.model.ConsultationMessage
import com.mentalhealth.app.model.ConsultationRecord
import com.mentalhealth.app.model.CounselorInfo
import com.mentalhealth.app.model.HelpRequest
import com.mentalhealth.app.network.ApiResult
import kotlinx.coroutines.launch

/** 咨询预约：加载咨询师 + 提交预约 */
class AppointmentViewModel : ViewModel() {
    private val repo = AppointmentRepository()

    private val _counselors = MutableLiveData<List<CounselorInfo>>(emptyList())
    val counselors: LiveData<List<CounselorInfo>> = _counselors

    private val _appointments = MutableLiveData<List<Appointment>>(emptyList())
    val appointments: LiveData<List<Appointment>> = _appointments

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    private val _message = MutableLiveData<String?>(null)
    val message: LiveData<String?> = _message

    private val _booked = MutableLiveData(false)
    val booked: LiveData<Boolean> = _booked

    private val _counselorUnavailable = MutableLiveData(false)
    val counselorUnavailable: LiveData<Boolean> = _counselorUnavailable

    fun loadCounselors() {
        viewModelScope.launch {
            when (val r = repo.counselors()) {
                is ApiResult.Success -> {
                    _counselors.value = r.data
                    _counselorUnavailable.value = r.data.isEmpty()
                }
                is ApiResult.Failure -> {
                    // 接口不可用时降级为手动填写咨询师 ID
                    _counselorUnavailable.value = true
                }
            }
        }
    }

    fun loadMy() {
        viewModelScope.launch {
            when (val r = repo.my()) {
                is ApiResult.Success -> _appointments.value = r.data.list
                is ApiResult.Failure -> _message.value = r.message
            }
        }
    }

    fun book(counselorId: Long, appointmentTime: String, reason: String) {
        if (counselorId <= 0) {
            _message.value = "请填写有效的咨询师 ID"
            return
        }
        if (appointmentTime.isBlank()) {
            _message.value = "请选择预约时间"
            return
        }
        viewModelScope.launch {
            _loading.value = true
            when (val r = repo.book(AppointmentRequest(counselorId, appointmentTime, reason))) {
                is ApiResult.Success -> {
                    _message.value = "预约提交成功"
                    _booked.value = true
                }
                is ApiResult.Failure -> _message.value = r.message
            }
            _loading.value = false
        }
    }

    fun cancel(id: Long, reason: String) {
        viewModelScope.launch {
            when (val r = repo.cancel(id, reason)) {
                is ApiResult.Success -> {
                    _message.value = "已取消预约"
                    loadMy()
                }
                is ApiResult.Failure -> _message.value = r.message
            }
        }
    }
}

/** 我的咨询 */
class ConsultationViewModel : ViewModel() {
    private val repo = ConsultationRepository()

    private val _records = MutableLiveData<List<ConsultationRecord>>(emptyList())
    val records: LiveData<List<ConsultationRecord>> = _records

    private val _detail = MutableLiveData<ConsultationDetail?>(null)
    val detail: LiveData<ConsultationDetail?> = _detail

    private val _messages = MutableLiveData<List<ConsultationMessage>>(emptyList())
    val messages: LiveData<List<ConsultationMessage>> = _messages

    private val _message = MutableLiveData<String?>(null)
    val message: LiveData<String?> = _message

    fun loadMy() {
        viewModelScope.launch {
            when (val r = repo.my()) {
                is ApiResult.Success -> _records.value = r.data.list
                is ApiResult.Failure -> _message.value = r.message
            }
        }
    }

    fun loadDetail(id: Long) {
        viewModelScope.launch {
            when (val r = repo.detail(id)) {
                is ApiResult.Success -> {
                    _detail.value = r.data
                    _messages.value = r.data.messages
                    repo.markRead(id)
                }
                is ApiResult.Failure -> _message.value = r.message
            }
        }
    }

    fun sendMessage(consultationId: Long, content: String) {
        if (content.isBlank()) return
        viewModelScope.launch {
            when (val r = repo.sendMessage(consultationId, content)) {
                is ApiResult.Success -> {
                    // 追加本地消息
                    _messages.value = _messages.value.orEmpty() + r.data
                }
                is ApiResult.Failure -> _message.value = r.message
            }
        }
    }

    fun refreshMessages(consultationId: Long) {
        viewModelScope.launch {
            when (val r = repo.messages(consultationId)) {
                is ApiResult.Success -> _messages.value = r.data
                is ApiResult.Failure -> {}
            }
        }
    }
}

/** 求助 */
class HelpViewModel : ViewModel() {
    private val repo = HelpRepository()

    private val _myHelps = MutableLiveData<List<HelpRequest>>(emptyList())
    val myHelps: LiveData<List<HelpRequest>> = _myHelps

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    private val _message = MutableLiveData<String?>(null)
    val message: LiveData<String?> = _message

    private val _submitted = MutableLiveData(false)
    val submitted: LiveData<Boolean> = _submitted

    fun submit(content: String, contact: String, type: Int = 1) {
        if (content.isBlank()) {
            _message.value = if (type == 2) "请描述您的意见或建议" else "请描述您需要帮助的内容"
            return
        }
        viewModelScope.launch {
            _loading.value = true
            when (val r = repo.submit(content, contact, type)) {
                is ApiResult.Success -> {
                    _message.value = if (type == 2) "反馈已提交，感谢您的建议" else "求助已提交，请保持联系方式畅通"
                    _submitted.value = true
                }
                is ApiResult.Failure -> _message.value = r.message
            }
            _loading.value = false
        }
    }

    fun loadMy() {
        viewModelScope.launch {
            when (val r = repo.my()) {
                is ApiResult.Success -> _myHelps.value = r.data
                is ApiResult.Failure -> _message.value = r.message
            }
        }
    }
}
