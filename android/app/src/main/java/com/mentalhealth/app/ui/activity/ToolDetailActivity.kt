package com.mentalhealth.app.ui.activity

import android.os.Bundle
import androidx.lifecycle.ViewModelProvider
import com.mentalhealth.app.R
import com.mentalhealth.app.databinding.ActivityToolDetailBinding
import com.mentalhealth.app.ui.common.BaseActivity
import com.mentalhealth.app.ui.common.markdownToSpannable
import com.mentalhealth.app.ui.viewmodel.ToolDetailViewModel

/** 自助工具详情页 */
class ToolDetailActivity : BaseActivity() {

    private lateinit var binding: ActivityToolDetailBinding
    private val viewModel: ToolDetailViewModel by lazy { ViewModelProvider(this)[ToolDetailViewModel::class.java] }

    /** 本次使用是否已上报，避免同一页面重复计数 */
    private var usageReported = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityToolDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val id = intent.getLongExtra("tool_id", 0L)
        if (id <= 0) {
            toast("参数错误")
            finish()
            return
        }

        // 后端 /api/tool/{id} 直接返回工具对象本身
        viewModel.detail.observe(this) { tool ->
            if (tool == null) return@observe
            binding.tvName.text = tool.name
            // 后端 type 是 1-4 的类型编号、duration 是秒数，这里换成可读文案
            val meta = mutableListOf<String>()
            meta.add(tool.typeText)
            if (tool.durationText.isNotBlank()) meta.add(tool.durationText)
            if (!tool.tags.isNullOrBlank()) meta.add(tool.tags)
            binding.tvMeta.text = meta.joinToString(" · ")
            binding.tvContent.text = markdownToSpannable(tool.content)
            val audio = tool.audioUrl
            if (!audio.isNullOrBlank()) {
                binding.tvAudio.text = "音频资源：$audio"
                binding.tvAudio.visibility = android.view.View.VISIBLE
            } else {
                binding.tvAudio.visibility = android.view.View.GONE
            }
            // 上报一次使用记录：咨询师端与心理健康档案里的「工具使用」统计依赖这条数据
            if (!usageReported) {
                usageReported = true
                viewModel.reportUse(tool.id, tool.duration)
            }
        }
        observeToast(viewModel.message)
        viewModel.load(id)
    }
}
