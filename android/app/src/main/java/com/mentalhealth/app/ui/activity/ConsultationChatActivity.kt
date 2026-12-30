package com.mentalhealth.app.ui.activity

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.lifecycle.ViewModelProvider
import com.mentalhealth.app.R
import com.mentalhealth.app.databinding.ActivityConsultationChatBinding
import com.mentalhealth.app.model.ConsultationMessage
import com.mentalhealth.app.ui.common.BaseActivity
import com.mentalhealth.app.ui.common.GenericAdapter
import com.mentalhealth.app.ui.common.formatTime
import com.mentalhealth.app.ui.common.vertical
import com.mentalhealth.app.ui.viewmodel.ConsultationViewModel

/** 咨询聊天页 */
class ConsultationChatActivity : BaseActivity() {

    private lateinit var binding: ActivityConsultationChatBinding
    private val viewModel: ConsultationViewModel by lazy { ViewModelProvider(this)[ConsultationViewModel::class.java] }
    private lateinit var adapter: GenericAdapter<ConsultationMessage>

    private var consultationId: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityConsultationChatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        consultationId = intent.getLongExtra("consultation_id", 0L)
        if (consultationId <= 0) {
            toast("参数错误")
            finish()
            return
        }

        ensureLoggedIn {
            binding.messageList.vertical()
            adapter = GenericAdapter(R.layout.item_message) { v, item, _ ->
                // 后端用 msgType 区分：1=学生留言 2=咨询师回复（学生留言的 counselorId 为空，不能按 ID 判断）
                val who = if (item.isMine) "我" else "咨询师"
                v.findViewById<TextView>(R.id.msgSender).text = who
                v.findViewById<TextView>(R.id.msgContent).text = item.content
                v.findViewById<TextView>(R.id.msgTime).text = formatTime(item.createTime)
            }
            binding.messageList.adapter = adapter

            viewModel.messages.observe(this) { list ->
                adapter.submit(list)
                if (list.isNotEmpty()) binding.messageList.scrollToPosition(list.size - 1)
            }
            observeToast(viewModel.message)

            binding.btnSend.setOnClickListener {
                val content = binding.etInput.text.toString().trim()
                if (content.isNotBlank()) {
                    viewModel.sendMessage(consultationId, content)
                    binding.etInput.text.clear()
                }
            }
            binding.btnRefresh.setOnClickListener { viewModel.refreshMessages(consultationId) }

            viewModel.loadDetail(consultationId)
        }
    }
}
