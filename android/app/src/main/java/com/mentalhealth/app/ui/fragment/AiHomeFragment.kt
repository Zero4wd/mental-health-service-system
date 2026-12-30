package com.mentalhealth.app.ui.fragment

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.mentalhealth.app.R
import com.mentalhealth.app.databinding.FragmentAiHomeBinding
import com.mentalhealth.app.model.AiSession
import com.mentalhealth.app.ui.activity.AiChatActivity
import com.mentalhealth.app.ui.activity.AiChatSessionListActivity
import com.mentalhealth.app.ui.activity.AiPlanActivity
import com.mentalhealth.app.ui.common.GenericAdapter
import com.mentalhealth.app.ui.common.formatTime
import com.mentalhealth.app.ui.common.oneLine
import com.mentalhealth.app.ui.common.vertical
import com.mentalhealth.app.ui.viewmodel.AiPlanViewModel
import com.mentalhealth.app.ui.viewmodel.AiSessionListViewModel

/** AI 助手页签：AI 心理助手 + 最近对话 + AI 成长计划 入口 */
class AiHomeFragment : Fragment() {

    private var _binding: FragmentAiHomeBinding? = null
    private val binding get() = _binding!!

    private val planViewModel: AiPlanViewModel by lazy {
        ViewModelProvider(this)[AiPlanViewModel::class.java]
    }

    private val sessionViewModel: AiSessionListViewModel by lazy {
        ViewModelProvider(this)[AiSessionListViewModel::class.java]
    }

    private lateinit var recentAdapter: GenericAdapter<AiSession>

    /** 首页只展示最近几条，更多记录进「查看全部」 */
    private val maxRecent = 5

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAiHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecentChats()

        binding.cardAiChat.setOnClickListener {
            startActivity(Intent(requireContext(), AiChatSessionListActivity::class.java))
        }
        binding.cardAiPlan.setOnClickListener {
            startActivity(Intent(requireContext(), AiPlanActivity::class.java))
        }
        binding.tvViewAllChats.setOnClickListener {
            startActivity(Intent(requireContext(), AiChatSessionListActivity::class.java))
        }

        planViewModel.plan.observe(viewLifecycleOwner) { p ->
            binding.tvPlanProgress.text = if (p == null || p.items.isEmpty()) {
                "暂无进行中的计划，点击生成"
            } else {
                val done = p.items.count { it.isCompleted == 1 }
                "已完成 $done / ${p.items.size} 项 · 共 ${p.cycleDays} 天"
            }
        }
        planViewModel.load()
    }

    /** 首页「最近对话」区块：展示历史聊天记录，点击直达该会话 */
    private fun setupRecentChats() {
        binding.recentChatList.vertical()
        recentAdapter = GenericAdapter(R.layout.item_ai_recent_chat) { v, session, _ ->
            v.findViewById<TextView>(R.id.tvTitle).text = session.title.ifBlank { "新对话" }
            v.findViewById<TextView>(R.id.tvTime).text = formatTime(session.updatedAt)
            v.findViewById<TextView>(R.id.tvLastMessage).text = session.lastMessage.oneLine()
            v.setOnClickListener { openChat(session) }
        }
        binding.recentChatList.adapter = recentAdapter

        sessionViewModel.sessions.observe(viewLifecycleOwner) { list ->
            val recent = list.take(maxRecent)
            recentAdapter.submit(recent)
            val empty = recent.isEmpty()
            binding.tvRecentEmpty.visibility = if (empty) View.VISIBLE else View.GONE
            binding.recentChatList.visibility = if (empty) View.GONE else View.VISIBLE
            binding.tvViewAllChats.visibility = if (empty) View.GONE else View.VISIBLE
        }
    }

    /** 直接进入指定会话的历史聊天记录 */
    private fun openChat(session: AiSession) {
        startActivity(Intent(requireContext(), AiChatActivity::class.java).apply {
            putExtra("session_id", session.id)
            putExtra("session_title", session.title)
        })
    }

    override fun onResume() {
        super.onResume()
        // 从子页面返回时刷新计划进度与最近对话
        planViewModel.load()
        sessionViewModel.loadSessions()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
