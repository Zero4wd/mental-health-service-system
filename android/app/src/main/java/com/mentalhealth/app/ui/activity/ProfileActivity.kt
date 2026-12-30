package com.mentalhealth.app.ui.activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.lifecycle.ViewModelProvider
import com.mentalhealth.app.R
import com.mentalhealth.app.databinding.ActivityProfileBinding
import com.mentalhealth.app.model.AssessmentRecord
import com.mentalhealth.app.model.MoodRecord
import com.mentalhealth.app.ui.common.BaseActivity
import com.mentalhealth.app.ui.common.GenericAdapter
import com.mentalhealth.app.ui.common.formatTime
import com.mentalhealth.app.ui.common.vertical
import com.mentalhealth.app.ui.viewmodel.ProfileViewModel

/** 心理健康档案页 */
class ProfileActivity : BaseActivity() {

    private lateinit var binding: ActivityProfileBinding
    private val viewModel: ProfileViewModel by lazy { ViewModelProvider(this)[ProfileViewModel::class.java] }
    private lateinit var assessmentAdapter: GenericAdapter<AssessmentRecord>
    private lateinit var moodAdapter: GenericAdapter<MoodRecord>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ensureLoggedIn {
            binding.assessList.vertical()
            binding.moodList.vertical()
            // 测评记录：显示量表名称，点击查看这次测评的结果与逐题明细
            assessmentAdapter = GenericAdapter(R.layout.item_archive_record) { v, item, _ ->
                v.findViewById<TextView>(R.id.recordTitle).text =
                    "${viewModel.scaleName(item.scaleId)} · ${item.riskText}"
                v.findViewById<TextView>(R.id.recordMeta).text =
                    "总分 ${item.totalScore} · ${formatTime(item.createTime)}"
                v.setOnClickListener {
                    startActivity(Intent(this@ProfileActivity, AssessmentResultActivity::class.java)
                        .putExtra("record_id", item.id))
                }
            }
            moodAdapter = GenericAdapter(R.layout.item_mood_record) { v, item, _ ->
                v.findViewById<TextView>(R.id.moodText).text = "${item.moodText} · 压力 ${item.stressLevel}/5"
                v.findViewById<TextView>(R.id.moodMeta).text = formatTime(item.createTime)
                v.findViewById<TextView>(R.id.moodDesc).text =
                    item.description.ifBlank { item.emotionTags.ifBlank { "无补充描述" } }
            }
            binding.assessList.adapter = assessmentAdapter
            binding.moodList.adapter = moodAdapter

            // 最新测评：由量表名映射与档案数据共同决定，任意一方到达都刷新一次
            val renderLatest = {
                val latest = viewModel.archive.value?.latestAssessment
                binding.tvLatest.text = if (latest == null) {
                    "暂无测评记录"
                } else {
                    "${viewModel.scaleName(latest.scaleId)}  ·  ${latest.riskText}  ·  ${latest.totalScore} 分"
                }
            }
            viewModel.archive.observe(this) { archive ->
                renderLatest()
                if (archive == null) return@observe
                assessmentAdapter.submit(archive.assessmentRecords)
                moodAdapter.submit(archive.moodRecords.takeLast(10))
                binding.assessEmpty.visibility = if (archive.assessmentRecords.isEmpty()) View.VISIBLE else View.GONE
                binding.moodEmpty.visibility = if (archive.moodRecords.isEmpty()) View.VISIBLE else View.GONE
            }
            viewModel.scaleNames.observe(this) {
                renderLatest()
                // 量表名晚于档案返回时，把列表里的「量表 #id」刷新成名称
                assessmentAdapter.submit(assessmentAdapter.items().toList())
            }
            observeToast(viewModel.message)
            viewModel.load()
        }
    }
}
