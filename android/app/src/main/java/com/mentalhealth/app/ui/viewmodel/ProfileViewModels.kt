package com.mentalhealth.app.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mentalhealth.app.data.repository.ProfileRepository
import com.mentalhealth.app.data.repository.ScaleRepository
import com.mentalhealth.app.model.ArchiveInfo
import com.mentalhealth.app.model.DataAuthorization
import com.mentalhealth.app.network.ApiResult
import kotlinx.coroutines.launch

/** 心理健康档案 */
class ProfileViewModel : ViewModel() {
    private val repo = ProfileRepository()

    private val _archive = MutableLiveData<ArchiveInfo?>(null)
    val archive: LiveData<ArchiveInfo?> = _archive

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    private val _message = MutableLiveData<String?>(null)
    val message: LiveData<String?> = _message

    /** 量表 ID → 量表名称，用来把档案里的「量表 #id」显示成真实名称 */
    private val _scaleNames = MutableLiveData<Map<Long, String>>(emptyMap())
    val scaleNames: LiveData<Map<Long, String>> = _scaleNames

    fun scaleName(scaleId: Long): String = _scaleNames.value?.get(scaleId) ?: "量表 #$scaleId"

    fun load() {
        viewModelScope.launch {
            _loading.value = true
            when (val r = repo.archive()) {
                is ApiResult.Success -> _archive.value = r.data
                is ApiResult.Failure -> _message.value = r.message
            }
            // 量表名称拿不到不影响档案展示，退回「量表 #id」
            when (val s = ScaleRepository().list()) {
                is ApiResult.Success -> _scaleNames.value = s.data.associate { it.id to it.name }
                is ApiResult.Failure -> {}
            }
            _loading.value = false
        }
    }
}

/** 隐私授权 */
class AuthorizationViewModel : ViewModel() {
    private val repo = ProfileRepository()

    private val _list = MutableLiveData<List<DataAuthorization>>(emptyList())
    val list: LiveData<List<DataAuthorization>> = _list

    private val _message = MutableLiveData<String?>(null)
    val message: LiveData<String?> = _message

    fun load() {
        viewModelScope.launch {
            when (val r = repo.authorizations()) {
                is ApiResult.Success -> _list.value = r.data
                is ApiResult.Failure -> _message.value = r.message
            }
        }
    }

    fun toggle(item: DataAuthorization, authorized: Boolean) {
        viewModelScope.launch {
            when (val r = repo.setAuthorization(item.counselorId, item.dataType, authorized)) {
                is ApiResult.Success -> _message.value = if (authorized) "已开启授权" else "已关闭授权"
                is ApiResult.Failure -> _message.value = r.message
            }
            // Reload either way: on failure the switch is restored to the server-side state
            load()
        }
    }
}
