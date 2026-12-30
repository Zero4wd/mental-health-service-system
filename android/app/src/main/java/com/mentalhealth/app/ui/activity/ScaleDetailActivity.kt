package com.mentalhealth.app.ui.activity

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.RecyclerView
import com.mentalhealth.app.R
import com.mentalhealth.app.databinding.ActivityScaleDetailBinding
import com.mentalhealth.app.model.ScaleQuestion
import com.mentalhealth.app.ui.common.BaseActivity
import com.mentalhealth.app.ui.common.vertical
import com.mentalhealth.app.ui.viewmodel.ScaleDetailViewModel

/** 测评答题页 */
class ScaleDetailActivity : BaseActivity() {

    private lateinit var binding: ActivityScaleDetailBinding
    private val viewModel: ScaleDetailViewModel by lazy { ViewModelProvider(this)[ScaleDetailViewModel::class.java] }

    private var scaleId: Long = 0
    private lateinit var adapter: QuestionAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityScaleDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        scaleId = intent.getLongExtra("scale_id", 0L)
        if (scaleId <= 0) {
            toast("量表参数错误")
            finish()
            return
        }

        ensureLoggedIn {
            binding.questionList.vertical()
            adapter = QuestionAdapter { qId, value, score -> viewModel.answer(qId, value, score) }
            binding.questionList.adapter = adapter

            viewModel.detail.observe(this) { detail ->
                if (detail == null) return@observe
                detail.scale?.let {
                    binding.tvTitle.text = it.name
                    binding.tvDesc.text = "${it.description}（共 ${it.questionCount} 题）"
                }
                adapter.submit(detail.questions)
            }
            viewModel.result.observe(this) { record ->
                if (record != null) {
                    startActivity(Intent(this, AssessmentResultActivity::class.java)
                        .putExtra("record_id", record.id)
                        .putExtra("risk_level", record.riskLevel)
                        .putExtra("total_score", record.totalScore)
                        .putExtra("result_text", record.resultText))
                    finish()
                }
            }
            viewModel.submitting.observe(this) { binding.btnSubmit.isEnabled = !it }
            observeToast(viewModel.message)

            binding.btnSubmit.setOnClickListener { viewModel.submit(scaleId) }
            viewModel.load(scaleId)
        }
    }

    private class QuestionAdapter(
        private val onAnswer: (Long, String, Int) -> Unit
    ) : RecyclerView.Adapter<QuestionAdapter.VH>() {

        private val items = mutableListOf<ScaleQuestion>()

        fun submit(list: List<ScaleQuestion>) {
            items.clear()
            items.addAll(list)
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val v = LayoutInflater.from(parent.context).inflate(R.layout.item_question, parent, false)
            return VH(v)
        }

        override fun getItemCount() = items.size

        override fun onBindViewHolder(holder: VH, position: Int) {
            val q = items[position]
            holder.tvQuestion.text = "${q.questionNo}. ${q.content}"
            holder.rg.removeAllViews()
            val options = q.optionList
            options.forEachIndexed { i, opt ->
                val rb = RadioButton(holder.rg.context)
                rb.text = opt.text  // 显示选项文本
                rb.tag = opt.score  // 存储分数
                holder.rg.addView(rb)
            }
            holder.rg.setOnCheckedChangeListener(null)
            holder.rg.setOnCheckedChangeListener { _, checkedId ->
                val rb = holder.rg.findViewById<RadioButton>(checkedId) ?: return@setOnCheckedChangeListener
                val score = rb.tag as? Int ?: 1
                onAnswer(q.id, rb.text.toString(), score)
            }
        }

        class VH(v: View) : RecyclerView.ViewHolder(v) {
            val tvQuestion: TextView = v.findViewById(R.id.tvQuestion)
            val rg: RadioGroup = v.findViewById(R.id.rgOptions)
        }
    }
}
