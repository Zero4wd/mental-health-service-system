package com.mentalhealth.app.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.RecyclerView
import com.mentalhealth.app.R
import com.mentalhealth.app.databinding.FragmentHomeBinding
import com.mentalhealth.app.data.local.TokenStore
import com.mentalhealth.app.ui.activity.MoodCheckinActivity
import com.mentalhealth.app.ui.activity.MoodTrendActivity
import com.mentalhealth.app.ui.activity.RecommendationActivity
import com.mentalhealth.app.ui.activity.ScaleDetailActivity
import com.mentalhealth.app.ui.common.GenericAdapter
import com.mentalhealth.app.ui.common.formatTime
import com.mentalhealth.app.ui.common.openRecommendation
import com.mentalhealth.app.ui.common.vertical
import com.mentalhealth.app.ui.viewmodel.HomeViewModel
import com.mentalhealth.app.ui.viewmodel.MoodTrendViewModel

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomeViewModel by activityViewModels()
    private lateinit var recommendAdapter: GenericAdapter<com.mentalhealth.app.model.Recommendation>

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val user = TokenStore.user
        binding.welcome.text = "你好，${user?.nickname ?: user?.username ?: "同学"}"

        // 快捷入口
        binding.btnCheckin.setOnClickListener { startActivity(android.content.Intent(requireContext(), MoodCheckinActivity::class.java)) }
        binding.btnTrend.setOnClickListener { startActivity(android.content.Intent(requireContext(), MoodTrendActivity::class.java)) }
        binding.btnScale.setOnClickListener {
            val i = android.content.Intent(requireContext(), com.mentalhealth.app.ui.activity.MainActivity::class.java).apply {
                putExtra("tab", 2)
                flags = android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP or android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            startActivity(i)
        }
        binding.btnRecommend.setOnClickListener { startActivity(android.content.Intent(requireContext(), RecommendationActivity::class.java)) }
        binding.btnAi.setOnClickListener { startActivity(android.content.Intent(requireContext(), com.mentalhealth.app.ui.activity.AiChatSessionListActivity::class.java)) }

        // 推荐列表：点击进入对应的知识文章 / 自助工具详情（与个性化推荐页一致）
        binding.recommendList.vertical()
        recommendAdapter = GenericAdapter(R.layout.item_simple_text) { v, item, _ ->
            v.findViewById<android.widget.TextView>(R.id.itemTitle).text = item.typeName + " · " + item.reason
            v.findViewById<android.widget.TextView>(R.id.itemSub).text = formatTime(item.createTime) + " · 点击查看"
            v.setOnClickListener { requireActivity().openRecommendation(item) }
        }
        binding.recommendList.adapter = recommendAdapter

        viewModel.todayMood.observe(viewLifecycleOwner) { r ->
            if (r == null) {
                binding.moodStatus.text = "今日尚未打卡，点击下方按钮记录此刻心情"
            } else {
                binding.moodStatus.text = "今日心情：${r.moodText}（压力 ${r.stressLevel}/5）· ${formatTime(r.checkinDate)}"
            }
        }
        viewModel.recommends.observe(viewLifecycleOwner) { list ->
            recommendAdapter.submit(list)
            binding.recommendEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        }
        viewModel.message.observe(viewLifecycleOwner) { msg ->
            if (!msg.isNullOrBlank()) android.widget.Toast.makeText(requireContext(), msg, android.widget.Toast.LENGTH_SHORT).show()
        }
        viewModel.load()
    }

    override fun onResume() {
        super.onResume()
        viewModel.load()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
