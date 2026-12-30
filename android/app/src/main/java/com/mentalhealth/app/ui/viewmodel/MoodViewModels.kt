package com.mentalhealth.app.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mentalhealth.app.data.repository.MoodRepository
import com.mentalhealth.app.model.MoodRecord
import com.mentalhealth.app.model.MoodTrendItem
import com.mentalhealth.app.model.Scale
import com.mentalhealth.app.data.repository.ScaleRepository
import com.mentalhealth.app.data.repository.RecommendRepository
import com.mentalhealth.app.model.Recommendation
import com.mentalhealth.app.model.SelfHelpTool
import com.mentalhealth.app.data.repository.ToolRepository
import com.mentalhealth.app.model.Knowledge
import com.mentalhealth.app.data.repository.KnowledgeRepository
import com.mentalhealth.app.network.ApiResult
import kotlinx.coroutines.launch
import com.mentalhealth.app.model.MoodPeriodItem
import com.mentalhealth.app.model.MoodSummary
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/** 首页：今日打卡状态 + 推荐入口 + 工具 + 知识摘要 */
class HomeViewModel : ViewModel() {
    private val moodRepo = MoodRepository()
    private val scaleRepo = ScaleRepository()
    private val recommendRepo = RecommendRepository()
    private val toolRepo = ToolRepository()
    private val knowledgeRepo = KnowledgeRepository()

    private val _todayMood = MutableLiveData<MoodRecord?>(null)
    val todayMood: LiveData<MoodRecord?> = _todayMood

    private val _trend = MutableLiveData<List<MoodTrendItem>>(emptyList())
    val trend: LiveData<List<MoodTrendItem>> = _trend

    private val _latestScale = MutableLiveData<Scale?>(null)
    val latestScale: LiveData<Scale?> = _latestScale

    private val _recommends = MutableLiveData<List<Recommendation>>(emptyList())
    val recommends: LiveData<List<Recommendation>> = _recommends

    private val _tools = MutableLiveData<List<SelfHelpTool>>(emptyList())
    val tools: LiveData<List<SelfHelpTool>> = _tools

    private val _knowledge = MutableLiveData<List<Knowledge>>(emptyList())
    val knowledge: LiveData<List<Knowledge>> = _knowledge

    private val _message = MutableLiveData<String?>(null)
    val message: LiveData<String?> = _message

    fun load() {
        viewModelScope.launch {
            runCatching {
                val mood = moodRepo.today()
                if (mood is ApiResult.Success) _todayMood.value = mood.data
                else if (mood is ApiResult.Failure) _message.value = mood.message

                when (val t = moodRepo.trend(7)) {
                    is ApiResult.Success -> _trend.value = t.data
                    is ApiResult.Failure -> {}
                }
                when (val s = scaleRepo.list()) {
                    is ApiResult.Success -> _latestScale.value = s.data.firstOrNull()
                    is ApiResult.Failure -> {}
                }
                when (val r = recommendRepo.my()) {
                    is ApiResult.Success -> _recommends.value = r.data
                    is ApiResult.Failure -> {}
                }
                // 后端 /api/tool/list 返回全量数组（非分页），首页只展示前 3 条
                when (val t = toolRepo.list(null)) {
                    is ApiResult.Success -> _tools.value = t.data.take(3)
                    is ApiResult.Failure -> {}
                }
                when (val k = knowledgeRepo.list(null, 1, 3)) {
                    is ApiResult.Success -> _knowledge.value = k.data.list
                    is ApiResult.Failure -> {}
                }
            }.onFailure { _message.value = it.message }
        }
    }
}

/** 心情打卡 */
class MoodCheckinViewModel : ViewModel() {
    private val repo = MoodRepository()

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    private val _message = MutableLiveData<String?>(null)
    val message: LiveData<String?> = _message

    private val _success = MutableLiveData(false)
    val success: LiveData<Boolean> = _success

    fun submit(
        mood: Int, emotionTags: String, stressLevel: Int,
        sleepHours: Float, studyStatus: Int?, description: String
    ) {
        viewModelScope.launch {
            _loading.value = true
            val body = com.mentalhealth.app.model.MoodCheckinRequest(
                mood = mood, emotionTags = emotionTags, stressLevel = stressLevel,
                sleepHours = sleepHours, studyStatus = studyStatus, description = description
            )
            when (val r = repo.checkin(body)) {
                is ApiResult.Success -> {
                    _message.value = "打卡成功"
                    _success.value = true
                }
                is ApiResult.Failure -> _message.value = r.message
            }
            _loading.value = false
        }
    }
}

/** 情绪趋势 */
class MoodTrendViewModel : ViewModel() {
    private val repo = MoodRepository()

    private val _trend = MutableLiveData<List<MoodTrendItem>>(emptyList())
    val trend: LiveData<List<MoodTrendItem>> = _trend

    private val _history = MutableLiveData<List<MoodRecord>>(emptyList())
    val history: LiveData<List<MoodRecord>> = _history

    private val _message = MutableLiveData<String?>(null)
    val message: LiveData<String?> = _message

    private val _periodList = MutableLiveData<List<MoodPeriodItem>>(emptyList())
    val periodList: LiveData<List<MoodPeriodItem>> = _periodList

    private val _summary = MutableLiveData<MoodSummary?>(null)
    val summary: LiveData<MoodSummary?> = _summary

    fun load(days: Int = 30) {
        viewModelScope.launch {
            when (val t = repo.trend(days)) {
                is ApiResult.Success -> _trend.value = t.data
                is ApiResult.Failure -> _message.value = t.message
            }
            when (val h = repo.history(1, 50)) {
                is ApiResult.Success -> _history.value = h.data.list
                is ApiResult.Failure -> {}
            }
        }
    }

    /** 周期统计：按 week/month/quarter 拉取聚合数据（FR-S08） */
    fun loadPeriod(period: String) {
        if (period.isBlank()) return
        val today = LocalDate.now()
        val start = when (period) {
            "week" -> today.with(DayOfWeek.MONDAY)
            "month" -> today.withDayOfMonth(1)
            "quarter" -> LocalDate.of(today.year, ((today.monthValue - 1) / 3) * 3 + 1, 1)
            else -> today.minusDays(29)
        }
        val startStr = start.format(DateTimeFormatter.ISO_LOCAL_DATE)
        val endStr = today.format(DateTimeFormatter.ISO_LOCAL_DATE)
        viewModelScope.launch {
            when (val s = repo.periodSummary(startStr, endStr)) {
                is ApiResult.Success -> _summary.value = s.data
                is ApiResult.Failure -> _message.value = s.message
            }
            when (val p = repo.periodTrend(period, startStr, endStr)) {
                is ApiResult.Success -> _periodList.value = p.data
                is ApiResult.Failure -> _message.value = p.message
            }
        }
    }
}
