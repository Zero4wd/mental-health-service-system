package com.mentalhealth.app.ui.activity

import android.os.Bundle
import android.view.View
import android.widget.CheckBox
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.ViewModelProvider
import com.mentalhealth.app.R
import com.mentalhealth.app.databinding.ActivityAiPlanBinding
import com.mentalhealth.app.model.AiPlan
import com.mentalhealth.app.model.AiPlanItem
import com.mentalhealth.app.ui.common.BaseActivity
import com.mentalhealth.app.ui.common.GenericAdapter
import com.mentalhealth.app.ui.common.vertical
import com.mentalhealth.app.ui.viewmodel.AiPlanViewModel

class AiPlanActivity : BaseActivity() {

    private lateinit var binding: ActivityAiPlanBinding
    private val viewModel: AiPlanViewModel by lazy {
        ViewModelProvider(this)[AiPlanViewModel::class.java]
    }
    private lateinit var adapter: GenericAdapter<AiPlanItem>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAiPlanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ensureLoggedIn {
            setupList()
            setupObservers()
            setupActions()
            viewModel.load()
        }
    }

    private fun setupList() {
        binding.planList.vertical()
        adapter = GenericAdapter(R.layout.item_ai_plan) { v, item, _ ->
            v.findViewById<TextView>(R.id.tvPhase).text = item.phase
            v.findViewById<TextView>(R.id.tvDay).text = "Day ${item.dayNum}"
            v.findViewById<TextView>(R.id.tvAction).text = item.action
            v.findViewById<CheckBox>(R.id.cbComplete).isChecked = item.isCompleted == 1
            v.setOnClickListener {
                if (item.isCompleted == 0) {
                    AlertDialog.Builder(this)
                        .setTitle("完成任务")
                        .setMessage("确定完成「${item.action}」吗？")
                        .setPositiveButton("确定") { _, _ -> viewModel.completeItem(item.id) }
                        .setNegativeButton("取消", null)
                        .show()
                }
            }
        }
        binding.planList.adapter = adapter
    }

    private fun setupObservers() {
        viewModel.plan.observe(this) { plan ->
            if (plan != null) {
                showPlan(plan)
            } else {
                binding.emptyView.visibility = View.VISIBLE
                binding.planList.visibility = View.GONE
            }
        }
        viewModel.loading.observe(this) { binding.btnRefresh.isEnabled = !it }
        viewModel.generating.observe(this) {
            binding.btnRegenerate.isEnabled = !it
            binding.btnRegenerate.text = if (it) "生成中..." else "生成新计划"
        }
        observeToast(viewModel.message)
    }

    private fun showPlan(plan: AiPlan) {
        binding.emptyView.visibility = View.GONE
        binding.planList.visibility = View.VISIBLE

        binding.tvGoal.text = "目标：${plan.goal}"
        binding.tvGoal.visibility = View.VISIBLE

        val items = plan.items.orEmpty()
        adapter.submit(items)
        binding.planList.visibility = if (items.isEmpty()) View.GONE else View.VISIBLE
        binding.emptyView.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE

        val completed = items.count { it.isCompleted == 1 }
        val total = items.size
        binding.tvProgress.text = "已完成 $completed / $total 项"
        val progress = if (total > 0) (completed * 100 / total) else 0
        binding.progressBar.progress = progress
    }

    private fun setupActions() {
        binding.btnRegenerate.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("重新生成计划")
                .setMessage("将重新生成14天成长计划，确定吗？")
                .setPositiveButton("确定") { _, _ -> viewModel.regenerate(14) }
                .setNegativeButton("取消", null)
                .show()
        }
        binding.btnRefresh.setOnClickListener { viewModel.load() }
    }
}
