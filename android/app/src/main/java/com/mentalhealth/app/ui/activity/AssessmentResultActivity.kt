package com.mentalhealth.app.ui.activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.lifecycle.ViewModelProvider
import com.mentalhealth.app.R
import com.mentalhealth.app.databinding.ActivityAssessmentResultBinding
import com.mentalhealth.app.model.AssessmentRecord
import com.mentalhealth.app.ui.common.BaseActivity
import com.mentalhealth.app.ui.theme.ThemeColors
import com.mentalhealth.app.ui.viewmodel.AssessmentResultViewModel

/**
 * 测评结果页：量表名 + 风险等级 + 逐题明细 + 免责声明，riskLevel>=3 强制展示求助入口。
 *
 * 两种进入方式：
 * 1. 刚做完测评：分数、等级随 Intent 传入，先直接展示；
 * 2. 从测评记录 / 心理健康档案点进来：只带 record_id，数据由 /scale/records/{id} 加载后回填
 *    （以前这种情况页面会一直显示「总分 0 · 低风险」，是错的）。
 */
class AssessmentResultActivity : BaseActivity() {

    private lateinit var binding: ActivityAssessmentResultBinding
    private val viewModel: AssessmentResultViewModel by lazy { ViewModelProvider(this)[AssessmentResultViewModel::class.java] }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAssessmentResultBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val recordId = intent.getLongExtra("record_id", 0L)
        val hasExtras = intent.hasExtra("risk_level")
        binding.btnHelp.setOnClickListener {
            startActivity(Intent(this, HelpActivity::class.java))
        }

        if (hasExtras) {
            render(
                AssessmentRecord(
                    riskLevel = intent.getIntExtra("risk_level", 1),
                    totalScore = intent.getIntExtra("total_score", 0),
                    resultText = intent.getStringExtra("result_text").orEmpty()
                )
            )
        } else {
            // 历史记录进入：先给出占位，等详情回来再显示真实分数
            binding.tvRisk.text = "加载中…"
            binding.tvRisk.setTextColor(ThemeColors.of(this, R.attr.mhColorTextSecondary))
            binding.tvScore.text = ""
            binding.tvResult.text = ""
            binding.tvDetail.text = ""
            binding.helpContainer.visibility = View.GONE
        }

        // 逐题明细 + 量表名 + 记录本体（历史记录进入时以此为准回填分数与等级）
        viewModel.detail.observe(this) { detail ->
            if (detail == null) return@observe
            val record = detail.record
            if (!hasExtras && record != null) render(record)
            if (!detail.scaleName.isNullOrBlank()) binding.tvScaleName.text = detail.scaleName
            val lines = detail.answers.mapIndexed { i, a ->
                "第 ${i + 1} 题：${a.answer}（${a.score} 分）"
            }
            binding.tvDetail.text = if (lines.isEmpty()) "暂无明细" else lines.joinToString("\n")
        }

        if (recordId > 0) viewModel.setRecord(AssessmentRecord(id = recordId))
    }

    /** 按测评记录刷新分数、风险等级、结果建议与求助入口 */
    private fun render(record: AssessmentRecord) {
        val riskLevel = record.riskLevel
        binding.tvScore.text = "总分：${record.totalScore}"
        binding.tvRisk.text = record.riskText
        binding.tvRisk.setTextColor(
            when (riskLevel) {
                1 -> ThemeColors.of(this, R.attr.mhColorRiskLow)
                2 -> ThemeColors.of(this, R.attr.mhColorRiskMid)
                else -> ThemeColors.of(this, R.attr.mhColorRiskHigh)
            }
        )
        binding.tvResult.text = record.resultText.ifBlank { "测评完成，请参考结果建议。" }
        // riskLevel >= 3 强制展示求助入口
        binding.helpContainer.visibility = if (riskLevel >= 3) View.VISIBLE else View.GONE
    }
}
