package com.mentalhealth.app.ui.activity

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.mentalhealth.app.R
import com.mentalhealth.app.databinding.ActivityAiChatBinding
import com.mentalhealth.app.model.AiMessage
import com.mentalhealth.app.ui.common.BaseActivity
import com.mentalhealth.app.ui.common.GenericAdapter
import com.mentalhealth.app.ui.common.decodeHtml
import com.mentalhealth.app.ui.common.formatTime
import com.mentalhealth.app.ui.common.markdownToSpannable
import com.mentalhealth.app.ui.viewmodel.AiChatViewModel
import com.mentalhealth.app.ui.theme.ThemeColors

class AiChatActivity : BaseActivity() {

    private lateinit var binding: ActivityAiChatBinding
    private val viewModel: AiChatViewModel by lazy {
        ViewModelProvider(this)[AiChatViewModel::class.java]
    }
    private lateinit var adapter: GenericAdapter<AiMessage>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAiChatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ensureLoggedIn {
            val sessionId = intent.getLongExtra("session_id", 0)
            val sessionTitle = intent.getStringExtra("session_title") ?: "AI 心理助手"
            binding.tvSessionTitle.text = sessionTitle

            setupList()
            setupObservers()
            setupActions()

            viewModel.init(sessionId)
        }
    }

    private fun setupList() {
        binding.messageList.layoutManager = LinearLayoutManager(this).apply {
            stackFromEnd = true
        }
        adapter = GenericAdapter(R.layout.item_message) { v, msg, _ ->
            val isUser = msg.role == "user"
            v.findViewById<TextView>(R.id.msgSender).text = if (isUser) "我" else "AI 小晴"
            v.findViewById<TextView>(R.id.msgSender)
                .setTextColor(
                    ThemeColors.of(this, if (isUser) R.attr.mhColorPrimary else R.attr.mhColorAccent)
                )
            v.findViewById<TextView>(R.id.msgContent).text = markdownToSpannable(msg.content)
            v.findViewById<TextView>(R.id.msgTime).text = formatTime(msg.createdAt)
        }
        binding.messageList.adapter = adapter
    }

    private fun setupObservers() {
        viewModel.messages.observe(this) { list ->
            adapter.submit(list)
            if (list.isNotEmpty()) {
                binding.messageList.scrollToPosition(list.size - 1)
            }
            // 无消息时展示欢迎引导与快捷问题，避免新会话页面一片空白
            val empty = list.isEmpty()
            binding.emptyChatView.visibility = if (empty) View.VISIBLE else View.GONE
        }
        // AI 模型未配置时给出明确提示，避免用户误以为 AI 功能坏了
        viewModel.modelReady.observe(this) { ready ->
            binding.tvAiWarn.visibility = if (ready) View.GONE else View.VISIBLE
        }
        viewModel.sending.observe(this) { sending ->
            binding.btnSend.isEnabled = !sending
            binding.btnSend.text = if (sending) "思考中..." else "发送"
        }
        observeToast(viewModel.message)
    }

    private fun setupActions() {
        binding.btnSend.setOnClickListener { sendInput() }
        // 快捷问题：点击后直接以该问题发起对话
        listOf(binding.quickAsk1, binding.quickAsk2, binding.quickAsk3).forEach { chip ->
            chip.setOnClickListener {
                binding.etInput.setText(chip.text.toString())
                sendInput()
            }
        }
    }

    /** 发送输入框内容（供发送按钮与快捷问题复用） */
    private fun sendInput() {
        val content = binding.etInput.text.toString().trim()
        if (content.isBlank()) return
        binding.etInput.text.clear()
        viewModel.send(content)
    }
}
