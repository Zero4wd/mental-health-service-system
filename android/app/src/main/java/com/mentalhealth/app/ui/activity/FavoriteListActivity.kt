package com.mentalhealth.app.ui.activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.lifecycle.ViewModelProvider
import com.mentalhealth.app.R
import com.mentalhealth.app.databinding.ActivityFavoriteListBinding
import com.mentalhealth.app.model.Knowledge
import com.mentalhealth.app.ui.common.BaseActivity
import com.mentalhealth.app.ui.common.GenericAdapter
import com.mentalhealth.app.ui.common.vertical
import com.mentalhealth.app.ui.viewmodel.FavoriteListViewModel

/** 我的收藏列表页 */
class FavoriteListActivity : BaseActivity() {

    private lateinit var binding: ActivityFavoriteListBinding
    private val viewModel: FavoriteListViewModel by lazy {
        ViewModelProvider(this)[FavoriteListViewModel::class.java]
    }
    private lateinit var adapter: GenericAdapter<Knowledge>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFavoriteListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.favoriteList.vertical()
        adapter = GenericAdapter(R.layout.item_favorite) { v, item, _ ->
            v.findViewById<TextView>(R.id.knowledgeTitle).text = item.title
            v.findViewById<TextView>(R.id.knowledgeMeta).text =
                "${item.tags.orEmpty().ifBlank { "心理健康" }}" +
                    (if (item.author.isNullOrBlank()) "" else " · ${item.author}")
            v.setOnClickListener {
                startActivity(Intent(this@FavoriteListActivity, KnowledgeDetailActivity::class.java)
                    .putExtra("knowledge_id", item.id))
            }
            // 列表内直接取消收藏，无需进详情页
            v.findViewById<TextView>(R.id.btnRemoveFavorite).setOnClickListener {
                viewModel.remove(item.id)
            }
        }
        binding.favoriteList.adapter = adapter

        viewModel.list.observe(this) { list ->
            adapter.submit(list)
            binding.emptyView.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        }
        observeToast(viewModel.message)
        viewModel.load()
    }

    override fun onResume() {
        super.onResume()
        // 从详情页返回后刷新收藏状态
        viewModel.load()
    }
}
