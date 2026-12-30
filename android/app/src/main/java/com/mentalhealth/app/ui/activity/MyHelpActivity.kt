package com.mentalhealth.app.ui.activity

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.lifecycle.ViewModelProvider
import com.mentalhealth.app.R
import com.mentalhealth.app.databinding.ActivityMyHelpBinding
import com.mentalhealth.app.model.HelpRequest
import com.mentalhealth.app.ui.common.BaseActivity
import com.mentalhealth.app.ui.common.GenericAdapter
import com.mentalhealth.app.ui.common.formatTime
import com.mentalhealth.app.ui.common.vertical
import com.mentalhealth.app.ui.viewmodel.HelpViewModel

/** 我的求助列表页 */
class MyHelpActivity : BaseActivity() {

    private lateinit var binding: ActivityMyHelpBinding
    private val viewModel: HelpViewModel by lazy { ViewModelProvider(this)[HelpViewModel::class.java] }
    private lateinit var adapter: GenericAdapter<HelpRequest>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMyHelpBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ensureLoggedIn {
            binding.helpList.vertical()
            adapter = GenericAdapter(R.layout.item_help) { v, item, _ ->
                // 后端 type / status 都是数字编码，统一转成文案再显示
                v.findViewById<TextView>(R.id.helpStatus).text = "${item.typeText} · ${item.statusText}"
                v.findViewById<TextView>(R.id.helpContent).text = item.content
                v.findViewById<TextView>(R.id.helpMeta).text = "提交时间：${formatTime(item.createTime)}"
            }
            binding.helpList.adapter = adapter

            viewModel.myHelps.observe(this) { list ->
                adapter.submit(list)
                binding.emptyView.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
            }
            observeToast(viewModel.message)
            viewModel.loadMy()
        }
    }
}
