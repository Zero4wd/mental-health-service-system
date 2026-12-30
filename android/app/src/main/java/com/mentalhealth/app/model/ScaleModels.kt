package com.mentalhealth.app.model

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.google.gson.reflect.TypeToken

/** 量表选项（后端 options 数组元素） */
data class ScaleOption(
    val label: String = "",
    val text: String = "",
    val score: Int = 0
)

/** 心理测评量表（对齐后端 Scale） */
data class Scale(
    val id: Long = 0,
    val name: String = "",
    val type: Int = 0,
    val description: String = "",
    val questionCount: Int = 0,
    val level: Int = 1,
    val status: Int = 1,
    val createTime: String = ""
) {
    /** 类型文案：1趣味测评 2专业量表 */
    val typeText: String
        get() = when (type) {
            1 -> "趣味测评"
            2 -> "专业量表"
            else -> "综合测评"
        }
}

/** 测评题目（对齐后端 ScaleQuestion，options 为 JSON 字符串） */
data class ScaleQuestion(
    val id: Long = 0,
    val scaleId: Long = 0,
    val questionNo: Int = 1,
    val content: String = "",
    val options: String = "",
    val sort: Int = 1
) {
    /** 解析 JSON 格式的选项列表 */
    val optionList: List<ScaleOption>
        get() = try {
            if (options.isBlank()) emptyList()
            else {
                val listType = object : TypeToken<List<ScaleOption>>() {}.type
                Gson().fromJson(options, listType) ?: emptyList()
            }
        } catch (e: Exception) {
            emptyList()
        }
}

/** 量表详情：量表 + 题目列表 */
data class ScaleDetail(
    val scale: Scale? = null,
    val questions: List<ScaleQuestion> = emptyList()
)

/** 单题作答 */
data class AssessmentAnswerDTO(
    val questionId: Long,
    val answer: String,
    val score: Int
)

/** 测评提交体 */
data class AssessmentSubmitRequest(
    val scaleId: Long,
    val answers: List<AssessmentAnswerDTO>
)

/** 测评记录（对齐后端 AssessmentRecord） */
data class AssessmentRecord(
    val id: Long = 0,
    val userId: Long = 0,
    val scaleId: Long = 0,
    val totalScore: Int = 0,
    val riskLevel: Int = 1,      // 1低风险 2中低 3中高 4高风险
    val resultText: String = "",
    val createTime: String = ""
) {
    val riskText: String
        get() = when (riskLevel) {
            1 -> "低风险"; 2 -> "中低风险"; 3 -> "中高风险"; else -> "高风险"
        }
}

/** 测评作答明细（对齐后端 AssessmentAnswer） */
data class AssessmentAnswer(
    val id: Long = 0,
    val recordId: Long = 0,
    val questionId: Long = 0,
    val answer: String = "",
    val score: Int = 0
)

/** 测评记录详情：记录 + 逐题答案 + 量表名 */
data class AssessmentRecordDetail(
    val record: AssessmentRecord? = null,
    val answers: List<AssessmentAnswer> = emptyList(),
    val scaleName: String = ""
)
