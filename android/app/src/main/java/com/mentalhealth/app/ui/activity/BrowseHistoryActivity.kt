package com.mentalhealth.app.ui.activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.lifecycle.ViewModelProvider
import com.mentalhealth.app.R
import com.mentalhealth.app.databinding.ActivityBrowseHistoryBinding
import com.mentalhealth.app.model.KnowledgeViewItem
import com.mentalhealth.app.ui.common.BaseActivity
import com.mentalhealth.app.ui.common.GenericAdapter
import com.mentalhealth.app.ui.common.formatTime
import com.mentalhealth.app.ui.common.vertical
import com.mentalhealth.app.ui.viewmodel.BrowseHistoryViewModel

/** 我的浏览记录页 */
class BrowseHistoryActivity : BaseActivity() {

    private lateinit var binding: ActivityBrowseHistoryBinding
    private val viewModel: BrowseHistoryViewModel by lazy {
        ViewModelProvider(this)[BrowseHistoryViewModel::class.java]
    }
    private lateinit var adapter: GenericAdapter<KnowledgeViewItem>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBrowseHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.viewList.vertical()
        adapter = GenericAdapter(R.layout.item_knowledge) { v, item, _ ->
            v.findViewById<TextView>(R.id.knowledgeTitle).text = item.title
            v.findViewById<TextView>(R.id.knowledgeMeta).text =
                "${item.tags.orEmpty().ifBlank { "心理健康" }} · ${formatTime(item.viewTime)}"
            v.setOnClickListener {
                startActivity(Intent(this@BrowseHistoryActivity, KnowledgeDetailActivity::class.java)
                    .putExtra("knowledge_id", item.knowledgeId))
            }
        }
        binding.viewList.adapter = adapter

        viewModel.list.observe(this) { list ->
            adapter.submit(list)
            binding.emptyView.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        }
        observeToast(viewModel.message)
        viewModel.load()
    }

    override fun onResume() {
        super.onResume()
        viewModel.load()
    }
}
