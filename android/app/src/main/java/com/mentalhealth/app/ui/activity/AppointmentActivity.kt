package com.mentalhealth.app.ui.activity

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.ViewModelProvider
import com.mentalhealth.app.R
import com.mentalhealth.app.databinding.ActivityAppointmentBinding
import com.mentalhealth.app.model.Appointment
import com.mentalhealth.app.model.CounselorInfo
import com.mentalhealth.app.ui.common.BaseActivity
import com.mentalhealth.app.ui.common.GenericAdapter
import com.mentalhealth.app.ui.common.formatAppointmentTime
import com.mentalhealth.app.ui.common.vertical
import com.mentalhealth.app.ui.viewmodel.AppointmentViewModel

/** 咨询预约页 */
class AppointmentActivity : BaseActivity() {

    private lateinit var binding: ActivityAppointmentBinding
    private val viewModel: AppointmentViewModel by lazy { ViewModelProvider(this)[AppointmentViewModel::class.java] }
    private lateinit var adapter: GenericAdapter<Appointment>

    /** 从可预约列表选中的人员 ID，>0 表示已选择 */
    private var selectedCounselorId = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAppointmentBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ensureLoggedIn {
            binding.apptList.vertical()
            adapter = GenericAdapter(R.layout.item_appointment) { v, item, _ ->
                v.findViewById<TextView>(R.id.apptTime).text = "预约时间：${formatAppointmentTime(item.appointmentTime)}"
                v.findViewById<TextView>(R.id.apptStatus).text = item.statusText
                v.findViewById<TextView>(R.id.apptReason).text = item.reason.ifBlank { "（无说明）" }
                val btnCancel = v.findViewById<TextView>(R.id.btnCancel)
                if (item.status == 0 || item.status == 1) {
                    btnCancel.visibility = View.VISIBLE
                    // 取消不可撤销，先弹窗确认，避免误触
                    btnCancel.setOnClickListener {
                        AlertDialog.Builder(this)
                            .setTitle("取消预约")
                            .setMessage("确定取消 ${formatAppointmentTime(item.appointmentTime)} 的预约吗？")
                            .setPositiveButton("取消预约") { _, _ -> viewModel.cancel(item.id, "用户主动取消") }
                            .setNegativeButton("再想想", null)
                            .show()
                    }
                } else {
                    btnCancel.visibility = View.GONE
                }
            }
            binding.apptList.adapter = adapter

            viewModel.appointments.observe(this) { list ->
                adapter.submit(list)
                binding.emptyView.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
            }
            viewModel.counselors.observe(this) { list ->
                if (list.isEmpty()) {
                    binding.tvCounselorHint.text = "当前暂无在线的可预约咨询师，可手动填写咨询师 ID"
                    binding.etCounselorId.visibility = View.VISIBLE
                    binding.tvCounselorSelect.visibility = View.GONE
                } else {
                    binding.tvCounselorHint.text = "请选择可预约咨询师（共 ${list.size} 人）"
                    binding.etCounselorId.visibility = View.GONE
                    binding.tvCounselorSelect.visibility = View.VISIBLE
                    binding.tvCounselorSelect.setOnClickListener { showCounselorPicker(list) }
                }
            }
            viewModel.counselorUnavailable.observe(this) { unavailable ->
                if (unavailable) {
                    binding.tvCounselorHint.text = "加载咨询师列表失败，可手动填写咨询师 ID"
                    binding.etCounselorId.visibility = View.VISIBLE
                    binding.tvCounselorSelect.visibility = View.GONE
                }
            }
            viewModel.booked.observe(this) { ok -> if (ok) viewModel.loadMy() }
            observeToast(viewModel.message)

            binding.btnBook.setOnClickListener {
                val counselorId = if (selectedCounselorId > 0) {
                    selectedCounselorId
                } else {
                    binding.etCounselorId.text.toString().trim().toLongOrNull() ?: 0L
                }
                val time = binding.etTime.text.toString().trim()
                val reason = binding.etReason.text.toString().trim()
                viewModel.book(counselorId, time, reason)
            }

            viewModel.loadCounselors()
            viewModel.loadMy()
        }
    }

    /** 弹出可预约人员单选对话框 */
    private fun showCounselorPicker(list: List<CounselorInfo>) {
        val names = list.map { it.displayName }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle("选择咨询师")
            .setItems(names) { _, which ->
                val counselor = list[which]
                selectedCounselorId = counselor.id
                binding.tvCounselorSelect.text = "已选择：${counselor.displayName}"
            }
            .setNegativeButton("取消", null)
            .show()
    }
}
