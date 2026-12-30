package com.mentalhealth.app.ui.activity

import android.os.Bundle
import androidx.lifecycle.ViewModelProvider
import com.mentalhealth.app.R
import com.mentalhealth.app.databinding.ActivityMoodCheckinBinding
import com.mentalhealth.app.ui.common.BaseActivity
import com.mentalhealth.app.ui.viewmodel.MoodCheckinViewModel

/** 心情打卡页 */
class MoodCheckinActivity : BaseActivity() {

    private lateinit var binding: ActivityMoodCheckinBinding
    private val viewModel: MoodCheckinViewModel by lazy { ViewModelProvider(this)[MoodCheckinViewModel::class.java] }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMoodCheckinBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ensureLoggedIn {
            binding.btnSubmit.setOnClickListener { submit() }
            observeToast(viewModel.message)
            viewModel.loading.observe(this) { binding.btnSubmit.isEnabled = !it }
            viewModel.success.observe(this) { if (it) finish() }
        }
    }

    private fun submit() {
        val mood = when (binding.rgMood.checkedRadioButtonId) {
            R.id.rbHappy -> 1
            R.id.rbCalm -> 2
            R.id.rbLow -> 3
            R.id.rbAnxious -> 4
            R.id.rbAngry -> 5
            else -> {
                toast("请选择今天的心情")
                return
            }
        }
        val tags = mutableListOf<String>()
        if (binding.cbStudy.isChecked) tags.add("学业压力大")
        if (binding.cbExam.isChecked) tags.add("考试焦虑")
        if (binding.cbRelation.isChecked) tags.add("人际关系")
        if (binding.cbSleep.isChecked) tags.add("睡眠不佳")
        if (binding.cbLow.isChecked) tags.add("情绪低落")
        if (binding.cbHappy.isChecked) tags.add("心情不错")
        if (binding.cbRelax.isChecked) tags.add("需要放松")

        val stress = binding.seekStress.progress + 1
        val sleep = binding.etSleep.text.toString().toFloatOrNull() ?: 7f
        // 后端 study_status 是 1-5 的数字（数值越大越好），只接受这个范围；留空表示未填
        val studyText = binding.etStudy.text.toString().trim()
        val studyStatus: Int? = if (studyText.isBlank()) {
            null
        } else {
            val v = studyText.toIntOrNull()
            if (v == null || v !in 1..5) {
                toast("学习状态请填 1-5 的数字")
                return
            }
            v
        }
        val description = binding.etDesc.text.toString().trim()

        viewModel.submit(
            mood = mood,
            emotionTags = tags.joinToString(","),
            stressLevel = stress,
            sleepHours = sleep,
            studyStatus = studyStatus,
            description = description
        )
    }
}
