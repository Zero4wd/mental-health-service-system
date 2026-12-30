package com.mentalhealth.app.ui.fragment

import android.content.Intent
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.mentalhealth.app.R
import com.mentalhealth.app.databinding.FragmentKnowledgeListBinding
import com.mentalhealth.app.model.Knowledge
import com.mentalhealth.app.model.KnowledgeCategory
import com.mentalhealth.app.ui.activity.BrowseHistoryActivity
import com.mentalhealth.app.ui.activity.FavoriteListActivity
import com.mentalhealth.app.ui.activity.KnowledgeDetailActivity
import com.mentalhealth.app.ui.common.GenericAdapter
import com.mentalhealth.app.ui.common.formatTime
import com.mentalhealth.app.ui.common.vertical
import com.mentalhealth.app.ui.theme.ThemeColors
import com.mentalhealth.app.ui.viewmodel.KnowledgeViewModel

/** 知识列表页签：分类筛选 + 文章列表 */
class KnowledgeListFragment : Fragment() {

    private var _binding: FragmentKnowledgeListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: KnowledgeViewModel by lazy {
        ViewModelProvider(this)[KnowledgeViewModel::class.java]
    }

    private lateinit var adapter: GenericAdapter<Knowledge>

    /** 当前选中的分类：null 表示「全部」 */
    private var currentCategory: Long? = null
    private var categories: List<KnowledgeCategory> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentKnowledgeListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.knowledgeList.vertical()
        adapter = GenericAdapter(R.layout.item_knowledge) { v, item, _ ->
            v.findViewById<TextView>(R.id.knowledgeTitle).text = item.title
            v.findViewById<TextView>(R.id.knowledgeMeta).text =
                "${item.tags.orEmpty().ifBlank { "心理健康" }} · ${item.viewCount} 阅读 · ${formatTime(item.createTime)}"
            v.setOnClickListener {
                startActivity(Intent(requireContext(), KnowledgeDetailActivity::class.java).putExtra("knowledge_id", item.id))
            }
        }
        binding.knowledgeList.adapter = adapter

        viewModel.categories.observe(viewLifecycleOwner) {
            categories = it
            renderChips()
        }
        viewModel.list.observe(viewLifecycleOwner) {
            adapter.submit(it)
            binding.knowledgeEmpty.visibility = if (it.isEmpty()) View.VISIBLE else View.GONE
        }
        viewModel.message.observe(viewLifecycleOwner) { msg ->
            if (!msg.isNullOrBlank()) android.widget.Toast.makeText(requireContext(), msg, android.widget.Toast.LENGTH_SHORT).show()
        }

        viewModel.load()
    }

    /** 顶部标签：我的收藏 / 浏览记录（入口） + 全部 + 各分类（互斥单选） */
    private fun renderChips() {
        val container = binding.categoryContainer
        container.removeAllViews()
        container.addView(createChip("我的收藏", selected = false) {
            startActivity(Intent(requireContext(), FavoriteListActivity::class.java))
        })
        container.addView(createChip("浏览记录", selected = false) {
            startActivity(Intent(requireContext(), BrowseHistoryActivity::class.java))
        })
        container.addView(createChip("全部", selected = currentCategory == null) { selectCategory(null) })
        categories.forEach { c ->
            container.addView(createChip(c.name, selected = currentCategory == c.id) { selectCategory(c.id) })
        }
    }

    private fun selectCategory(categoryId: Long?) {
        if (currentCategory == categoryId) return
        currentCategory = categoryId
        renderChips()
        viewModel.loadList(categoryId)
    }

    /**
     * 分类标签：选中的用主色实底 + 白字，未选中的用浅色底。
     * 以前所有标签长得一样，点「全部」看不出有没有选中。
     */
    private fun createChip(text: String, selected: Boolean, onClick: () -> Unit): TextView {
        return TextView(requireContext()).apply {
            this.text = text
            isSelected = selected
            textSize = 13f
            setPadding(32, 16, 32, 16)
            val primary = ThemeColors.of(requireContext(), R.attr.mhColorPrimary)
            if (selected) {
                setTextColor(android.graphics.Color.WHITE)
                background = GradientDrawable().apply {
                    cornerRadius = 24f * resources.displayMetrics.density
                    setColor(primary)
                }
            } else {
                setTextColor(primary)
                setBackgroundResource(R.drawable.bg_chip)
            }
            setOnClickListener { onClick() }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
