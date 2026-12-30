package com.mentalhealth.app.ui.activity

import android.os.Bundle
import androidx.lifecycle.ViewModelProvider
import com.mentalhealth.app.R
import com.mentalhealth.app.databinding.ActivityKnowledgeDetailBinding
import com.mentalhealth.app.ui.common.BaseActivity
import com.mentalhealth.app.ui.common.markdownToSpannable
import com.mentalhealth.app.ui.viewmodel.KnowledgeDetailViewModel

/** 知识详情页 */
class KnowledgeDetailActivity : BaseActivity() {

    private lateinit var binding: ActivityKnowledgeDetailBinding
    private val viewModel: KnowledgeDetailViewModel by lazy { ViewModelProvider(this)[KnowledgeDetailViewModel::class.java] }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityKnowledgeDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val id = intent.getLongExtra("knowledge_id", 0L)
        if (id <= 0) {
            toast("参数错误")
            finish()
            return
        }

        viewModel.detail.observe(this) { detail ->
            detail?.knowledge?.let {
                binding.tvTitle.text = it.title
                binding.tvMeta.text = "${it.author.orEmpty()}  ·  阅读 ${it.viewCount} 次" +
                    if (it.tags.isNullOrBlank()) "" else "  ·  ${it.tags}"
                // 正文含 Markdown 小标题 / 列表 / 加粗，复用统一渲染避免星号井号裸露
                binding.tvContent.text = markdownToSpannable(it.content)
            }
        }
        viewModel.favorited.observe(this) { favorited ->
            binding.btnFavorite.text = if (favorited) "取消收藏" else "收藏文章"
        }
        binding.btnFavorite.setOnClickListener {
            val id = intent.getLongExtra("knowledge_id", 0L)
            if (id > 0) viewModel.toggleFavorite(id)
        }
        observeToast(viewModel.message)
        viewModel.load(id)
    }
}
