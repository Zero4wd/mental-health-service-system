package com.mentalhealth.app.ui.activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.ViewModelProvider
import com.mentalhealth.app.R
import com.mentalhealth.app.databinding.ActivityAiChatSessionListBinding
import com.mentalhealth.app.model.AiSession
import com.mentalhealth.app.ui.common.BaseActivity
import com.mentalhealth.app.ui.common.GenericAdapter
import com.mentalhealth.app.ui.common.formatTime
import com.mentalhealth.app.ui.common.oneLine
import com.mentalhealth.app.ui.common.vertical
import com.mentalhealth.app.ui.viewmodel.AiSessionListViewModel

class AiChatSessionListActivity : BaseActivity() {

    private lateinit var binding: ActivityAiChatSessionListBinding
    private val viewModel: AiSessionListViewModel by lazy {
        ViewModelProvider(this)[AiSessionListViewModel::class.java]
    }
    private lateinit var adapter: GenericAdapter<AiSession>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAiChatSessionListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ensureLoggedIn {
            setupList()
            setupObservers()
            setupActions()
            viewModel.loadSessions()
        }
    }

    private fun setupList() {
        binding.sessionList.vertical()
        adapter = GenericAdapter(R.layout.item_ai_session) { v, session, _ ->
            v.findViewById<TextView>(R.id.tvTitle).text = session.title.ifBlank { "新对话" }
            v.findViewById<TextView>(R.id.tvTime).text = formatTime(session.updatedAt)
            // 显示最后一条消息摘要，一眼看出这个会话聊了什么
            v.findViewById<TextView>(R.id.tvLastMessage).apply {
                val summary = session.lastMessage.oneLine()
                text = summary
                visibility = if (summary.isBlank()) View.GONE else View.VISIBLE
            }
            v.setOnClickListener {
                startActivity(Intent(this, AiChatActivity::class.java).apply {
                    putExtra("session_id", session.id)
                    putExtra("session_title", session.title)
                })
            }
            v.setOnLongClickListener {
                AlertDialog.Builder(this)
                    .setTitle("删除对话")
                    .setMessage("确定删除「${session.title}」吗？")
                    .setPositiveButton("删除") { _, _ -> viewModel.deleteSession(session.id) }
                    .setNegativeButton("取消", null)
                    .show()
                true
            }
        }
        binding.sessionList.adapter = adapter
    }

    private fun setupObservers() {
        viewModel.sessions.observe(this) { list ->
            adapter.submit(list)
            binding.emptyView.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
            binding.sessionList.visibility = if (list.isEmpty()) View.GONE else View.VISIBLE
        }
        viewModel.loading.observe(this) { binding.btnRefresh.isEnabled = !it }
        observeToast(viewModel.message)
    }

    private fun setupActions() {
        binding.btnNewChat.setOnClickListener {
            viewModel.createSession("新对话") { sessionId ->
                startActivity(Intent(this, AiChatActivity::class.java).apply {
                    putExtra("session_id", sessionId)
                    putExtra("session_title", "新对话")
                })
            }
        }
        binding.btnRefresh.setOnClickListener { viewModel.loadSessions() }
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadSessions()
    }
}
