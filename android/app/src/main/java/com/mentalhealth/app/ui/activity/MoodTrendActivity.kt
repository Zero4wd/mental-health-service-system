package com.mentalhealth.app.ui.activity

import android.os.Bundle
import android.widget.TextView
import androidx.lifecycle.ViewModelProvider
import com.mentalhealth.app.R
import com.mentalhealth.app.databinding.ActivityMoodTrendBinding
import com.mentalhealth.app.model.MoodRecord
import com.mentalhealth.app.ui.common.BaseActivity
import com.mentalhealth.app.ui.common.GenericAdapter
import com.mentalhealth.app.ui.common.formatTime
import com.mentalhealth.app.ui.common.vertical
import com.mentalhealth.app.ui.viewmodel.MoodTrendViewModel
import java.text.DecimalFormat

/** 情绪趋势页：柱状趋势 + 周期统计（FR-S08）+ 历史打卡列表 */
class MoodTrendActivity : BaseActivity() {

    private lateinit var binding: ActivityMoodTrendBinding
    private val viewModel: MoodTrendViewModel by lazy { ViewModelProvider(this)[MoodTrendViewModel::class.java] }
    private lateinit var adapter: GenericAdapter<MoodRecord>
    private val df = DecimalFormat("0.0")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMoodTrendBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ensureLoggedIn {
            binding.historyList.vertical()
            adapter = GenericAdapter(R.layout.item_mood_record) { v, item, _ ->
                v.findViewById<TextView>(R.id.moodText).text = "${item.moodText} · 压力 ${item.stressLevel}/5"
                v.findViewById<TextView>(R.id.moodMeta).text =
                    "${formatTime(item.createTime)} ${item.emotionTags.ifBlank { "无标签" }}"
                v.findViewById<TextView>(R.id.moodDesc).text = item.description
            }
            binding.historyList.adapter = adapter

            viewModel.trend.observe(this) { list ->
                binding.chartView.setData(list)
            }
            viewModel.history.observe(this) { list ->
                adapter.submit(list)
                binding.emptyView.visibility = if (list.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
            }
            viewModel.summary.observe(this) { s ->
                binding.tvPeriodSummary.text = if (s == null) {
                    "暂无统计"
                } else {
                    "共 ${s.checkinCount} 次打卡 · 平均 ${df.format(s.avgMood)} 分 · 最高 ${s.maxMood} · 最低 ${s.minMood}\n统计区间：${s.startDate} 至 ${s.endDate}"
                }
            }
            viewModel.periodList.observe(this) { list ->
                binding.tvPeriodDetail.text = if (list.isEmpty()) {
                    "该周期暂无情绪打卡数据"
                } else {
                    list.joinToString("\n") { p -> "· ${p.period}：${p.count} 次，平均 ${df.format(p.mood)}" }
                }
            }
            observeToast(viewModel.message)

            binding.btnWeek.setOnClickListener { selectPeriod("week") }
            binding.btnMonth.setOnClickListener { selectPeriod("month") }
            binding.btnQuarter.setOnClickListener { selectPeriod("quarter") }

            viewModel.load(30)
            selectPeriod("week")
        }
    }

    private fun selectPeriod(period: String) {
        binding.btnWeek.isSelected = period == "week"
        binding.btnMonth.isSelected = period == "month"
        binding.btnQuarter.isSelected = period == "quarter"
        viewModel.loadPeriod(period)
    }
}
