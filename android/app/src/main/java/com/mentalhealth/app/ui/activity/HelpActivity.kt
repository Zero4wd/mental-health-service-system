package com.mentalhealth.app.ui.activity

import android.os.Bundle
import androidx.lifecycle.ViewModelProvider
import com.mentalhealth.app.R
import com.mentalhealth.app.databinding.ActivityHelpBinding
import com.mentalhealth.app.ui.common.BaseActivity
import com.mentalhealth.app.ui.viewmodel.HelpViewModel

/** 求助提交页 */
class HelpActivity : BaseActivity() {

    private lateinit var binding: ActivityHelpBinding
    private val viewModel: HelpViewModel by lazy { ViewModelProvider(this)[HelpViewModel::class.java] }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHelpBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ensureLoggedIn {
            binding.rgType.setOnCheckedChangeListener { _, checkedId ->
                val isFeedback = checkedId == R.id.rbFeedback
                binding.etContent.hint = if (isFeedback) "请描述你的意见或建议" else "请描述你需要帮助的内容"
                binding.btnSubmit.text = if (isFeedback) "提交反馈" else "提交求助"
            }
            binding.btnSubmit.setOnClickListener {
                val type = if (binding.rbFeedback.isChecked) 2 else 1
                viewModel.submit(
                    binding.etContent.text.toString().trim(),
                    binding.etContact.text.toString().trim(),
                    type
                )
            }
            viewModel.loading.observe(this) { binding.btnSubmit.isEnabled = !it }
            viewModel.submitted.observe(this) { ok -> if (ok) finish() }
            observeToast(viewModel.message)
        }
    }
}
