package com.mentalhealth.app.ui.activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.lifecycle.ViewModelProvider
import com.mentalhealth.app.R
import com.mentalhealth.app.databinding.ActivityToolListBinding
import com.mentalhealth.app.model.SelfHelpTool
import com.mentalhealth.app.ui.common.BaseActivity
import com.mentalhealth.app.ui.common.GenericAdapter
import com.mentalhealth.app.ui.common.vertical
import com.mentalhealth.app.ui.viewmodel.ToolViewModel

/** 自助工具列表页 */
class ToolListActivity : BaseActivity() {

    private lateinit var binding: ActivityToolListBinding
    private val viewModel: ToolViewModel by lazy { ViewModelProvider(this)[ToolViewModel::class.java] }
    private lateinit var adapter: GenericAdapter<SelfHelpTool>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityToolListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 可选：按类型过滤（1-4 的类型编号）
        val type: Int? = intent.getStringExtra("type")?.trim()?.takeIf { it.isNotEmpty() }?.toIntOrNull()
            ?: intent.getIntExtra("type", 0).takeIf { it > 0 }
        binding.tvType.text = if (type == null) "自助工具" else SelfHelpTool(type = type).typeText

        binding.toolList.vertical()
        adapter = GenericAdapter(R.layout.item_tool) { v, item, _ ->
            v.findViewById<TextView>(R.id.toolName).text = item.name
            // 后端 type 是 1-4 的类型编号、duration 是秒数，这里换成可读文案
            val meta = mutableListOf<String>()
            meta.add(item.typeText)
            if (item.durationText.isNotBlank()) meta.add(item.durationText)
            if (!item.tags.isNullOrBlank()) meta.add(item.tags)
            v.findViewById<TextView>(R.id.toolMeta).text = meta.joinToString(" · ")
            v.setOnClickListener {
                startActivity(Intent(this@ToolListActivity, ToolDetailActivity::class.java)
                    .putExtra("tool_id", item.id))
            }
        }
        binding.toolList.adapter = adapter

        viewModel.tools.observe(this) { list ->
            adapter.submit(list)
            binding.emptyView.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        }
        observeToast(viewModel.message)
        viewModel.load(type)
    }
}
