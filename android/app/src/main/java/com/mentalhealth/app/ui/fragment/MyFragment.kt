package com.mentalhealth.app.ui.fragment

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.mentalhealth.app.R
import com.mentalhealth.app.databinding.FragmentMyBinding
import com.mentalhealth.app.ui.activity.AuthorizationActivity
import com.mentalhealth.app.ui.activity.FavoriteListActivity
import com.mentalhealth.app.ui.activity.HelpActivity
import com.mentalhealth.app.ui.activity.LoginActivity
import com.mentalhealth.app.ui.activity.MoodCheckinActivity
import com.mentalhealth.app.ui.activity.MoodTrendActivity
import com.mentalhealth.app.ui.activity.MyConsultationActivity
import com.mentalhealth.app.ui.activity.MyHelpActivity
import com.mentalhealth.app.ui.activity.ProfileActivity
import com.mentalhealth.app.ui.activity.ThemeActivity
import com.mentalhealth.app.ui.activity.ToolListActivity
import com.mentalhealth.app.ui.viewmodel.MyViewModel

/** 我的页签：个人信息 + 功能入口 + 退出登录 */
class MyFragment : Fragment() {

    private var _binding: FragmentMyBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MyViewModel by lazy {
        ViewModelProvider(this)[MyViewModel::class.java]
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMyBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.user.observe(viewLifecycleOwner) { user ->
            binding.userName.text = user?.nickname ?: user?.username ?: "同学"
            val info = listOf(user?.college, user?.grade, user?.studentNo)
                .filter { !it.isNullOrBlank() }
                .joinToString(" · ")
            binding.userInfo.text = info.ifBlank { "完善个人信息，获取更精准的服务" }
        }
        viewModel.loggedOut.observe(viewLifecycleOwner) { out ->
            if (out) {
                startActivity(Intent(requireContext(), LoginActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                })
                activity?.finish()
            }
        }
        viewModel.refresh()

        binding.rowCheckin.setOnClickListener { startActivity(Intent(requireContext(), MoodCheckinActivity::class.java)) }
        binding.rowTrend.setOnClickListener { startActivity(Intent(requireContext(), MoodTrendActivity::class.java)) }
        binding.rowTool.setOnClickListener { startActivity(Intent(requireContext(), ToolListActivity::class.java)) }
        // 我的收藏：以前只能在「知识」页签顶部的筛选标签里找到，这里补一个常驻入口
        binding.rowFavorite.setOnClickListener { startActivity(Intent(requireContext(), FavoriteListActivity::class.java)) }
        binding.rowConsultation.setOnClickListener { startActivity(Intent(requireContext(), MyConsultationActivity::class.java)) }
        binding.rowHelp.setOnClickListener { startActivity(Intent(requireContext(), HelpActivity::class.java)) }
        binding.rowMyHelp.setOnClickListener { startActivity(Intent(requireContext(), MyHelpActivity::class.java)) }
        binding.rowProfile.setOnClickListener { startActivity(Intent(requireContext(), ProfileActivity::class.java)) }
        binding.rowAuthorization.setOnClickListener { startActivity(Intent(requireContext(), AuthorizationActivity::class.java)) }
        binding.rowTheme.setOnClickListener { startActivity(Intent(requireContext(), ThemeActivity::class.java)) }
        binding.btnLogout.setOnClickListener {
            androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("退出登录")
                .setMessage("确定要退出当前账号吗？")
                .setPositiveButton("确认") { _, _ -> viewModel.logout() }
                .setNegativeButton("取消", null)
                .show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
