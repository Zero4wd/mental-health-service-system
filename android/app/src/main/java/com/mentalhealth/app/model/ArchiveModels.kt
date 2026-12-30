package com.mentalhealth.app.model

/**
 * 心理健康档案（对齐后端 /api/archive/mine 返回结构）：
 * {latestAssessment, assessmentRecords, moodRecords, moodTrend}
 */
data class ArchiveInfo(
    val latestAssessment: AssessmentRecord? = null,
    val assessmentRecords: List<AssessmentRecord> = emptyList(),
    val moodRecords: List<MoodRecord> = emptyList(),
    val moodTrend: List<MoodTrendItem> = emptyList()
)
