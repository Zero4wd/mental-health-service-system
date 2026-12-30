package com.mentalhealth.app.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mentalhealth.app.data.repository.ScaleRepository
import com.mentalhealth.app.model.AssessmentAnswerDTO
import com.mentalhealth.app.model.AssessmentRecord
import com.mentalhealth.app.model.AssessmentRecordDetail
import com.mentalhealth.app.model.Scale
import com.mentalhealth.app.model.ScaleDetail
import com.mentalhealth.app.network.ApiResult
import kotlinx.coroutines.launch

/** 测评列表 */
class ScaleListViewModel : ViewModel() {
    private val repo = ScaleRepository()

    private val _scales = MutableLiveData<List<Scale>>(emptyList())
    val scales: LiveData<List<Scale>> = _scales

    private val _records = MutableLiveData<List<AssessmentRecord>>(emptyList())
    val records: LiveData<List<AssessmentRecord>> = _records

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    private val _message = MutableLiveData<String?>(null)
    val message: LiveData<String?> = _message

    fun loadScales() {
        viewModelScope.launch {
            _loading.value = true
            when (val r = repo.list()) {
                is ApiResult.Success -> _scales.value = r.data
                is ApiResult.Failure -> _message.value = r.message
            }
            _loading.value = false
        }
    }

    fun loadRecords() {
        viewModelScope.launch {
            when (val r = repo.records(1, 50)) {
                is ApiResult.Success -> _records.value = r.data.list
                is ApiResult.Failure -> {}
            }
        }
    }
}

/** 答题页：加载量表详情 + 收集作答 + 提交 */
class ScaleDetailViewModel : ViewModel() {
    private val repo = ScaleRepository()

    private val _detail = MutableLiveData<ScaleDetail?>(null)
    val detail: LiveData<ScaleDetail?> = _detail

    private val _answers = mutableMapOf<Long, Pair<String, Int>>()

    private val _submitting = MutableLiveData(false)
    val submitting: LiveData<Boolean> = _submitting

    private val _result = MutableLiveData<AssessmentRecord?>(null)
    val result: LiveData<AssessmentRecord?> = _result

    private val _message = MutableLiveData<String?>(null)
    val message: LiveData<String?> = _message

    fun load(id: Long) {
        viewModelScope.launch {
            when (val r = repo.detail(id)) {
                is ApiResult.Success -> _detail.value = r.data
                is ApiResult.Failure -> _message.value = r.message
            }
        }
    }

    /** 记录某题作答：value 为用户选择的选项文本，score 为选项分值（此处以选项索引+1 计） */
    fun answer(questionId: Long, value: String, score: Int) {
        _answers[questionId] = value to score
    }

    fun submit(scaleId: Long) {
        val questions = _detail.value?.questions.orEmpty()
        if (_answers.size < questions.size) {
            _message.value = "还有 ${questions.size - _answers.size} 题未作答"
            return
        }
        val body = questions.map { q ->
            val (value, score) = _answers[q.id] ?: ("" to 0)
            AssessmentAnswerDTO(questionId = q.id, answer = value, score = score)
        }
        viewModelScope.launch {
            _submitting.value = true
            when (val r = repo.submit(scaleId, body)) {
                is ApiResult.Success -> _result.value = r.data
                is ApiResult.Failure -> _message.value = r.message
            }
            _submitting.value = false
        }
    }
}

/** 测评结果页：展示风险等级 + 免责声明，riskLevel>=3 强制展示求助入口 */
class AssessmentResultViewModel : ViewModel() {
    private val repo = ScaleRepository()

    private val _record = MutableLiveData<AssessmentRecord?>(null)
    val record: LiveData<AssessmentRecord?> = _record

    private val _detail = MutableLiveData<AssessmentRecordDetail?>(null)
    val detail: LiveData<AssessmentRecordDetail?> = _detail

    fun setRecord(record: AssessmentRecord) {
        _record.value = record
        if (record.id > 0) loadDetail(record.id)
    }

    private fun loadDetail(id: Long) {
        viewModelScope.launch {
            when (val r = repo.recordDetail(id)) {
                is ApiResult.Success -> _detail.value = r.data
                is ApiResult.Failure -> {}
            }
        }
    }
}
