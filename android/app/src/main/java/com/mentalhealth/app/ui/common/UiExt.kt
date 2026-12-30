package com.mentalhealth.app.ui.common

import android.app.Activity
import android.content.Intent
import android.graphics.Typeface
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.LeadingMarginSpan
import android.text.style.RelativeSizeSpan
import android.text.style.StyleSpan
import android.text.TextUtils
import android.view.View
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.mentalhealth.app.model.Recommendation
import com.mentalhealth.app.ui.activity.KnowledgeDetailActivity
import com.mentalhealth.app.ui.activity.ToolDetailActivity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** 通用 UI 工具 */

fun RecyclerView.vertical() {
    layoutManager = LinearLayoutManager(context)
}

fun TextView.textOrDash(value: String?) {
    text = if (value.isNullOrBlank()) "-" else value
}

fun View.visible(show: Boolean) {
    visibility = if (show) View.VISIBLE else View.GONE
}

/** 格式化 yyyy-MM-dd'T'HH:mm:ss 或 yyyy-MM-dd HH:mm:ss -> MM-dd HH:mm */
fun formatTime(time: String?): String {
    if (time.isNullOrBlank()) return ""
    return runCatching {
        val src = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.CHINA)
        val dst = SimpleDateFormat("MM-dd HH:mm", Locale.CHINA)
        dst.format(src.parse(time))
    }.getOrElse {
        runCatching {
            val src2 = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA)
            val dst2 = SimpleDateFormat("MM-dd HH:mm", Locale.CHINA)
            dst2.format(src2.parse(time))
        }.getOrElse { time }
    }
}

/** 后端时间统一显示成 yyyy-MM-dd HH:mm，不把 ISO 的 T 和秒暴露给用户 */
fun formatAppointmentTime(time: String?): String {
    if (time.isNullOrBlank()) return ""
    val s = time.replace('T', ' ')
    return if (s.length >= 16) s.take(16) else s
}

/** 解码 HTML 实体（&#10; 等）*/
fun decodeHtml(text: String?): String {
    if (text.isNullOrBlank()) return ""
    return text
        .replace("&amp;", "&")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
        .replace("&quot;", "\"")
        .replace("&#10;", "\n")
        .replace("&#13;", "\r")
        .replace("&nbsp;", " ")
}

/**
 * 轻量 Markdown 渲染：把大模型回复里的 **加粗**、# 标题、- 列表符号
 * 转成真正的排版样式，避免星号/井号直接暴露给用户。
 * 不引入第三方依赖，保证离线可用。
 */
fun markdownToSpannable(raw: String?): CharSequence {
    if (raw.isNullOrBlank()) return ""
    val decoded = decodeHtml(raw)

    // 第一步：处理行首的标题 / 列表标记，并记录标题、列表所在行号
    val lines = decoded.split('\n')
    val titleLines = mutableSetOf<Int>()
    val listLines = mutableSetOf<Int>()
    val cleaned = StringBuilder()
    lines.forEachIndexed { index, line ->
        val trimmed = line.trimStart()
        when {
            trimmed.startsWith("### ") -> { titleLines.add(index); cleaned.append(trimmed.removePrefix("### ").trim()) }
            trimmed.startsWith("## ") -> { titleLines.add(index); cleaned.append(trimmed.removePrefix("## ").trim()) }
            trimmed.startsWith("# ") -> { titleLines.add(index); cleaned.append(trimmed.removePrefix("# ").trim()) }
            trimmed.startsWith("- ") -> { listLines.add(index); cleaned.append("• " + trimmed.removePrefix("- ")) }
            trimmed.startsWith("* ") -> { listLines.add(index); cleaned.append("• " + trimmed.removePrefix("* ")) }
            else -> cleaned.append(line)
        }
        if (index < lines.size - 1) cleaned.append('\n')
    }
    val text = cleaned.toString()

    // 第二步：处理 **加粗**，同时把标记本身去掉
    val result = SpannableStringBuilder()
    val boldRegex = Regex("\\*\\*(.+?)\\*\\*", RegexOption.DOT_MATCHES_ALL)
    var cursor = 0
    for (match in boldRegex.findAll(text)) {
        if (match.range.first > cursor) result.append(text.substring(cursor, match.range.first))
        val start = result.length
        result.append(match.groupValues[1])
        result.setSpan(StyleSpan(Typeface.BOLD), start, result.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        cursor = match.range.last + 1
    }
    if (cursor < text.length) result.append(text.substring(cursor))

    // 第三步：标题行加粗并放大，列表项缩进对齐
    var offset = 0
    result.toString().split('\n').forEachIndexed { index, line ->
        if (index in titleLines && line.isNotBlank()) {
            result.setSpan(StyleSpan(Typeface.BOLD), offset, offset + line.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            result.setSpan(RelativeSizeSpan(1.12f), offset, offset + line.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        if (index in listLines && line.isNotBlank()) {
            result.setSpan(
                LeadingMarginSpan.Standard(28, 28),
                offset, offset + line.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }
        offset += line.length + 1
    }
    return result
}

fun currentDateTime(): String {
    return SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA).format(Date())
}

fun joinTags(tags: String?): String {
    if (tags.isNullOrBlank()) return ""
    return tags.split(",").filter { it.isNotBlank() }.joinToString(" / ")
}

/** 把多行文本压成单行并截断，用于列表项摘要展示 */
fun String.oneLine(max: Int = 60): String {
    val flat = replace(Regex("\\s+"), " ").trim()
    return if (flat.length > max) flat.take(max) + "…" else flat
}

/**
 * 打开推荐条目对应的详情页：resourceType 1=心理健康知识 2=自助工具。
 * 首页「今日推荐」与个性化推荐页共用，避免两处各写一份跳转逻辑。
 */
fun Activity.openRecommendation(item: Recommendation) {
    val intent = if (item.resourceType == 2) {
        Intent(this, ToolDetailActivity::class.java).putExtra("tool_id", item.resourceId)
    } else {
        Intent(this, KnowledgeDetailActivity::class.java).putExtra("knowledge_id", item.resourceId)
    }
    startActivity(intent)
}
