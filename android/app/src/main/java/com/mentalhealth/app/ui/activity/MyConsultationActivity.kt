package com.mentalhealth.app.ui.activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.lifecycle.ViewModelProvider
import com.mentalhealth.app.R
import com.mentalhealth.app.databinding.ActivityMyConsultationBinding
import com.mentalhealth.app.model.ConsultationRecord
import com.mentalhealth.app.ui.common.BaseActivity
import com.mentalhealth.app.ui.common.GenericAdapter
import com.mentalhealth.app.ui.common.formatTime
import com.mentalhealth.app.ui.common.vertical
import com.mentalhealth.app.ui.viewmodel.ConsultationViewModel

/** 我的咨询列表页 */
class MyConsultationActivity : BaseActivity() {

    private lateinit var binding: ActivityMyConsultationBinding
    private val viewModel: ConsultationViewModel by lazy { ViewModelProvider(this)[ConsultationViewModel::class.java] }
    private lateinit var adapter: GenericAdapter<ConsultationRecord>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMyConsultationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ensureLoggedIn {
            binding.recordList.vertical()
            adapter = GenericAdapter(R.layout.item_consultation_record) { v, item, _ ->
                v.findViewById<TextView>(R.id.consTitle).text = "咨询 #${item.id}"
                v.findViewById<TextView>(R.id.consMeta).text =
                    "${item.summary.ifBlank { "暂无摘要" }} · ${formatTime(item.createTime)}"
                v.setOnClickListener {
                    startActivity(Intent(this@MyConsultationActivity, ConsultationChatActivity::class.java)
                        .putExtra("consultation_id", item.id))
                }
            }
            binding.recordList.adapter = adapter

            viewModel.records.observe(this) { list ->
                adapter.submit(list)
                val empty = list.isEmpty()
                binding.emptyView.visibility = if (empty) View.VISIBLE else View.GONE
                binding.recordList.visibility = if (empty) View.GONE else View.VISIBLE
            }
            binding.btnGoAppointment.setOnClickListener {
                startActivity(Intent(this, AppointmentActivity::class.java))
            }
            // 右上角「刷新」：之前只画了文字没挂事件，点了没反应
            binding.btnRefresh.setOnClickListener { viewModel.loadMy() }
            observeToast(viewModel.message)
            viewModel.loadMy()
        }
    }
}
